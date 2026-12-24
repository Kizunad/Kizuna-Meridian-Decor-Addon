package dev.kizuna.meridian.decor;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.Direction;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.Vec3;

/** 分左右的屋面件（垂脊、翘角）。左右按人在屋外面对檐口看。 */
public final class SidedDecorBlock extends DecorBlock {
    public static final EnumProperty<Side> SIDE = EnumProperty.create("side", Side.class);

    public SidedDecorBlock(DecorKind kind, Properties properties) {
        super(kind, properties);
        registerDefaultState(defaultBlockState().setValue(SIDE, Side.RIGHT));
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return simpleCodec(properties -> new SidedDecorBlock(kind, properties));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(SIDE);
    }

    /** 一边接着同向的瓦，收头就放另一边；两边都没有或都有，看点在哪半边。 */
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        var state = super.getStateForPlacement(context);
        var facing = state.getValue(FACING);
        // 人面对檐口，右手边是朝向的逆时针方向。
        var right = facing.getCounterClockWise();
        boolean onRight = continues(context, right, facing);
        boolean onLeft = continues(context, right.getOpposite(), facing);
        if (onRight != onLeft) {
            return state.setValue(SIDE, onLeft ? Side.RIGHT : Side.LEFT);
        }
        var hit = context.getClickLocation().subtract(Vec3.atCenterOf(context.getClickedPos()));
        return state.setValue(SIDE, hit.x * right.getStepX() + hit.z * right.getStepZ() >= 0 ? Side.RIGHT : Side.LEFT);
    }

    private static boolean continues(BlockPlaceContext context, Direction side, Direction facing) {
        var neighbor = context.getLevel().getBlockState(context.getClickedPos().relative(side));
        return neighbor.getBlock() instanceof DecorBlock block && block.kind().roof()
                && neighbor.getValue(FACING) == facing;
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        return mirror == Mirror.NONE ? state : super.mirror(state, mirror).cycle(SIDE);
    }

    public enum Side implements StringRepresentable {
        LEFT("left"), RIGHT("right");

        private final String name;

        Side(String name) {
            this.name = name;
        }

        @Override
        public String getSerializedName() {
            return name;
        }
    }
}
