package dev.kizuna.meridian.decor.clienttest;

import static dev.kizuna.meridian.decor.clienttest.HouseholdScenes.check;
import static dev.kizuna.meridian.decor.clienttest.HouseholdScenes.click;
import static dev.kizuna.meridian.decor.clienttest.HouseholdScenes.look;
import static dev.kizuna.meridian.decor.clienttest.HouseholdScenes.mode;
import static dev.kizuna.meridian.decor.clienttest.HouseholdScenes.shoot;

import dev.kizuna.meridian.decor.DecorMod;
import dev.kizuna.meridian.decor.prop.BeastTrapBlock;
import dev.kizuna.meridian.decor.prop.Props;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.minecraft.client.CameraType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** 来路和机关实拍：在工作台上做几件，砸掉大佛、巨钟、龟趺碑只剩碎料，踩一回捕兽夹再掰开。每刻一帧。 */
public final class AcquireScenes implements FabricClientGameTest {
    private static final List<String> MADE = List.of("pipa", "guqin", "paper_lantern", "straw_broom", "archery_target",
            "chess_table", "cloth_awning_sag_ochre", "barricade_spiked_3");
    private static final List<String> SMASHED = List.of("buddha_seated", "bronze_bell_giant", "turtle_stele");
    private static final int SETTLE = 40;
    private static final int SHOWN = 14;
    private static final int LONGEST_DIG = 200;
    private static final int GRID = 3;

    @Override
    public void runTest(ClientGameTestContext context) {
        if (ClientFrames.skipped("acquire")) {
            return;
        }
        try (var world = context.worldBuilder().create()) {
            world.getConnection().waitForChunksRender();
            var host = world.getServer();
            for (var command : new String[] {"gamerule spawn_mobs false", "gamerule advance_time false", "time set 3000",
                    "weather clear"}) {
                host.runCommand(command);
            }
            var origin = host.computeOnServer(server -> server.overworld()
                    .getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, new BlockPos(8, 0, 8)));
            context.runOnClient(client -> client.gui.setScreen(null));
            Files.createDirectories(Path.of("..", "decor-frames"));
            mode(host, GameType.SURVIVAL);
            craft(context, host, origin);
            context.runOnClient(ClientFrames::showHud);
            for (int i = 0; i < SMASHED.size(); i++) {
                smash(context, host, origin.offset(0, 0, 16 * (i + 1)), SMASHED.get(i));
            }
            trap(context, host, origin.offset(16, 0, 0));
            CourtScenes.fall(context, host, origin.offset(16, 16, 48), "acquire-5-pit", true);
            CourtScenes.fall(context, host, origin.offset(16, 16, 48), "acquire-6-pit-eyes", false);
            context.runOnClient(ClientFrames::hideHud);
            shrine(context, host, origin.offset(16, 0, 24));
            Files.writeString(Path.of("..", "decor-acquire-results.txt"), "success=true\n");
        } catch (IOException failure) {
            throw new UncheckedIOException(failure);
        }
    }

    /** 右键工作台，照配方摆料，从成品格取走。 */
    private static void craft(ClientGameTestContext context, TestServerContext host, BlockPos table) {
        host.runOnServer(server -> server.overworld().setBlock(table, Blocks.CRAFTING_TABLE.defaultBlockState(),
                Block.UPDATE_ALL));
        look(host, Vec3.atBottomCenterOf(table).add(0, 0, -2), Vec3.atCenterOf(table));
        context.waitTicks(SETTLE);
        click(context, table, Direction.NORTH);
        context.waitFor(client -> client.player.containerMenu instanceof CraftingMenu);
        int frame = 0;
        for (var id : MADE) {
            host.runOnServer(server -> lay(server.getPlayerList().getPlayers().getFirst().containerMenu,
                    (ShapedRecipe) server.getRecipeManager().byKey(ResourceKey.create(Registries.RECIPE,
                            Identifier.fromNamespaceAndPath(DecorMod.MOD_ID, id))).orElseThrow().value()));
            for (int i = 0; i < SHOWN; i++) {
                shoot(context, "acquire-1-craft", frame++);
            }
            context.runOnClient(client -> client.gameMode.handleContainerInput(client.player.containerMenu.containerId,
                    0 /* 成品格 */, 0, ContainerInput.QUICK_MOVE, client.player));
            for (int i = 0; i < SHOWN; i++) {
                shoot(context, "acquire-1-craft", frame++);
            }
            check(host.computeOnServer(server -> server.getPlayerList().getPlayers().getFirst().getInventory()
                    .contains(new ItemStack(Props.block(id)))), id + " 做出来没进包");
        }
        context.runOnClient(client -> client.player.closeContainer());
        // 服务端也收了工作台再清包，不然快捷栏还画着旧东西。
        context.waitTicks(SETTLE);
        host.runCommand("clear @a");
        context.waitTicks(SETTLE);
    }

    private static void lay(AbstractContainerMenu menu, ShapedRecipe recipe) {
        var slots = ((CraftingMenu) menu).getInputGridSlots();
        var ingredients = recipe.getIngredients();
        for (int i = 0; i < ingredients.size(); i++) {
            int slot = i / recipe.getWidth() * GRID + i % recipe.getWidth();
            slots.get(slot).set(ingredients.get(i).map(it -> new ItemStack(it.items().findFirst().orElseThrow()))
                    .orElse(ItemStack.EMPTY));
        }
    }

    /** 拿铁镐敲，直到整件没了；地上和包里都不许有整件。 */
    private static void smash(ClientGameTestContext context, TestServerContext host, BlockPos at, String id) {
        var block = Props.block(id);
        host.runOnServer(server -> {
            var state = block.defaultBlockState();
            server.overworld().setBlock(at, state, Block.UPDATE_ALL);
            block.setPlacedBy(server.overworld(), at, state, null, ItemStack.EMPTY);
            server.getPlayerList().getPlayers().getFirst().getInventory().setSelectedItem(new ItemStack(Items.IRON_PICKAXE));
        });
        // 站在正面外两格半，平视原点那格往上一点。
        double front = block.spec().parts().stream().mapToInt(BlockPos::getZ).min().orElse(0);
        look(host, Vec3.atBottomCenterOf(at).add(0, 0, front - 2.5), Vec3.atCenterOf(at).add(0, .3, front));
        context.waitTicks(SETTLE);
        int frame = 0;
        for (int i = 0; i < SHOWN; i++) {
            shoot(context, "acquire-2-" + id, frame++);
        }
        context.getInput().holdKey(options -> options.keyAttack);
        boolean gone = false;
        for (int i = 0; i < LONGEST_DIG && !gone; i++) {
            shoot(context, "acquire-2-" + id, frame++);
            gone = host.computeOnServer(server -> !server.overworld().getBlockState(at).is(block));
        }
        context.getInput().releaseKey(options -> options.keyAttack);
        for (int i = 0; i < SETTLE; i++) {
            shoot(context, "acquire-2-" + id, frame++);
        }
        check(gone, id + " 敲不掉");
        host.runOnServer(server -> {
            var whole = new ItemStack(block);
            var near = server.overworld().getEntities(EntityTypes.ITEM, new AABB(at).inflate(8), item -> true);
            check(near.stream().map(ItemEntity::getItem).noneMatch(stack -> stack.is(block.asItem()))
                    && !server.getPlayerList().getPlayers().getFirst().getInventory().contains(whole), id + " 掉了整件");
        });
        host.runCommand("clear @a");
        host.runCommand("kill @e[type=item]");
    }

    /** 往前走踩上捕兽夹，挣着往前走不动，掰到松开再走；侧面定机位，开着 HUD 看伤在哪一处。 */
    private static void trap(ClientGameTestContext context, TestServerContext host, BlockPos at) {
        host.runOnServer(server -> server.overworld().setBlock(at, Props.block("beast_trap").defaultBlockState(),
                Block.UPDATE_ALL));
        mode(host, GameType.SURVIVAL);
        host.runCommand("execute as @a run meridian body heal");
        host.runCommand("execute as @a run meridian watch damage on");
        var middle = Vec3.atBottomCenterOf(at);
        look(host, middle.add(0, 0, -3), middle.add(0, 0.6, 1));
        context.waitTicks(SETTLE);
        context.runOnClient(client -> client.options.setCameraType(CameraType.THIRD_PERSON_BACK));
        SideCamera.look(middle.add(4.5, 1.6, -1.5), middle.add(0, 0.7, -0.4));
        context.getInput().holdKey(options -> options.keyUp);
        int frame = 0;
        boolean bitten = false;
        for (int i = 0; i < 60; i++) {
            shoot(context, "acquire-3-trap", frame++);
            bitten |= host.computeOnServer(server -> {
                var source = server.getPlayerList().getPlayers().getFirst().getLastDamageSource();
                return source != null && source.is(BeastTrapBlock.BITE);
            });
        }
        check(bitten, "走过去没被夹");
        for (int i = 0; i < LONGEST_DIG && jaws(host, at) == BeastTrapBlock.Jaws.BITING; i++) {
            check(context.computeOnClient(client -> client.player.position().distanceTo(middle)) < 1, "夹住了还走得动");
            if (i % 5 == 0) {
                click(context, at, Direction.UP);
            }
            shoot(context, "acquire-3-trap", frame++);
        }
        for (int i = 0; i < SETTLE; i++) {
            shoot(context, "acquire-3-trap", frame++);
        }
        context.getInput().releaseKey(options -> options.keyUp);
        check(context.computeOnClient(client -> client.player.position().distanceTo(middle)) > 1.5, "松开了还走不了");
        SideCamera.release();
        context.runOnClient(client -> client.options.setCameraType(CameraType.FIRST_PERSON));
    }

    private static BeastTrapBlock.Jaws jaws(TestServerContext host, BlockPos at) {
        return host.computeOnServer(server -> server.overworld().getBlockState(at).getValue(BeastTrapBlock.JAWS));
    }

    /** 关帝居中，关平、周仓各隔两格站两边，合一张影。 */
    private static void shrine(ClientGameTestContext context, TestServerContext host, BlockPos at) {
        mode(host, GameType.SPECTATOR);
        var middle = Vec3.atBottomCenterOf(at);
        look(host, middle.add(1.5, 0.4, -7), middle.add(0, 1.8, 0));
        host.runOnServer(server -> {
            var ids = List.of("idol_guanping", "idol_guandi", "idol_zhoucang");
            for (int i = 0; i < ids.size(); i++) {
                var block = Props.block(ids.get(i));
                var pos = at.offset(3 * (i - 1), 0, 0);
                server.overworld().setBlock(pos, block.defaultBlockState(), Block.UPDATE_ALL);
                block.setPlacedBy(server.overworld(), pos, block.defaultBlockState(), null, ItemStack.EMPTY);
            }
        });
        context.waitTicks(SETTLE);
        shoot(context, "acquire-4-shrine", 0);
    }
}
