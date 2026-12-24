package dev.kizuna.meridian.decor;

import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

/** 看不见的座位：人起身或椅子没了就消失；坐着退出游戏，座位跟着人存，回来还坐着。 */
public final class SeatEntity extends Entity {
    /** 坐着时头能往两边转多少度。 */
    private static final float HEAD_TURN = 100;

    public SeatEntity(EntityType<? extends SeatEntity> type, Level level) {
        super(type, level);
        noPhysics = true;
        setNoGravity(true);
    }

    @Override
    public void tick() {
        if (!level().isClientSide()
                && (!isVehicle() || !(level().getBlockState(blockPosition()).getBlock() instanceof SeatBlock))) {
            ejectPassengers();
            discard();
        }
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
