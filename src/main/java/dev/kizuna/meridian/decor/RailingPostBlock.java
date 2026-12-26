package dev.kizuna.meridian.decor;

import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.PipeBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** 栏杆望柱：不分朝向，哪边挨着同一种栏杆就往哪边接。 */
public final class RailingPostBlock extends Block implements SimpleWaterloggedBlock {
    public static final BooleanProperty WATERLOGGED = DecorBlock.WATERLOGGED;
    private static final Map<Direction, VoxelShape> ARMS = Shapes.rotateHorizontal(Block.box(6.4, 0, 0, 9.6, 16, 6));
    private static final Map<Direction, VoxelShape> TALL_ARMS =
            Shapes.rotateHorizontal(Block.box(6.4, 0, 0, 9.6, 24, 6));

    private final DecorKind kind;
    private final DecorKind railing;

    public RailingPostBlock(DecorKind kind, Properties properties) {
        super(properties);
        this.kind = kind;
        this.railing = kind == DecorKind.STONE_RAILING_POST ? DecorKind.STONE_RAILING : DecorKind.RAILING;
        var state = stateDefinition.any().setValue(WATERLOGGED, false);
        for (var side : Direction.Plane.HORIZONTAL) {
            state = state.setValue(arm(side), false);
        }
        registerDefaultState(state);
    }

    public static BooleanProperty arm(Direction side) {
        return PipeBlock.PROPERTY_BY_DIRECTION.get(side);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(WATERLOGGED);
        Direction.Plane.HORIZONTAL.forEach(side -> builder.add(arm(side)));
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        var state = defaultBlockState().setValue(WATERLOGGED,
                context.getLevel().getFluidState(context.getClickedPos()).is(Fluids.WATER));
        for (var side : Direction.Plane.HORIZONTAL) {
            state = state.setValue(arm(side),
                    joins(context.getLevel().getBlockState(context.getClickedPos().relative(side)), side));
        }
        return state;
    }

    private boolean joins(BlockState neighbor, Direction side) {
        return neighbor.is(this)
                || neighbor.getBlock() instanceof DecorBlock block && block.kind() == railing
                && neighbor.getValue(DecorBlock.FACING).getAxis() != side.getAxis();
    }

    @Override
    protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos,
            Direction side, BlockPos neighborPos, BlockState neighbor, RandomSource random) {
        if (state.getValue(WATERLOGGED)) {
            ticks.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }
        return side.getAxis().isHorizontal() ? state.setValue(arm(side), joins(neighbor, side)) : state;
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        var turned = state;
        for (var side : Direction.Plane.HORIZONTAL) {
            turned = turned.setValue(arm(rotation.rotate(side)), state.getValue(arm(side)));
        }
        return turned;
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        var turned = state;
        for (var side : Direction.Plane.HORIZONTAL) {
            turned = turned.setValue(arm(mirror.mirror(side)), state.getValue(arm(side)));
        }
        return turned;
    }

    @Override
    protected FluidState getFluidState(BlockState state) {
        return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return joined(state, kind.outline, ARMS);
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos,
            CollisionContext context) {
        return joined(state, kind.collision, TALL_ARMS);
    }

    private static VoxelShape joined(BlockState state, VoxelShape post, Map<Direction, VoxelShape> arms) {
        var shape = post;
        for (var side : Direction.Plane.HORIZONTAL) {
            if (state.getValue(arm(side))) {
                shape = Shapes.or(shape, arms.get(side));
            }
        }
        return shape;
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }
}
