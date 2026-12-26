package dev.kizuna.meridian.decor.clienttest;

import dev.kizuna.meridian.decor.prop.PropBlock;
import dev.kizuna.meridian.decor.prop.Props;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LightBlock;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.phys.Vec3;

/** 小件摆进三处真地点实拍：古墓、药王洞、路边营地。坐标都是地点模板里的格子。 */
public final class SiteScenes implements FabricClientGameTest {
    private static final Path FRAMES = Path.of("..", "decor-frames");
    private static final int WIDTH = 1280;
    private static final int HEIGHT = 720;
    private static final int GAP = 64;
    private static final int LIFT = 24;
    private static final int LAWN = 12;
    private static final int SETTLE = 60;

    /** 一件摆件：模板里的格子和正面朝向。 */
    private record Put(String id, int x, int y, int z, Direction facing) { }

    /** 一个机位：眼睛在哪、看哪。 */
    private record Shot(String name, Vec3 eye, Vec3 target) { }

    private record Site(String name, boolean lawn, List<BlockPos> cleared, List<BlockPos> lights, List<BlockPos> planks, List<Put> props, List<Shot> shots) { }

    private static final List<Site> SITES = List.of(
            new Site("old_tomb", false, List.of(), List.of(
                    new BlockPos(4, 8, 25),
                    new BlockPos(10, 8, 26),
                    new BlockPos(14, 8, 25),
                    new BlockPos(8, 8, 33),
                    new BlockPos(12, 8, 32)), List.of(),
                    List.of(
                            new Put("bronze_zun", 4, 6, 24, Direction.SOUTH),
                            new Put("bronze_ding", 5, 6, 24, Direction.SOUTH),
                            new Put("bronze_jue", 6, 6, 24, Direction.SOUTH),
                            new Put("figurine_maid", 9, 6, 24, Direction.SOUTH),
                            new Put("tomb_beast", 10, 6, 24, Direction.SOUTH),
                            new Put("figurine_dancer", 14, 6, 24, Direction.SOUTH),
                            new Put("clay_jar_painted", 15, 6, 24, Direction.SOUTH),
                            new Put("bone_pile", 19, 6, 24, Direction.SOUTH),
                            new Put("lacquer_ear_cups", 5, 6, 27, Direction.NORTH),
                            new Put("clay_urn_broken", 8, 6, 27, Direction.NORTH),
                            new Put("figurine_musician", 11, 6, 27, Direction.NORTH),
                            new Put("tomb_beast", 13, 6, 27, Direction.NORTH),
                            new Put("burial_chest", 3, 6, 25, Direction.EAST),
                            new Put("stone_sarcophagus", 8, 5, 35, Direction.NORTH)),
                    List.of(
                            new Shot("a_corridor", new Vec3(14.6, 7.9, 26.6), new Vec3(9.6, 6.3, 24.8)),
                            new Shot("b_vessels", new Vec3(6.4, 7.7, 26.6), new Vec3(4.6, 6.3, 24.4)),
                            new Shot("c_chamber", new Vec3(12.5, 8.6, 32.2), new Vec3(8, 5.4, 35.5)))),
            new Site("medicine_cave", false, List.of(), List.of(), List.of(
                    new BlockPos(9, 2, 17),
                    new BlockPos(10, 2, 17),
                    new BlockPos(11, 2, 17),
                    new BlockPos(10, 2, 18),
                    new BlockPos(10, 3, 18)),
                    List.of(
                            new Put("idol_medicine_king", 10, 4, 18, Direction.NORTH),
                            new Put("offering_dishes", 9, 3, 17, Direction.NORTH),
                            new Put("incense_burner_table", 10, 3, 17, Direction.NORTH),
                            new Put("bowl_chime", 11, 3, 17, Direction.NORTH),
                            new Put("temple_block", 12, 2, 17, Direction.NORTH),
                            new Put("ever_burning_lamp", 8, 2, 18, Direction.NORTH),
                            new Put("ever_burning_lamp", 12, 2, 18, Direction.NORTH),
                            new Put("herb_rack", 5, 2, 14, Direction.EAST),
                            new Put("stone_mortar", 5, 2, 11, Direction.EAST)),
                    List.of(
                            new Shot("a_altar", new Vec3(9.2, 4.3, 14.7), new Vec3(10.5, 3.4, 18)),
                            new Shot("b_herbs", new Vec3(8.6, 3.9, 15.8), new Vec3(5.4, 2.7, 12.8)))),
            new Site("escort_camp", true, List.of(new BlockPos(7, 1, 7)), List.of(), List.of(
                    new BlockPos(13, 1, 2),
                    new BlockPos(13, 2, 2),
                    new BlockPos(13, 3, 2),
                    new BlockPos(12, 3, 2)),
                    List.of(
                            new Put("camp_pot", 7, 1, 3, Direction.NORTH),
                            new Put("signpost", 2, 1, 1, Direction.NORTH),
                            new Put("beast_trap", 6, 1, 1, Direction.NORTH),
                            new Put("wish_rack", 10, 1, 3, Direction.NORTH),
                            new Put("wish_ribbons", 12, 2, 2, Direction.NORTH),
                            new Put("bird_nest", 0, 2, 8, Direction.NORTH)),
                    List.of(
                            new Shot("a_front", new Vec3(7.2, 3, -1.6), new Vec3(7.3, 1.5, 3)),
                            new Shot("b_side", new Vec3(12.6, 2.9, -0.6), new Vec3(9.4, 1.9, 3.4))))
    );

    @Override
    public void runTest(ClientGameTestContext context) {
        if (ClientFrames.skipped("sites")) {
            return;
        }
        try (var world = context.worldBuilder().create()) {
            world.getConnection().waitForChunksRender();
            var host = world.getServer();
            for (var command : new String[] {"gamerule spawn_mobs false", "gamerule advance_time false",
                    "gamerule advance_weather false", "time set 3000", "weather clear"}) {
                host.runCommand(command);
            }
            var ground = host.computeOnServer(server -> server.overworld()
                    .getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, new BlockPos(8, 0, 8)));
            context.runOnClient(client -> client.gui.setScreen(null));
            context.runOnClient(ClientFrames::hideHud);
            // 墓里只有几点烛火，亮度开到选项里的最高一档才看得清摆件。
            context.runOnClient(client -> client.options.gamma().set(1.0));
            host.runOnServer(server -> server.getPlayerList().getPlayers().getFirst().setGameMode(GameType.SPECTATOR));
            Files.createDirectories(FRAMES);
            for (int i = 0; i < SITES.size(); i++) {
                film(context, host, ground.offset(GAP * i, LIFT, 0), SITES.get(i));
            }
            Files.writeString(Path.of("..", "decor-sites-results.txt"), "success=true\n");
        } catch (IOException failure) {
            throw new UncheckedIOException(failure);
        }
    }

    private static void film(ClientGameTestContext context, TestServerContext host, BlockPos origin, Site site) {
        // 先把人挪过去，区块载入了再搭。
        look(host, origin, site.shots().getFirst());
        context.waitTicks(SETTLE);
        host.runOnServer(server -> {
            var level = server.overworld();
            if (site.lawn()) {
                for (var pos : BlockPos.betweenClosed(origin.offset(-LAWN, 0, -LAWN),
                        origin.offset(LAWN + 15, 0, LAWN + 15))) {
                    level.setBlock(pos, Blocks.GRASS_BLOCK.defaultBlockState(), Block.UPDATE_CLIENTS);
                }
            }
            try (var in = SiteScenes.class.getResourceAsStream("/decor_sites/" + site.name() + ".nbt")) {
                var template = new StructureTemplate();
                template.load(level.holderLookup(Registries.BLOCK),
                        NbtIo.readCompressed(in, NbtAccounter.unlimitedHeap()));
                check(template.placeInWorld(level, origin, origin, new StructurePlaceSettings(), level.getRandom(),
                        Block.UPDATE_CLIENTS), site.name() + " 没搭起来");
            } catch (IOException failure) {
                throw new UncheckedIOException(failure);
            }
            // 营地原有的营火和吊锅底下那堆挨着，只留一堆。
            site.cleared().forEach(cell -> level.setBlockAndUpdate(origin.offset(cell), Blocks.AIR.defaultBlockState()));
            for (var cell : site.lights()) {
                check(level.getBlockState(origin.offset(cell)).isAir(), site.name() + " 补光的格子不空 " + cell);
                level.setBlockAndUpdate(origin.offset(cell), Blocks.LIGHT.defaultBlockState().setValue(LightBlock.LEVEL, 12));
            }
            site.planks().forEach(cell -> level.setBlockAndUpdate(origin.offset(cell),
                    Blocks.SPRUCE_PLANKS.defaultBlockState()));
            for (var put : site.props()) {
                var block = Props.block(put.id());
                var pos = origin.offset(put.x(), put.y(), put.z());
                var state = block.defaultBlockState().setValue(PropBlock.FACING, put.facing());
                for (var cell : block.cells(pos, state)) {
                    check(level.getBlockState(cell).canBeReplaced(), put.id() + " 撞上 " + level.getBlockState(cell));
                }
                level.setBlock(pos, state, Block.UPDATE_ALL);
                block.setPlacedBy(level, pos, state, null, ItemStack.EMPTY);
            }
        });
        for (var shot : site.shots()) {
            look(host, origin, shot);
            context.waitTicks(SETTLE);
            var path = FRAMES.resolve("site-" + site.name() + "-" + shot.name() + ".png");
            context.runOnClient(client -> ClientFrames.capture(client, path, WIDTH, HEIGHT));
        }
    }

    private static void look(TestServerContext host, BlockPos origin, Shot shot) {
        host.runOnServer(server -> {
            var player = server.getPlayerList().getPlayers().getFirst();
            var feet = Vec3.atLowerCornerOf(origin).add(shot.eye()).subtract(0, player.getEyeHeight(), 0);
            var to = shot.target().subtract(shot.eye());
            player.connection.teleport(feet.x, feet.y, feet.z, (float) Math.toDegrees(Math.atan2(-to.x, to.z)),
                    (float) -Math.toDegrees(Math.atan2(to.y, to.horizontalDistance())));
        });
    }

    private static void check(boolean condition, String failure) {
        if (!condition) {
            throw new AssertionError(failure);
        }
    }
}
