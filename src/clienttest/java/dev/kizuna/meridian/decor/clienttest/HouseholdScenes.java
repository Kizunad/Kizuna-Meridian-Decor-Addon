package dev.kizuna.meridian.decor.clienttest;

import dev.kizuna.meridian.decor.BlindBlock;
import dev.kizuna.meridian.decor.SeatEntity;
import dev.kizuna.meridian.decor.SmelterMouthBlock;
import dev.kizuna.meridian.decor.prop.Props;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.function.IntFunction;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.minecraft.client.CameraType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** 第二批实拍：黄瓦小殿外头一圈、里头一圈，铺面一圈；真的右键开门、卷帘、灭火点火，再顺着绳往上爬、坐废剑座。每刻一帧。 */
public final class HouseholdScenes implements FabricClientGameTest {
    private static final Path FRAMES = Path.of("..", "decor-frames");
    private static final int WIDTH = 1280;
    private static final int HEIGHT = 720;
    private static final int SETTLE = 40;
    private static final int YARD_X = 40;
    private static final double EYE = 1.62;

    @Override
    public void runTest(ClientGameTestContext context) {
        if (ClientFrames.skipped("household")) {
            return;
        }
        try (var world = context.worldBuilder().create()) {
            world.getConnection().waitForChunksRender();
            var host = world.getServer();
            for (var command : new String[] {"gamerule spawn_mobs false", "gamerule advance_time false",
                    "gamerule advance_weather false", "time set 3000", "weather clear"}) {
                host.runCommand(command);
            }
            var origin = host.computeOnServer(server -> server.overworld()
                    .getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, new BlockPos(8, 0, 8)));
            host.runOnServer(server -> {
                new SampleBuildings(server.overworld(), origin).palace();
                new SampleBuildings(server.overworld(), origin.offset(YARD_X, 0, 0)).yard();
            });
            context.runOnClient(client -> client.gui.setScreen(null));
            context.runOnClient(ClientFrames::hideHud);
            Files.createDirectories(FRAMES);
            var base = Vec3.atLowerCornerOf(origin);

            mode(host, GameType.SPECTATOR);
            film(context, host, "house-1-palace", 160, i -> {
                double angle = 2 * Math.PI * i / 160;
                var middle = base.add(2, 3.5, 2.5);
                return new Shot(middle.add(15 * Math.sin(angle), 4 - EYE, -15 * Math.cos(angle)), middle);
            });
            film(context, host, "house-2-front", 80, i -> new Shot(base.add(-6 + i * .16, .4, -7), base.add(-4 + i * .12, 1.6, 0)));
            film(context, host, "house-3-inside", 100, i -> {
                double t = i / 99.0;
                return new Shot(base.add(4.5, .4, 1.6), base.add(8.2 - 7.6 * t, 1.2, 5));
            });
            var yard = base.add(YARD_X, 0, 0);
            film(context, host, "house-4-yard", 140, i -> {
                double t = i / 139.0;
                return new Shot(yard.add(-1 + 13 * t, .8, -3.4 + Math.abs(t - .5) * 1.5), yard.add(1 + 9 * t, .8, 3));
            });
            use(context, host, origin);
            smother(context, host, origin.offset(YARD_X + 10, 0, 3));
            climb(context, host, origin.offset(YARD_X + 7, 1, 3));
            throne(context, host, origin.offset(YARD_X + 20, 0, 2));
            Files.writeString(Path.of("..", "decor-household-results.txt"), "success=true\n");
        } catch (IOException failure) {
            throw new UncheckedIOException(failure);
        }
    }

    /** 站在阶前依次推开三扇门，再把三幅竹帘卷起来、放下去。 */
    private static void use(ClientGameTestContext context, TestServerContext host, BlockPos origin) {
        mode(host, GameType.CREATIVE);
        var feet = Vec3.atLowerCornerOf(origin).add(4.5, 0, -2.6);
        look(host, feet, feet.add(0, 1.9, 2.6));
        context.waitTicks(SETTLE);
        int frame = 0;
        var doors = List.of(origin.offset(4, 0, 0), origin.offset(3, 0, 0), origin.offset(5, 0, 0));
        for (int i = 0; i < 9; i++) {
            var pos = doors.get(i % 3).above(i < 3 ? 0 : 2);
            click(context, pos, Direction.NORTH);
            for (int k = 0; k < 12; k++) {
                shoot(context, "house-5-doors", frame++);
            }
            boolean open = i < 6;
            host.runOnServer(server -> {
                var state = server.overworld().getBlockState(pos);
                boolean now = state.getBlock() instanceof DoorBlock ? state.getValue(DoorBlock.OPEN)
                        : state.getValue(BlindBlock.OPEN);
                check(now == open, "右键没用：" + state);
            });
        }
    }

    private static void smother(ClientGameTestContext context, TestServerContext host, BlockPos mouth) {
        var feet = Vec3.atBottomCenterOf(mouth).add(-.8, 0, -2.6);
        look(host, feet, Vec3.atCenterOf(mouth));
        context.waitTicks(SETTLE);
        int frame = 0;
        for (var tool : List.of(ItemStack.EMPTY, new ItemStack(Items.IRON_SHOVEL), new ItemStack(Items.FLINT_AND_STEEL))) {
            host.runOnServer(server -> server.getPlayerList().getPlayers().getFirst()
                    .setItemInHand(InteractionHand.MAIN_HAND, tool.copy()));
            context.waitTicks(4);
            if (!tool.isEmpty()) {
                click(context, mouth, Direction.NORTH);
            }
            for (int k = 0; k < 40; k++) {
                shoot(context, "house-6-embers", frame++);
            }
            boolean lit = !tool.is(Items.IRON_SHOVEL);
            host.runOnServer(server -> check(server.overworld().getBlockState(mouth).getValue(SmelterMouthBlock.LIT) == lit,
                    "炉口该" + (lit ? "着" : "灭")));
        }
        host.runOnServer(server -> server.getPlayerList().getPlayers().getFirst()
                .setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY));
    }

    /** 站到绳底下按住前进键，人应当往上去。 */
    private static void climb(ClientGameTestContext context, TestServerContext host, BlockPos rope) {
        mode(host, GameType.SURVIVAL);
        var feet = Vec3.atBottomCenterOf(rope);
        look(host, feet, feet.add(0, EYE, 3));
        context.runOnClient(client -> client.options.setCameraType(CameraType.THIRD_PERSON_BACK));
        context.waitTicks(2);
        double from = context.computeOnClient(client -> client.player.getY());
        double top = from;
        context.getInput().holdKey(options -> options.keyJump);
        for (int i = 0; i < 24; i++) {
            shoot(context, "house-7-climb", i);
            top = Math.max(top, context.computeOnClient(client -> client.player.getY()));
        }
        context.getInput().releaseKey(options -> options.keyJump);
        context.runOnClient(client -> client.options.setCameraType(CameraType.FIRST_PERSON));
        check(top - from > .6, "顺着绳只上了 " + (top - from));
    }

    /** 废剑座：绕一圈看各格接缝，再真的坐上去。 */
    private static void throne(ClientGameTestContext context, TestServerContext host, BlockPos at) {
        var block = Props.block("sword_throne");
        host.runOnServer(server -> {
            var level = server.overworld();
            level.setBlock(at, block.defaultBlockState(), Block.UPDATE_ALL);
            block.setPlacedBy(level, at, level.getBlockState(at), null, ItemStack.EMPTY);
        });
        mode(host, GameType.SPECTATOR);
        var middle = Vec3.atBottomCenterOf(at).add(0, 1.1, .5);
        film(context, host, "house-8-throne", 100, i -> {
            double angle = 2 * Math.PI * i / 100;
            return new Shot(middle.add(4 * Math.sin(angle), 1.2 - EYE, -4 * Math.cos(angle)), middle);
        });
        mode(host, GameType.SURVIVAL);
        var feet = Vec3.atBottomCenterOf(at).add(0, 0, -1.4);
        look(host, feet, feet.add(1.8, EYE + 1.2, -4));
        context.waitTicks(SETTLE);
        context.runOnClient(client -> client.options.setCameraType(CameraType.THIRD_PERSON_FRONT));
        click(context, at, Direction.UP);
        for (int i = 0; i < 40; i++) {
            shoot(context, "house-9-sit", i);
        }
        check(context.computeOnClient(client -> client.player.getVehicle() instanceof SeatEntity), "废剑座没坐下");
        context.runOnClient(client -> client.options.setCameraType(CameraType.FIRST_PERSON));
    }

    static void click(ClientGameTestContext context, BlockPos pos, Direction side) {
        context.runOnClient(client -> {
            client.gameMode.useItemOn(client.player, InteractionHand.MAIN_HAND,
                    new BlockHitResult(Vec3.atCenterOf(pos), side, pos, false));
            client.player.swing(InteractionHand.MAIN_HAND);
        });
    }

    static void film(ClientGameTestContext context, TestServerContext host, String take, int frames,
            IntFunction<Shot> path) {
        var first = path.apply(0);
        look(host, first.feet(), first.target());
        context.waitTicks(SETTLE);
        for (int i = 0; i < frames; i++) {
            var shot = path.apply(i);
            look(host, shot.feet(), shot.target());
            shoot(context, take, i);
        }
    }

    static void shoot(ClientGameTestContext context, String take, int frame) {
        context.waitTick();
        var path = FRAMES.resolve(String.format("%s-%03d.png", take, frame));
        context.runOnClient(client -> ClientFrames.capture(client, path, WIDTH, HEIGHT));
    }

    static void look(TestServerContext host, Vec3 feet, Vec3 target) {
        var to = target.subtract(feet.add(0, EYE, 0));
        host.runOnServer(server -> server.getPlayerList().getPlayers().getFirst().connection.teleport(
                feet.x, feet.y, feet.z, (float) Math.toDegrees(Math.atan2(-to.x, to.z)),
                (float) -Math.toDegrees(Math.atan2(to.y, to.horizontalDistance()))));
    }

    static void mode(TestServerContext host, GameType type) {
        host.runOnServer(server -> server.getPlayerList().getPlayers().getFirst().setGameMode(type));
    }

    static void check(boolean condition, String failure) {
        if (!condition) {
            throw new AssertionError(failure);
        }
    }

    record Shot(Vec3 feet, Vec3 target) { }
}
