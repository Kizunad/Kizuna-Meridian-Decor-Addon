package dev.kizuna.meridian.decor;

import java.util.List;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** 掉落、配方、瓦坡能走能挡雨挡光、坐得下起得来、望柱自接、转向翻面不乱；门、帘、绳、炉口、灯、床、陷坑各自能用。 */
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
            // 床和原版一样，只有床头那格掉。
            var state = kind == DecorKind.CANOPY_BED
                    ? block.defaultBlockState().setValue(BedBlock.PART, BedPart.HEAD) : block.defaultBlockState();
            var drops = Block.getDrops(state, test.getLevel(), test.absolutePos(BlockPos.ZERO), null);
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
    @GameTest(maxTicks = 400, skyAccess = true)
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
        // 光照在别的线程算，开跑那阵刻数补得快，得等它算完，不能数刻。
        test.succeedWhen(() -> {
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

    /** 隔扇门是真门：一扇占两格，手推得开，开了能过人，拆一半整扇没。 */
    @GameTest
    public void latticeDoorsOpenAndBreakWhole(GameTestHelper test) {
        var at = new BlockPos(3, 1, 3);
        test.setBlock(at.below(), Blocks.STONE);
        var player = test.makeMockPlayer(GameType.SURVIVAL);
        place(test, player, DecorKind.LATTICE_DOOR, at, 0);
        test.assertTrue(test.getBlockState(at.above()).is(DecorMod.block(DecorKind.LATTICE_DOOR)), "门只有下半截");
        test.assertTrue(DoorBlock.isWoodenDoor(test.getBlockState(at)), "村民不认这扇门");
        var shut = test.getBlockState(at).getCollisionShape(test.getLevel(), test.absolutePos(at));
        use(test, at, player, ItemStack.EMPTY);
        for (var half : List.of(at, at.above())) {
            test.assertTrue(test.getBlockState(half).getValue(DoorBlock.OPEN), "推不开：" + test.getBlockState(half));
        }
        test.assertFalse(shut.equals(test.getBlockState(at).getCollisionShape(test.getLevel(), test.absolutePos(at))),
                "开了门碰撞没让开");
        test.setBlock(at, Blocks.AIR);
        test.assertTrue(test.getBlockState(at.above()).isAir(), "拆了下半截上半截还在");
        test.succeed();
    }

    @GameTest
    public void blindsRollUpOutOfTheWay(GameTestHelper test) {
        var at = new BlockPos(3, 1, 3);
        test.setBlock(at, state(DecorKind.BAMBOO_BLIND, Direction.EAST));
        var player = test.makeMockPlayer(GameType.SURVIVAL);
        for (boolean open : new boolean[] {true, false}) {
            use(test, at, player, ItemStack.EMPTY);
            var blind = test.getBlockState(at);
            test.assertTrue(blind.getValue(BlindBlock.OPEN) == open, "竹帘没动：" + blind);
            test.assertTrue(blind.getCollisionShape(test.getLevel(), test.absolutePos(at)).isEmpty() == open,
                    "竹帘挡路不对：" + blind);
        }
        test.succeed();
    }

    /** 三段垂绳只有最末一段带梢；上头拆了，整条都掉。 */
    @GameTest(maxTicks = 40)
    public void hangingRopesEndOnceAndFallTogether(GameTestHelper test) {
        var beam = new BlockPos(3, 6, 3);
        var player = test.makeMockPlayer(GameType.SURVIVAL);
        for (DecorKind kind : List.of(DecorKind.HANGING_ROPE_RED, DecorKind.HANGING_SILK_PLAIN)) {
            test.setBlock(beam, Blocks.STONE);
            for (int i = 1; i <= 3; i++) {
                place(test, player, kind, beam.below(i), 0);
            }
            for (int i = 1; i <= 3; i++) {
                test.assertTrue(test.getBlockState(beam.below(i)).getValue(HangingBlock.END) == (i == 3),
                        kind + " 第 " + i + " 段的梢不对");
            }
            test.assertTrue(test.getBlockState(beam.below()).is(BlockTags.CLIMBABLE)
                    == (kind == DecorKind.HANGING_ROPE_RED), kind + " 能不能攀不对");
            test.setBlock(beam, Blocks.AIR);
            for (int i = 1; i <= 3; i++) {
                test.assertTrue(test.getBlockState(beam.below(i)).isAir(), kind + " 上头拆了，第 " + i + " 段还悬着");
            }
        }
        test.succeed();
    }

    @GameTest
    public void smelterMouthsCanBeSmotheredAndRelit(GameTestHelper test) {
        var at = new BlockPos(3, 1, 3);
        test.setBlock(at, DecorMod.block(DecorKind.SMELTER_MOUTH));
        test.assertTrue(test.getBlockState(at).getLightEmission() > 0, "余火不亮");
        var player = test.makeMockPlayer(GameType.SURVIVAL);
        use(test, at, player, new ItemStack(Items.IRON_SHOVEL));
        test.assertTrue(test.getBlockState(at).getLightEmission() == 0, "锹盖不灭");
        use(test, at, player, new ItemStack(Items.FLINT_AND_STEEL));
        test.assertTrue(test.getBlockState(at).getValue(SmelterMouthBlock.LIT), "打火石点不着");
        var block = (SmelterMouthBlock) DecorMod.block(DecorKind.SMELTER_MOUTH);
        block.placeLiquid(test.getLevel(), test.absolutePos(at), test.getBlockState(at), Fluids.WATER.getSource(false));
        test.assertFalse(test.getBlockState(at).getValue(SmelterMouthBlock.LIT), "进了水还烧着");
        use(test, at, player, new ItemStack(Items.FLINT_AND_STEEL));
        test.assertFalse(test.getBlockState(at).getValue(SmelterMouthBlock.LIT), "泡在水里点着了");
        test.succeed();
    }

    /** 白石望柱只接白石栏杆；雀替贴着点中的那根柱子；黄琉璃件接黄脊和接灰脊一样会收口。 */
    @GameTest
    public void newPiecesJoinTheRightNeighbours(GameTestHelper test) {
        var at = new BlockPos(3, 1, 3);
        test.setBlock(at, DecorMod.block(DecorKind.STONE_RAILING_POST));
        test.setBlock(at.east(), state(DecorKind.STONE_RAILING, Direction.NORTH));
        test.setBlock(at.west(), state(DecorKind.RAILING, Direction.NORTH));
        var post = test.getBlockState(at);
        test.assertTrue(post.getValue(RailingPostBlock.arm(Direction.EAST))
                && !post.getValue(RailingPostBlock.arm(Direction.WEST)), "白石望柱接错了：" + post);

        var player = test.makeMockPlayer(GameType.CREATIVE);
        for (Direction side : Direction.Plane.HORIZONTAL) {
            var brace = new BlockPos(3, 4, 3);
            var stack = new ItemStack(DecorMod.block(DecorKind.BEAM_BRACE));
            player.setItemInHand(InteractionHand.MAIN_HAND, stack);
            ((BlockItem) stack.getItem()).place(new BlockPlaceContext(player, InteractionHand.MAIN_HAND, stack,
                    new BlockHitResult(Vec3.atCenterOf(test.absolutePos(brace)), side, test.absolutePos(brace), false)));
            var column = side.getOpposite();
            test.assertTrue(height(test, test.getBlockState(brace), 8 + 5 * column.getStepX(), 8 + 5 * column.getStepZ()) == 1
                    && test.getBlockState(brace).getValue(DecorBlock.FACING) == column.getClockWise(), "雀替没贴着柱子：" + side);
            test.setBlock(brace, Blocks.AIR);
        }

        test.setBlock(new BlockPos(3, 1, 6), state(DecorKind.GLAZED_MAIN_RIDGE, Direction.NORTH));
        test.assertTrue(place(test, player, DecorKind.GLAZED_MAIN_RIDGE_END, new BlockPos(4, 1, 6), 0)
                .getValue(DecorBlock.FACING) == Direction.SOUTH, "黄琉璃脊端反了");
        test.assertTrue(DecorKind.GLAZED_TILE_ROOF_EAVE.roof() && DecorKind.GLAZED_MAIN_RIDGE_EVEN.ridge(), "黄琉璃瓦没当屋面");
        test.setBlock(new BlockPos(3, 4, 6), state(DecorKind.GLAZED_MAIN_RIDGE_EVEN, Direction.NORTH));
        test.assertTrue(place(test, player, DecorKind.GLAZED_RIDGE_DRAGON_EVEN, new BlockPos(4, 4, 6), 0)
                .getValue(EvenRidgeDragonBlock.SIDE) == SidedDecorBlock.Side.LEFT, "黄琉璃鸱吻左右件挑反了");
        test.succeed();
    }

    /** 猪踩上虚掩草皮：连着的几格全塌，掉到坑底的尖桩上，比摔在平地上伤得重；鸡走上去没事。 */
    @GameTest(maxTicks = 120)
    public void aPigFallsThroughFalseTurfOntoTheStakes(GameTestHelper test) {
        for (int z = 1; z <= 6; z++) {
            for (int x = 1; x <= 6; x++) {
                test.setBlock(x, 0, z, Blocks.STONE);
            }
        }
        for (int x = 1; x <= 3; x++) {
            test.setBlock(new BlockPos(x, 1, 2), DecorMod.block(DecorKind.SHARP_STAKES));
            test.setBlock(new BlockPos(x, 5, 2), DecorMod.block(DecorKind.FALSE_TURF));
        }
        test.setBlock(new BlockPos(5, 5, 5), DecorMod.block(DecorKind.FALSE_TURF));
        var pig = test.spawn(EntityTypes.PIG, new BlockPos(2, 6, 2));
        test.spawnWithNoFreeWill(EntityTypes.CHICKEN, new BlockPos(5, 6, 5));
        test.runAfterDelay(60, () -> {
            for (int x = 1; x <= 3; x++) {
                test.assertBlockPresent(Blocks.AIR, new BlockPos(x, 5, 2));
            }
            // 平地上落四格只伤 1 点，尖桩至少 5 点。
            test.assertTrue(pig.getMaxHealth() - pig.getHealth() >= 5, "尖桩只伤了 " + (pig.getMaxHealth() - pig.getHealth()));
            test.assertBlockPresent(DecorMod.block(DecorKind.FALSE_TURF), new BlockPos(5, 5, 5));
            test.succeed();
        });
    }

    /** 从高处摔到虚掩草皮上，草皮塌了，这一段摔伤照算：不能拿它当垫子。 */
    @GameTest(maxTicks = 120, skyAccess = true)
    public void falseTurfDoesNotCushionTheFall(GameTestHelper test) {
        var turf = new BlockPos(3, 1, 3);
        test.setBlock(turf.below(), Blocks.STONE);
        test.setBlock(turf, DecorMod.block(DecorKind.FALSE_TURF));
        var pig = test.spawnWithNoFreeWill(EntityTypes.PIG, turf.above(9));
        test.runAfterDelay(60, () -> {
            test.assertBlockPresent(Blocks.AIR, turf);
            float hurt = pig.getMaxHealth() - pig.getHealth();
            // 落到草皮上这一段有八格，伤 5 点；草皮底下只剩一格，摔不出伤。
            test.assertTrue(pig.isAlive() && hurt >= 4, "从八格高落到草皮上只伤了 " + hurt);
            test.succeed();
        });
    }

    /** 灯和纸窗右键点上、吹灭，亮度跟着变；进水就灭，水里点不着。 */
    @GameTest
    public void lampsAreLitAndSnuffedByHand(GameTestHelper test) {
        var player = test.makeMockPlayer(GameType.SURVIVAL);
        var at = new BlockPos(3, 1, 3);
        for (var kind : List.of(DecorKind.CANDLE_STAND, DecorKind.OIL_LAMP, DecorKind.STONE_LAMP, DecorKind.PAPER_WINDOW)) {
            boolean lit = place(test, player, kind, at, 0).getValue(LampBlock.LIT);
            test.assertTrue(lit == (kind != DecorKind.PAPER_WINDOW), kind + " 刚放下亮暗不对");
            for (int i = 0; i < 2; i++) {
                use(test, at, player, ItemStack.EMPTY);
                lit = !lit;
                test.assertTrue(test.getBlockState(at).getValue(LampBlock.LIT) == lit
                        && test.getBlockState(at).getLightEmission() > 0 == lit, kind + " 点不着或吹不灭");
            }
            test.setBlock(at, test.getBlockState(at).setValue(LampBlock.LIT, true));
            var wet = test.absolutePos(at);
            ((LampBlock) DecorMod.block(kind)).placeLiquid(test.getLevel(), wet, test.getBlockState(at),
                    Fluids.WATER.getSource(false));
            use(test, at, player, ItemStack.EMPTY);
            test.assertTrue(!test.getBlockState(at).getValue(LampBlock.LIT), kind + " 在水里还亮着");
            test.setBlock(at, Blocks.AIR);
        }
        test.succeed();
    }

    /** 梅花桩往上接，只有最顶上那段缠绳；上头拆了，下面那段接着当顶。 */
    @GameTest
    public void onlyTheTopStakeIsBound(GameTestHelper test) {
        var player = test.makeMockPlayer(GameType.CREATIVE);
        for (int y = 1; y <= 3; y++) {
            place(test, player, DecorKind.PLUM_STAKE, new BlockPos(3, y, 3), 0);
        }
        for (int y = 1; y <= 3; y++) {
            test.assertTrue(test.getBlockState(new BlockPos(3, y, 3)).getValue(StakeBlock.END) == (y == 3), "第 " + y + " 段不对");
        }
        test.setBlock(new BlockPos(3, 3, 3), Blocks.AIR);
        test.assertTrue(test.getBlockState(new BlockPos(3, 2, 3)).getValue(StakeBlock.END), "拆了顶，下面没补上");
        test.succeed();
    }

    /** 架子床放下占两格，敞着的长边朝人；夜里能躺下；拆一头整张没了，只掉一张。 */
    @GameTest
    public void theCanopyBedIsARealBed(GameTestHelper test) {
        var player = test.makeMockPlayer(GameType.SURVIVAL);
        var foot = new BlockPos(3, 1, 3);
        for (int turn = 0; turn < 4; turn++) {
            for (int x = 1; x <= 5; x++) {
                for (int z = 1; z <= 5; z++) {
                    test.setBlock(x, 0, z, Blocks.STONE);
                }
            }
            var state = place(test, player, DecorKind.CANOPY_BED, foot, 90 * turn);
            var head = foot.relative(state.getValue(BedBlock.FACING));
            var other = test.getBlockState(head);
            test.assertTrue(state.getValue(BedBlock.PART) == BedPart.FOOT && other.is(state.getBlock())
                    && other.getValue(BedBlock.PART) == BedPart.HEAD, "床没占满两格：" + state + other);
            // 模型朝北时床头在东，敞着的长边就是床头方向逆时针转一格，应当朝着人。
            test.assertTrue(state.getValue(BedBlock.FACING).getCounterClockWise()
                    == Direction.fromYRot(90 * turn).getOpposite(), "敞着的那边没朝人：" + state);
            player.startSleeping(test.absolutePos(head));
            test.assertTrue(player.isSleeping() && player.getBedOrientation() == state.getValue(BedBlock.FACING), "躺不下");
            player.stopSleeping();
            test.getLevel().destroyBlock(test.absolutePos(turn % 2 == 0 ? foot : head), true);
            test.assertBlockPresent(Blocks.AIR, foot);
            test.assertBlockPresent(Blocks.AIR, head);
            var items = test.getEntities(EntityTypes.ITEM);
            int beds = items.stream().filter(item -> item.getItem().is(state.getBlock().asItem()))
                    .mapToInt(item -> item.getItem().getCount()).sum();
            test.assertTrue(beds == 1, "拆床掉了 " + beds + " 张");
            items.forEach(item -> item.discard());
        }
        test.succeed();
    }

    private static void use(GameTestHelper test, BlockPos pos, Player player, ItemStack stack) {
        var absolute = test.absolutePos(pos);
        var hit = new BlockHitResult(Vec3.atCenterOf(absolute), Direction.UP, absolute, false);
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);
        var state = test.getLevel().getBlockState(absolute);
        if (stack.isEmpty()) {
            state.useWithoutItem(test.getLevel(), player, hit);
        } else {
            state.useItemOn(stack, test.getLevel(), player, InteractionHand.MAIN_HAND, hit);
        }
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
