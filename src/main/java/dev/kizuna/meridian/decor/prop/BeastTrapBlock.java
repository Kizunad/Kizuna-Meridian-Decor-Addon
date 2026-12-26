package dev.kizuna.meridian.decor.prop;

import com.mojang.serialization.MapCodec;
import dev.kizuna.meridian.decor.DecorMod;
import java.util.Locale;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

/** 捕兽夹：踩中就合拢，伤在腿脚，夹住了挪不动，掰上几下才松。空手右键能合上，合着的能再掰开。 */
public final class BeastTrapBlock extends PropBlock {
    public static final EnumProperty<Jaws> JAWS = EnumProperty.create("jaws", Jaws.class);
    public static final ResourceKey<DamageType> BITE = ResourceKey.create(Registries.DAMAGE_TYPE,
            Identifier.fromNamespaceAndPath(DecorMod.MOD_ID, "beast_trap"));
    private static final float DAMAGE = 5;
    /** 踩到中间的踏板才算，从边上擦过去不算。 */
    private static final VoxelShape PLATE = Block.box(5, 0, 5, 11, 4, 11);
    private static final Vec3 HELD = new Vec3(0.02, 0.05, 0.02);
    private static final int STRUGGLE_INTERVAL = 20;
    /** 自己挣脱平均要十来秒，拿手掰平均八下。 */
    private static final int STRUGGLE_ODDS = 10;
    private static final int PRY_ODDS = 8;

    public enum Jaws implements StringRepresentable {
        OPEN, BITING, SHUT;

        @Override
        public String getSerializedName() {
            return name().toLowerCase(Locale.ROOT);
        }
    }

    public BeastTrapBlock(PropSpec spec, Properties properties) {
        super(spec, properties);
        registerDefaultState(defaultBlockState().setValue(JAWS, Jaws.OPEN));
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return simpleCodec(properties -> new BeastTrapBlock(spec(), properties));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(JAWS);
    }

    @Override
    protected VoxelShape getEntityInsideCollisionShape(BlockState state, BlockGetter level, BlockPos pos,
            Entity entity) {
        return PLATE;
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity,
            InsideBlockEffectApplier effects, boolean precise) {
        if (state.getValue(JAWS) == Jaws.SHUT || !catches(entity)) {
            return;
        }
        entity.makeStuckInBlock(state, HELD);
        if (!(level instanceof ServerLevel server)) {
            return;
        }
        if (state.getValue(JAWS) == Jaws.OPEN) {
            turn(server, pos, state, Jaws.BITING, SoundEvents.IRON_TRAPDOOR_CLOSE, 0.6F);
            entity.hurtServer(server, bite(server), DAMAGE);
        }
        if (!server.getBlockTicks().hasScheduledTick(pos, this)) {
            server.scheduleTick(pos, this, STRUGGLE_INTERVAL);
        }
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (state.getValue(JAWS) != Jaws.BITING) {
            return;
        }
        if (!holding(level, pos) || random.nextInt(STRUGGLE_ODDS) == 0) {
            turn(level, pos, state, Jaws.SHUT, SoundEvents.CHAIN_BREAK, 0.8F);
        } else {
            level.scheduleTick(pos, this, STRUGGLE_INTERVAL);
        }
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
            BlockHitResult hit) {
        if (state.getValue(JAWS) == Jaws.SHUT && holding(level, pos)) {
            return InteractionResult.PASS;
        }
        if (level instanceof ServerLevel server) {
            switch (state.getValue(JAWS)) {
                case OPEN -> turn(server, pos, state, Jaws.SHUT, SoundEvents.IRON_TRAPDOOR_CLOSE, 0.6F);
                case SHUT -> turn(server, pos, state, Jaws.OPEN, SoundEvents.IRON_TRAPDOOR_OPEN, 0.6F);
                case BITING -> {
                    if (level.getRandom().nextInt(PRY_ODDS) == 0) {
                        turn(server, pos, state, Jaws.SHUT, SoundEvents.CHAIN_BREAK, 0.8F);
                    } else {
                        level.playSound(null, pos, SoundEvents.CHAIN_HIT, SoundSource.BLOCKS, 1, 0.8F);
                    }
                }
            }
        }
        return InteractionResult.SUCCESS;
    }

    private static DamageSource bite(ServerLevel level) {
        return new DamageSource(level.registryAccess().lookupOrThrow(Registries.DAMAGE_TYPE).getOrThrow(BITE));
    }

    private static void turn(ServerLevel level, BlockPos pos, BlockState state, Jaws jaws, SoundEvent sound,
            float pitch) {
        level.setBlock(pos, state.setValue(JAWS, jaws), UPDATE_ALL);
        level.playSound(null, pos, sound, SoundSource.BLOCKS, 1, pitch);
    }

    private static boolean holding(Level level, BlockPos pos) {
        return !level.getEntitiesOfClass(LivingEntity.class, PLATE.bounds().move(pos), BeastTrapBlock::catches)
                .isEmpty();
    }

    private static boolean catches(Entity entity) {
        return entity instanceof LivingEntity living && living.isAlive() && !entity.isInvulnerable()
                && !entity.isSpectator() && !(entity instanceof ArmorStand)
                && !(entity instanceof Player player && player.getAbilities().invulnerable);
    }

    /** 野物看不出这儿有夹子，照走不误。 */
    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return true;
    }
}
