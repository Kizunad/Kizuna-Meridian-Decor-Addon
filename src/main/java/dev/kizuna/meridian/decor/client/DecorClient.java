package dev.kizuna.meridian.decor.client;

import dev.kizuna.meridian.decor.DecorKind;
import dev.kizuna.meridian.decor.DecorMod;
import java.util.List;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.BlockColorRegistry;
import net.minecraft.client.color.block.BlockTintSources;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.client.renderer.entity.NoopRenderer;

/** 座位不画；虚掩草皮跟着当地草色走。 */
public final class DecorClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        EntityRenderers.register(DecorMod.SEAT, NoopRenderer::new);
        BlockColorRegistry.register(List.of(BlockTintSources.grassBlock()), DecorMod.block(DecorKind.FALSE_TURF));
    }
}
