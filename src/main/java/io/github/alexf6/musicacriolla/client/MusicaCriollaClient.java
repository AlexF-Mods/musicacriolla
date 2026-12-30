package io.github.alexf6.musicacriolla.client;

import io.github.alexf6.musicacriolla.network.PicoSoundPayload;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

/**
 * Inicializador de cliente de {@code musicacriolla}: receptor de audio del Picó.
 */
public class MusicaCriollaClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        ClientPlayNetworking.registerGlobalReceiver(PicoSoundPayload.TYPE, PicoSoundManager::handlePayload);
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> client.execute(PicoSoundManager::stopAll));
    }
}
