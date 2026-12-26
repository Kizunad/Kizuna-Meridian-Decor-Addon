package dev.kizuna.meridian.decor.clienttest;

import com.mojang.blaze3d.systems.RenderSystem;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Path;
import java.util.Set;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;

/** 录像截帧：在客户端线程按指定尺寸把当前画面重画一遍再存图，世界不多走一刻，相邻两帧就是相邻两刻。 */
final class ClientFrames {
    private ClientFrames() { }

    /** 只拍点了名的场景：-PdecorScenes=held,menu；不写就全拍。 */
    static boolean skipped(String scene) {
        var wanted = System.getProperty("decor.scenes", "");
        return !wanted.isEmpty() && !Set.of(wanted.split(",")).contains(scene);
    }

    static void capture(Minecraft client, Path path, int width, int height) {
        var renderer = client.gameRenderer;
        var window = client.getWindow();
        int shownWidth = window.getWidth();
        int shownHeight = window.getHeight();
        var target = renderer.mainRenderTarget();
        try {
            window.setWidth(width);
            window.setHeight(height);
            target.resize(width, height);
            renderer.update(DeltaTracker.ONE);
            renderer.extract(DeltaTracker.ONE, true /* renderLevel */);
            renderer.render(DeltaTracker.ONE, true /* renderLevel */);
            RenderSystem.getDevice().createCommandEncoder().submit();
            Screenshot.takeScreenshot(target, image -> {
                try (image) {
                    image.writeToFile(path);
                } catch (IOException error) {
                    throw new UncheckedIOException(error);
                }
            });
        } finally {
            window.setWidth(shownWidth);
            window.setHeight(shownHeight);
            target.resize(shownWidth, shownHeight);
        }
    }

    /** 几个场景连着跑，已经藏了就不再切回来。 */
    static void hideHud(Minecraft client) {
        if (!client.gui.hud.isHidden()) {
            client.gui.hud.toggle();
        }
    }

    /** 藏了 HUD 原版连第一人称的手也不画，拍手里的东西要放出来；聊天提示先清掉。 */
    static void showHud(Minecraft client) {
        client.gui.hud.getChat().clearMessages(false /* clearHistory */);
        if (client.gui.hud.isHidden()) {
            client.gui.hud.toggle();
        }
    }
}
