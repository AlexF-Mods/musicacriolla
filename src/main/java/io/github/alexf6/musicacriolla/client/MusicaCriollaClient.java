package io.github.alexf6.musicacriolla.client;

import io.github.alexf6.musicacriolla.block.entity.ModBlockEntities;
import io.github.alexf6.musicacriolla.item.PlayableInstrumentItem;
import io.github.alexf6.musicacriolla.network.BandPayload;
import io.github.alexf6.musicacriolla.network.PicoSoundPayload;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionResult;

/**
 * Inicializador de cliente de {@code musicacriolla}: audio del Picó, letreros y luces de la tarima, y teclado de los instrumentos.
 */
public class MusicaCriollaClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        BlockEntityRendererRegistry.register(ModBlockEntities.PANEL, PanelRenderer::new);
        BlockEntityRendererRegistry.register(ModBlockEntities.CABEZA_MOVIL, context -> new MovingHeadRenderer());
        ClientPlayNetworking.registerGlobalReceiver(PicoSoundPayload.TYPE, PicoSoundManager::handlePayload);
        ClientPlayNetworking.registerGlobalReceiver(BandPayload.TYPE, BandManager::handlePayload);
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> client.execute(() -> {
            PicoSoundManager.stopAll();
            BandManager.clear();
        }));
        UseItemCallback.EVENT.register((player, level, hand) -> {
            if (level.isClientSide() && !player.isSpectator() && !player.isSecondaryUseActive()
                    && player.getItemInHand(hand).getItem() instanceof PlayableInstrumentItem item) {
                Minecraft.getInstance().gui.setScreen(new InstrumentScreen(item, hand));
            }
            return InteractionResult.PASS;
        });
    }
}
