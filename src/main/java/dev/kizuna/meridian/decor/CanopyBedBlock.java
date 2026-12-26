package dev.kizuna.meridian.decor;

import com.mojang.serialization.MapCodec;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.state.BlockState;
/** 架子床：两格长，睡觉、记出生点都和原版床一样；放下时敞着的长边朝着人，床头在人的左手。 */
public final class CanopyBedBlock extends BedBlock {
    public CanopyBedBlock(Properties properties) {
        super(DyeColor.BLUE, properties);
    }

    @Override
    @SuppressWarnings("unchecked")
    public MapCodec<BedBlock> codec() {
        return (MapCodec<BedBlock>) (MapCodec<?>) simpleCodec(CanopyBedBlock::new);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        var head = context.getHorizontalDirection().getCounterClockWise();
        var beside = context.getClickedPos().relative(head);
        var level = context.getLevel();
        return level.getBlockState(beside).canBeReplaced(context) && level.getWorldBorder().isWithinBounds(beside)
                ? defaultBlockState().setValue(FACING, head) : null;
    }
}
