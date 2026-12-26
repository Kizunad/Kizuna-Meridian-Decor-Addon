package dev.kizuna.meridian.decor;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
/** 灯烛和糊纸的窗：右键点上、吹灭；进水就灭，水里点不着。 */
public final class LampBlock extends DecorBlock {
    public static final BooleanProperty LIT = BlockStateProperties.LIT;

    public LampBlock(DecorKind kind, Properties properties) {
        super(kind, properties);
        registerDefaultState(defaultBlockState().setValue(LIT, false));
    }

    static int light(DecorKind kind, BlockState state) {
        if (!state.getValue(LIT)) {
            return 0;
        }
        return switch (kind) {
            case CANDLE_STAND -> 14;
            case STONE_LAMP -> 13;
            case PAPER_WINDOW -> 11;
            default -> 10;
        };
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return simpleCodec(properties -> new LampBlock(kind, properties));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(LIT);
    }

    /** 灯放下就是亮的；窗子先暗着。 */
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        var state = super.getStateForPlacement(context);
        return state.setValue(LIT, kind != DecorKind.PAPER_WINDOW && !state.getValue(WATERLOGGED));
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
            BlockHitResult hit) {
        if (state.getValue(WATERLOGGED)) {
            return InteractionResult.PASS;
        }
        level.setBlock(pos, state.cycle(LIT), UPDATE_ALL);
        level.playSound(player, pos, state.getValue(LIT) ? SoundEvents.CANDLE_EXTINGUISH
                : SoundEvents.FLINTANDSTEEL_USE, SoundSource.BLOCKS, 0.7F, 1);
        return InteractionResult.SUCCESS;
    }

    @Override
    public boolean placeLiquid(LevelAccessor level, BlockPos pos, BlockState state, FluidState fluid) {
        return super.placeLiquid(level, pos, state.setValue(LIT, false), fluid);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (state.getValue(LIT) && random.nextInt(3) == 0
                && (kind == DecorKind.CANDLE_STAND || kind == DecorKind.OIL_LAMP)) {
            // 中间那根烛的火头；油灯的火头在碗沿正面。
            var tip = Vec3.upFromBottomCenterOf(pos, kind == DecorKind.CANDLE_STAND ? 1.72 : 0.6);
            if (kind == DecorKind.OIL_LAMP) {
                tip = tip.add(state.getValue(FACING).getUnitVec3().scale(0.2));
            }
            level.addParticle(ParticleTypes.SMOKE, tip.x, tip.y, tip.z, 0, 0, 0);
        }
    }
}
