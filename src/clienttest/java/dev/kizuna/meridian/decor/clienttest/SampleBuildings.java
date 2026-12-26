package dev.kizuna.meridian.decor.clienttest;

import static dev.kizuna.meridian.decor.DecorKind.*;

import dev.kizuna.meridian.decor.DecorBlock;
import dev.kizuna.meridian.decor.DecorKind;
import dev.kizuna.meridian.decor.DecorMod;
import dev.kizuna.meridian.decor.EvenRidgeDragonBlock;
import dev.kizuna.meridian.decor.HangingBlock;
import dev.kizuna.meridian.decor.LampBlock;
import dev.kizuna.meridian.decor.RailingPostBlock;
import dev.kizuna.meridian.decor.SidedDecorBlock;
import dev.kizuna.meridian.decor.SidedDecorBlock.Side;
import dev.kizuna.meridian.decor.prop.Props;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.DoorHingeSide;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

/**
 * 实拍用的几座：四坡亭、敞厅（单数进深）、小门屋（双数进深）、黄瓦小殿、铺面和寨墙、
 * 白石台基和红宫墙、三间房、场院、猎坑。原点是西北角的地面上一格，正面朝北。
 */
final class SampleBuildings {
    private static final Block PLASTER = Blocks.DYED_TERRACOTTA.white();
    private static final Direction N = Direction.NORTH;
    private static final Direction E = Direction.EAST;
    private static final Direction S = Direction.SOUTH;
    private static final Direction W = Direction.WEST;

    private final ServerLevel level;
    private final BlockPos origin;
    /** 开着的时候，铺的瓦都换成黄琉璃的同一件。 */
    private boolean glazed;

    SampleBuildings(ServerLevel level, BlockPos origin) {
        this.level = level;
        this.origin = origin;
    }

    void pavilion() {
        int x1 = 8;
        int z1 = 6;
        fill(Blocks.STONE_BRICKS, 0, -1, 0, x1, -1, z1);
        for (int x : new int[] {1, 4, 7}) {
            fill(Blocks.STRIPPED_MANGROVE_LOG, x, 0, 1, x, 2, 1);
            fill(Blocks.STRIPPED_MANGROVE_LOG, x, 0, 5, x, 2, 5);
        }
        for (int x = 2; x < 7; x++) {
            put(BRACKET_SET, x, 3, 1, N);
            put(BRACKET_SET, x, 3, 5, S);
        }
        for (int z = 2; z < 5; z++) {
            put(BRACKET_SET, 1, 3, z, W);
            put(BRACKET_SET, 7, 3, z, E);
        }
        corners(BRACKET_SET_CORNER, 1, 3, 1, 7, 5);
        for (int ring = 0; ring < 3; ring++) {
            int y = 4 + ring;
            corners(ring == 0 ? UPTURNED_CORNER : TILE_ROOF_HIP, ring, y, ring, x1 - ring, z1 - ring);
            var slope = ring == 0 ? TILE_ROOF_EAVE : TILE_ROOF_SLOPE;
            for (int x = ring + 1; x < x1 - ring; x++) {
                put(slope, x, y, ring, N);
                put(slope, x, y, z1 - ring, S);
            }
            for (int z = ring + 1; z < z1 - ring; z++) {
                put(slope, ring, y, z, W);
                put(slope, x1 - ring, y, z, E);
            }
        }
        put(MAIN_RIDGE_HIP_END, 3, 7, 3, N);
        put(MAIN_RIDGE, 4, 7, 3, N);
        put(MAIN_RIDGE_HIP_END, 5, 7, 3, S);
        put(RIDGE_DRAGON, 3, 8, 3, N);
        put(RIDGE_DRAGON, 5, 8, 3, S);
        for (int x : new int[] {2, 3, 5, 6}) {
            put(RAILING, x, 0, 1, N);
            put(LEANING_BENCH_RAIL, x, 0, 5, S);
        }
        for (int z = 2; z < 5; z++) {
            put(LEANING_BENCH_RAIL, 7, 0, z, E);
        }
        put(EIGHT_IMMORTALS_TABLE, 4, 0, 3, N);
        put(SQUARE_STOOL, 3, 0, 3, N);
        put(SQUARE_STOOL, 5, 0, 3, N);
    }

    /** 敞厅：前面开着，后墙三种花窗，家什都在里面。 */
    void hall() {
        fill(Blocks.SPRUCE_PLANKS, 0, -1, 0, 9, -1, 6);
        fill(PLASTER, 0, 0, 0, 0, 3, 6);
        fill(PLASTER, 9, 0, 0, 9, 3, 6);
        fill(PLASTER, 0, 0, 6, 9, 3, 6);
        for (int x : new int[] {0, 3, 6, 9}) {
            fill(Blocks.STRIPPED_MANGROVE_LOG, x, 0, 6, x, 3, 6);
            fill(Blocks.STRIPPED_MANGROVE_LOG, x, 0, 0, x, 3, 0);
        }
        for (int x = 0; x <= 9; x++) {
            put(BRACKET_SET, x, 3, 0, N);
        }
        var windows = new DecorKind[] {ICE_CRACK_WINDOW, STEPPED_LATTICE_WINDOW, MULLION_WINDOW};
        for (int bay = 0; bay < windows.length; bay++) {
            for (int y = 1; y <= 2; y++) {
                put(windows[bay], 3 * bay + 1, y, 6, S);
                put(windows[bay], 3 * bay + 2, y, 6, S);
            }
        }
        for (int step = 0; step < 3; step++) {
            fill(PLASTER, 0, 4 + step, step, 0, 4 + step, 6 - step);
            fill(PLASTER, 9, 4 + step, step, 9, 4 + step, 6 - step);
        }
        gable(-1, 10, 4, -1, 7);
        for (int x = 0; x < 9; x += 8) {
            put(MAIN_RIDGE_END, x == 0 ? -1 : 10, 8, 3, x == 0 ? N : S);
            put(RIDGE_DRAGON, x == 0 ? -1 : 10, 9, 3, x == 0 ? N : S);
        }
        for (int x = 0; x <= 9; x++) {
            put(MAIN_RIDGE, x, 8, 3, N);
        }
        put(EIGHT_IMMORTALS_TABLE, 3, 0, 3, N);
        put(LONG_BENCH, 3, 0, 2, N);
        put(LONG_BENCH, 3, 0, 4, N);
        put(OFFICIAL_HAT_CHAIR, 4, 0, 3, W);
        put(ROUND_BACK_CHAIR, 2, 0, 3, E);
        put(ROUND_BACK_CHAIR, 5, 0, 5, N);
        put(OFFICIAL_HAT_CHAIR, 4, 0, 5, N);
        put(SQUARE_STOOL, 1, 0, 1, N);
        put(WINE_JAR, 7, 0, 5, N);
        put(WINE_JAR_SEALED, 8, 0, 5, N);
        put(WINE_JAR_STACK, 8, 0, 4, W);
        put(WEAPON_RACK_FILLED, 1, 0, 5, N);
        put(WEAPON_RACK, 2, 0, 5, N);
        put(WOODEN_DUMMY, 7, 0, 2, W);
        for (int x : new int[] {1, 2, 7, 8}) {
            put(RAILING, x, 0, 0, N);
        }
        fill(Blocks.LANTERN, 2, 3, 3, 2, 3, 3);
        fill(Blocks.LANTERN, 7, 3, 3, 7, 3, 3);
        fill(Blocks.STRIPPED_MANGROVE_LOG, 2, 4, 3, 2, 4, 3);
        fill(Blocks.STRIPPED_MANGROVE_LOG, 7, 4, 3, 7, 4, 3);
    }

    /** 小门屋：四格进深，脊骑在两格当中；旁边带一段压脊的墙和转角的栏杆。 */
    void gate() {
        for (int x : new int[] {1, 5}) {
            fill(PLASTER, x, 0, 1, x, 3, 2);
            fill(PLASTER, x, 4, 1, x, 4, 2);
        }
        gable(0, 6, 3, 0, 3);
        for (int x = 1; x <= 5; x++) {
            put(MAIN_RIDGE_EVEN, x, 5, 1, N);
        }
        put(RIDGE_DRAGON_EVEN, 0, 5, 1, N);
        set(6, 5, 1, at(RIDGE_DRAGON_EVEN, S).setValue(EvenRidgeDragonBlock.SIDE, Side.LEFT));
        fill(PLASTER, 6, 0, 1, 9, 1, 1);
        for (int x = 6; x <= 9; x++) {
            put(WALL_RIDGE, x, 2, 1, N);
        }
        put(RIDGE_BEAST, 9, 3, 1, N);
        put(RAILING, -2, 0, 1, N);
        put(RAILING, -3, 0, 1, N);
        put(RAILING, -4, 0, 2, W);
        set(-4, 0, 1, DecorMod.block(RAILING_POST).defaultBlockState()
                .setValue(RailingPostBlock.arm(E), true).setValue(RailingPostBlock.arm(S), true));
        set(-1, 0, 1, DecorMod.block(RAILING_POST).defaultBlockState().setValue(RailingPostBlock.arm(W), true));
        // 天沟：两段坡在墙角折过来。
        put(TILE_ROOF_VALLEY, -3, 0, 6, S);
        put(TILE_ROOF_SLOPE, -4, 0, 6, S);
        put(TILE_ROOF_SLOPE, -3, 0, 5, E);
    }

    /** 两面坡，檐口在 z0 和 z1，不含正脊。 */
    private void gable(int x0, int x1, int y, int z0, int z1) {
        for (int row = 0; z0 + row < z1 - row; row++) {
            for (int x = x0; x <= x1; x++) {
                boolean end = x == x0 || x == x1;
                var kind = end
                        ? row == 0 ? UPTURNED_EAVE : row == 1 ? SLOPING_RIDGE_BEASTS : SLOPING_RIDGE
                        : row == 0 ? TILE_ROOF_EAVE : TILE_ROOF_SLOPE;
                var front = at(kind, N);
                var back = at(kind, S);
                if (end) {
                    front = front.setValue(SidedDecorBlock.SIDE, x == x0 ? Side.RIGHT : Side.LEFT);
                    back = back.setValue(SidedDecorBlock.SIDE, x == x0 ? Side.LEFT : Side.RIGHT);
                }
                set(x, y + row, z0 + row, front);
                set(x, y + row, z1 - row, back);
            }
        }
    }

    /** 黄瓦小殿：两面坡，前檐隔扇门挂竹帘，阶前白石栏杆，西边院墙开月洞门。 */
    void palace() {
        fill(Blocks.SMOOTH_QUARTZ, -7, -1, -3, 9, -1, 6);
        fill(PLASTER, 0, 0, 0, 0, 3, 6);
        fill(PLASTER, 8, 0, 0, 8, 3, 6);
        fill(PLASTER, 0, 0, 6, 8, 3, 6);
        for (int x : new int[] {0, 2, 6, 8}) {
            fill(Blocks.STRIPPED_MANGROVE_LOG, x, 0, 0, x, 3, 0);
        }
        for (int x = 0; x <= 8; x++) {
            put(BRACKET_SET, x, 3, 0, N);
        }
        for (int x = 3; x <= 5; x++) {
            door(x, 0, 0, x == 5 ? DoorHingeSide.RIGHT : DoorHingeSide.LEFT);
            put(BAMBOO_BLIND, x, 2, 0, N);
        }
        for (int x : new int[] {1, 7}) {
            fill(PLASTER, x, 0, 0, x, 0, 0);
            put(STEPPED_LATTICE_WINDOW, x, 1, 0, N);
            put(STEPPED_LATTICE_WINDOW, x, 2, 0, N);
        }
        put(BEAM_BRACE, 3, 2, -1, N);
        put(BEAM_BRACE, 5, 2, -1, S);
        for (int x : new int[] {2, 6}) {
            fill(Blocks.STRIPPED_MANGROVE_LOG, x, 0, -1, x, 3, -1);
            prop("drum_door_stone", x, 0, -2, N);
        }
        for (int step = 0; step < 3; step++) {
            fill(PLASTER, 0, 4 + step, step, 0, 4 + step, 6 - step);
            fill(PLASTER, 8, 4 + step, step, 8, 4 + step, 6 - step);
        }
        glazed = true;
        gable(-1, 9, 4, -1, 7);
        for (int x = 0; x <= 8; x++) {
            put(MAIN_RIDGE, x, 8, 3, N);
        }
        put(MAIN_RIDGE_END, -1, 8, 3, N);
        put(MAIN_RIDGE_END, 9, 8, 3, S);
        put(RIDGE_DRAGON, -1, 9, 3, N);
        put(RIDGE_DRAGON, 9, 9, 3, S);
        glazed = false;
        // 门前两列白石栏杆，中间留路。
        for (int x : new int[] {0, 1, 7, 8}) {
            put(STONE_RAILING, x, 0, -3, N);
        }
        for (int x : new int[] {-1, 2, 6, 9}) {
            post(STONE_RAILING_POST, x, 0, -3, x == -1 || x == 6 ? new Direction[] {E} : new Direction[] {W});
        }
        // 院墙和月洞门，墙头压黄脊。
        fill(PLASTER, -7, 0, 0, -1, 2, 0);
        fill(Blocks.AIR, -5, 0, 0, -3, 2, 0);
        prop("moon_gate", -4, 0, 0, N);
        glazed = true;
        for (int x = -7; x <= -2; x++) {
            put(WALL_RIDGE, x, 3, 0, N);
        }
        put(RIDGE_BEAST, -7, 4, 0, N);
        glazed = false;
        // 殿里。
        prop("folding_screen", 3, 0, 4, N);
        prop("folding_screen", 4, 0, 4, N);
        prop("folding_screen", 5, 0, 4, N);
        prop("scroll_shelf", 1, 0, 5, N);
        prop("curio_shelf", 7, 0, 5, N);
        prop("long_table", 1, 0, 2, E);
        for (int x : new int[] {2, 6}) {
            fill(Blocks.STRIPPED_MANGROVE_LOG, x, 4, 3, x, 4, 3);
            for (int y = 3; y >= 1; y--) {
                set(x, y, 3, at(HANGING_SILK_RED, N).setValue(HangingBlock.END, y == 1));
            }
        }
    }

    /** 铺面：柜台、药柜、货包、炉子和风箱，外头一段寨墙，横梁上挂两条绳。 */
    void yard() {
        fill(Blocks.SPRUCE_PLANKS, 0, -1, 0, 10, -1, 5);
        for (int x = 0; x <= 10; x++) {
            put(PALISADE, x, 0, 6, N);
            put(PALISADE, x, 1, 6, N);
            put(PALISADE_TOP, x, 2, 6, N);
        }
        for (int x = 0; x < 3; x++) {
            prop("shop_counter", x, 0, 1, N);
            prop("medicine_cabinet", x, 0, 4, N);
            prop("medicine_cabinet", x, 1, 4, N);
        }
        prop("hemp_sack", 4, 0, 1, N);
        prop("hemp_sack_stack", 5, 0, 3, N);
        prop("salt_sack", 4, 0, 3, N);
        prop("salt_sack_stack", 6, 0, 1, W);
        put(SMELTER_MOUTH, 10, 0, 3, N);
        fill(Blocks.BRICKS, 10, 1, 3, 10, 2, 3);
        prop("box_bellows", 8, 0, 3, N);
        fill(Blocks.STRIPPED_SPRUCE_LOG, 7, 0, 5, 7, 4, 5);
        fill(Blocks.STRIPPED_SPRUCE_LOG, 7, 4, 1, 7, 4, 4);
        for (int y = 3; y >= 1; y--) {
            set(7, y, 1, at(HANGING_ROPE_PLAIN, N).setValue(HangingBlock.END, y == 1));
            set(7, y, 3, at(HANGING_ROPE_RED, N).setValue(HangingBlock.END, y == 1));
        }
    }

    /** 白石台基托着一段红宫墙：四角、螭首、台阶夹御路、阴角，墙头压黄脊。 */
    void terrace() {
        fill(Blocks.SMOOTH_QUARTZ, 1, 0, 1, 11, 0, 5);
        corners(TERRACE_CORNER, 0, 0, 0, 12, 6);
        for (int x = 1; x <= 11; x++) {
            put(x == 2 || x == 10 ? TERRACE_SPOUT : TERRACE_EDGE, x, 0, 0, N);
            put(TERRACE_EDGE, x, 0, 6, S);
        }
        for (int z = 1; z <= 5; z++) {
            put(TERRACE_EDGE, 0, 0, z, W);
            put(TERRACE_EDGE, 12, 0, z, E);
        }
        for (int x = 5; x <= 7; x++) {
            put(x == 6 ? TERRACE_RAMP : TERRACE_STEPS, x, 0, -1, N);
        }
        // 东头往北伸一截月台，拐角处用阴角。
        fill(Blocks.SMOOTH_QUARTZ, 13, 0, -1, 14, 0, 5);
        put(TERRACE_INNER_CORNER, 12, 0, 0, N);
        put(TERRACE_EDGE, 12, 0, -1, W);
        put(TERRACE_CORNER, 12, 0, -2, N);
        put(TERRACE_EDGE, 13, 0, -2, N);
        put(TERRACE_CORNER, 14, 0, -2, E);
        for (int x = 1; x <= 11; x++) {
            put(PALACE_WALL_FOOT, x, 1, 5, N);
            put(PALACE_WALL, x, 2, 5, N);
            put(PALACE_WALL, x, 3, 5, N);
        }
        fill(Blocks.DARK_OAK_PLANKS, 5, 1, 5, 7, 3, 5);
        prop("door_knocker", 5, 2, 4, N);
        prop("door_knocker", 7, 2, 4, N);
        glazed = true;
        for (int x = 1; x <= 11; x++) {
            put(WALL_RIDGE, x, 4, 5, N);
        }
        glazed = false;
        put(STONE_LAMP, 2, 1, 3, N);
        put(STONE_LAMP, 10, 1, 3, N);
    }

    /** 三间房，前面敞着：卧房、书斋、当铺。 */
    void rooms() {
        fill(Blocks.SPRUCE_PLANKS, 0, -1, 0, 15, -1, 5);
        fill(PLASTER, 0, 0, 5, 15, 3, 5);
        for (int x : new int[] {0, 5, 10, 15}) {
            fill(PLASTER, x, 0, 0, x, 3, 5);
        }
        fill(Blocks.SPRUCE_PLANKS, 0, 4, 0, 15, 4, 5);
        var bed = DecorMod.block(CANOPY_BED).defaultBlockState().setValue(DecorBlock.FACING, E);
        set(1, 0, 4, bed);
        set(2, 0, 4, bed.setValue(BedBlock.PART, BedPart.HEAD));
        prop("dressing_table", 4, 0, 4, N);
        prop("robe_rack", 4, 0, 2, W);
        lit(CANDLE_STAND, 1, 0, 2);
        put(CLOTH_CURTAIN, 1, 3, 0, N);
        put(CLOTH_CURTAIN, 2, 3, 0, N);
        put(CLOTH_CURTAIN, 3, 3, 0, N);
        prop("luohan_bed", 6, 0, 4, N);
        prop("hanging_scroll_landscape", 6, 1, 4, N);
        prop("hanging_scroll_blossom", 7, 1, 4, N);
        prop("hanging_scroll_blank", 8, 1, 4, N);
        put(EIGHT_IMMORTALS_TABLE, 8, 0, 2, N);
        prop("writing_set", 8, 1, 2, N);
        put(EIGHT_IMMORTALS_TABLE, 7, 0, 2, N);
        prop("tea_set", 7, 1, 2, N);
        put(EIGHT_IMMORTALS_TABLE, 9, 0, 2, N);
        lit(OIL_LAMP, 9, 1, 2);
        prop("rush_cushion", 7, 0, 1, S);
        for (int y = 1; y <= 2; y++) {
            for (int x = 12; x <= 13; x++) {
                lit(PAPER_WINDOW, x, y, 5);
            }
        }
        for (int x = 11; x <= 14; x++) {
            prop("pawn_counter", x, 0, 3, N);
        }
        put(SHOP_COUNTER_CORNER, 11, 0, 1, N);
        prop("shop_counter", 12, 0, 1, N);
        prop("wine_set", 12, 1, 1, N);
    }

    /** 场院：正堂座屏供桌在后，练武的在左，灶间和晒场在右。 */
    void court() {
        fill(Blocks.COARSE_DIRT, 0, -1, 0, 17, -1, 8);
        prop("seat_screen", 7, 0, 8, N);
        prop("offering_table", 7, 0, 6, N);
        prop("merit_box", 9, 0, 6, N);
        prop("rush_cushion", 7, 0, 4, S);
        for (int[] at : new int[][] {{0, 5, 2}, {1, 7, 1}, {2, 5, 2}, {3, 7, 1}, {4, 5, 2}}) {
            for (int y = 0; y < at[2]; y++) {
                set(at[0], y, at[1], at(PLUM_STAKE, N).setValue(HangingBlock.END, y == at[2] - 1));
            }
        }
        prop("stone_barbell", 1, 0, 3, N);
        fill(Blocks.STRIPPED_SPRUCE_LOG, 5, 0, 2, 5, 3, 2);
        fill(Blocks.STRIPPED_SPRUCE_LOG, 3, 3, 2, 4, 3, 2);
        prop("sand_bag", 3, 1, 2, N);
        prop("water_vat", 10, 0, 3, N);
        prop("rice_jar", 11, 0, 3, N);
        prop("grain_bin", 12, 0, 3, N);
        prop("woven_basket", 11, 0, 1, N);
        put(EIGHT_IMMORTALS_TABLE, 9, 0, 1, N);
        prop("cutting_board", 9, 1, 1, N);
        prop("steamer_stack", 8, 0, 1, N);
        prop("millstone", 14, 0, 1, N);
        prop("winnowing_tray", 16, 0, 1, N);
        prop("drying_pole", 13, 0, 7, N);
        prop("feed_trough", 11, 0, 6, N);
        prop("hay_stack", 16, 0, 6, N);
        prop("firewood_pile", 16, 0, 3, N);
    }

    /** 猎坑：六格草皮盖着的深坑，坑底是尖桩。地面在 y=-1，坑往下挖。 */
    void pit() {
        fill(Blocks.DIRT, 1, -6, -5, 5, -2, 5);
        fill(Blocks.GRASS_BLOCK, 1, -1, -5, 5, -1, 5);
        fill(Blocks.GLASS, 5, -5, 2, 5, -1, 3);
        fill(Blocks.AIR, 2, -5, 2, 4, -1, 3);
        for (int x = 2; x <= 4; x++) {
            for (int z = 2; z <= 3; z++) {
                put(FALSE_TURF, x, -1, z, N);
                put(SHARP_STAKES, x, -5, z, N);
            }
        }
    }

    private void lit(DecorKind kind, int x, int y, int z) {
        set(x, y, z, at(kind, N).setValue(LampBlock.LIT, true));
    }

    private void door(int x, int y, int z, DoorHingeSide hinge) {
        // 门的朝向是推门人看的方向：从北边推，往南看。
        var lower = DecorMod.block(LATTICE_DOOR).defaultBlockState().setValue(DoorBlock.FACING, S)
                .setValue(DoorBlock.HINGE, hinge);
        set(x, y, z, lower);
        set(x, y + 1, z, lower.setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER));
    }

    private void post(DecorKind kind, int x, int y, int z, Direction... arms) {
        var state = DecorMod.block(kind).defaultBlockState();
        for (var arm : arms) {
            state = state.setValue(RailingPostBlock.arm(arm), true);
        }
        set(x, y, z, state);
    }

    private void prop(String id, int x, int y, int z, Direction facing) {
        var block = Props.block(id);
        var state = block.defaultBlockState().setValue(DecorBlock.FACING, facing);
        set(x, y, z, state);
        block.setPlacedBy(level, origin.offset(x, y, z), state, null, ItemStack.EMPTY);
    }

    private void corners(DecorKind kind, int x0, int y, int z0, int x1, int z1) {
        put(kind, x0, y, z0, N);
        put(kind, x1, y, z0, E);
        put(kind, x1, y, z1, S);
        put(kind, x0, y, z1, W);
    }

    private void fill(Block block, int x0, int y0, int z0, int x1, int y1, int z1) {
        for (var pos : BlockPos.betweenClosed(x0, y0, z0, x1, y1, z1)) {
            set(pos.getX(), pos.getY(), pos.getZ(), block.defaultBlockState());
        }
    }

    private void put(DecorKind kind, int x, int y, int z, Direction facing) {
        set(x, y, z, at(kind, facing));
    }

    private BlockState at(DecorKind kind, Direction facing) {
        return DecorMod.block(glazed ? DecorKind.valueOf("GLAZED_" + kind.name()) : kind).defaultBlockState().setValue(DecorBlock.FACING, facing);
    }

    private void set(int x, int y, int z, BlockState state) {
        level.setBlock(origin.offset(x, y, z), state, Block.UPDATE_ALL);
    }
}
