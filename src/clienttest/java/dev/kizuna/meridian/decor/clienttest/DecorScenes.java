package dev.kizuna.meridian.decor.clienttest;

import dev.kizuna.meridian.decor.DecorKind;
import dev.kizuna.meridian.decor.DecorMod;
import dev.kizuna.meridian.decor.SeatEntity;
import dev.kizuna.meridian.decor.prop.Props;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.function.IntFunction;
import net.fabricmc.fabric.api.client.creativetab.v1.FabricCreativeModeInventoryScreen;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** 实拍：绕亭子一圈、按住前进键走上瓦坡、雨天查漏、坐下、敞厅一圈、双数进深的小门屋。每刻一帧。 */
public final class DecorScenes implements FabricClientGameTest {
    private static final Path FRAMES = Path.of("..", "decor-frames");
    private static final int WIDTH = 1280;
    private static final int HEIGHT = 720;
    private static final int SETTLE = 40;
    private static final int RAIN_SETTLE = 160;
    private static final double EYE = 1.62;
    private static final int PAVILION_X = 0;
    private static final int HALL_X = 30;
    private static final int GATE_X = 60;

    @Override
    public void runTest(ClientGameTestContext context) {
        if (ClientFrames.skipped("decor")) {
            // 总结果由最后一个场景写：前面哪个没过都到不了这里。
            try {
                Files.writeString(Path.of("..", "decor-client-results.txt"), "success=true\n");
            } catch (IOException failure) {
                throw new UncheckedIOException(failure);
            }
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
                new SampleBuildings(server.overworld(), origin.offset(PAVILION_X, 0, 0)).pavilion();
                new SampleBuildings(server.overworld(), origin.offset(HALL_X, 0, 0)).hall();
                new SampleBuildings(server.overworld(), origin.offset(GATE_X, 0, 0)).gate();
                server.getPlayerList().getPlayers().getFirst().setGameMode(GameType.CREATIVE);
            });
            context.waitFor(client -> client.player.getAbilities().instabuild);
            context.runOnClient(client -> client.gui.setScreen(null));
            showTab(context);
            Files.createDirectories(FRAMES);
            var base = Vec3.atLowerCornerOf(origin);

            fly(host, true);
            context.runOnClient(ClientFrames::hideHud);
            orbit(context, host, "1-pavilion", base.add(4.5, 3.5, 3.5), 13, 3.5, 160);
            orbit(context, host, "5-gate", base.add(GATE_X + 3, 2, 2), 11, 3, 140);
            // 直接铺在草地上的瓦：瓦缝和边上都看不穿地面。
            orbit(context, host, "7-on-ground", base.add(GATE_X - 2.5, .4, 6.5), 3, 1.8, 100);
            film(context, host, "4-hall", 160, i -> {
                double t = i / 159.0;
                var at = base.add(HALL_X + 4.5 + 3.4 * Math.cos(t * Math.PI), .3, -5 + 6 * Math.sin(t * Math.PI));
                return new Shot(at, base.add(HALL_X + 4.5 - 3 * Math.cos(t * Math.PI), 1.2, 4.5));
            });
            climb(context, host, origin);
            rain(context, host, origin);
            sit(context, host, origin.offset(HALL_X + 5, 0, 5), new Vec3(0, 0, -1), "3-chair");
            sit(context, host, origin.offset(PAVILION_X + 7, 0, 3), new Vec3(-1, 0, 0), "3-bench");
            Files.writeString(Path.of("..", "decor-client-results.txt"), "success=true\n");
        } catch (IOException failure) {
            throw new UncheckedIOException(failure);
        }
    }

    /** 从南檐上按住前进键往北走到脊边：不跳也上得去。 */
    private static void climb(ClientGameTestContext context, TestServerContext host, BlockPos origin) {
        fly(host, false);
        var eave = Vec3.atLowerCornerOf(origin).add(4.5, 4.6, 6.6);
        look(host, eave, eave.add(0, 1, -4));
        context.runOnClient(client -> client.options.setCameraType(CameraType.THIRD_PERSON_BACK));
        context.waitTicks(10);
        double from = context.computeOnClient(client -> client.player.getY());
        double edge = origin.getZ() + 3.9;
        context.getInput().holdKey(options -> options.keyUp);
        int frame = 0;
        while (frame < 60 && context.computeOnClient(client -> client.player.getZ()) > edge) {
            shoot(context, "2-climb", frame++);
        }
        context.getInput().releaseKey(options -> options.keyUp);
        double climbed = context.computeOnClient(client -> client.player.getY()) - from;
        for (int i = 0; i < 20; i++) {
            shoot(context, "2-climb", frame++);
        }
        context.runOnClient(client -> client.options.setCameraType(CameraType.FIRST_PERSON));
        check(climbed > 2, "按住前进键走瓦坡只上了 " + climbed);
    }

    private static void rain(ClientGameTestContext context, TestServerContext host, BlockPos origin) {
        host.runCommand("weather rain");
        context.waitTicks(RAIN_SETTLE);
        host.runOnServer(server -> {
            var level = server.overworld();
            check(level.isRainingAt(origin.offset(4, 0, -4)), "外面没下雨");
            for (var inside : BlockPos.betweenClosed(origin.offset(0, 0, 0), origin.offset(8, 3, 6))) {
                check(!level.isRainingAt(inside), "亭子里漏雨 " + inside);
            }
            for (var inside : BlockPos.betweenClosed(origin.offset(HALL_X, 0, 0), origin.offset(HALL_X + 9, 3, 6))) {
                check(!level.isRainingAt(inside), "厅里漏雨 " + inside);
            }
        });
        host.runCommand("weather clear");
        context.waitTicks(RAIN_SETTLE);
    }

    /** 真的右键坐下，从斜前方高处看两秒，再潜行起身。 */
    private static void sit(ClientGameTestContext context, TestServerContext host, BlockPos seat, Vec3 front,
            String take) {
        fly(host, false);
        var middle = Vec3.atBottomCenterOf(seat);
        // 镜头在人视线那头四格远处回头看：视线朝外、略抬头、偏一点，才拍得到整个人和椅子。
        var feet = middle.add(front.scale(1.2));
        look(host, feet, feet.add(0, EYE, 0).add(front.yRot(.5F).scale(4)).add(0, 1.4, 0));
        context.waitTicks(SETTLE);
        context.runOnClient(client -> client.options.setCameraType(CameraType.THIRD_PERSON_FRONT));
        for (int i = 0; i < 70; i++) {
            if (i == 10) {
                context.runOnClient(client -> client.gameMode.useItemOn(client.player, InteractionHand.MAIN_HAND,
                        new BlockHitResult(middle.add(0, .5, 0), Direction.UP, seat, false)));
            }
            if (i == 50) {
                check(context.computeOnClient(client -> client.player.getVehicle() instanceof SeatEntity), take + " 没坐下");
                context.getInput().holdKey(options -> options.keyShift);
            }
            if (i == 55) {
                context.getInput().releaseKey(options -> options.keyShift);
            }
            shoot(context, take, i);
        }
        check(!context.computeOnClient(client -> client.player.isPassenger()), take + " 起不来");
        context.runOnClient(client -> client.options.setCameraType(CameraType.FIRST_PERSON));
    }

    private static void orbit(ClientGameTestContext context, TestServerContext host, String take, Vec3 center,
            double radius, double height, int frames) {
        film(context, host, take, frames, i -> {
            double angle = 2 * Math.PI * i / frames;
            return new Shot(center.add(radius * Math.sin(angle), height - EYE, -radius * Math.cos(angle)), center);
        });
    }

    private static void film(ClientGameTestContext context, TestServerContext host, String take, int frames,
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

    private static void shoot(ClientGameTestContext context, String take, int frame) {
        context.waitTick();
        var path = FRAMES.resolve(String.format("%s-%03d.png", take, frame));
        context.runOnClient(client -> ClientFrames.capture(client, path, WIDTH, HEIGHT));
    }

    private static void look(TestServerContext host, Vec3 feet, Vec3 target) {
        var to = target.subtract(feet.add(0, EYE, 0));
        host.runOnServer(server -> server.getPlayerList().getPlayers().getFirst().connection.teleport(
                feet.x, feet.y, feet.z, (float) Math.toDegrees(Math.atan2(-to.x, to.z)),
                (float) -Math.toDegrees(Math.atan2(to.y, to.horizontalDistance()))));
    }

    private static void fly(TestServerContext host, boolean spectator) {
        host.runOnServer(server -> server.getPlayerList().getPlayers().getFirst()
                .setGameMode(spectator ? GameType.SPECTATOR : GameType.SURVIVAL));
    }

    /** 创造页从头翻到尾，看图标。 */
    private static void showTab(ClientGameTestContext context) {
        context.runOnClient(DecorScenes::openTab);
        for (int page = 0; page < 2; page++) {
            context.waitTicks(3);
            context.takeScreenshot(TestScreenshotOptions.of("decor-creative-" + page).disableCounterPrefix());
            context.runOnClient(client -> client.gui.screen().mouseScrolled(0, 0, 0, -20));
        }
        context.runOnClient(client -> client.gui.setScreen(null));
    }

    private static void openTab(Minecraft client) {
        var screen = new CreativeModeInventoryScreen(client.player, client.level.enabledFeatures(),
                false /* displayOperatorCreativeTab */);
        client.gui.setScreen(screen);
        var tab = BuiltInRegistries.CREATIVE_MODE_TAB.getOptional(DecorMod.TAB).orElseThrow();
        var pages = (FabricCreativeModeInventoryScreen) screen;
        pages.switchToPage(pages.getPage(tab));
        pages.setSelectedTab(tab);
        check(tab.getDisplayItems().size() == DecorKind.values().length + Props.shown().size(), "创造页缺东西");
    }

    private static void check(boolean condition, String failure) {
        if (!condition) {
            throw new AssertionError(failure);
        }
    }

    private record Shot(Vec3 feet, Vec3 target) { }
}
