package dev.kizuna.meridian.decor.clienttest;

import dev.kizuna.meridian.decor.DecorMod;
import dev.kizuna.meridian.decor.prop.PropBlock;
import dev.kizuna.meridian.decor.prop.Props;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.minecraft.client.CameraType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** 手持物实拍：第三人称前后看、右键摆上桌、绕桌一圈、敲一下收走；会发光的再在夜里摆一遍。每刻一帧。 */
public final class HeldPropScenes implements FabricClientGameTest {
    private static final Path FRAMES = Path.of("..", "decor-frames");
    private static final int WIDTH = 1280;
    private static final int HEIGHT = 720;
    private static final int GROUND = 12;
    private static final int SETTLE = 40;
    private static final int HOLD = 24;
    private static final int ORBIT = 48;
    private static final int CLICK = 6;
    private static final int LOOK_UP = 14;
    private static final int DAY = 3000;
    private static final int NIGHT = 18000;
    private static final double EYE = 1.62;

    @Override
    public void runTest(ClientGameTestContext context) {
        if (ClientFrames.skipped("held")) {
            return;
        }
        try (var world = context.worldBuilder().create()) {
            world.getConnection().waitForChunksRender();
            var host = world.getServer();
            for (var command : new String[] {"gamerule spawn_mobs false", "gamerule advance_time false",
                    "gamerule advance_weather false", "time set " + DAY, "weather clear"}) {
                host.runCommand(command);
            }
            var table = host.computeOnServer(server -> server.overworld()
                    .getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, new BlockPos(8, 0, 8)));
            host.runOnServer(server -> {
                for (var pos : BlockPos.betweenClosed(table.offset(-GROUND, -1, -GROUND),
                        table.offset(GROUND, 6, GROUND))) {
                    server.overworld().setBlock(pos, (pos.getY() < table.getY() ? Blocks.SMOOTH_STONE : Blocks.AIR)
                            .defaultBlockState(), 2);
                }
                server.overworld().setBlockAndUpdate(table, Blocks.SPRUCE_PLANKS.defaultBlockState());
            });
            context.runOnClient(client -> client.gui.setScreen(null));
            context.runOnClient(ClientFrames::hideHud);
            Files.createDirectories(FRAMES);
            // 只拍点了名的：-PdecorHeld=guqin,xiao；不写就全拍。
            var wanted = System.getProperty("decor.held", "");
            for (var block : Props.all()) {
                if (block.spec().handheld()
                        && (wanted.isEmpty() || Set.of(wanted.split(",")).contains(block.spec().id()))) {
                    film(context, host, table, block);
                }
            }
            // 长凳是构件方块，不在摆件表里；架势里要抡它，只看拿在手上的样子
            if (wanted.isEmpty() || Set.of(wanted.split(",")).contains("long_bench")) {
                give(host, new ItemStack(BuiltInRegistries.ITEM.getValue(
                        Identifier.fromNamespaceAndPath(DecorMod.MOD_ID, "long_bench"))));
                hold(context, host, Vec3.atBottomCenterOf(table.above()), "held-long_bench-1-hold-");
            }
            Files.writeString(Path.of("..", "decor-held-results.txt"), "success=true\n");
        } catch (IOException failure) {
            throw new UncheckedIOException(failure);
        }
    }

    private static void film(ClientGameTestContext context, TestServerContext host, BlockPos table, PropBlock block) {
        String take = "held-" + block.spec().id();
        var spot = table.above();
        var surface = Vec3.atBottomCenterOf(spot);
        give(host, new ItemStack(block));
        hold(context, host, surface, take + "-1-hold-");
        for (int i = 0; i < HOLD; i++) {
            if (i == CLICK) {
                place(context, table, surface);
            }
            shoot(context, take + "-2-place", i);
        }
        check(host.computeOnServer(server -> server.overworld().getBlockState(spot).is(block)
                && server.getPlayerList().getPlayers().getFirst().getMainHandItem().isEmpty()), take + " 没摆上桌");
        orbit(context, host, surface, take + "-3-table");

        mode(host, GameType.SURVIVAL);
        stand(host, surface);
        context.runOnClient(ClientFrames::showHud);
        context.waitTicks(SETTLE);
        for (int i = 0; i < 2 * HOLD; i++) {
            if (i == CLICK) {
                context.runOnClient(client -> client.gameMode.startDestroyBlock(spot, Direction.UP));
            }
            if (i == LOOK_UP) {
                look(host, surface.add(0, 0, .2), surface.add(0, .5, -4));
            }
            shoot(context, take + "-4-take", i);
        }
        check(host.computeOnServer(server -> server.overworld().getBlockState(spot).isAir()
                && server.getPlayerList().getPlayers().getFirst().getInventory().contains(new ItemStack(block))),
                take + " 敲一下没收回来");
        if (block.spec().light() > 0) {
            night(context, host, table, block, take);
        }
    }

    /** 夜里：先拿在手里（手持不照亮周围），再摆上桌，看它把地面照亮。 */
    private static void night(ClientGameTestContext context, TestServerContext host, BlockPos table, PropBlock block,
            String take) {
        var spot = table.above();
        var surface = Vec3.atBottomCenterOf(spot);
        host.runCommand("time set " + NIGHT);
        give(host, new ItemStack(block));
        hold(context, host, surface, take + "-5-night-hold-");
        for (int i = 0; i < HOLD; i++) {
            if (i == CLICK) {
                place(context, table, surface);
            }
            shoot(context, take + "-6-night-place", i);
        }
        int lit = host.computeOnServer(server -> server.overworld().getMaxLocalRawBrightness(spot.north()));
        check(lit >= block.spec().light() - 1, take + " 旁边没照亮：" + lit);
        orbit(context, host, surface, take + "-7-night-table");
        host.runOnServer(server -> server.overworld().setBlockAndUpdate(spot, Blocks.AIR.defaultBlockState()));
        host.runCommand("time set " + DAY);
    }

    private static void hold(ClientGameTestContext context, TestServerContext host, Vec3 surface, String take) {
        mode(host, GameType.SURVIVAL);
        stand(host, surface);
        context.runOnClient(ClientFrames::showHud);
        context.waitTicks(SETTLE);
        // 转身背着桌子走开几步，前后两个机位都不被桌子挡。第一人称整包里看不到手，不拍。
        look(host, surface.add(0, -1, 6), surface.add(0, 1.2, 10));
        context.runOnClient(ClientFrames::hideHud);
        for (var camera : List.of(CameraType.THIRD_PERSON_BACK, CameraType.THIRD_PERSON_FRONT)) {
            context.runOnClient(client -> client.options.setCameraType(camera));
            context.waitTicks(camera == CameraType.THIRD_PERSON_BACK ? SETTLE : 4);
            for (int i = 0; i < HOLD; i++) {
                shoot(context, take + camera.ordinal(), i);
            }
        }
        context.runOnClient(client -> client.options.setCameraType(CameraType.FIRST_PERSON));
        stand(host, surface);
        context.runOnClient(ClientFrames::showHud);
        context.waitTicks(SETTLE);
    }

    private static void orbit(ClientGameTestContext context, TestServerContext host, Vec3 surface, String take) {
        mode(host, GameType.SPECTATOR);
        context.runOnClient(ClientFrames::hideHud);
        for (int i = 0; i < ORBIT; i++) {
            double angle = 2 * Math.PI * i / ORBIT;
            look(host, surface.add(1.9 * Math.sin(angle), 1.1 - EYE, 1.9 * Math.cos(angle)), surface.add(0, .3, 0));
            if (i == 0) {
                context.waitTicks(SETTLE);
            }
            shoot(context, take, i);
        }
    }

    private static void place(ClientGameTestContext context, BlockPos table, Vec3 surface) {
        context.runOnClient(client -> client.gameMode.useItemOn(client.player, InteractionHand.MAIN_HAND,
                new BlockHitResult(surface, Direction.UP, table, false)));
    }

    private static void give(TestServerContext host, ItemStack stack) {
        host.runOnServer(server -> {
            var player = server.getPlayerList().getPlayers().getFirst();
            player.getInventory().clearContent();
            player.setItemInHand(InteractionHand.MAIN_HAND, stack);
        });
    }

    private static void stand(TestServerContext host, Vec3 surface) {
        look(host, surface.add(0, -1, 2.4), surface.add(0, .1, 0));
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

    private static void mode(TestServerContext host, GameType type) {
        host.runOnServer(server -> server.getPlayerList().getPlayers().getFirst().setGameMode(type));
    }

    private static void check(boolean condition, String failure) {
        if (!condition) {
            throw new AssertionError(failure);
        }
    }
}
