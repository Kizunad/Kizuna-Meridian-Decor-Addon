package dev.kizuna.meridian.decor;

import com.mojang.serialization.MapCodec;
import java.util.Comparator;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** 能坐的：空手或拿着东西右键坐下，潜行起身。长凳坐两个人。 */
public final class SeatBlock extends DecorBlock {
    private static final double SAME_PLACE = 0.2;

    public SeatBlock(DecorKind kind, Properties properties) {
        super(kind, properties);
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return simpleCodec(properties -> new SeatBlock(kind, properties));
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
            BlockHitResult hit) {
        if (player.isSecondaryUseActive() || player.isPassenger()) {
            return InteractionResult.PASS;
        }
        var free = places(state, pos).stream().filter(place -> !taken(level, place))
                .min(Comparator.comparingDouble(place -> place.distanceToSqr(hit.getLocation())));
        if (free.isEmpty()) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide()) {
            var seat = new SeatEntity(DecorMod.SEAT, level);
            seat.snapTo(free.get(), facing(state, pos, player).toYRot(), 0);
            level.addFreshEntity(seat);
            if (!player.startRiding(seat)) {
                seat.discard();
                return InteractionResult.PASS;
            }
        }
        return InteractionResult.SUCCESS;
    }

    private static boolean taken(Level level, Vec3 place) {
        return !level.getEntitiesOfClass(SeatEntity.class, AABB.ofSize(place, SAME_PLACE, SAME_PLACE, SAME_PLACE))
                .isEmpty();
    }

    /** 坐面上的位置。 */
    private List<Vec3> places(BlockState state, BlockPos pos) {
        double top = switch (kind) {
            case LEANING_BENCH_RAIL -> 8.2;
            case ROUND_BACK_CHAIR, OFFICIAL_HAT_CHAIR -> 8.95;
            default -> 8.8;
        } / 16;
        var center = Vec3.upFromBottomCenterOf(pos, top);
        if (kind != DecorKind.LONG_BENCH) {
            return List.of(center);
        }
        var along = Vec3.atLowerCornerOf(state.getValue(FACING).getClockWise().getUnitVec3i()).scale(0.25);
        return List.of(center.add(along), center.subtract(along));
    }

    /** 坐下后面朝哪边：椅子朝正面，美人靠背朝外，凳子朝人来的那边。 */
    private Direction facing(BlockState state, BlockPos pos, Player player) {
        var front = state.getValue(FACING);
        var toward = player.position().subtract(Vec3.atBottomCenterOf(pos));
        return switch (kind) {
            case LEANING_BENCH_RAIL -> front.getOpposite();
            case LONG_BENCH -> toward.x * front.getStepX() + toward.z * front.getStepZ() >= 0
                    ? front : front.getOpposite();
            case SQUARE_STOOL -> Direction.getApproximateNearest(toward.x, 0, toward.z);
            default -> front;
        };
    }
}
