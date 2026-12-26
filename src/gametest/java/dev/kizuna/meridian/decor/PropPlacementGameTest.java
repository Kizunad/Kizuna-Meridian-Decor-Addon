package dev.kizuna.meridian.decor;

import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import dev.kizuna.meridian.decor.prop.PropBlock;
import dev.kizuna.meridian.decor.prop.PropPlacement;
import dev.kizuna.meridian.decor.prop.Props;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.IntStream;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

/** 不经玩家的手摆东西：单放和手放一样挑剔；照表摆的跟着建筑转、分区块写拼得成整件、各区块抽到的一样。 */
public final class PropPlacementGameTest {
    /** 前后各伸一格、立起三格高，转错朝向一眼就看得出。 */
    private static final String TALL = "turtle_stele";
    private static final BlockPos AT = new BlockPos(3, 1, 3);

    @GameTest
    public void placingOnePutsDownEveryCellInAllFourDirections(GameTestHelper test) {
        for (var name : List.of(TALL, "rush_cushion", "coffin_black")) {
            var block = Props.block(name);
            for (var facing : Direction.Plane.HORIZONTAL) {
                var head = test.absolutePos(AT);
                test.assertTrue(Props.place(test.getLevel(), head, id(name), facing), name + " 朝 " + facing + " 没放下");
                whole(test, block, head, facing);
                test.getLevel().destroyBlock(head, false);
            }
        }
        test.succeed();
    }

    @GameTest
    public void aBlockedOrUnsupportedPropIsLeftOutWhole(GameTestHelper test) {
        var head = test.absolutePos(AT);
        test.setBlock(AT.above(2), Blocks.STONE);
        test.assertTrue(!Props.place(test.getLevel(), head, id(TALL), Direction.NORTH), "上面挡着还放得下");
        test.assertBlockPresent(Blocks.AIR, AT);
        test.assertBlockPresent(Blocks.AIR, AT.above());
        test.assertTrue(!Props.place(test.getLevel(), head, id("door_knocker"), Direction.NORTH), "没有墙也贴上了");
        test.setBlock(AT.south(), Blocks.STONE);
        test.assertTrue(Props.place(test.getLevel(), head, id("door_knocker"), Direction.NORTH), "有墙却贴不上");
        test.assertTrue(!Props.place(test.getLevel(), head.above(3), id("no_such_prop"), Direction.NORTH), "没有的件也放下了");
        test.succeed();
    }

    /** 一个区块写一趟：头一趟只许动自己那半边，两趟写完是整件，建筑转到哪边都一样。 */
    @GameTest
    public void aPropAcrossAChunkBorderIsWrittenInTwoPasses(GameTestHelper test) {
        var props = List.of(prop(TALL, BlockPos.ZERO, Direction.NORTH));
        for (var rotation : Rotation.values()) {
            var facing = rotation.rotate(Direction.NORTH);
            var head = test.absolutePos(AT);
            var block = Props.block(TALL);
            // 边界切在正面那格和头格之间。
            var front = around(head.relative(facing, 3), 2);
            var rest = around(head.relative(facing, -2), 2);
            fill(test, front, head, rotation, props, 1);
            for (var cell : cells(block, head, facing)) {
                test.assertTrue(test.getLevel().getBlockState(cell).is(block) == front.isInside(cell),
                        rotation + " 头一趟写错了 " + cell);
            }
            fill(test, rest, head, rotation, props, 1);
            whole(test, block, head, facing);
            test.getLevel().destroyBlock(head, false);
        }
        test.succeed();
    }

    /** 同一个种子抽出来的一样，不管写的是哪个区块；一组里正好抽够数，机会为零的从不出现。 */
    @GameTest
    public void everyChunkDrawsTheSameProps(GameTestHelper test) {
        var props = List.of(
                new PropPlacement(id("rush_cushion"), new BlockPos(0, 0, 0), Direction.NORTH, 0, Optional.empty(), 1, Map.of()),
                grouped(new BlockPos(1, 0, 0)), grouped(new BlockPos(2, 0, 0)), grouped(new BlockPos(3, 0, 0)),
                grouped(new BlockPos(4, 0, 0)),
                new PropPlacement(id("rush_cushion"), new BlockPos(5, 0, 0), Direction.NORTH, 0.5F, Optional.empty(), 1, Map.of()));
        var origin = test.absolutePos(new BlockPos(1, 1, 3));
        var seen = new HashSet<List<Boolean>>();
        for (int seed = 0; seed < 40; seed++) {
            fill(test, around(origin, 7), origin, Rotation.NONE, props, seed);
            var once = row(test, origin);
            fill(test, new BoundingBox(origin.getX(), origin.getY(), origin.getZ(), origin.getX() + 2, origin.getY(), origin.getZ()),
                    origin, Rotation.NONE, props, seed);
            fill(test, new BoundingBox(origin.getX() + 3, origin.getY(), origin.getZ(), origin.getX() + 5, origin.getY(), origin.getZ()),
                    origin, Rotation.NONE, props, seed);
            test.assertTrue(row(test, origin).equals(once), "分两趟写和一趟写不一样，种子 " + seed);
            test.assertTrue(!once.getFirst(), "机会为零的也放了");
            test.assertTrue(once.subList(1, 5).stream().filter(there -> there).count() == 2, "一组没抽够两件：" + once);
            seen.add(once);
        }
        test.assertTrue(seen.size() > 6, "四十个种子只抽出 " + seen.size() + " 种摆法");
        test.succeed();
    }

    /** 灯是亮的、写了灭就灭；床有两截；垂绳中段不带梢；没有的件不碍着后面的。 */
    @GameTest
    public void furnitureComesOutTheWayAHandWouldLeaveIt(GameTestHelper test) {
        var props = List.of(prop("no_such_prop", BlockPos.ZERO, Direction.NORTH),
                prop("candle_stand", BlockPos.ZERO, Direction.NORTH),
                new PropPlacement(id("oil_lamp"), new BlockPos(1, 0, 0), Direction.NORTH, 1, Optional.empty(), 1, Map.of("lit", "false")),
                prop("canopy_bed", new BlockPos(2, 0, 1), Direction.NORTH),
                prop("hanging_rope_red", new BlockPos(3, 3, 0), Direction.NORTH),
                prop("hanging_rope_red", new BlockPos(3, 2, 0), Direction.NORTH));
        var origin = test.absolutePos(new BlockPos(1, 1, 2));
        fill(test, around(origin, 7), origin, Rotation.NONE, props, 1);
        var level = test.getLevel();
        test.assertTrue(level.getBlockState(origin).is(DecorMod.block(DecorKind.CANDLE_STAND))
                && level.getBlockState(origin).getValue(LampBlock.LIT), "烛台没点着");
        test.assertTrue(level.getBlockState(origin.east()).is(DecorMod.block(DecorKind.OIL_LAMP))
                && !level.getBlockState(origin.east()).getValue(LampBlock.LIT), "写了灭的油灯还亮着");
        var foot = level.getBlockState(origin.offset(2, 0, 1));
        var pillow = level.getBlockState(origin.offset(2, 0, 0));
        test.assertTrue(foot.is(DecorMod.block(DecorKind.CANOPY_BED)) && foot.getValue(BedBlock.PART) == BedPart.FOOT
                && pillow.is(foot.getBlock()) && pillow.getValue(BedBlock.PART) == BedPart.HEAD, "床不成整张：" + foot + pillow);
        test.assertTrue(!level.getBlockState(origin.offset(3, 3, 0)).getValue(HangingBlock.END)
                && level.getBlockState(origin.offset(3, 2, 0)).getValue(HangingBlock.END), "垂绳的梢不在最末一段");
        test.succeed();
    }

    /** 每一件都从头格放得出来。车船摊开有十几格，会碰到隔壁的场地，这里只写头格那一格。 */
    @GameTest
    public void everyPropStartsFromItsHeadCell(GameTestHelper test) {
        var head = test.absolutePos(AT);
        for (var block : Props.all()) {
            fill(test, new BoundingBox(head), head, Rotation.NONE,
                    List.of(prop(block.spec().id(), BlockPos.ZERO, Direction.EAST)), 1);
            var there = test.getLevel().getBlockState(head);
            test.assertTrue(there.is(block) && there.getValue(PropBlock.FACING) == Direction.EAST,
                    block.spec().id() + " 头格上是 " + there);
            test.setBlock(AT, Blocks.AIR);
        }
        test.succeed();
    }

    @GameTest
    public void theShortFormInAnchorsFilesIsEnough(GameTestHelper test) {
        var read = PropPlacement.CODEC.parse(JsonOps.INSTANCE, JsonParser.parseString(
                "{\"id\": \"meridian_decor:rush_cushion\", \"pos\": [7, 1, 12], \"facing\": \"south\"}")).getOrThrow();
        test.assertTrue(read.equals(prop("rush_cushion", new BlockPos(7, 1, 12), Direction.SOUTH)), "读成了 " + read);
        test.assertTrue(PropPlacement.CODEC.parse(JsonOps.INSTANCE, JsonParser.parseString(
                "{\"id\": \"meridian_decor:rush_cushion\", \"pos\": [7, 1, 12], \"facing\": \"up\"}")).isError(), "朝天的也读进来了");
        test.succeed();
    }

    private static Identifier id(String name) {
        return Identifier.fromNamespaceAndPath(DecorMod.MOD_ID, name);
    }

    private static PropPlacement prop(String name, BlockPos pos, Direction facing) {
        return new PropPlacement(id(name), pos, facing, 1, Optional.empty(), 1, Map.of());
    }

    private static PropPlacement grouped(BlockPos pos) {
        return new PropPlacement(id("rush_cushion"), pos, Direction.NORTH, 1, Optional.of("cushions"), 2, Map.of());
    }

    private static void fill(GameTestHelper test, BoundingBox chunk, BlockPos origin, Rotation rotation,
            List<PropPlacement> props, int seed) {
        Props.placeAll(test.getLevel(), chunk, origin, rotation, Mirror.NONE, props,
                // 连号的小种子抽出来的头几个数几乎一样，先打散，和按坐标取种子的生成一样。
                RandomSource.create(Mth.getSeed(seed, 0, 0)));
    }

    private static BoundingBox around(BlockPos pos, int reach) {
        return new BoundingBox(pos).inflatedBy(reach);
    }

    /** 蒲团在不在，数完就收走。 */
    private static List<Boolean> row(GameTestHelper test, BlockPos origin) {
        var row = IntStream.range(0, 6)
                .mapToObj(x -> test.getLevel().getBlockState(origin.east(x)).is(Props.block("rush_cushion"))).toList();
        for (int x = 0; x < 6; x++) {
            test.getLevel().setBlockAndUpdate(origin.east(x), Blocks.AIR.defaultBlockState());
        }
        return row;
    }

    private static List<BlockPos> cells(PropBlock block, BlockPos head, Direction facing) {
        var state = block.defaultBlockState().setValue(PropBlock.FACING, facing);
        // 头格是最低的那一块，这几件都是原点那块。
        return block.cells(head, state);
    }

    private static void whole(GameTestHelper test, PropBlock block, BlockPos head, Direction facing) {
        var cells = cells(block, head, facing);
        for (int i = 0; i < cells.size(); i++) {
            var there = test.getLevel().getBlockState(cells.get(i));
            test.assertTrue(there.is(block) && block.part(there) == i && there.getValue(PropBlock.FACING) == facing,
                    block.spec().id() + " 朝 " + facing + " 第 " + i + " 格是 " + there);
        }
    }
}
