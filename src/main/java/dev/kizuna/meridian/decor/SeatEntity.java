package dev.kizuna.meridian.decor;

import dev.kizuna.meridian.decor.prop.PropBlock;
import net.minecraft.core.Direction;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** 看不见的座位：人起身或椅子没了就消失；坐着退出游戏，座位跟着人存，回来还坐着。 */
public final class SeatEntity extends Entity {
    /** 坐着时头能往两边转多少度。 */
    private static final float HEAD_TURN = 100;

    /** 两个座位离得比这近就算同一个。 */
    private static final double SAME_PLACE = 0.2;

    public SeatEntity(EntityType<? extends SeatEntity> type, Level level) {
        super(type, level);
        noPhysics = true;
        setNoGravity(true);
    }

    /** 在这个位置坐下，脸朝 facing；潜行、已经坐着、有人占着都不坐。 */
    public static InteractionResult sit(Level level, Player player, Vec3 place, Direction facing) {
        if (player.isSecondaryUseActive() || player.isPassenger() || taken(level, place)) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide()) {
            var seat = new SeatEntity(DecorMod.SEAT, level);
            seat.snapTo(place, facing.toYRot(), 0);
            level.addFreshEntity(seat);
            if (!player.startRiding(seat)) {
                seat.discard();
                return InteractionResult.PASS;
            }
        }
        return InteractionResult.SUCCESS;
    }

    static boolean taken(Level level, Vec3 place) {
        return !level.getEntitiesOfClass(SeatEntity.class, AABB.ofSize(place, SAME_PLACE, SAME_PLACE, SAME_PLACE))
                .isEmpty();
    }

    @Override
    public void tick() {
        if (!level().isClientSide() && (!isVehicle() || !seated())) {
            ejectPassengers();
            discard();
        }
    }

    private boolean seated() {
        var block = level().getBlockState(blockPosition()).getBlock();
        return block instanceof SeatBlock || block instanceof PropBlock prop && prop.spec().seat() != null;
    }

    @Override
    protected void positionRider(Entity passenger, MoveFunction move) {
        super.positionRider(passenger, move);
        turnWithSeat(passenger);
    }

    @Override
    public void onPassengerTurned(Entity passenger) {
        turnWithSeat(passenger);
    }

    private void turnWithSeat(Entity passenger) {
        passenger.setYBodyRot(getYRot());
        float turn = Mth.wrapDegrees(passenger.getYRot() - getYRot());
        float excess = turn - Mth.clamp(turn, -HEAD_TURN, HEAD_TURN);
        passenger.yRotO -= excess;
        passenger.setYRot(passenger.getYRot() - excess);
        passenger.setYHeadRot(passenger.getYRot());
    }

    /** 往前站起来；前面被桌子挡着就站到座位上。 */
    @Override
    public Vec3 getDismountLocationForPassenger(LivingEntity passenger) {
        var front = Vec3.atBottomCenterOf(blockPosition().relative(getDirection()));
        var room = passenger.getDimensions(passenger.getPose()).makeBoundingBox(front);
        return level().noCollision(passenger, room) ? front : position();
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        return false;
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
    }
}
