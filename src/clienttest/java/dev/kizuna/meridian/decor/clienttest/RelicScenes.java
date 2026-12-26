package dev.kizuna.meridian.decor.clienttest;

import static dev.kizuna.meridian.decor.clienttest.HouseholdScenes.look;
import static dev.kizuna.meridian.decor.clienttest.HouseholdScenes.mode;
import static dev.kizuna.meridian.decor.clienttest.HouseholdScenes.shoot;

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
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.VineBlock;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

/** 要成组才看得出意思的摆件：琥珀里的人、并排的刻名、藤上的果子、一路铺到莲台的脚印。镜头都在北边往南看。 */
public final class RelicScenes implements FabricClientGameTest {
    private static final int SETTLE = 40;
    private static final int GAP = 24;
    private static final int BOUGH = 4;

    /** 一组：怎么搭，站哪里、看哪里（都相对这一组的原点）。 */
    private record Group(String take, Builder builder, Vec3 feet, Vec3 target, boolean night) { }

    private interface Builder {
        void build(ServerLevel level, BlockPos at);
    }

    private static final List<Group> GROUPS = List.of(
            amber("amber_sleeper_1", BlockPos.ZERO.above()),
            amber("amber_sleeper_2", BlockPos.ZERO.above()),
            amber("amber_sleeper_3", BlockPos.ZERO.east()),
            new Group("names", (level, at) -> {
                fill(level, at.offset(-1, 0, 1), at.offset(4, 3, 1), Blocks.STRIPPED_SPRUCE_LOG);
                prop(level, at, "carved_names_1");
                prop(level, at.offset(2, 0, 0), "carved_names_2");
            }, new Vec3(2, 0, -4), new Vec3(2, 1, 1), false),
            new Group("cloth", (level, at) -> row(level, at, 3, "robe_rack", "drying_pole", "merit_box", "feed_trough",
                    "millstone", "winnowing_tray", "signpost"), new Vec3(9.5, 1.5, -7), new Vec3(9.5, 0.5, 0), false),
            new Group("drums", (level, at) -> row(level, at, 4, "stone_drum_gong", "stone_drum_shang", "stone_drum_jue",
                    "stone_drum_zhi", "stone_drum_yu"), new Vec3(8.5, 1.5, -8), new Vec3(8.5, 1, 0), false),
            new Group("bell", (level, at) -> prop(level, at.offset(4, 0, 4), "bronze_bell_sunken"),
                    new Vec3(4.5, 3, -9), new Vec3(4.5, 3.5, 4), false),
            new Group("fruit", (level, at) -> {
                bough(level, at, 8);
                prop(level, at.above(BOUGH - 1), "hanging_fruit_s");
                prop(level, at.offset(3, BOUGH - 1, 0), "hanging_fruit_m");
                prop(level, at.offset(6, BOUGH - 1, 0), "hanging_fruit_l");
            }, new Vec3(4, 0, -5), new Vec3(4, 3, 0), true),
            new Group("vines", (level, at) -> {
                bough(level, at, 5);
                var ids = List.of("vine_hat", "vine_waterskin", "vine_abacus");
                for (int i = 0; i < ids.size(); i++) {
                    level.setBlock(at.offset(2 * i, BOUGH - 1, 0), Blocks.VINE.defaultBlockState()
                            .setValue(VineBlock.UP, true).setValue(VineBlock.SOUTH, true), Block.UPDATE_CLIENTS);
                    prop(level, at.offset(2 * i, BOUGH - 2, 0), ids.get(i));
                }
            }, new Vec3(2.5, 0, -4), new Vec3(2.5, 2.5, 0), false),
            new Group("hooks", (level, at) -> row(level, at, 2, "axe_hook_1", "axe_hook_2", "axe_hook_3", "axe_hook_new",
                    "axe_hook_empty"), new Vec3(4.5, 0.5, -5), new Vec3(4.5, 1, 0), false),
            new Group("wedged", (level, at) -> {
                fill(level, at.offset(-1, 0, 1), at.offset(5, 3, 1), Blocks.OAK_LOG);
                prop(level, at.above(), "wedged_sword");
                prop(level, at.offset(1, 2, 0), "wedged_spear");
                prop(level, at.offset(2, 1, 0), "wedged_saber");
                prop(level, at.offset(3, 2, 0), "wedged_arrows");
                prop(level, at.offset(4, 1, 0), "iron_piton");
            }, new Vec3(2.5, 0, -4), new Vec3(2.5, 1.6, 1), false),
            new Group("fallen", (level, at) -> row(level, at, 2, "fallen_lantern", "fallen_pack", "fallen_claw", "bedroll_tied",
                    "bedroll_folded"), new Vec3(4.5, 0.5, -4), new Vec3(4.5, 0.3, 0), false),
            new Group("hollow", (level, at) -> {
                bough(level, at, 5);
                prop(level, at.above(BOUGH - 1), "resin_drip");
                prop(level, at.offset(2, 0, 0), "hollow_offerings");
                prop(level, at.offset(4, 0, 0), "amber_lump");
            }, new Vec3(2.5, 0, -4), new Vec3(2.5, 1.4, 0), true),
            new Group("bones", (level, at) -> {
                row(level, at, 4, "bone_sorting_cloth", "spine_seat", "shoal_bone_case");
                prop(level, at.offset(2, 0, 2), "bone_carry_frame");
                prop(level, at.offset(10, 0, 0), "shoal_bone_case_open");
            }, new Vec3(5, 1, -5), new Vec3(5, 0.4, 0), false),
            new Group("shoal", (level, at) -> row(level, at, 3, "shoal_spear_stone", "shoal_paw_stele", "tooth_offering"),
                    new Vec3(3.5, 0.5, -4), new Vec3(3.5, 0.7, 0), false),
            new Group("footprints", (level, at) -> {
                fill(level, at.offset(-2, -1, -1), at.offset(2, -1, 8), Blocks.SMOOTH_STONE);
                for (int z = 0; z < 6; z++) {
                    prop(level, at.offset(0, 0, z), z == 5 ? "dust_footprints_end" : "dust_footprints", Direction.SOUTH);
                }
                prop(level, at.offset(0, 0, 6), "dusty_lotus_seat");
            }, new Vec3(0.5, 0, -2), new Vec3(0.5, 0, 4), false),
            new Group("cliff", (level, at) -> row(level, at, 3, "sutra_stone_case", "sutra_stone_case_open", "dead_votive_lamps",
                    "mason_tally_stele", "niche_broken_chain", "fallen_buddha_finger"),
                    new Vec3(8, 1.5, -7), new Vec3(8, 0.5, 0), false),
            new Group("frost", (level, at) -> row(level, at, 3, "frost_sword_cradle", "jade_sword_case", "jade_sword_case_open",
                    "jade_grinding_bench", "ice_bound_arms", "frost_bedside_rack"),
                    new Vec3(8, 1.5, -7), new Vec3(8, 0.5, 0), false),
            new Group("thunder", (level, at) -> row(level, at, 3, "thunder_sword_stone", "thunder_sword_stone_split",
                    "thunder_name_stele", "thunder_chain_stake", "thunder_rain_altar"),
                    new Vec3(6.5, 1.5, -7), new Vec3(6.5, 0.5, 0), false),
            new Group("chief", (level, at) -> row(level, at, 4, "chief_blade_stand", "chief_trophy_rack", "chief_arms_chain"),
                    new Vec3(4.5, 0.5, -5), new Vec3(4.5, 0.8, 0), false),
            new Group("training", (level, at) -> row(level, at, 3, "training_sandbag", "stone_barbell", "cormorant_perched",
                    "cormorant_drying"), new Vec3(5, 0.5, -5), new Vec3(5, 0.8, 0), false));

    @Override
    public void runTest(ClientGameTestContext context) {
        if (ClientFrames.skipped("relics")) {
            return;
        }
        try (var world = context.worldBuilder().create()) {
            world.getConnection().waitForChunksRender();
            var host = world.getServer();
            for (var command : new String[] {"gamerule spawn_mobs false", "gamerule advance_time false",
                    "gamerule advance_weather false", "weather clear"}) {
                host.runCommand(command);
            }
            var origin = host.computeOnServer(server -> server.overworld()
                    .getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, new BlockPos(8, 0, 8)));
            context.runOnClient(client -> client.gui.setScreen(null));
            context.runOnClient(ClientFrames::hideHud);
            Files.createDirectories(Path.of("..", "decor-frames"));
            mode(host, GameType.SPECTATOR);
            var wanted = Set.of(System.getProperty("decor.stills", "").split(","));
            for (int i = 0; i < GROUPS.size(); i++) {
                if (!wanted.contains("") && !wanted.contains(GROUPS.get(i).take())) {
                    continue;
                }
                picture(context, host, origin.offset(0, 0, GAP * i), GROUPS.get(i));
            }
            Files.writeString(Path.of("..", "decor-relics-results.txt"), "success=true\n");
        } catch (IOException failure) {
            throw new UncheckedIOException(failure);
        }
    }

    /** 右手边站一个人比大小。 */
    private static void picture(ClientGameTestContext context, TestServerContext host, BlockPos at, Group group) {
        host.runCommand("time set " + (group.night() ? 18000 : 3000));
        var base = Vec3.atLowerCornerOf(at);
        look(host, base.add(group.feet()), base.add(group.target()));
        host.runOnServer(server -> group.builder().build(server.overworld(), at));
        host.runCommand(String.format("summon minecraft:mannequin %d %d %d {Rotation:[180f,0f],immovable:true,"
                + "hide_description:true}", at.getX() - 2, at.getY(), at.getZ()));
        context.waitTicks(SETTLE);
        shoot(context, "relics-" + group.take(), 0);
    }

    /** 琥珀裹着人：四面和顶上各一格厚，人占的格子空着。 */
    private static Group amber(String id, BlockPos rest) {
        return new Group(id, (level, at) -> {
            for (var pos : BlockPos.betweenClosed(at.offset(-1, 0, -1), at.offset(1 + rest.getX(), 2, 1))) {
                boolean outer = Math.floorMod(pos.getX() + pos.getY() + pos.getZ(), 4) == 0;
                level.setBlock(pos, (outer ? Blocks.STAINED_GLASS.yellow() : Blocks.STAINED_GLASS.orange()).defaultBlockState(),
                        Block.UPDATE_CLIENTS);
            }
            level.setBlock(at.offset(rest), Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
            prop(level, at, id);
        }, new Vec3(0.5, 0, -4), new Vec3(0.5 + rest.getX() / 2.0, 1, 0), false);
    }

    /** 头顶一排枝叶，挂东西用。 */
    private static void bough(ServerLevel level, BlockPos at, int length) {
        for (var pos : BlockPos.betweenClosed(at.offset(-1, BOUGH, -1), at.offset(length, BOUGH, 1))) {
            level.setBlock(pos, Blocks.OAK_LEAVES.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true),
                    Block.UPDATE_CLIENTS);
        }
    }

    private static void row(ServerLevel level, BlockPos at, int step, String... ids) {
        for (int i = 0; i < ids.length; i++) {
            prop(level, at.offset(step * i, 0, 0), ids[i]);
        }
    }

    private static void fill(ServerLevel level, BlockPos from, BlockPos to, Block block) {
        for (var pos : BlockPos.betweenClosed(from, to)) {
            level.setBlock(pos, block.defaultBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    private static void prop(ServerLevel level, BlockPos pos, String id) {
        prop(level, pos, id, Direction.NORTH);
    }

    private static void prop(ServerLevel level, BlockPos pos, String id, Direction facing) {
        var block = Props.block(id);
        var state = block.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, facing);
        level.setBlock(pos, state, Block.UPDATE_ALL);
        block.setPlacedBy(level, pos, state, null, ItemStack.EMPTY);
    }
}
