package dev.kizuna.meridian.decor;

import com.mojang.serialization.MapCodec;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** 双数进深的鸱吻，骑在两格当中。朝北时外头在西：右件骑南边那条格线，左件骑北边那条。 */
public final class EvenRidgeDragonBlock extends DecorBlock {
    public static final EnumProperty<SidedDecorBlock.Side> SIDE = SidedDecorBlock.SIDE;
    private final Map<Direction, VoxelShape> left;

    public EvenRidgeDragonBlock(DecorKind kind, Properties properties) {
        super(kind, properties);
        this.left = Shapes.rotateHorizontal(Block.box(0, 0, 0, 16, 16, 4));
        registerDefaultState(defaultBlockState().setValue(SIDE, SidedDecorBlock.Side.RIGHT));
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return simpleCodec(properties -> new EvenRidgeDragonBlock(kind, properties));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(SIDE);
    }

    /** 挨着双数正脊就骑在同一条格线上，没挨着看点在哪半边。 */
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        var state = super.getStateForPlacement(context);
        var facing = state.getValue(FACING);
        var right = facing.getOpposite();
        var ridge = context.getLevel().getBlockState(context.getClickedPos().relative(facing.getClockWise()));
        boolean onRight;
        if (ridge.getBlock() instanceof DecorBlock block && block.kind().base == DecorKind.MAIN_RIDGE_EVEN
                && ridge.getValue(FACING).getAxis() == facing.getAxis()) {
            onRight = ridge.getValue(FACING).getOpposite() == right;
        } else {
            var hit = context.getClickLocation().subtract(Vec3.atCenterOf(context.getClickedPos()));
            onRight = hit.x * right.getStepX() + hit.z * right.getStepZ() >= 0;
        }
        return state.setValue(SIDE, onRight ? SidedDecorBlock.Side.RIGHT : SidedDecorBlock.Side.LEFT);
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        return mirror == Mirror.NONE ? state : super.mirror(state, mirror).cycle(SIDE);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return state.getValue(SIDE) == SidedDecorBlock.Side.LEFT ? left.get(state.getValue(FACING))
                : super.getShape(state, level, pos, context);
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos,
            CollisionContext context) {
        return getShape(state, level, pos, context);
    }
}
