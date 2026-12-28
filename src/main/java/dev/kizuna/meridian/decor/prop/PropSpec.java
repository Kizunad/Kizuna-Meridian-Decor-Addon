package dev.kizuna.meridian.decor.prop;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.kizuna.meridian.decor.DecorMod;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * 表里的一件摆件。parts 是各部件格相对原点格的偏移（朝北时），第 0 个是原点；outlines、collisions 按部件排，
 * 碰撞箱可以伸出自己那格最多一格，和模型一样。
 *
 * @param sound 右键敲响的声音，不能敲就是空串
 * @param icon  物品图标成不成样：手绘的，或整件的立体模型；不成的不进创造页
 * @param water 船这类浮在水上的：对着水面放，原点格落在水面那一格，表里可以不写
 * @param light 亮度，表里不写就是 0
 * @param replica 只能看的摆设版，能用的在别处（车船在 Vehicles 仓，农具、火把用原版的）；创造页里排最后，表里不写就不是
 * @param handheld 能拿在手里的小件：一碰就收，底下空了就掉；表里不写就不是
 * @param seat 能坐的：坐面离原点格底面中心多远，x 恒为 0，z 往靠背那边为正；表里写 [坐面高, 离正面多深] 两个像素数，不写就是 null，不能坐
 * @param trap 踩中会合拢夹脚的，表里不写就不是
 * @param walk 人能走过去的部件格的序号，寻路时不当墙；表里不写就是一格也没有
 * @param mount 靠什么撑着：摆在哪都行、背贴实心墙面、挂在方块底下；依托没了就掉，表里不写就是第一种
 */
public record PropSpec(String id, Material material, List<BlockPos> parts, List<VoxelShape> outlines,
        List<VoxelShape> collisions, boolean heads, String sound, float pitch, boolean icon,
        boolean water, int light, boolean replica, boolean handheld, Vec3 seat, boolean trap, Set<Integer> walk,
        Mount mount) {
    private static final String TABLES = "data/" + DecorMod.MOD_ID + "/prop";

    public enum Material { STONE, METAL, WOOD, CERAMIC, CLOTH }

    public enum Mount { GROUND, WALL, HANG }

    /** 读模组里 prop 目录下的每一张表，按文件名排，表内按写的先后。 */
    static List<PropSpec> load() {
        var root = FabricLoader.getInstance().getModContainer(DecorMod.MOD_ID).orElseThrow().findPath(TABLES)
                .orElseThrow(() -> new IllegalStateException("缺摆件表目录 " + TABLES));
        var specs = new ArrayList<PropSpec>();
        try (var files = Files.list(root)) {
            for (Path file : files.filter(path -> path.toString().endsWith(".json")).sorted().toList()) {
                try (var reader = Files.newBufferedReader(file)) {
                    for (var entry : JsonParser.parseReader(reader).getAsJsonObject().entrySet()) {
                        specs.add(parse(entry.getKey(), entry.getValue().getAsJsonObject()));
                    }
                }
            }
        } catch (IOException failure) {
            throw new UncheckedIOException(failure);
        }
        return List.copyOf(specs);
    }

    private static PropSpec parse(String id, JsonObject json) {
        var parts = new ArrayList<BlockPos>();
        for (var part : json.getAsJsonArray("parts")) {
            var at = part.getAsJsonArray();
            parts.add(new BlockPos(at.get(0).getAsInt(), at.get(1).getAsInt(), at.get(2).getAsInt()));
        }
        var outlines = shapes(json.getAsJsonArray("outline"));
        var collisions = shapes(json.getAsJsonArray("collision"));
        if (!parts.getFirst().equals(BlockPos.ZERO) || outlines.size() != parts.size()
                || collisions.size() != parts.size()) {
            throw new IllegalStateException("摆件 " + id + " 的部件和形状对不上");
        }
        return new PropSpec(id, Material.valueOf(json.get("material").getAsString()), List.copyOf(parts), outlines,
                collisions, json.get("heads").getAsBoolean(), json.get("sound").getAsString(),
                json.get("pitch").getAsFloat(), json.get("icon").getAsBoolean(),
                json.has("water") && json.get("water").getAsBoolean(),
                json.has("light") ? json.get("light").getAsInt() : 0,
                json.has("replica") && json.get("replica").getAsBoolean(),
                json.has("handheld") && json.get("handheld").getAsBoolean(),
                json.has("seat") ? seat(json.getAsJsonArray("seat")) : null,
                json.has("trap") && json.get("trap").getAsBoolean(),
                json.has("walk") ? indexes(json.getAsJsonArray("walk")) : Set.of(),
                json.has("mount") ? Mount.valueOf(json.get("mount").getAsString()) : Mount.GROUND);
    }

    private static Vec3 seat(JsonArray at) {
        return new Vec3(0, at.get(0).getAsDouble() / 16, at.get(1).getAsDouble() / 16 - 0.5);
    }

    private static Set<Integer> indexes(JsonArray parts) {
        return parts.asList().stream().map(JsonElement::getAsInt).collect(Collectors.toUnmodifiableSet());
    }

    private static List<VoxelShape> shapes(JsonArray perPart) {
        var shapes = new ArrayList<VoxelShape>();
        for (var boxes : perPart) {
            var shape = Shapes.empty();
            for (var box : boxes.getAsJsonArray()) {
                var at = box.getAsJsonArray();
                shape = Shapes.or(shape, Block.box(at.get(0).getAsDouble(), at.get(1).getAsDouble(),
                        at.get(2).getAsDouble(), at.get(3).getAsDouble(), at.get(4).getAsDouble(),
                        at.get(5).getAsDouble()));
            }
            shapes.add(shape);
        }
        return List.copyOf(shapes);
    }

    /** 玩家放的时候点中的那格放哪一块：最低的一块，免得往地里长；挂着的从最高的一块往下垂；浮在水上的点中的是水面上头那格，放原点上头那块。 */
    int footing() {
        if (water) {
            int above = parts.indexOf(BlockPos.ZERO.above());
            if (above < 0) {
                throw new IllegalStateException("浮在水上的摆件 " + id + " 缺原点上头那一格");
            }
            return above;
        }
        int foot = 0;
        for (int i = 1; i < parts.size(); i++) {
            int above = parts.get(i).getY() - parts.get(foot).getY();
            if (mount == Mount.HANG ? above > 0 : above < 0) {
                foot = i;
            }
        }
        return foot;
    }
}
