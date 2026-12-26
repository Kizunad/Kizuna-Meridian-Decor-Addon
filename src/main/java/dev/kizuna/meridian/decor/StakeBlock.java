package dev.kizuna.meridian.decor;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
/** 梅花桩：一段段往上接，最顶上那段自己缠绳、露出桩面。 */
public final class StakeBlock extends DecorBlock {
    public static final BooleanProperty END = HangingBlock.END;

    public StakeBlock(DecorKind kind, Properties properties) {
        super(kind, properties);
        registerDefaultState(defaultBlockState().setValue(END, true));
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return simpleCodec(properties -> new StakeBlock(kind, properties));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(END);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return super.getStateForPlacement(context)
                .setValue(END, !context.getLevel().getBlockState(context.getClickedPos().above()).is(this));
    }

    @Override
    protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos,
            Direction side, BlockPos neighborPos, BlockState neighbor, RandomSource random) {
        var next = super.updateShape(state, level, ticks, pos, side, neighborPos, neighbor, random);
        return side == Direction.UP ? next.setValue(END, !neighbor.is(this)) : next;
    }
}
