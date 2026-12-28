package dev.kizuna.meridian.decor.prop;

import com.mojang.serialization.MapCodec;
import dev.kizuna.meridian.decor.SeatEntity;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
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
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * 照表登记的多格摆件。每个部件格是一个方块，玩家放一件就铺满，拆任何一格整件都没了、只掉一份。
 * 建筑模板是逐格写的，所以缺了别的格不自毁，只在被拆、被换掉时带走其余各格。
 */
public class PropBlock extends HorizontalDirectionalBlock implements SimpleWaterloggedBlock {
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
        var state = defaultBlockState()
                .setValue(WATERLOGGED, level.getFluidState(pos).is(Fluids.WATER));
        if (part != null) {
            state = state.setValue(part, spec.footing());
        }
        if (spec.heads()) {
            state = state.setValue(HEAD, headAt(pos));
        }
        for (var facing : facings(context)) {
            var turned = state.setValue(FACING, facing);
            if (fits(turned, level, pos)) {
                return turned;
            }
        }
        return null;
    }

    /** 照位置挑头，成排放下去自然是混的；缺头的只由模板和指令放。 */
    static PropHead headAt(BlockPos pos) {
        return PropHead.values()[Math.floorMod(Long.hashCode(Mth.getSeed(pos)), 3)];
    }

    /** 头格放在 pos、别的属性照 state 时，整件各格该是什么。 */
    Map<BlockPos, BlockState> spread(BlockPos pos, BlockState state) {
        if (part == null) {
            return Map.of(pos, state);
        }
        var cells = cells(pos, state.setValue(part, spec.footing()));
        var spread = new LinkedHashMap<BlockPos, BlockState>();
        for (int i = 0; i < cells.size(); i++) {
            spread.put(cells.get(i), state.setValue(part, i));
        }
        return spread;
    }

    /** 贴墙的从眼前的墙挑起，哪面墙撑得住就贴哪面；别的正面朝着人。 */
    private List<Direction> facings(BlockPlaceContext context) {
        if (spec.mount() != PropSpec.Mount.WALL) {
            return List.of(context.getHorizontalDirection().getOpposite());
        }
        return Arrays.stream(context.getNearestLookingDirections()).filter(side -> side.getAxis().isHorizontal())
                .map(Direction::getOpposite).toList();
    }

    private boolean fits(BlockState state, Level level, BlockPos pos) {
        var cells = cells(pos, state);
        for (int i = 0; i < cells.size(); i++) {
            var cell = cells.get(i);
            if (level.isOutsideBuildHeight(cell) || !level.getWorldBorder().isWithinBounds(cell)
                    || !cell.equals(pos) && !level.getBlockState(cell).canBeReplaced()
                    || !held(state.getValue(FACING), i, level, cell)) {
                return false;
            }
        }
        return true;
    }

    /** 第 i 格有没有依托；挂着的只看系绳的那一格，别的格由它带着。 */
    private boolean held(Direction facing, int i, LevelReader level, BlockPos cell) {
        return switch (spec.mount()) {
            case GROUND -> true;
            case WALL -> {
                // 往外伸好几格的，只有最里面那格贴墙。
                var wall = cell.relative(facing.getOpposite());
                yield spec.parts().contains(spec.parts().get(i).south()) || level.getBlockState(wall).isFaceSturdy(level, wall, facing);
            }
            case HANG -> i != spec.footing() || beam(level, cell.above());
        };
    }

    /** 挂得住东西的：有碰撞的方块，或藤蔓这类没有碰撞、但人能攀的。 */
    private static boolean beam(LevelReader level, BlockPos pos) {
        var state = level.getBlockState(pos);
        return !state.getCollisionShape(level, pos).isEmpty() || state.is(BlockTags.CLIMBABLE);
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
        if (spec.seat() != null) {
            var facing = state.getValue(FACING);
            return SeatEntity.sit(level, player, Vec3.atBottomCenterOf(cells(pos, state).getFirst())
                    .add(0, spec.seat().y, 0).subtract(facing.getUnitVec3().scale(spec.seat().z)), facing);
        }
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
            return held(state.getValue(FACING), part(state), level, pos);
        }
        var below = pos.below();
        var top = level.getBlockState(below).getCollisionShape(level, below);
        return !top.isEmpty() && top.max(Direction.Axis.Y, 0.5, 0.5) >= LOWEST_TOP;
    }

    @Override
    protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos,
            Direction side, BlockPos neighborPos, BlockState neighbor, RandomSource random) {
        var support = switch (spec.mount()) {
            case WALL -> state.getValue(FACING).getOpposite();
            case HANG -> Direction.UP;
            case GROUND -> spec.handheld() ? Direction.DOWN : null;
        };
        if (side == support && !canSurvive(state, level, pos)) {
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
        return spec.handheld() || type == PathComputationType.LAND && spec.walk().contains(part(state));
    }
}
