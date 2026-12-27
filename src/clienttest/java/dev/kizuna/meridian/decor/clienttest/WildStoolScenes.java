package dev.kizuna.meridian.decor.clienttest;

import static dev.kizuna.meridian.decor.clienttest.HouseholdScenes.check;
import static dev.kizuna.meridian.decor.clienttest.HouseholdScenes.look;
import static dev.kizuna.meridian.decor.clienttest.HouseholdScenes.mode;
import static dev.kizuna.meridian.decor.clienttest.HouseholdScenes.shoot;

import com.mojang.authlib.GameProfile;
import dev.kizuna.meridian.decor.DecorMod;
import dev.kizuna.meridian.decor.prop.Props;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.UUID;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;

/** 渡口、药王洞、茶棚三只矮凳：空着拍一张，再各坐一个做活计的人。动作仓只在整套装配里有，反射着调。 */
public final class WildStoolScenes implements FabricClientGameTest {
    /** 一只凳子和坐在上面的人做的那段动作。 */
    private record Sitter(String stool, String clip, UUID skin) { }

    // 26.2 按 UUID 选默认皮肤，这三个账号都取粗臂 Steve。
    private static final List<Sitter> SITTERS = List.of(
            new Sitter("ferry_log_stool", "idle_wild_ferry_net", new UUID(0, 0x0f)),
            new Sitter("healer_bamboo_stool", "idle_wild_healer_grind", new UUID(0, 0x21)),
            new Sitter("tea_shed_short_bench", "idle_wild_tea_doze", new UUID(0, 0x33)));
    private static final int FIRST_ID = Integer.MAX_VALUE - 1;
    private static final int GAP = 3;
    /** 人在坐面前沿前头 4 个人物像素；坐面前沿离格子当中 5 像素。 */
    private static final double AHEAD = (5 + 4 * 0.9375) / 16;
    private static final int SETTLE = 60;
    private static final int FOV = 45;

    @Override
    public void runTest(ClientGameTestContext context) {
        if (!System.getProperty("decor.scenes", "").contains("stools") || ClientFrames.skipped("stools")) {
            return;
        }
        try (var world = context.worldBuilder().create()) {
            world.getConnection().waitForChunksRender();
            for (var command : new String[] {"gamerule spawn_mobs false", "gamerule advance_time false", "weather clear",
                    "time set 3000", "gamemode creative @a", "execute at @p run fill ~-10 ~-1 ~-10 ~10 ~-1 ~18 smooth_stone",
                    "execute at @p run fill ~-10 ~ ~-10 ~10 ~8 ~18 air"}) {
                world.getServer().runCommand(command);
            }
            Files.createDirectories(Path.of("..", "decor-frames"));
            var origin = world.getServer().computeOnServer(server -> {
                var at = BlockPos.containing(server.getPlayerList().getPlayers().getFirst().position()).offset(-GAP, 0, 4);
                for (int i = 0; i < SITTERS.size(); i++) {
                    check(Props.place(server.overworld(), at.offset(i * GAP, 0, 0), id(SITTERS.get(i).stool()),
                            Direction.NORTH), "没放下 " + SITTERS.get(i).stool());
                }
                var player = server.getPlayerList().getPlayers().getFirst();
                SITTERS.forEach(sitter -> player.getInventory().add(new ItemStack(Props.block(sitter.stool()))));
                return at;
            });
            mode(world.getServer(), GameType.SURVIVAL);
            context.waitTicks(SETTLE);
            context.runOnClient(client -> client.gui.setScreen(new InventoryScreen(client.player)));
            context.waitTicks(5);
            shoot(context, "stools-icons", 0);
            int fov = context.computeOnClient(client -> {
                client.gui.setScreen(null);
                ClientFrames.hideHud(client);
                client.options.setCameraType(CameraType.FIRST_PERSON);
                return client.options.fov().get();
            });
            context.runOnClient(client -> client.options.fov().set(FOV));
            mode(world.getServer(), GameType.SPECTATOR);
            var base = Vec3.atBottomCenterOf(origin);
            var middle = base.add(GAP, 0, 0);
            look(world.getServer(), middle.add(0.6, 0.4, -5), middle.add(0, 0.2, 0));
            context.waitTicks(SETTLE);
            shoot(context, "stools-empty", 0);
            for (int i = 0; i < SITTERS.size(); i++) {
                int at = i;
                context.runOnClient(client -> sit(client, SITTERS.get(at), at, base.add(at * GAP, 0, -AHEAD)));
            }
            look(world.getServer(), middle.add(1.2, 0.2, -6.4), middle.add(0, 0.7, 0));
            context.waitTicks(SETTLE);
            shoot(context, "stools-sitting", 0);
            for (int i = 0; i < SITTERS.size(); i++) {
                var seat = base.add(i * GAP, 0, 0);
                look(world.getServer(), seat.add(1.7, -0.5, -2.4), seat.add(0, 0.6, -0.3));
                context.waitTicks(SETTLE);
                shoot(context, "stools-" + SITTERS.get(i).stool() + "-front", 0);
                look(world.getServer(), seat.add(2.2, -0.7, 1.4), seat.add(0, 0.6, -0.3));
                context.waitTicks(SETTLE);
                shoot(context, "stools-" + SITTERS.get(i).stool() + "-back", 0);
            }
            context.runOnClient(client -> client.options.fov().set(fov));
            Files.writeString(Path.of("..", "decor-stools-results.txt"), "success=true\n");
        } catch (IOException failure) {
            throw new UncheckedIOException(failure);
        }
    }

    private static Identifier id(String name) {
        return Identifier.fromNamespaceAndPath(DecorMod.MOD_ID, name);
    }

    private static void sit(Minecraft client, Sitter sitter, int index, Vec3 feet) {
        var subject = new RemotePlayer(client.level, new GameProfile(sitter.skin(), "Sitter" + index));
        float north = Direction.NORTH.toYRot();
        subject.setId(FIRST_ID - index);
        subject.snapTo(feet, north, 0);
        subject.setYHeadRot(north);
        subject.setYBodyRot(north);
        subject.setOldPosAndRot();
        client.level.addEntity(subject);
        try {
            Class.forName("dev.kizuna.playeranimation.client.PlayerAnimations")
                    .getMethod("play", UUID.class, String.class).invoke(null, sitter.skin(), sitter.clip());
        } catch (ReflectiveOperationException failure) {
            throw new AssertionError("动作仓没接上：" + sitter.clip(), failure);
        }
    }
}
