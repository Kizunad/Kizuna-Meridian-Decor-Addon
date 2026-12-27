package dev.kizuna.meridian.decor.clienttest;

import dev.kizuna.meridian.decor.DecorMod;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;
import net.fabricmc.fabric.api.client.creativetab.v1.FabricCreativeModeInventoryScreen;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.AbstractScrollArea;
import net.minecraft.client.gui.components.events.ContainerEventHandler;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.dialog.DialogListDialog;
import net.minecraft.world.level.GameType;
import org.lwjgl.glfw.GLFW;

/** 创造页从头翻到尾，再从暂停菜单点进图鉴，每一类开头、末尾各拍一屏。 */
public final class MenuScenes implements FabricClientGameTest {
    private static final Path FRAMES = Path.of("..", "decor-frames");
    private static final int WIDTH = 1280;
    private static final int HEIGHT = 720;
    private static final int ROWS = 5;
    private static final int COLUMNS = 9;
    private static final int SETTLE = 10;

    @Override
    public void runTest(ClientGameTestContext context) {
        if (ClientFrames.skipped("menu")) {
            return;
        }
        try (var world = context.worldBuilder().create()) {
            var host = world.getServer();
            Files.createDirectories(FRAMES);
            host.runOnServer(server -> server.getPlayerList().getPlayers().getFirst().setGameMode(GameType.CREATIVE));
            context.waitFor(client -> client.player.getAbilities().instabuild);
            context.runOnClient(MenuScenes::openTab);
            // 鼠标停在正中会弹出说明框，挡住两行图标。
            context.getInput().setCursorPos(0, 0);
            // 一屏五行，按总行数算要翻几屏，一行都不漏。
            int rows = context.computeOnClient(client -> Math.ceilDiv(
                    ((CreativeModeInventoryScreen) client.gui.screen()).getMenu().items.size(), COLUMNS));
            int scrolls = Math.ceilDiv(rows, ROWS);
            for (int i = 0; i < scrolls; i++) {
                float at = Math.min(1F, (float) i * ROWS / Math.max(1, rows - ROWS));
                context.runOnClient(client -> ((CreativeModeInventoryScreen) client.gui.screen()).getMenu().scrollTo(at));
                shoot(context, "menu-creative-" + i);
            }
            context.runOnClient(client -> client.gui.setScreen(null));

            var title = Component.translatable("guide.meridian_decor.title");
            context.runOnClient(client -> client.pauseGame(false /* pauseOnly */));
            context.waitFor(client -> client.gui.screen() instanceof PauseScreen);
            // 装配里往暂停菜单加对话框的不止一家，原版收进「自定义选项…」二级入口。
            context.runOnClient(client -> press(client, Component.translatable("menu.custom_options")));
            context.waitFor(client -> client.gui.screen() != null && !(client.gui.screen() instanceof PauseScreen));
            context.runOnClient(client -> press(client, title));
            context.waitFor(client -> client.gui.screen() != null
                    && client.gui.screen().getTitle().getString().equals(title.getString()));
            shoot(context, "menu-guide");
            context.runOnClient(client -> client.gui.setScreen(null));

            int pages = host.computeOnServer(server -> guide(server.registryAccess()).dialogs().size());
            for (int i = 0; i < pages; i++) {
                int page = i;
                host.runOnServer(server -> server.getPlayerList().getPlayers().getFirst()
                        .openDialog(guide(server.registryAccess()).dialogs().get(page)));
                context.waitFor(client -> client.gui.screen() != null);
                context.getInput().setCursorPos(0, 0);
                shoot(context, "menu-guide-" + page);
                context.runOnClient(client -> widgets(client.gui.screen().children())
                        .filter(AbstractScrollArea.class::isInstance).map(AbstractScrollArea.class::cast)
                        .forEach(area -> area.setScrollAmount(area.maxScrollAmount())));
                shoot(context, "menu-guide-" + page + "-end");
                context.runOnClient(client -> client.gui.setScreen(null));
                context.waitTick();
            }
            Files.writeString(Path.of("..", "decor-menu-results.txt"), "success=true\n");
        } catch (IOException failure) {
            throw new UncheckedIOException(failure);
        }
    }

    private static DialogListDialog guide(RegistryAccess registries) {
        return (DialogListDialog) registries.lookupOrThrow(Registries.DIALOG)
                .getValue(Identifier.fromNamespaceAndPath(DecorMod.MOD_ID, "guide"));
    }

    private static void openTab(Minecraft client) {
        var screen = new CreativeModeInventoryScreen(client.player, client.level.enabledFeatures(),
                false /* displayOperatorCreativeTab */);
        client.gui.setScreen(screen);
        var tab = BuiltInRegistries.CREATIVE_MODE_TAB.getOptional(DecorMod.TAB).orElseThrow();
        var pages = (FabricCreativeModeInventoryScreen) screen;
        pages.switchToPage(pages.getPage(tab));
        pages.setSelectedTab(tab);
    }

    private static void shoot(ClientGameTestContext context, String name) {
        context.waitTicks(SETTLE);
        context.runOnClient(client -> ClientFrames.capture(client, FRAMES.resolve(name + ".png"), WIDTH, HEIGHT));
    }

    private static void press(Minecraft client, Component label) {
        widgets(client.gui.screen().children()).filter(AbstractButton.class::isInstance).map(AbstractButton.class::cast)
                .filter(button -> button.getMessage().getString().equals(label.getString())).findFirst()
                .orElseThrow(() -> new AssertionError("菜单里没有按钮 " + label.getString()))
                .onPress(new KeyEvent(GLFW.GLFW_KEY_ENTER, 0, 0));
    }

    /** 列表的按钮套在滚动容器里，要往下找。 */
    private static Stream<GuiEventListener> widgets(List<? extends GuiEventListener> widgets) {
        return widgets.stream().flatMap(widget -> Stream.concat(Stream.of(widget),
                widget instanceof ContainerEventHandler container ? widgets(container.children()) : Stream.empty()));
    }
}
