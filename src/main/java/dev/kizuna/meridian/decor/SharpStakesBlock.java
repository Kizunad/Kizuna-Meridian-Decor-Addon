package dev.kizuna.meridian.decor;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
/** 木尖桩：摔在上面照滴水石锥的算法加重，伤害类型也用它的，伤落在腿脚。 */
public final class SharpStakesBlock extends DecorBlock {
    private static final double EXTRA_HEIGHT = 2.5;
    private static final float HARSHER = 2;

    public SharpStakesBlock(DecorKind kind, Properties properties) {
        super(kind, properties);
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return simpleCodec(properties -> new SharpStakesBlock(kind, properties));
    }

    @Override
    public void fallOn(Level level, BlockState state, BlockPos pos, Entity entity, double distance) {
        entity.causeFallDamage(distance + EXTRA_HEIGHT, HARSHER, level.damageSources().stalagmite());
    }
}
