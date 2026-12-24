package dev.kizuna.meridian.decor.clienttest;

import static dev.kizuna.meridian.decor.DecorKind.*;

import dev.kizuna.meridian.decor.DecorBlock;
import dev.kizuna.meridian.decor.DecorKind;
import dev.kizuna.meridian.decor.DecorMod;
import dev.kizuna.meridian.decor.EvenRidgeDragonBlock;
import dev.kizuna.meridian.decor.RailingPostBlock;
import dev.kizuna.meridian.decor.SidedDecorBlock;
import dev.kizuna.meridian.decor.SidedDecorBlock.Side;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** 实拍用的三座：四坡亭、敞厅（单数进深）、小门屋（双数进深）。原点是西北角的地面上一格，正面朝北。 */
record SampleBuildings(ServerLevel level, BlockPos origin) {
    private static final Block PLASTER = Blocks.DYED_TERRACOTTA.white();
    private static final Direction N = Direction.NORTH;
    private static final Direction E = Direction.EAST;
    private static final Direction S = Direction.SOUTH;
    private static final Direction W = Direction.WEST;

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

    private static BlockState at(DecorKind kind, Direction facing) {
        return DecorMod.block(kind).defaultBlockState().setValue(DecorBlock.FACING, facing);
    }

    private void set(int x, int y, int z, BlockState state) {
        level.setBlock(origin.offset(x, y, z), state, Block.UPDATE_ALL);
    }
}
