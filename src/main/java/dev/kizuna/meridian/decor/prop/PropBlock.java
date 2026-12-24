package dev.kizuna.meridian.decor.prop;

import com.mojang.serialization.MapCodec;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * 照表登记的多格摆件。每个部件格是一个方块，玩家放一件就铺满，拆任何一格整件都没了、只掉一份。
 * 建筑模板是逐格写的，所以缺了别的格不自毁，只在被拆、被换掉时带走其余各格。
 */
public final class PropBlock extends HorizontalDirectionalBlock implements SimpleWaterloggedBlock {
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
    public static final EnumProperty<PropHead> HEAD = EnumProperty.create("head", PropHead.class);
    /** 八仙桌的桌面比整格矮一点，也要摆得住。 */
    private static final double LOWEST_TOP = 15 / 16.0;
    private final PropSpec spec;
    private final IntegerProperty part;
    private final List<Map<Direction, VoxelShape>> outlines;
    private final List<Map<Direction, VoxelShape>> collisions;

    public PropBlock(PropSpec spec, Properties properties) {
        // 父类构造时就会建状态、问形状，这几样得先有。
        this.spec = spec;
        this.part = spec.parts().size() > 1 ? IntegerProperty.create("part", 0, spec.parts().size() - 1) : null;
        this.outlines = spec.outlines().stream().map(Shapes::rotateHorizontal).toList();
        this.collisions = spec.collisions().stream().map(Shapes::rotateHorizontal).toList();
        super(properties);
        var state = stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(WATERLOGGED, false);
        if (part != null) {
            state = state.setValue(part, 0);
        }
        registerDefaultState(spec.heads() ? state.setValue(HEAD, PropHead.LEFT) : state);
    }

    public PropSpec spec() {
        return spec;
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return simpleCodec(properties -> new PropBlock(spec, properties));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, WATERLOGGED);
        if (part != null) {
            builder.add(part);
        }
        if (spec.heads()) {
            builder.add(HEAD);
        }
    }

    public int part(BlockState state) {
        return part == null ? 0 : state.getValue(part);
    }

    /** 整件各格的位置，次序和表里的部件一样。 */
    public List<BlockPos> cells(BlockPos pos, BlockState state) {
        var turn = turn(state.getValue(FACING));
        var origin = pos.subtract(spec.parts().get(part(state)).rotate(turn));
        var cells = new ArrayList<BlockPos>();
        for (var offset : spec.parts()) {
            cells.add(origin.offset(offset.rotate(turn)));
        }
        return cells;
    }

    private static Rotation turn(Direction facing) {
        return switch (facing) {
            case EAST -> Rotation.CLOCKWISE_90;
            case SOUTH -> Rotation.CLOCKWISE_180;
            case WEST -> Rotation.COUNTERCLOCKWISE_90;
            default -> Rotation.NONE;
        };
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        var level = context.getLevel();
        var pos = context.getClickedPos();
        var state = defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite())
                .setValue(WATERLOGGED, level.getFluidState(pos).is(Fluids.WATER));
        if (part != null) {
            state = state.setValue(part, spec.footing());
        }
        if (spec.heads()) {
            // 照位置挑头，成排放下去自然是混的；缺头的只由模板和指令放。
            state = state.setValue(HEAD, PropHead.values()[Math.floorMod(Long.hashCode(Mth.getSeed(pos)), 3)]);
        }
        for (var cell : cells(pos, state)) {
            if (level.isOutsideBuildHeight(cell) || !level.getWorldBorder().isWithinBounds(cell)
                    || !cell.equals(pos) && !level.getBlockState(cell).canBeReplaced()) {
                return null;
            }
        }
        return state;
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (part == null || level.isClientSide()) {
            return;
        }
        var cells = cells(pos, state);
        for (int i = 0; i < cells.size(); i++) {
            var cell = cells.get(i);
            if (!cell.equals(pos)) {
                level.setBlock(cell, state.setValue(part, i)
                        .setValue(WATERLOGGED, level.getFluidState(cell).is(Fluids.WATER)), UPDATE_ALL);
            }
        }
    }

    @Override
    protected void affectNeighborsAfterRemoval(BlockState state, ServerLevel level, BlockPos pos,
            boolean movedByPiston) {
        super.affectNeighborsAfterRemoval(state, level, pos, movedByPiston);
        var cells = cells(pos, state);
        for (int i = 0; i < cells.size(); i++) {
            var other = level.getBlockState(cells.get(i));
            if (!cells.get(i).equals(pos) && other.is(this) && part(other) == i
                    && other.getValue(FACING) == state.getValue(FACING)) {
                level.setBlock(cells.get(i), other.getFluidState().createLegacyBlock(),
                        UPDATE_ALL | UPDATE_SUPPRESS_DROPS);
            }
        }
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
            BlockHitResult hit) {
        if (spec.sound().isEmpty()) {
            return super.useWithoutItem(state, level, pos, player, hit);
        }
        var sound = BuiltInRegistries.SOUND_EVENT.getValue(Identifier.parse(spec.sound()));
        level.playSound(player, pos, sound, SoundSource.BLOCKS, 2, spec.pitch());
        return InteractionResult.SUCCESS;
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        if (!spec.handheld()) {
            return super.canSurvive(state, level, pos);
        }
        var below = pos.below();
        var top = level.getBlockState(below).getCollisionShape(level, below);
        return !top.isEmpty() && top.max(Direction.Axis.Y, 0.5, 0.5) >= LOWEST_TOP;
    }

    @Override
    protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos,
            Direction side, BlockPos neighborPos, BlockState neighbor, RandomSource random) {
        if (spec.handheld() && side == Direction.DOWN && !canSurvive(state, level, pos)) {
            return Blocks.AIR.defaultBlockState();
        }
        if (state.getValue(WATERLOGGED)) {
            ticks.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }
        return super.updateShape(state, level, ticks, pos, side, neighborPos, neighbor, random);
    }

    @Override
    protected FluidState getFluidState(BlockState state) {
        return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return outlines.get(part(state)).get(state.getValue(FACING));
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos,
            CollisionContext context) {
        return collisions.get(part(state)).get(state.getValue(FACING));
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return spec.handheld();
    }
}
