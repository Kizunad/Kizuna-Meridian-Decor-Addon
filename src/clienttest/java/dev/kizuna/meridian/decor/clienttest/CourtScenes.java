package dev.kizuna.meridian.decor.clienttest;

import static dev.kizuna.meridian.decor.clienttest.HouseholdScenes.check;
import static dev.kizuna.meridian.decor.clienttest.HouseholdScenes.click;
import static dev.kizuna.meridian.decor.clienttest.HouseholdScenes.film;
import static dev.kizuna.meridian.decor.clienttest.HouseholdScenes.look;
import static dev.kizuna.meridian.decor.clienttest.HouseholdScenes.mode;
import static dev.kizuna.meridian.decor.clienttest.HouseholdScenes.shoot;

import dev.kizuna.meridian.decor.BlindBlock;
import dev.kizuna.meridian.decor.DecorKind;
import dev.kizuna.meridian.decor.DecorMod;
import dev.kizuna.meridian.decor.LampBlock;
import dev.kizuna.meridian.decor.clienttest.HouseholdScenes.Shot;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.minecraft.client.CameraType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

/** 第三批实拍：白石台基和红宫墙、三间房、场院各走一遍；真的撩帘、点灯、躺床、踩塌虚掩草皮。每刻一帧。 */
public final class CourtScenes implements FabricClientGameTest {
    private static final int SETTLE = 40;
    private static final int APART = 40;
    /** 超平坦世界地下只有四层，陷坑挖不下去，整座抬到半空。 */
    private static final int PIT_RISE = 16;
    private static final int WALK = 20;

    @Override
    public void runTest(ClientGameTestContext context) {
        if (ClientFrames.skipped("court")) {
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
            var rooms = origin.offset(APART, 0, 0);
            var court = origin.offset(0, 0, APART);
            var pit = origin.offset(APART, PIT_RISE, APART);
            host.runOnServer(server -> {
                new SampleBuildings(server.overworld(), origin).terrace();
                new SampleBuildings(server.overworld(), rooms).rooms();
                new SampleBuildings(server.overworld(), court).court();
                new SampleBuildings(server.overworld(), pit).pit();
            });
            context.runOnClient(client -> client.gui.setScreen(null));
            context.runOnClient(ClientFrames::hideHud);
            Files.createDirectories(Path.of("..", "decor-frames"));

            mode(host, GameType.SPECTATOR);
            var base = Vec3.atLowerCornerOf(origin);
            film(context, host, "court-1-terrace", 140, i -> {
                double t = i / 139.0;
                return new Shot(base.add(-1 + 17 * t, 1.2, -6 + 1.5 * Math.sin(Math.PI * t)), base.add(3 + 8 * t, 1.4, 1));
            });
            var house = Vec3.atLowerCornerOf(rooms);
            film(context, host, "court-2-rooms", 150, i -> {
                double t = i / 149.0;
                return new Shot(house.add(2 + 11.5 * t, .3, -2.4), house.add(2 + 11.5 * t, 1.1, 4));
            });
            var yard = Vec3.atLowerCornerOf(court);
            film(context, host, "court-3-yard", 160, i -> {
                double t = i / 159.0;
                return new Shot(yard.add(17.5 * t, 1.6, -3.4), yard.add(1 + 15 * t, .7, 4));
            });
            use(context, host, rooms);
            sleep(context, host, rooms);
            fall(context, host, pit, "court-7-pit-side", true);
            fall(context, host, pit, "court-7-pit-eyes", false);
            Files.writeString(Path.of("..", "decor-court-results.txt"), "success=true\n");
        } catch (IOException failure) {
            throw new UncheckedIOException(failure);
        }
    }

    /** 夜里：撩起三幅布帘，吹灭再点上烛台，再到屋后看透光的纸窗。 */
    private static void use(ClientGameTestContext context, TestServerContext host, BlockPos rooms) {
        host.runCommand("time set 18000");
        mode(host, GameType.CREATIVE);
        var feet = Vec3.atLowerCornerOf(rooms).add(2.5, 0, .4);
        look(host, feet, feet.add(-.4, 2, 3));
        context.waitTicks(SETTLE);
        int frame = 0;
        for (var pos : new BlockPos[] {rooms.offset(1, 3, 0), rooms.offset(2, 3, 0), rooms.offset(3, 3, 0),
                rooms.offset(1, 0, 2), rooms.offset(1, 0, 2)}) {
            var before = host.computeOnServer(server -> server.overworld().getBlockState(pos));
            click(context, pos, Direction.NORTH);
            for (int k = 0; k < 16; k++) {
                shoot(context, "court-4-night", frame++);
            }
            var turned = before.getBlock() instanceof LampBlock ? LampBlock.LIT : BlindBlock.OPEN;
            host.runOnServer(server -> check(server.overworld().getBlockState(pos).getValue(turned)
                    != before.getValue(turned), "右键没用：" + before));
        }
        mode(host, GameType.SPECTATOR);
        var study = Vec3.atLowerCornerOf(rooms);
        film(context, host, "court-5-windows", 60, i -> new Shot(study.add(12.5 + i * .02, .6, 9), study.add(12.8, 1.6, 5)));
    }

    /** 右键架子床，人应当躺下。 */
    private static void sleep(ClientGameTestContext context, TestServerContext host, BlockPos rooms) {
        mode(host, GameType.SURVIVAL);
        var bed = rooms.offset(1, 0, 4);
        var feet = Vec3.atBottomCenterOf(bed).add(.5, 0, -1.4);
        look(host, feet, Vec3.atCenterOf(bed));
        context.waitTicks(SETTLE);
        context.runOnClient(client -> client.options.setCameraType(CameraType.THIRD_PERSON_BACK));
        click(context, bed, Direction.UP);
        for (int i = 0; i < 40; i++) {
            shoot(context, "court-6-bed", i);
        }
        check(context.computeOnClient(client -> client.player.isSleeping()), "架子床躺不下");
        host.runOnServer(server -> server.getPlayerList().getPlayers().getFirst().stopSleepInBed(true, true));
        context.runOnClient(client -> client.options.setCameraType(CameraType.FIRST_PERSON));
        context.runOnClient(client -> client.gui.setScreen(null));
    }

    /** 往前走上草皮，塌下去，落在尖桩上。开着 HUD，伤害日志写出伤在哪一处；侧面一遍，自己眼里一遍。 */
    static void fall(ClientGameTestContext context, TestServerContext host, BlockPos pit, String take,
            boolean aside) {
        host.runCommand("time set 3000");
        // 坑架在半空，没搭好之前脚下没地，先悬着。
        mode(host, GameType.SPECTATOR);
        var base = Vec3.atLowerCornerOf(pit);
        var feet = base.add(3.5, 0, -1.5);
        // 先把人挪到坑外再重搭：人还在坑里就搭，草皮刚铺上就给踩塌了。
        look(host, feet, aside ? feet.add(0, 1.6, 4) : feet.add(0, 0, 3.6));
        context.waitTicks(SETTLE);
        host.runOnServer(server -> new SampleBuildings(server.overworld(), pit).pit());
        mode(host, GameType.SURVIVAL);
        host.runCommand("execute as @a run meridian body heal");
        host.runCommand("execute as @a run meridian watch damage on");
        context.waitTicks(SETTLE);
        context.runOnClient(client -> client.gui.setScreen(null));
        context.runOnClient(ClientFrames::showHud);
        if (aside) {
            context.runOnClient(client -> client.options.setCameraType(CameraType.THIRD_PERSON_BACK));
            // 坑落在画面右边，左下角留给聊天栏。
            SideCamera.look(base.add(13, -1, 3), base.add(4, -2.8, 5));
        }
        check(host.computeOnServer(server -> server.overworld().getBlockState(pit.offset(3, -1, 2))
                .is(DecorMod.block(DecorKind.FALSE_TURF))), take + " 还没走上去草皮就塌了");
        boolean staked = false;
        context.getInput().holdKey(options -> options.keyUp);
        for (int i = 0; i < 80; i++) {
            if (i == WALK) {
                context.getInput().releaseKey(options -> options.keyUp);
            }
            shoot(context, take, i);
            // 装着全套附属时伤记在身体部位上，原版血量不动，所以认伤害来源。
            staked |= host.computeOnServer(server -> {
                var source = server.getPlayerList().getPlayers().getFirst().getLastDamageSource();
                return source != null && source.is(DamageTypes.STALAGMITE);
            });
        }
        SideCamera.release();
        context.runOnClient(client -> client.options.setCameraType(CameraType.FIRST_PERSON));
        context.runOnClient(ClientFrames::hideHud);
        double depth = host.computeOnServer(server -> pit.getY() - server.getPlayerList().getPlayers().getFirst().getY());
        check(depth > 3 && depth < 6, "没落在坑底，深 " + depth);
        check(staked, "摔在尖桩上没伤");
        // 两遍之间隔开，免得上一遍的伤害来源还没过期。
        context.waitTicks(SETTLE);
    }
}
