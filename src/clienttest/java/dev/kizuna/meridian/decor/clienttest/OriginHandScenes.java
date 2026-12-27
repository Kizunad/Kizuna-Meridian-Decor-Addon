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
import java.util.Map;
import java.util.UUID;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;

/** 出身支线的手持物，另找一个客户端玩家拿着做那段动作，正面、侧面各拍一遍：东西按剪辑里的时刻出现、换样、收走。动作仓只在整套装配里有，反射着调。 */
public final class OriginHandScenes implements FabricClientGameTest {
    /** 手上那份：从第几秒到第几秒，哪只手，哪件，用哪个摆法。 */
    private record Held(double from, double to, InteractionHand hand, String prop, String model) { }

    private record Clip(String id, double seconds, List<Held> held) { }

    private static final InteractionHand RIGHT = InteractionHand.MAIN_HAND;
    private static final InteractionHand LEFT = InteractionHand.OFF_HAND;
    private static final List<Clip> CLIPS = List.of(
            new Clip("gesture_branch_feast_cook_pot", 6.0, List.of(
                    new Held(0, 0.35, RIGHT, "long_ladle", "long_ladle_feast_cook"),
                    new Held(0.95, 5.1, LEFT, "feast_wok", "feast_wok_feast_cook"),
                    new Held(5.7, 99, RIGHT, "long_ladle", "long_ladle_feast_cook"))),
            new Clip("gesture_branch_star_seeker_draw", 7.6, List.of(
                    new Held(2.55, 3.4, LEFT, "bell_gap_sketch", "bell_gap_sketch_blank_star_seeker"),
                    new Held(3.4, 6.6, LEFT, "bell_gap_sketch", "bell_gap_sketch_star_seeker"),
                    new Held(2.55, 6.6, RIGHT, "charcoal_stick", "charcoal_stick_star_seeker"))),
            new Clip("gesture_branch_wine_keeper_page", 5.8, List.of(
                    new Held(1.95, 3.14, RIGHT, "torn_ledger_page", "torn_ledger_page_wine_keeper"),
                    new Held(3.14, 4.9, RIGHT, "torn_ledger_page", "torn_ledger_page_folded_wine_keeper"))));
    // 26.2 按 UUID 选默认皮肤，这个账号取粗臂 Steve。
    private static final UUID WIDE = UUID.fromString("00000000-0000-0000-0000-00000000000f");
    private static final int SUBJECT = Integer.MAX_VALUE - 1;
    private static final int SETTLE = 60;
    private static final int LEAD = 6;
    private static final int TAIL = 6;
    /** 合照后排的大件，从西往东：开着的棺和靠在它东边的盖，盖好的棺，箱子，豆腐板，晾肉架。 */
    private static final Map<String, Integer> BIG = Map.of("wide_old_coffin", 0, "wide_old_coffin_lid", 1, "wide_old_coffin_lidded", 3,
            "plain_crate", 5, "plain_crate_open", 6, "tofu_press", 7, "tofu_press_lifted", 8, "meat_drying_rack", 10);
    private static final List<String> SMALL = List.of("feast_wok", "long_ladle", "short_rice_ladle", "coarse_bowl", "wine_bowl_empty",
            "squared_timber", "wooden_ruler", "charcoal_stick", "pig_sticker", "paperweight", "boundary_stake", "survey_flag",
            "incense_stick", "torn_ledger_page", "torn_sword_manual", "blue_cloth_bundle", "cloth_wrapped_scabbard", "bell_gap_sketch");
    private static final int ROW = 9;
    private static final double AWAY = 3.2;
    private static final int FOV = 45;

    @Override
    public void runTest(ClientGameTestContext context) {
        if (!System.getProperty("decor.scenes", "").contains("origin") || ClientFrames.skipped("origin")) {
            return;
        }
        try (var world = context.worldBuilder().create()) {
            world.getConnection().waitForChunksRender();
            for (var command : new String[] {"gamerule spawn_mobs false", "gamerule advance_time false", "weather clear",
                    "time set 3000", "gamemode creative @a", "execute at @p run fill ~-10 ~-1 ~-10 ~10 ~-1 ~18 smooth_stone",
                    "execute at @p run fill ~-10 ~ ~-10 ~10 ~8 ~18 air", "execute as @p at @s run tp @s ~ ~ ~ 0 8"}) {
                world.getServer().runCommand(command);
            }
            int fov = context.computeOnClient(client -> client.options.fov().get());
            context.runOnClient(client -> {
                client.gui.setScreen(null);
                ClientFrames.hideHud(client);
                client.options.setCameraType(CameraType.FIRST_PERSON);
                client.options.fov().set(FOV);
            });
            context.waitTicks(SETTLE);
            Files.createDirectories(Path.of("..", "decor-frames"));
            group(context, world.getServer());
            world.getServer().runCommand("gamemode creative @a");
            for (var clip : CLIPS) {
                film(context, clip, "front", 180);
                film(context, clip, "side", 125);
            }
            context.runOnClient(client -> client.options.fov().set(fov));
            Files.writeString(Path.of("..", "decor-origin-results.txt"), "success=true\n");
        } catch (IOException failure) {
            throw new UncheckedIOException(failure);
        }
    }

    /** 全部摆在一起拍一张，小件再凑近拍两张；拍完清掉，人站回原处。 */
    private static void group(ClientGameTestContext context, TestServerContext host) {
        var home = host.computeOnServer(server -> server.getPlayerList().getPlayers().getFirst().position());
        var origin = BlockPos.containing(home).offset(-5, 0, 0);
        host.runOnServer(server -> {
            var level = server.overworld();
            BIG.forEach((id, x) -> place(level, origin.offset(x, 0, 4), id));
            for (int i = 0; i < SMALL.size(); i++) {
                place(level, origin.offset(1 + i % ROW, 0, i / ROW), SMALL.get(i));
            }
        });
        mode(host, GameType.SPECTATOR);
        var base = Vec3.atLowerCornerOf(origin);
        still(context, host, base.add(5.5, 2.4, -5.5), base.add(5.5, 0.4, 2), "origin-group");
        still(context, host, base.add(3.3, 0.6, -2.6), base.add(3.3, 0.1, 0.8), "origin-near-west");
        still(context, host, base.add(7.8, 0.6, -2.6), base.add(7.8, 0.1, 0.8), "origin-near-east");
        host.runCommand(String.format("fill %d %d %d %d %d %d air", origin.getX() - 1, origin.getY(), origin.getZ() - 1,
                origin.getX() + 12, origin.getY() + 3, origin.getZ() + 7));
        host.runCommand("kill @e[type=minecraft:item]");
        host.runOnServer(server -> server.getPlayerList().getPlayers().getFirst().connection
                .teleport(home.x, home.y, home.z, 0, 8));
        context.waitTicks(SETTLE);
    }

    private static void still(ClientGameTestContext context, TestServerContext host, Vec3 feet, Vec3 target, String take) {
        look(host, feet, target);
        context.waitTicks(SETTLE);
        shoot(context, take, 0);
    }

    private static void place(ServerLevel level, BlockPos at, String id) {
        check(Props.place(level, at, Identifier.fromNamespaceAndPath(DecorMod.MOD_ID, id),
                id.equals("survey_flag") ? Direction.EAST : Direction.NORTH), "没放下 " + id);
    }

    private static void film(ClientGameTestContext context, Clip clip, String view, float yaw) {
        var subject = context.computeOnClient(client -> stand(client, yaw));
        context.runOnClient(client -> animate("play", new Class<?>[] {UUID.class, String.class}, WIDE, "stance_idle"));
        int length = (int) Math.ceil(clip.seconds() * 20);
        for (int i = -LEAD; i < length + TAIL; i++) {
            double now = i / 20.0;
            if (i == 0) {
                context.runOnClient(client -> animate("play", new Class<?>[] {UUID.class, String.class}, WIDE, clip.id()));
            }
            context.runOnClient(client -> {
                for (var hand : InteractionHand.values()) {
                    subject.setItemInHand(hand, clip.held().stream()
                            .filter(held -> held.hand() == hand && held.from() <= Math.max(now, 0) && now < held.to())
                            .findFirst().map(OriginHandScenes::stack).orElse(ItemStack.EMPTY));
                }
            });
            shoot(context, "origin-" + clip.id() + "-" + view, i + LEAD);
        }
        context.runOnClient(client -> {
            animate("stopAll", new Class<?>[] {UUID.class}, WIDE);
            client.level.removeEntity(SUBJECT, Entity.RemovalReason.DISCARDED);
        });
        context.waitTicks(2);
    }

    private static RemotePlayer stand(Minecraft client, float yaw) {
        var subject = new RemotePlayer(client.level, new GameProfile(WIDE, "Origin"));
        subject.setId(SUBJECT);
        subject.snapTo(client.player.position().add(0, 0, AWAY), yaw, 0);
        subject.setYHeadRot(yaw);
        subject.setYBodyRot(yaw);
        subject.setOldPosAndRot();
        subject.setMainArm(HumanoidArm.RIGHT);
        client.level.addEntity(subject);
        return subject;
    }

    private static ItemStack stack(Held held) {
        var stack = new ItemStack(Props.block(held.prop()));
        stack.set(DataComponents.ITEM_MODEL, Identifier.fromNamespaceAndPath(DecorMod.MOD_ID, held.model()));
        return stack;
    }

    private static void animate(String method, Class<?>[] types, Object... arguments) {
        try {
            Class.forName("dev.kizuna.playeranimation.client.PlayerAnimations").getMethod(method, types)
                    .invoke(null, arguments);
        } catch (ReflectiveOperationException failure) {
            throw new AssertionError("动作仓没接上：" + method, failure);
        }
    }
}
