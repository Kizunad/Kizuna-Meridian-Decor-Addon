package dev.kizuna.meridian.decor;

import java.util.List;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** 掉落、配方、瓦坡能走能挡雨挡光、坐得下起得来、望柱自接、转向翻面不乱。 */
public final class DecorGameTest {
    /** 取样点避开碰撞箱常用的整数边线，压在线上时翻面前后算不算在内不一样。 */
    private static final double LOW = 2.1;
    private static final double HIGH = 13.9;
    private static final double STEP = 0.1;
    private static final double GRAVITY = -0.2;

    @GameTest
    public void everyBlockDropsItselfAndHasARecipe(GameTestHelper test) {
        var recipes = test.getLevel().getServer().getRecipeManager();
        for (DecorKind kind : DecorKind.values()) {
            var block = DecorMod.block(kind);
            var drops = Block.getDrops(block.defaultBlockState(), test.getLevel(), test.absolutePos(BlockPos.ZERO), null);
            test.assertTrue(drops.size() == 1 && drops.getFirst().is(block.asItem()), kind + " 掉的不是自己：" + drops);
            var recipe = ResourceKey.create(Registries.RECIPE, Identifier.parse("meridian_decor:" + kind.path()));
            test.assertTrue(recipes.byKey(recipe).isPresent(), kind + " 没有配方");
        }
        test.succeed();
    }

    /** 檐口起步，连走三格坡到脊边，一步都不用跳；每个朝向各走一遍。 */
    @GameTest
    public void roofsAreWalkedUpWithoutJumping(GameTestHelper test) {
        for (Direction facing : Direction.Plane.HORIZONTAL) {
            var up = facing.getOpposite();
            var start = new BlockPos(3, 1, 3).relative(facing, 2);
            var kinds = List.of(DecorKind.TILE_ROOF_EAVE, DecorKind.TILE_ROOF_SLOPE, DecorKind.SLOPING_RIDGE);
            for (int i = 0; i < kinds.size(); i++) {
                test.setBlock(start.relative(up, i).above(i), state(kinds.get(i), facing));
            }
            test.setBlock(start.relative(facing).below(), Blocks.STONE);
            var walker = test.spawnWithNoFreeWill(EntityTypes.ZOMBIE, start.relative(facing));
            walker.setNoGravity(true);
            var from = test.absoluteVec(Vec3.atBottomCenterOf(start)).add(facing.getUnitVec3().scale(0.9));
            walker.snapTo(from.x, from.y, from.z);
            walker.move(MoverType.SELF, new Vec3(0, GRAVITY, 0));
            for (int i = 0; i < 32; i++) {
                walker.move(MoverType.SELF, up.getUnitVec3().scale(STEP).add(0, GRAVITY, 0));
            }
            double climbed = walker.getY() - from.y;
            test.assertTrue(climbed > 2.7, facing + " 走瓦坡被卡住，只上了 " + climbed);
            walker.discard();
            for (int i = 0; i < kinds.size(); i++) {
                test.setBlock(start.relative(up, i).above(i), Blocks.AIR);
            }
        }
        test.succeed();
    }

    /** 四面瓦合成的小亭顶，四周用石头围死：屋里照不进天光，雨也落在瓦上。 */
    @GameTest(maxTicks = 200, skyAccess = true)
    public void roofsKeepOutRainAndDaylight(GameTestHelper test) {
        for (int x = 1; x <= 5; x++) {
            for (int z = 1; z <= 5; z++) {
                // 场地底下是空的，不铺地板天光会从墙脚钻进来。
                test.setBlock(x, 0, z, Blocks.STONE);
                for (int y = 1; y <= 2; y++) {
                    test.setBlock(x, y, z, x == 1 || x == 5 || z == 1 || z == 5 ? Blocks.STONE : Blocks.AIR);
                }
            }
        }
        for (int ring = 0; ring < 2; ring++) {
            int low = 1 + ring;
            int high = 5 - ring;
            int y = 3 + ring;
            var corner = ring == 0 ? DecorKind.UPTURNED_CORNER : DecorKind.TILE_ROOF_HIP;
            var side = ring == 0 ? DecorKind.TILE_ROOF_EAVE : DecorKind.TILE_ROOF_SLOPE;
            test.setBlock(new BlockPos(low, y, low), state(corner, Direction.NORTH));
            test.setBlock(new BlockPos(high, y, low), state(corner, Direction.EAST));
            test.setBlock(new BlockPos(high, y, high), state(corner, Direction.SOUTH));
            test.setBlock(new BlockPos(low, y, high), state(corner, Direction.WEST));
            for (int i = low + 1; i < high; i++) {
                test.setBlock(new BlockPos(i, y, low), state(side, Direction.NORTH));
                test.setBlock(new BlockPos(i, y, high), state(side, Direction.SOUTH));
                test.setBlock(new BlockPos(low, y, i), state(side, Direction.WEST));
                test.setBlock(new BlockPos(high, y, i), state(side, Direction.EAST));
            }
        }
        test.setBlock(new BlockPos(3, 5, 3), state(DecorKind.MAIN_RIDGE, Direction.NORTH));
        test.runAfterDelay(40, () -> {
            for (int x = 1; x <= 5; x++) {
                for (int z = 1; z <= 5; z++) {
                    var floor = test.absolutePos(new BlockPos(x, 1, z));
                    int ring = Math.min(Math.min(x, 6 - x), Math.min(z, 6 - z)) - 1;
                    int top = test.getLevel().getHeight(Heightmap.Types.MOTION_BLOCKING, floor.getX(), floor.getZ());
                    test.assertTrue(top == floor.getY() + 3 + ring,
                            x + "," + z + " 雨会漏进来，最高挡到 " + (top - floor.getY()));
                }
            }
            test.assertTrue(test.getLevel().getBrightness(LightLayer.SKY, test.absolutePos(new BlockPos(3, 9, 3))) == 15,
                    "测试场地上空没有天光");
            for (var inside : List.of(new BlockPos(3, 2, 3), new BlockPos(2, 1, 2), new BlockPos(3, 3, 2),
                    new BlockPos(3, 4, 3))) {
                int light = test.getLevel().getBrightness(LightLayer.SKY, test.absolutePos(inside));
                test.assertTrue(light == 0, inside + " 透进天光 " + light);
            }
            test.succeed();
        });
    }

    @GameTest(maxTicks = 100)
    public void seatsHoldPeopleAndVanishAfterwards(GameTestHelper test) {
        var bench = new BlockPos(2, 1, 2);
        test.setBlock(bench, state(DecorKind.LONG_BENCH, Direction.NORTH));
        var chair = new BlockPos(5, 1, 5);
        test.setBlock(chair, state(DecorKind.OFFICIAL_HAT_CHAIR, Direction.EAST));
        var first = test.makeMockPlayer(GameType.SURVIVAL);
        var second = test.makeMockPlayer(GameType.SURVIVAL);
        var third = test.makeMockPlayer(GameType.SURVIVAL);
        test.assertTrue(sit(test, bench, first) && sit(test, bench, second), "长凳坐不下两个人");
        test.assertFalse(sit(test, bench, third), "长凳坐了三个人");
        test.assertTrue(first.getVehicle().position().distanceTo(second.getVehicle().position()) > 0.4, "两个人坐在同一处");
        test.assertTrue(sit(test, chair, third), "官帽椅坐不下");
        test.assertTrue(third.getVehicle().getDirection() == Direction.EAST, "坐椅子没有朝正面");
        test.assertFalse(sit(test, chair, first), "坐着的人又坐了别处");
        first.stopRiding();
        second.stopRiding();
        test.setBlock(chair, Blocks.AIR);
        test.succeedWhen(() -> {
            test.assertFalse(third.isPassenger(), "椅子拆了人还坐着");
            test.assertTrue(test.getEntities(DecorMod.SEAT).isEmpty(), "座位没收掉");
        });
    }

    @GameTest
    public void postsReachForRailingsOnly(GameTestHelper test) {
        var at = new BlockPos(3, 1, 3);
        test.setBlock(at, DecorMod.block(DecorKind.RAILING_POST));
        test.setBlock(at.east(), state(DecorKind.RAILING, Direction.NORTH));
        test.setBlock(at.south(), state(DecorKind.RAILING, Direction.EAST));
        test.setBlock(at.west(), state(DecorKind.RAILING, Direction.EAST));
        test.setBlock(at.north(), Blocks.STONE);
        var post = test.getBlockState(at);
        for (Direction side : Direction.Plane.HORIZONTAL) {
            boolean expected = side == Direction.EAST || side == Direction.SOUTH;
            test.assertTrue(post.getValue(RailingPostBlock.arm(side)) == expected, "望柱往" + side + "接得不对");
        }
        test.setBlock(at.east(), Blocks.AIR);
        test.assertFalse(test.getBlockState(at).getValue(RailingPostBlock.arm(Direction.EAST)), "栏杆拆了望柱还伸着");
        test.succeed();
    }

    /** 碰撞箱跟着方块翻面和转向走：先翻方块再取形状，和先取形状再翻应当一样。 */
    @GameTest
    public void mirroredAndTurnedPiecesKeepTheirShape(GameTestHelper test) {
        for (DecorKind kind : DecorKind.values()) {
            for (BlockState state : DecorMod.block(kind).getStateDefinition().getPossibleStates()) {
                for (Mirror mirror : List.of(Mirror.FRONT_BACK, Mirror.LEFT_RIGHT)) {
                    test.assertTrue(state.mirror(mirror).mirror(mirror) == state, state + " 翻两次回不来");
                    for (double[] point : new double[][] {{LOW, LOW}, {LOW, HIGH}, {HIGH, LOW}, {HIGH, HIGH}}) {
                        double x = mirror == Mirror.FRONT_BACK ? 16 - point[0] : point[0];
                        double z = mirror == Mirror.LEFT_RIGHT ? 16 - point[1] : point[1];
                        test.assertTrue(height(test, state, point[0], point[1])
                                == height(test, state.mirror(mirror), x, z), state + " 翻面后形状不对 " + mirror);
                    }
                }
                test.assertTrue(height(test, state, LOW, LOW)
                        == height(test, state.rotate(Rotation.CLOCKWISE_90), HIGH, LOW), state + " 转向后形状不对");
            }
        }
        test.succeed();
    }

    /** 真的拿着方块放：檐口朝人，垂脊接着瓦收边，脊端背着脊收口，鸱吻跟着脊端，翻角低处朝人。 */
    @GameTest
    public void piecesFaceTheRightWayWhenPlaced(GameTestHelper test) {
        var player = test.makeMockPlayer(GameType.CREATIVE);
        test.assertTrue(place(test, player, DecorKind.TILE_ROOF_EAVE, new BlockPos(2, 1, 2), 0)
                .getValue(DecorBlock.FACING) == Direction.NORTH, "檐口没朝着人");
        var right = place(test, player, DecorKind.UPTURNED_EAVE, new BlockPos(1, 1, 2), 0);
        test.assertTrue(right.getValue(SidedDecorBlock.SIDE) == SidedDecorBlock.Side.RIGHT, "翘角左右反了：" + right);
        var left = place(test, player, DecorKind.UPTURNED_EAVE, new BlockPos(3, 1, 2), 0);
        test.assertTrue(left.getValue(SidedDecorBlock.SIDE) == SidedDecorBlock.Side.LEFT, "翘角左右反了：" + left);
        test.setBlock(new BlockPos(3, 1, 5), state(DecorKind.MAIN_RIDGE, Direction.NORTH));
        test.assertTrue(place(test, player, DecorKind.MAIN_RIDGE_END, new BlockPos(2, 1, 5), 0)
                .getValue(DecorBlock.FACING) == Direction.NORTH, "西头的脊端反了");
        test.assertTrue(place(test, player, DecorKind.MAIN_RIDGE_END, new BlockPos(4, 1, 5), 0)
                .getValue(DecorBlock.FACING) == Direction.SOUTH, "东头的脊端反了");
        test.assertTrue(place(test, player, DecorKind.RIDGE_DRAGON, new BlockPos(4, 2, 5), 90)
                .getValue(DecorBlock.FACING) == Direction.SOUTH, "鸱吻没跟着脊端");
        test.setBlock(new BlockPos(3, 4, 5), state(DecorKind.MAIN_RIDGE_EVEN, Direction.NORTH));
        for (int x : new int[] {2, 4}) {
            var dragon = place(test, player, DecorKind.RIDGE_DRAGON_EVEN, new BlockPos(x, 4, 5), 0);
            test.assertTrue(dragon.getValue(DecorBlock.FACING) == (x == 2 ? Direction.NORTH : Direction.SOUTH),
                    "双数鸱吻没背着脊：" + dragon);
            test.assertTrue(dragon.getValue(EvenRidgeDragonBlock.SIDE) == (x == 2 ? SidedDecorBlock.Side.RIGHT
                    : SidedDecorBlock.Side.LEFT), "双数鸱吻左右件挑反了：" + dragon);
            test.assertTrue(height(test, dragon, 8, 14) == 1, "双数鸱吻没和脊骑在同一条线上：" + dragon);
        }
        test.assertTrue(place(test, player, DecorKind.UPTURNED_CORNER, new BlockPos(6, 1, 2), -45)
                .getValue(DecorBlock.FACING) == Direction.NORTH, "翘角低处没朝着人");
        test.assertTrue(place(test, player, DecorKind.LEANING_BENCH_RAIL, new BlockPos(6, 1, 5), 0)
                .getValue(DecorBlock.FACING) == Direction.SOUTH, "美人靠没朝里");
        test.succeed();
    }

    /** 加左右件之前放下的双数鸱吻，存档里没有 side：读进来还是原来那件，朝向和形状不变。 */
    @GameTest
    public void oldEvenRidgeDragonsLoadUnchanged(GameTestHelper test) {
        for (Direction facing : Direction.Plane.HORIZONTAL) {
            var properties = new CompoundTag();
            properties.putString("facing", facing.getSerializedName());
            properties.putString("waterlogged", "false");
            var saved = new CompoundTag();
            saved.putString("Name", "meridian_decor:ridge_dragon_even");
            saved.put("Properties", properties);
            var loaded = NbtUtils.readBlockState(test.getLevel().holderLookup(Registries.BLOCK), saved);
            test.assertTrue(loaded == state(DecorKind.RIDGE_DRAGON_EVEN, facing)
                    && loaded.getValue(EvenRidgeDragonBlock.SIDE) == SidedDecorBlock.Side.RIGHT, "旧鸱吻读成了 " + loaded);
            var right = facing.getOpposite();
            test.assertTrue(height(test, loaded, 8 + 6 * right.getStepX(), 8 + 6 * right.getStepZ()) == 1,
                    "旧鸱吻的形状变了：" + loaded);
        }
        test.succeed();
    }

    private static BlockState place(GameTestHelper test, Player player, DecorKind kind, BlockPos pos, float yaw) {
        var absolute = test.absolutePos(pos);
        player.setYRot(yaw);
        var stack = new ItemStack(DecorMod.block(kind));
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);
        ((BlockItem) stack.getItem()).place(new BlockPlaceContext(player, InteractionHand.MAIN_HAND, stack,
                new BlockHitResult(Vec3.atCenterOf(absolute), Direction.UP, absolute, false)));
        var placed = test.getBlockState(pos);
        test.assertTrue(placed.is(DecorMod.block(kind)), kind + " 放不下");
        return placed;
    }

    private static double height(GameTestHelper test, BlockState state, double x, double z) {
        // 竖直方向的 max 先收 z 再收 x。
        return state.getCollisionShape(test.getLevel(), BlockPos.ZERO)
                .max(Direction.Axis.Y, z / 16, x / 16);
    }

    private static boolean sit(GameTestHelper test, BlockPos pos, Player player) {
        var absolute = test.absolutePos(pos);
        boolean riding = player.isPassenger();
        if (!riding) {
            player.snapTo(Vec3.atBottomCenterOf(absolute.north()));
        }
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        var before = player.getVehicle();
        test.getLevel().getBlockState(absolute).useWithoutItem(test.getLevel(), player,
                new BlockHitResult(Vec3.atCenterOf(absolute), Direction.UP, absolute, false));
        return player.getVehicle() != before;
    }

    private static BlockState state(DecorKind kind, Direction facing) {
        return DecorMod.block(kind).defaultBlockState().setValue(DecorBlock.FACING, facing);
    }
}
