package dev.kizuna.meridian.decor.clienttest;

import dev.kizuna.meridian.decor.prop.PropBlock;
import dev.kizuna.meridian.decor.prop.PropSpec;
import dev.kizuna.meridian.decor.prop.Props;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** 摆件实拍：每件真的右键放下，绕一圈看，再拆掉一格看整件没了。每刻一帧。 */
public final class PropScenes implements FabricClientGameTest {
    private static final Path FRAMES = Path.of("..", "decor-frames");
    private static final String[] SAMPLES =
            System.getProperty("meridian_decor.props", "turtle_stele,clay_archer,barricade_spiked_3").split(",");
    private static final Set<String> STILLS = Arrays.stream(System.getProperty("decor.stills", "").split(","))
            .filter(id -> !id.isEmpty()).collect(Collectors.toSet());
    private static final int WIDTH = 1280;
    private static final int HEIGHT = 720;
    private static final int GAP = 16;
    private static final int GROUND = 9;
    private static final int SETTLE = 40;
    private static final int ORBIT = 200;
    private static final int YARD = 40;
    private static final int MESHED = 8;
    private static final double EYE = 1.62;
    private static final int BEAM = 3;

    @Override
    public void runTest(ClientGameTestContext context) {
        if (ClientFrames.skipped("props")) {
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
            host.runOnServer(server -> {
                for (var pos : BlockPos.betweenClosed(origin.offset(-GROUND, -1, -GROUND),
                        origin.offset(GAP * (SAMPLES.length - 1) + GROUND, 10, GROUND))) {
                    server.overworld().setBlock(pos, (pos.getY() < origin.getY() ? Blocks.GRASS_BLOCK : Blocks.AIR)
                            .defaultBlockState(), 2);
                }
            });
            context.runOnClient(client -> client.gui.setScreen(null));
            context.runOnClient(ClientFrames::hideHud);
            Files.createDirectories(FRAMES);
            // 点了名就只补这几件的静图，样板三件不重拍。
            for (int i = 0; STILLS.isEmpty() && i < SAMPLES.length; i++) {
                show(context, host, origin.offset(GAP * i, 0, 0), Props.block(SAMPLES[i]));
            }
            // 生存模式会从半空掉到地上，镜头就低了。
            mode(host, GameType.SPECTATOR);
            for (var block : Props.all()) {
                if (STILLS.isEmpty() || STILLS.contains(block.spec().id())) {
                    still(context, host, origin.offset(0, 0, YARD), block);
                }
            }
            Files.writeString(Path.of("..", "decor-props-results.txt"), "success=true\n");
        } catch (IOException failure) {
            throw new UncheckedIOException(failure);
        }
    }

    /** 站在北边朝南放，正面就朝着人；再绕一圈，最后拆掉其中一格。 */
    private static void show(ClientGameTestContext context, TestServerContext host, BlockPos at, PropBlock block) {
        String take = "prop-" + block.spec().id();
        mode(host, GameType.CREATIVE);
        var middle = Vec3.atBottomCenterOf(at);
        look(host, middle.add(0, 0, -4), middle.add(0, 1.2, 0));
        host.runOnServer(server -> player(server.getPlayerList().getPlayers().getFirst(), new ItemStack(block)));
        context.waitTicks(SETTLE);
        int frame = 0;
        for (int i = 0; i < 30; i++) {
            if (i == 10) {
                context.runOnClient(client -> client.gameMode.useItemOn(client.player, InteractionHand.MAIN_HAND,
                        new BlockHitResult(middle, Direction.UP, at.below(), false)));
            }
            shoot(context, take, frame++);
        }
        host.runOnServer(server -> {
            var level = server.overworld();
            var state = level.getBlockState(at);
            check(state.is(block), take + " 没放下：" + state);
            check(state.getValue(PropBlock.FACING) == Direction.NORTH, take + " 正面没朝着人：" + state);
            for (var cell : block.cells(at, state)) {
                check(level.getBlockState(cell).is(block), take + " 没铺满 " + cell);
            }
            player(server.getPlayerList().getPlayers().getFirst(), ItemStack.EMPTY);
        });
        mode(host, GameType.SPECTATOR);
        stand(host, bounds(block, at));
        for (int i = 0; i < ORBIT; i++) {
            double angle = 2 * Math.PI * i / ORBIT;
            look(host, middle.add(4.8 * Math.sin(angle), 2.6 - EYE, -4.8 * Math.cos(angle)), middle.add(0, 1.4, 0));
            shoot(context, take, frame++);
        }
        host.runOnServer(server -> {
            var level = server.overworld();
            var cells = block.cells(at, level.getBlockState(at));
            level.destroyBlock(cells.getLast(), false);
            for (var cell : cells) {
                check(level.getBlockState(cell).isAir(), take + " 拆一格还剩 " + cell);
            }
        });
        for (int i = 0; i < 20; i++) {
            shoot(context, take, frame++);
        }
        leave(host);
    }

    /** 每件整件摆上，从正面斜上方拍一张，再拆掉；贴墙的背后砌一面墙，挂着的头顶架一根梁，浮水的底下挖一池水。 */
    private static void still(ClientGameTestContext context, TestServerContext host, BlockPos at, PropBlock block) {
        var heights = block.spec().parts().stream().mapToInt(BlockPos::getY).summaryStatistics();
        boolean hung = block.spec().mount() == PropSpec.Mount.HANG;
        // 梁跟着挂件的高矮走，最底下那格离地至少一格。
        int beam = Math.max(BEAM, heights.getMax() - heights.getMin() + 2);
        // 浮水的原点格就是水面那一格。
        int lift = block.spec().water() ? -1 : -heights.getMin();
        var pos = at.above(hung ? beam - 1 - heights.getMax() : lift);
        var frame = new ArrayList<BlockPos>();
        if (hung) {
            BlockPos.betweenClosed(at.offset(-2, beam, 0), at.offset(2, beam, 0)).forEach(cell -> frame.add(cell.immutable()));
            for (int y = 0; y < beam; y++) {
                frame.add(at.offset(-2, y, 0));
                frame.add(at.offset(2, y, 0));
            }
        } else if (block.spec().mount() == PropSpec.Mount.WALL) {
            BlockPos.betweenClosed(at.offset(-2, 0, 1), at.offset(2, BEAM - 1, 1)).forEach(cell -> frame.add(cell.immutable()));
        }
        var state = block.defaultBlockState().setValue(PropBlock.WATERLOGGED, block.spec().water());
        var bounds = bounds(block, pos);
        var pond = new ArrayList<BlockPos>();
        if (block.spec().water()) {
            // 西边不留水，比大小的人偶站在岸上。
            BlockPos.betweenClosed((int) bounds.minX, at.getY() - 1, (int) bounds.minZ - 1,
                    (int) bounds.maxX, at.getY() - 1, (int) bounds.maxZ).forEach(cell -> pond.add(cell.immutable()));
        }
        var middle = bounds.getCenter();
        double back = Math.max(2.6, Math.max(bounds.getSize() * 1.5, bounds.getYsize() * 1.4));
        look(host, middle.add(.6 * back, .45 * back - EYE, -back), middle);
        host.runOnServer(server -> {
            var level = server.overworld();
            pond.forEach(cell -> level.setBlock(cell, Blocks.WATER.defaultBlockState(), Block.UPDATE_ALL));
            frame.forEach(cell -> level.setBlock(cell, Blocks.STRIPPED_SPRUCE_LOG.defaultBlockState(), Block.UPDATE_ALL));
            level.setBlock(pos, state, Block.UPDATE_ALL);
            block.setPlacedBy(level, pos, state, null, ItemStack.EMPTY);
        });
        stand(host, bounds.setMinY(at.getY()));
        context.waitTicks(MESHED);
        var path = FRAMES.resolve("still-" + block.spec().id() + ".png");
        context.runOnClient(client -> ClientFrames.capture(client, path, WIDTH, HEIGHT));
        // 不走拆除，免得碎屑飘进下一张。
        var used = new ArrayList<>(block.cells(pos, state));
        used.addAll(frame);
        host.runOnServer(server -> {
            used.forEach(cell -> server.overworld().setBlock(cell,
                    Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE));
            pond.forEach(cell -> server.overworld().setBlock(cell,
                    Blocks.GRASS_BLOCK.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE));
        });
        leave(host);
    }

    private static AABB bounds(PropBlock block, BlockPos pos) {
        var bounds = new AABB(pos);
        for (var cell : block.cells(pos, block.defaultBlockState())) {
            bounds = bounds.minmax(new AABB(cell));
        }
        return bounds;
    }

    /** 旁边站个真人大小的人偶比大小，和摆件一样面朝北。 */
    private static void stand(TestServerContext host, AABB bounds) {
        host.runCommand(String.format(Locale.ROOT, "summon minecraft:mannequin %.2f %.2f %.2f "
                + "{Rotation:[180f,0f],immovable:true,hide_description:true}",
                bounds.minX - .6, bounds.minY, bounds.getCenter().z));
    }

    private static void leave(TestServerContext host) {
        host.runOnServer(server -> server.overworld().getEntities(EntityTypes.MANNEQUIN, person -> true)
                .forEach(Entity::discard));
    }

    private static void player(Player player, ItemStack stack) {
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);
    }

    private static void shoot(ClientGameTestContext context, String take, int frame) {
        context.waitTick();
        var path = FRAMES.resolve(String.format("%s-%03d.png", take, frame));
        context.runOnClient(client -> ClientFrames.capture(client, path, WIDTH, HEIGHT));
    }

    private static void look(TestServerContext host, Vec3 feet, Vec3 target) {
        var to = target.subtract(feet.add(0, EYE, 0));
        host.runOnServer(server -> server.getPlayerList().getPlayers().getFirst().connection.teleport(
                feet.x, feet.y, feet.z, (float) Math.toDegrees(Math.atan2(-to.x, to.z)),
                (float) -Math.toDegrees(Math.atan2(to.y, to.horizontalDistance()))));
    }

    private static void mode(TestServerContext host, GameType type) {
        host.runOnServer(server -> server.getPlayerList().getPlayers().getFirst().setGameMode(type));
    }

    private static void check(boolean condition, String failure) {
        if (!condition) {
            throw new AssertionError(failure);
        }
    }
}
