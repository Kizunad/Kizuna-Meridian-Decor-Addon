package dev.kizuna.meridian.decor;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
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

/** 炉口：放下时带着余火，会发光；用锹盖灭、进水熄灭，用打火石或火焰弹再点着。 */
public final class SmelterMouthBlock extends DecorBlock {
    public static final BooleanProperty LIT = BlockStateProperties.LIT;
    private static final int GLOW = 9;

    public SmelterMouthBlock(DecorKind kind, Properties properties) {
        super(kind, properties);
        registerDefaultState(defaultBlockState().setValue(LIT, true));
    }

    static int light(BlockState state) {
        return state.getValue(LIT) ? GLOW : 0;
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return simpleCodec(properties -> new SmelterMouthBlock(kind, properties));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(LIT);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        var state = super.getStateForPlacement(context);
        return state.setValue(LIT, !state.getValue(WATERLOGGED));
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
            InteractionHand hand, BlockHitResult hit) {
        if (state.getValue(LIT) && stack.is(ItemTags.SHOVELS)) {
            turn(level, pos, state, player, SoundEvents.FIRE_EXTINGUISH);
            stack.hurtAndBreak(1, player, hand);
            return InteractionResult.SUCCESS;
        }
        if (!state.getValue(LIT) && !state.getValue(WATERLOGGED)) {
            if (stack.is(Items.FLINT_AND_STEEL)) {
                turn(level, pos, state, player, SoundEvents.FLINTANDSTEEL_USE);
                stack.hurtAndBreak(1, player, hand);
                return InteractionResult.SUCCESS;
            }
            if (stack.is(Items.FIRE_CHARGE)) {
                turn(level, pos, state, player, SoundEvents.FIRECHARGE_USE);
                stack.consume(1, player);
                return InteractionResult.SUCCESS;
            }
        }
        return super.useItemOn(stack, state, level, pos, player, hand, hit);
    }

    private static void turn(Level level, BlockPos pos, BlockState state, Player player, SoundEvent sound) {
        level.setBlock(pos, state.cycle(LIT), UPDATE_ALL);
        level.playSound(player, pos, sound, SoundSource.BLOCKS, 1, 1);
    }

    @Override
    public boolean placeLiquid(LevelAccessor level, BlockPos pos, BlockState state, FluidState fluid) {
        return super.placeLiquid(level, pos, state.setValue(LIT, false), fluid);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (!state.getValue(LIT)) {
            return;
        }
        var at = Vec3.atCenterOf(pos).add(state.getValue(FACING).getUnitVec3().scale(0.2))
                .add((random.nextDouble() - 0.5) * 0.3, -0.15, (random.nextDouble() - 0.5) * 0.3);
        level.addParticle(random.nextInt(3) == 0 ? ParticleTypes.SMALL_FLAME : ParticleTypes.SMOKE,
                at.x, at.y, at.z, 0, 0.01, 0);
        if (random.nextInt(10) == 0) {
            level.playLocalSound(at.x, at.y, at.z, SoundEvents.CAMPFIRE_CRACKLE, SoundSource.BLOCKS, 0.4F, 0.8F,
                    false /* distanceDelay */);
        }
    }
}
