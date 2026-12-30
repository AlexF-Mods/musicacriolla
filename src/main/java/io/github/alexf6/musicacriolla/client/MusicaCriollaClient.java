package io.github.alexf6.musicacriolla.client;

import io.github.alexf6.musicacriolla.network.PicoSoundPayload;
import io.github.alexf6.musicacriolla.block.entity.ModBlockEntities;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry;

/**
 * Inicializador de cliente de {@code musicacriolla}: audio del Picó, letreros y luces de la tarima.
 */
public class MusicaCriollaClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        BlockEntityRendererRegistry.register(ModBlockEntities.PANEL, PanelRenderer::new);
        BlockEntityRendererRegistry.register(ModBlockEntities.CABEZA_MOVIL, context -> new MovingHeadRenderer());
        ClientPlayNetworking.registerGlobalReceiver(PicoSoundPayload.TYPE, PicoSoundManager::handlePayload);
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> client.execute(PicoSoundManager::stopAll));
    }
}
