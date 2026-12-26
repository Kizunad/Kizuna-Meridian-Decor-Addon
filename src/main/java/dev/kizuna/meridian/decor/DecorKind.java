package dev.kizuna.meridian.decor;

import java.util.Locale;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** 全部方块：材质、怎么朝向、碰撞箱。碰撞箱照朝北的样子写，正面是北；其余朝向由方块转。 */
public enum DecorKind {
    TILE_ROOF_SLOPE(Material.TILE, Turn.FRONT, Roof.slope(4, 8, 12, 16)),
    TILE_ROOF_HIP(Material.TILE, Turn.CORNER, Roof.hip(4, 8, 12, 16)),
    TILE_ROOF_VALLEY(Material.TILE, Turn.CORNER, Roof.valley(4, 8, 12, 16)),
    TILE_ROOF_EAVE(Material.TILE, Turn.FRONT, Roof.slope(6, 8, 12, 16)),
    WALL_RIDGE(Material.TILE, Turn.FRONT, box(0, 0, 4, 16, 10, 12)),
    MAIN_RIDGE(Material.TILE, Turn.FRONT, Roof.ridge()),
    MAIN_RIDGE_EVEN(Material.TILE, Turn.FRONT, box(0, 0, 12, 16, 10, 16)),
    MAIN_RIDGE_END(Material.TILE, Turn.ALONG, Roof.ridge()),
    MAIN_RIDGE_HIP_END(Material.TILE, Turn.ALONG, Roof.ridge()),
    SLOPING_RIDGE(Material.TILE, Turn.SIDED, Roof.slope(4, 8, 12, 16)),
    UPTURNED_EAVE(Material.TILE, Turn.SIDED, Roof.slope(6, 8, 12, 16)),
    UPTURNED_CORNER(Material.TILE, Turn.CORNER, Roof.hip(6, 8, 12, 16)),
    RIDGE_BEAST(Material.TILE, Turn.FRONT, box(5, 0, 3, 11, 15, 13)),
    SLOPING_RIDGE_BEASTS(Material.TILE, Turn.SIDED, Roof.slope(4, 8, 12, 16)),
    RIDGE_DRAGON(Material.TILE, Turn.ALONG, box(0, 0, 4, 16, 16, 12)),
    RIDGE_DRAGON_EVEN(Material.TILE, Turn.ALONG, box(0, 0, 12, 16, 16, 16)),
    BRACKET_SET(Material.WOOD, Turn.FRONT, Shapes.or(box(4, 0, 4, 12, 6, 12), box(0, 6, 0, 16, 16, 16))),
    BRACKET_SET_CORNER(Material.WOOD, Turn.CORNER, Shapes.or(box(4, 0, 4, 12, 6, 12), box(0, 6, 0, 16, 16, 16))),
    ICE_CRACK_WINDOW(Material.WOOD, Turn.FRONT, box(0, 0, 6.6, 16, 16, 9.4)),
    STEPPED_LATTICE_WINDOW(Material.WOOD, Turn.FRONT, box(0, 0, 6.6, 16, 16, 9.4)),
    MULLION_WINDOW(Material.WOOD, Turn.FRONT, box(0, 0, 6.6, 16, 16, 9.4)),
    RAILING(Material.WOOD, Turn.FRONT, box(0, 0, 6.4, 16, 16, 9.6), box(0, 0, 6.4, 16, 24, 9.6)),
    RAILING_POST(Material.WOOD, Turn.POST, box(6, 0, 6, 10, 16, 10), box(6, 0, 6, 10, 24, 10)),
    LEANING_BENCH_RAIL(Material.WOOD, Turn.SEAT, Shapes.or(box(0, 0, 3, 16, 8.2, 12.6), box(0, 8.2, 0, 16, 16, 4)),
            Shapes.or(box(0, 0, 3, 16, 8.2, 12.6), box(0, 8.2, 0, 16, 24, 4))),
    EIGHT_IMMORTALS_TABLE(Material.WOOD, Turn.FRONT, box(0, 0, 0, 16, 15.2, 16)),
    LONG_BENCH(Material.WOOD, Turn.SEAT, box(0, 0, 4, 16, 8.8, 12)),
    SQUARE_STOOL(Material.WOOD, Turn.SEAT, box(3, 0, 3, 13, 8.8, 13)),
    ROUND_BACK_CHAIR(Material.WOOD, Turn.SEAT, Shapes.or(box(1.6, 0, 2.4, 14.4, 9, 13.6), box(1.6, 9, 11.5, 14.4, 16, 14))),
    OFFICIAL_HAT_CHAIR(Material.WOOD, Turn.SEAT, Shapes.or(box(1.6, 0, 2.4, 14.4, 9, 13.6), box(1.6, 9, 12, 14.4, 21, 15.6))),
    WINE_JAR(Material.CERAMIC, Turn.FRONT, box(2, 0, 2, 14, 14.6, 14)),
    WINE_JAR_SEALED(Material.CERAMIC, Turn.FRONT, box(2, 0, 2, 14, 14.8, 14)),
    WINE_JAR_STACK(Material.CERAMIC, Turn.FRONT, Shapes.or(box(0, 0, 5, 16, 9.6, 13.5), box(4, 9.6, 3, 12, 18, 11))),
    WEAPON_RACK(Material.WOOD, Turn.FRONT, box(0, 0, 5, 16, 21, 11)),
    WEAPON_RACK_FILLED(Material.WOOD, Turn.FRONT, box(0, 0, 5, 16, 21, 11)),
    WOODEN_DUMMY(Material.WOOD, Turn.FRONT, Shapes.or(box(4.5, 0, 3.5, 11.5, 28, 10.5), box(0, 0, 9.6, 16, 28, 12))),
    LATTICE_DOOR(Material.WOOD, Turn.DOOR, box(0, 0, 0, 16, 16, 3)),
    BAMBOO_BLIND(Material.WOOD, Turn.BLIND, box(0, 0, 6.8, 16, 16, 9.2)),
    STONE_RAILING(Material.STONE, Turn.FRONT, box(0, 0, 5.4, 16, 15, 10.6), box(0, 0, 5.4, 16, 24, 10.6)),
    STONE_RAILING_POST(Material.STONE, Turn.POST, box(5, 0, 5, 11, 16, 11), box(5, 0, 5, 11, 24, 11)),
    BEAM_BRACE(Material.WOOD, Turn.BRACE, Shapes.or(box(0, 2, 6, 5, 16, 10), box(0, 10, 6, 15.6, 16, 10))),
    PALISADE(Material.WOOD, Turn.FRONT, box(0, 0, 5, 16, 16, 12)),
    PALISADE_TOP(Material.WOOD, Turn.FRONT, box(0, 0, 5, 16, 15, 12), box(0, 0, 5, 16, 24, 12)),
    SMELTER_MOUTH(Material.STONE, Turn.FIRE, Shapes.or(box(0, 0, 7, 16, 16, 16), box(0, 0, 0, 3, 16, 7),
            box(13, 0, 0, 16, 16, 7), box(3, 11, 0, 13, 16, 7), box(3, 0, 0, 13, 2, 7))),
    HANGING_ROPE_RED(Material.CLOTH, Turn.HANG, box(6.4, 0, 6.4, 9.6, 16, 9.6), Shapes.empty()),
    HANGING_ROPE_PLAIN(Material.CLOTH, Turn.HANG, box(6.4, 0, 6.4, 9.6, 16, 9.6), Shapes.empty()),
    HANGING_SILK_RED(Material.CLOTH, Turn.HANG, box(2.6, 0, 6.8, 13.4, 16, 9.2), Shapes.empty()),
    HANGING_SILK_PLAIN(Material.CLOTH, Turn.HANG, box(2.6, 0, 6.8, 13.4, 16, 9.2), Shapes.empty()),
    PALACE_WALL(Material.STONE, Turn.FRONT, Shapes.block()),
    PALACE_WALL_FOOT(Material.STONE, Turn.FRONT, Shapes.block()),
    TERRACE_EDGE(Material.STONE, Turn.FRONT, Shapes.block()),
    TERRACE_CORNER(Material.STONE, Turn.CORNER, Shapes.block()),
    TERRACE_INNER_CORNER(Material.STONE, Turn.CORNER, Shapes.block()),
    TERRACE_SPOUT(Material.STONE, Turn.FRONT, Shapes.or(Shapes.block(), box(5, 8, -9, 11, 15, 0))),
    TERRACE_STEPS(Material.STONE, Turn.FRONT, Roof.slope(4, 8, 12, 16)),
    TERRACE_RAMP(Material.STONE, Turn.FRONT, Roof.slope(4, 8, 12, 16)),
    CLOTH_CURTAIN(Material.CLOTH, Turn.BLIND, box(0, 0, 6.8, 16, 16, 9.2), Shapes.empty()),
    PAPER_WINDOW(Material.WOOD, Turn.LAMP, box(0, 0, 6, 16, 16, 10)),
    CANDLE_STAND(Material.METAL, Turn.LAMP, Shapes.or(box(4, 0, 4, 12, 1.4, 12), box(6.7, 1.4, 6.7, 9.3, 17, 9.3),
            box(0.6, 17, 6.2, 15.4, 24, 9.8))),
    OIL_LAMP(Material.CERAMIC, Turn.LAMP, box(4.5, 0, 4.5, 11.5, 7.6, 11.5)),
    STONE_LAMP(Material.STONE, Turn.LAMP, Shapes.or(box(3, 0, 3, 13, 3.4, 13), box(5.8, 3.4, 5.8, 10.2, 10, 10.2),
            box(2.6, 10, 2.6, 13.4, 19.8, 13.4))),
    SHOP_COUNTER_CORNER(Material.WOOD, Turn.CORNER, Shapes.block()),
    /** 朝向是床头那边，敞着的长边在它左手；床架高两格，上面那格要空着。 */
    CANOPY_BED(Material.WOOD, Turn.BED, box(0, 0, 0, 16, 9.9, 16)),
    PLUM_STAKE(Material.WOOD, Turn.STAKE, box(4.8, 0, 4.8, 11.2, 16, 11.2)),
    SHARP_STAKES(Material.WOOD, Turn.SPIKE, box(1.5, 0, 1.5, 14.5, 11, 14.5)),
    FALSE_TURF(Material.TURF, Turn.TURF, box(0, 12.6, 0, 16, 16, 16)),
    GLAZED_TILE_ROOF_SLOPE(TILE_ROOF_SLOPE),
    GLAZED_TILE_ROOF_HIP(TILE_ROOF_HIP),
    GLAZED_TILE_ROOF_VALLEY(TILE_ROOF_VALLEY),
    GLAZED_TILE_ROOF_EAVE(TILE_ROOF_EAVE),
    GLAZED_WALL_RIDGE(WALL_RIDGE),
    GLAZED_MAIN_RIDGE(MAIN_RIDGE),
    GLAZED_MAIN_RIDGE_EVEN(MAIN_RIDGE_EVEN),
    GLAZED_MAIN_RIDGE_END(MAIN_RIDGE_END),
    GLAZED_MAIN_RIDGE_HIP_END(MAIN_RIDGE_HIP_END),
    GLAZED_SLOPING_RIDGE(SLOPING_RIDGE),
    GLAZED_UPTURNED_EAVE(UPTURNED_EAVE),
    GLAZED_UPTURNED_CORNER(UPTURNED_CORNER),
    GLAZED_RIDGE_BEAST(RIDGE_BEAST),
    GLAZED_SLOPING_RIDGE_BEASTS(SLOPING_RIDGE_BEASTS),
    GLAZED_RIDGE_DRAGON(RIDGE_DRAGON),
    GLAZED_RIDGE_DRAGON_EVEN(RIDGE_DRAGON_EVEN);

    enum Material { TILE, GLAZED_TILE, WOOD, CERAMIC, STONE, CLOTH, METAL, TURF }

    /**
     * 怎么定朝向：正面朝放的人；角朝放的人；顺着放的人看过去；带左右；四面自接；能坐；贴着柱子；门；能卷的帘；炉口；往下挂；
     * 能点的灯；床；桩；扎人的桩；一踩就塌的草皮。
     */
    enum Turn { FRONT, CORNER, ALONG, SIDED, POST, SEAT, BRACE, DOOR, BLIND, FIRE, HANG, LAMP, BED, STAKE, SPIKE, TURF }

    /** 黄琉璃件指向同形的灰瓦件，别的就是自己。 */
    final DecorKind base;
    final Material material;
    final Turn turn;
    final VoxelShape outline;
    final VoxelShape collision;

    DecorKind(Material material, Turn turn, VoxelShape shape) {
        this(material, turn, shape, shape);
    }

    /** 黄琉璃：形状和放法都照灰瓦那件。 */
    DecorKind(DecorKind grey) {
        this.base = grey;
        this.material = Material.GLAZED_TILE;
        this.turn = grey.turn;
        this.outline = grey.outline;
        this.collision = grey.collision;
    }

    DecorKind(Material material, Turn turn, VoxelShape outline, VoxelShape collision) {
        this.base = this;
        this.material = material;
        this.turn = turn;
        this.outline = outline;
        this.collision = collision;
    }

    public String path() {
        return name().toLowerCase(Locale.ROOT);
    }

    /** 屋面：底下整面封住，挡雨雪也挡天光；上面分级，走上去不用跳。 */
    boolean roof() {
        return switch (base) {
            case TILE_ROOF_SLOPE, TILE_ROOF_HIP, TILE_ROOF_VALLEY, TILE_ROOF_EAVE, MAIN_RIDGE, MAIN_RIDGE_END,
                    MAIN_RIDGE_HIP_END, SLOPING_RIDGE, UPTURNED_EAVE, UPTURNED_CORNER, SLOPING_RIDGE_BEASTS -> true;
            default -> false;
        };
    }

    /** 横着连成一条的脊，端头挨着它收口。 */
    boolean ridge() {
        return base == MAIN_RIDGE || base == MAIN_RIDGE_EVEN || base == WALL_RIDGE;
    }

    /** 六面都满的整块，照常遮挡相邻的面。 */
    boolean solid() {
        return this == PALACE_WALL || this == PALACE_WALL_FOOT;
    }

    private static VoxelShape box(double x0, double y0, double z0, double x1, double y1, double z1) {
        return Block.box(x0, y0, z0, x1, y1, z1);
    }

    /** 斜面按四像素一级分台阶，参数是由低到高四级的高度。 */
    private static final class Roof {
        private static VoxelShape slope(int... heights) {
            var shape = Shapes.empty();
            for (int i = 0; i < heights.length; i++) {
                shape = Shapes.or(shape, box(0, 0, 4 * i, 16, heights[i], 16));
            }
            return shape;
        }

        /** 低角在西北。 */
        private static VoxelShape hip(int... heights) {
            var shape = Shapes.empty();
            for (int i = 0; i < heights.length; i++) {
                shape = Shapes.or(shape, box(4 * i, 0, 4 * i, 16, heights[i], 16));
            }
            // 最矮那一级要铺满整格，角上才不漏。
            return Shapes.or(shape, box(0, 0, 0, 16, heights[0], 16));
        }

        private static VoxelShape valley(int... heights) {
            var shape = Shapes.empty();
            for (int i = 0; i < heights.length; i++) {
                shape = Shapes.or(shape, box(4 * i, 0, 0, 16, heights[i], 16), box(0, 0, 4 * i, 16, heights[i], 16));
            }
            return shape;
        }

        private static VoxelShape ridge() {
            return Shapes.or(box(0, 0, 0, 16, 4, 16), box(0, 4, 4, 16, 8, 12), box(0, 8, 5, 16, 16, 11));
        }
    }
}
