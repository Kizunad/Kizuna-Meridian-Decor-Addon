package dev.kizuna.meridian.decor.clienttest;

import static dev.kizuna.meridian.decor.clienttest.HouseholdScenes.look;
import static dev.kizuna.meridian.decor.clienttest.HouseholdScenes.mode;
import static dev.kizuna.meridian.decor.clienttest.HouseholdScenes.shoot;

import com.google.gson.JsonParser;
import com.mojang.blaze3d.systems.RenderSystem;
import dev.kizuna.meridian.decor.DecorMod;
import dev.kizuna.meridian.decor.prop.PropSpec;
import dev.kizuna.meridian.decor.prop.Props;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import org.lwjgl.opengl.GL;
import org.lwjgl.opengl.GL11;

/** 按表把整批摆件一排排摆出来拍（wave），顺手记下方块图集多大；块数最多的几件一屏放四尊量帧时间（weight）。镜头都在北边往南看。 */
public final class WaveScenes implements FabricClientGameTest {
    /** 要拍的表，-PdecorTables 点名，不写就全拍。 */
    private static final List<String> TABLES = List.of(System.getProperty("decor.tables", "").isEmpty()
            ? "sects_a,warprops,sectprops_b,sectprops_c,cloud_01,cloud_02,cloud_03,cloud_04,cloud_05,cloud_06,cloud_07,cloud_08".split(",")
            : System.getProperty("decor.tables").split(","));
    private static final List<String> HEAVY = List.of("samantabhadra_on_elephant", "vairocana_bronze", "incense_burner_giant");
    private static final int SETTLE = 40;
    private static final int FRAMES = 200;
    private static final int WARM_UP = 60;
    private static final int CLEAR = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE | Block.UPDATE_SUPPRESS_DROPS;
    /** 清场的范围，比最大的一屏宽。 */
    private static final BlockPos LOW = new BlockPos(-8, 0, -12);
    private static final BlockPos HIGH = new BlockPos(48, 14, 14);

    /** 一件朝北时占的范围，相对手放时点中的那一格。 */
    private record Item(PropSpec spec, Vec3i min, Vec3i max) {
        static Item of(PropSpec spec) {
            boolean hangs = spec.mount() == PropSpec.Mount.HANG;
            var head = spec.parts().getFirst();
            for (var part : spec.parts()) {
                if (hangs ? part.getY() > head.getY() : part.getY() < head.getY()) {
                    head = part;
                }
            }
            int[] low = {0, 0, 0};
            int[] high = {0, 0, 0};
            for (var part : spec.parts()) {
                var at = part.subtract(head);
                int[] cell = {at.getX(), at.getY(), at.getZ()};
                for (int i = 0; i < cell.length; i++) {
                    low[i] = Math.min(low[i], cell[i]);
                    high[i] = Math.max(high[i], cell[i]);
                }
            }
            return new Item(spec, new Vec3i(low[0], low[1], low[2]), new Vec3i(high[0], high[1], high[2]));
        }

        int width() {
            return max.getX() - min.getX() + 1;
        }

        int height() {
            return max.getY() - min.getY() + 1;
        }

        /** 小的和小的拍一屏，大的和大的拍一屏。 */
        int size() {
            int most = Math.max(width(), Math.max(height(), max.getZ() - min.getZ() + 1));
            return most == 1 ? 0 : most <= 3 ? 1 : 2;
        }
    }

    @Override
    public void runTest(ClientGameTestContext context) {
        boolean wave = !ClientFrames.skipped("wave");
        // 软件画的帧时间没有意义，点了名才量。
        boolean weight = List.of(System.getProperty("decor.scenes", "").split(",")).contains("weight");
        if (!wave && !weight) {
            return;
        }
        try (var world = context.worldBuilder().create()) {
            world.getConnection().waitForChunksRender();
            var host = world.getServer();
            for (var command : new String[] {"gamerule spawn_mobs false", "gamerule advance_time false",
                    "gamerule advance_weather false", "weather clear", "time set 3000"}) {
                host.runCommand(command);
            }
            var origin = host.computeOnServer(server -> server.overworld()
                    .getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, new BlockPos(8, 0, 8)));
            context.runOnClient(client -> client.gui.setScreen(null));
            context.runOnClient(ClientFrames::hideHud);
            Files.createDirectories(Path.of("..", "decor-frames"));
            Files.writeString(Path.of("..", "decor-frames", "atlas.txt"), context.computeOnClient(client -> {
                var atlas = client.getTextureManager().getTexture(TextureAtlas.LOCATION_BLOCKS).getTexture();
                return "方块图集 " + atlas.getWidth(0) + "×" + atlas.getHeight(0) + "，" + atlas.getMipLevels() + " 级\n";
            }));
            mode(host, GameType.SPECTATOR);
            if (wave) {
                host.runCommand(String.format("summon minecraft:mannequin %d %d %d {Rotation:[180f,0f],immovable:true,"
                        + "hide_description:true}", origin.getX() - 2, origin.getY(), origin.getZ()));
                var missing = new ArrayList<String>();
                for (var table : TABLES) {
                    table(context, host, origin, table, missing);
                }
                if (!missing.isEmpty()) {
                    throw new AssertionError("没放下：" + missing);
                }
            }
            if (weight) {
                weigh(context, host, origin);
            }
            Files.writeString(Path.of("..", "decor-wave-results.txt"), "success=true\n");
        } catch (IOException failure) {
            throw new UncheckedIOException(failure);
        }
    }

    private static void table(ClientGameTestContext context, TestServerContext host, BlockPos origin, String table,
            List<String> missing) throws IOException {
        var items = new ArrayList<Item>();
        var file = FabricLoader.getInstance().getModContainer(DecorMod.MOD_ID).orElseThrow()
                .findPath("data/" + DecorMod.MOD_ID + "/prop/" + table + ".json").orElseThrow();
        for (var id : JsonParser.parseString(Files.readString(file)).getAsJsonObject().keySet()) {
            items.add(Item.of(Props.block(id).spec()));
        }
        items.sort(Comparator.comparingInt(Item::size));
        var log = new StringBuilder();
        var shelf = new ArrayList<Item>();
        int width = 0;
        int shot = 0;
        for (int i = 0; i <= items.size(); i++) {
            var next = i < items.size() ? items.get(i) : null;
            if (!shelf.isEmpty() && (next == null || next.size() != shelf.getFirst().size()
                    || width + next.width() + 1 > (next.size() == 0 ? 10 : next.size() == 1 ? 14 : 22))) {
                var take = String.format("wave-%s-%02d", table, shot++);
                picture(context, host, origin, shelf, width, take, missing);
                log.append(take).append("（从左到右）");
                shelf.reversed().forEach(item -> log.append(' ').append(item.spec().id()));
                log.append('\n');
                shelf.clear();
                width = 0;
            }
            if (next != null) {
                shelf.add(next);
                width += next.width() + 1;
            }
        }
        Files.writeString(Path.of("..", "decor-frames", "wave-" + table + ".txt"), log.toString());
    }

    /** 镜头往南看，东边在画面左手：从西往东摆，最后一件在最左。最西边站一个人比大小。 */
    private static void picture(ClientGameTestContext context, TestServerContext host, BlockPos origin, List<Item> shelf,
            int width, String take, List<String> missing) {
        int height = shelf.stream().mapToInt(Item::height).max().orElseThrow();
        int near = shelf.stream().mapToInt(item -> item.min().getZ()).min().orElseThrow();
        host.runOnServer(server -> {
            var level = server.overworld();
            clear(level, origin);
            int x = 0;
            for (var item : shelf) {
                var at = origin.offset(x - item.min().getX(), 0, 0);
                if (item.spec().mount() == PropSpec.Mount.WALL) {
                    fill(level, at.offset(item.min().getX(), 0, item.max().getZ() + 1),
                            at.offset(item.max().getX(), height, item.max().getZ() + 1), Blocks.CALCITE);
                }
                if (item.spec().mount() == PropSpec.Mount.HANG) {
                    at = at.above(height - 1);
                    fill(level, at.offset(item.min().getX(), 1, item.min().getZ()),
                            at.offset(item.max().getX(), 1, item.max().getZ()), Blocks.SPRUCE_PLANKS);
                }
                if (item.spec().water()) {
                    for (var side : Direction.Plane.HORIZONTAL) {
                        fill(level, at.relative(side), at.relative(side), Blocks.STONE);
                    }
                    fill(level, at, at, Blocks.WATER);
                    at = at.above();
                }
                if (!Props.place(level, at, Identifier.fromNamespaceAndPath(DecorMod.MOD_ID, item.spec().id()), Direction.NORTH)) {
                    missing.add(item.spec().id());
                }
                x += item.width() + 1;
            }
        });
        double away = Math.max((width + 4) * 0.43, height * 0.85) + 1 - near;
        var base = Vec3.atLowerCornerOf(origin).add(width / 2.0 - 1.5, 0, 0);
        look(host, base.add(0, height * 0.35 + 0.4, -away), base.add(0, height * 0.42, 0));
        context.waitTicks(SETTLE);
        shoot(context, take, 0);
    }

    /** 空场、放四尊，两样交替量三回，写中位数。 */
    private static void weigh(ClientGameTestContext context, TestServerContext host, BlockPos origin) throws IOException {
        var report = new StringBuilder();
        for (var id : HEAVY) {
            var item = Item.of(Props.block(id).spec());
            int step = item.width() + 1;
            var base = Vec3.atLowerCornerOf(origin).add(step * 2, 0, 0);
            look(host, base.add(0, 2, -step * 2 - 4), base.add(0, item.height() * 0.4, 0));
            double[] empty = new double[3];
            double[] full = new double[3];
            for (int round = 0; round < empty.length; round++) {
                host.runOnServer(server -> clear(server.overworld(), origin));
                context.waitTicks(SETTLE);
                empty[round] = context.computeOnClient(WaveScenes::frameMillis);
                host.runOnServer(server -> {
                    for (int i = 0; i < 4; i++) {
                        Props.place(server.overworld(), origin.offset(step * i - item.min().getX(), 0, 0),
                                Identifier.fromNamespaceAndPath(DecorMod.MOD_ID, id), Direction.NORTH);
                    }
                });
                context.waitTicks(SETTLE);
                full[round] = context.computeOnClient(WaveScenes::frameMillis);
            }
            shoot(context, "weight-" + id, 0);
            Arrays.sort(empty);
            Arrays.sort(full);
            report.append(String.format(Locale.ROOT, "%s 空场 %.2f 毫秒，四尊 %.2f 毫秒，多 %.2f 毫秒%n",
                    id, empty[1], full[1], full[1] - empty[1]));
        }
        Files.writeString(Path.of("..", "decor-frames", "weight.txt"), report.toString());
    }

    /** 连画一串同样的帧，每帧等显卡画完，取中位数。 */
    private static double frameMillis(Minecraft client) {
        GL.getCapabilities();
        double[] took = new double[FRAMES];
        for (int i = -WARM_UP; i < FRAMES; i++) {
            long began = System.nanoTime();
            client.gameRenderer.update(DeltaTracker.ONE);
            client.gameRenderer.extract(DeltaTracker.ONE, true /* renderLevel */);
            client.gameRenderer.render(DeltaTracker.ONE, true /* renderLevel */);
            RenderSystem.getDevice().createCommandEncoder().submit();
            GL11.glFinish();
            if (i >= 0) {
                took[i] = (System.nanoTime() - began) / 1e6;
            }
        }
        Arrays.sort(took);
        return took[FRAMES / 2];
    }

    private static void clear(ServerLevel level, BlockPos origin) {
        for (var pos : BlockPos.betweenClosed(origin.offset(LOW), origin.offset(HIGH))) {
            if (!level.getBlockState(pos).isAir()) {
                level.setBlock(pos, Blocks.AIR.defaultBlockState(), CLEAR);
            }
        }
    }

    private static void fill(ServerLevel level, BlockPos from, BlockPos to, Block block) {
        for (var pos : BlockPos.betweenClosed(from, to)) {
            level.setBlock(pos, block.defaultBlockState(), Block.UPDATE_CLIENTS);
        }
    }
}
