package dev.kizuna.meridian.decor;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.pathfinder.PathComputationType;

/** 垂绳、垂绸：挂在上一格底下，一段接一段，最末一段自己带梢；上头断了整条掉下来。 */
public final class HangingBlock extends DecorBlock {
    public static final BooleanProperty END = BooleanProperty.create("end");

    public HangingBlock(DecorKind kind, Properties properties) {
        super(kind, properties);
        registerDefaultState(defaultBlockState().setValue(END, true));
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return simpleCodec(properties -> new HangingBlock(kind, properties));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(END);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        var level = context.getLevel();
        var pos = context.getClickedPos();
        var above = level.getBlockState(pos.above());
        var state = super.getStateForPlacement(context).setValue(END, !level.getBlockState(pos.below()).is(this));
        // 接着上一段放，花纹朝向跟着它。
        return above.is(this) ? state.setValue(FACING, above.getValue(FACING)) : state;
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        var above = level.getBlockState(pos.above());
        return above.is(this) || !above.getCollisionShape(level, pos.above()).isEmpty();
    }

    @Override
    protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos,
            Direction side, BlockPos neighborPos, BlockState neighbor, RandomSource random) {
        if (side == Direction.UP && !canSurvive(state, level, pos)) {
            return Blocks.AIR.defaultBlockState();
        }
        var next = super.updateShape(state, level, ticks, pos, side, neighborPos, neighbor, random);
        return side == Direction.DOWN ? next.setValue(END, !neighbor.is(this)) : next;
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return true;
    }
}
