package dev.kizuna.meridian.decor.client;

import dev.kizuna.meridian.decor.DecorMod;
import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.client.renderer.entity.NoopRenderer;

/** 座位不画。 */
public final class DecorClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        EntityRenderers.register(DecorMod.SEAT, NoopRenderer::new);
    }
}
