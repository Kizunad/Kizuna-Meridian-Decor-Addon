package dev.kizuna.meridian.decor;

import com.mojang.serialization.MapCodec;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** 有四个朝向的摆设和构件。 */
public class DecorBlock extends HorizontalDirectionalBlock implements SimpleWaterloggedBlock {
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
    protected final DecorKind kind;
    private final Map<Direction, VoxelShape> outlines;
    private final Map<Direction, VoxelShape> collisions;

    public DecorBlock(DecorKind kind, Properties properties) {
        // 父类构造时就会问要不要按形状遮光，得先有 kind。
        this.kind = kind;
        super(properties);
        this.outlines = Shapes.rotateHorizontal(kind.outline);
        this.collisions = Shapes.rotateHorizontal(kind.collision);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(WATERLOGGED, false));
    }

    public DecorKind kind() {
        return kind;
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return simpleCodec(properties -> new DecorBlock(kind, properties));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, WATERLOGGED);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        var look = context.getHorizontalDirection();
        var facing = switch (kind.turn) {
            case CORNER -> corner(context.getRotation());
            case ALONG -> end(context.getLevel(), context.getClickedPos(), look);
            // 柱子在西：点着柱子的侧面放就贴着它，不然贴着人看的那边。
            case BRACE -> (context.getClickedFace().getAxis().isHorizontal()
                    ? context.getClickedFace().getOpposite() : look).getClockWise();
            // 美人靠在屋里放，坐面朝着人。
            case SEAT -> kind == DecorKind.LEANING_BENCH_RAIL ? look : look.getOpposite();
            default -> look.getOpposite();
        };
        return defaultBlockState().setValue(FACING, facing)
                .setValue(WATERLOGGED, context.getLevel().getFluidState(context.getClickedPos()).is(Fluids.WATER));
    }

    /** 脊的端头（朝北时外头在西）：叠在端头上就跟着它，挨着脊就背对着脊收口，都没有就朝人看的那边收口。 */
    private static Direction end(BlockGetter level, BlockPos pos, Direction look) {
        if (level.getBlockState(pos.below()).getBlock() instanceof DecorBlock below
                && below.kind.turn == DecorKind.Turn.ALONG) {
            return level.getBlockState(pos.below()).getValue(FACING);
        }
        for (var side : Direction.Plane.HORIZONTAL) {
            var neighbor = level.getBlockState(pos.relative(side));
            if (neighbor.getBlock() instanceof DecorBlock block && block.kind.ridge()
                    && neighbor.getValue(FACING).getAxis() != side.getAxis()) {
                return side.getOpposite().getClockWise();
            }
        }
        return look.getClockWise();
    }

    /** 低角朝向放的人：朝北是西北角低，顺时针依次东北、东南、西南。 */
    static Direction corner(float yaw) {
        return switch (Math.floorMod((int) Math.floor(yaw / 90), 4)) {
            case 0 -> Direction.EAST;
            case 1 -> Direction.SOUTH;
            case 2 -> Direction.WEST;
            default -> Direction.NORTH;
        };
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        var facing = state.getValue(FACING);
        if (mirror == Mirror.NONE) {
            return state;
        }
        return state.setValue(FACING, switch (kind.turn) {
            // 角在两个方向之间：翻东西换到隔壁的角，翻南北换到另一边的角。
            case CORNER -> (facing.getAxis() == Direction.Axis.Z) == (mirror == Mirror.FRONT_BACK)
                    ? facing.getClockWise() : facing.getCounterClockWise();
            case ALONG, BRACE -> mirror.mirror(facing.getClockWise()).getCounterClockWise();
            default -> mirror.mirror(facing);
        });
    }

    @Override
    protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos,
            Direction side, BlockPos neighborPos, BlockState neighbor, RandomSource random) {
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
        return outlines.get(state.getValue(FACING));
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos,
            CollisionContext context) {
        return collisions.get(state.getValue(FACING));
    }

    @Override
    protected boolean useShapeForLightOcclusion(BlockState state) {
        return kind.roof();
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }
}
