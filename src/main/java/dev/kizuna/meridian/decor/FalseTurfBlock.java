package dev.kizuna.meridian.decor;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
/** 虚掩草皮：架在坑口的一层枝条和草。人或大的活物一踩就塌，连着的几格跟着陷；鸡兔这类小东西踩不塌。 */
public final class FalseTurfBlock extends DecorBlock {
    /** 比这小的踩不塌：狼、狐狸在下面，猪、羊和人在上面。单位是立方格。 */
    private static final double HEAVY = 0.6;
    private static final int SPREAD_DELAY = 2;

    public FalseTurfBlock(DecorKind kind, Properties properties) {
        super(kind, properties);
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return simpleCodec(properties -> new FalseTurfBlock(kind, properties));
    }

    @Override
    public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
        if (level instanceof ServerLevel server && heavy(entity)) {
            giveWay(server, pos);
        }
        super.stepOn(level, pos, state, entity);
    }

    /** 从高处落下来的，这一段摔伤照算，当场就塌；接着往坑底落的另算。原版调完这里就把下落距离清零，不结算就白免了。 */
    @Override
    public void fallOn(Level level, BlockState state, BlockPos pos, Entity entity, double distance) {
        super.fallOn(level, state, pos, entity, distance);
        if (level instanceof ServerLevel server && heavy(entity)) {
            giveWay(server, pos);
        }
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        giveWay(level, pos);
    }

    private static boolean heavy(Entity entity) {
        return entity instanceof Player || entity instanceof LivingEntity
                && entity.getBbWidth() * entity.getBbWidth() * entity.getBbHeight() >= HEAVY;
    }

    private void giveWay(ServerLevel level, BlockPos pos) {
        // 落下来塌掉以后，原版同一刻还会按旧状态问一次踩踏。
        if (!level.getBlockState(pos).is(this)) {
            return;
        }
        level.destroyBlock(pos, false);
        level.playSound(null, pos, SoundEvents.SCAFFOLDING_BREAK, SoundSource.BLOCKS, 1, 0.7F);
        for (var side : Direction.Plane.HORIZONTAL) {
            if (level.getBlockState(pos.relative(side)).is(this)) {
                level.scheduleTick(pos.relative(side), this, SPREAD_DELAY);
            }
        }
    }
}
