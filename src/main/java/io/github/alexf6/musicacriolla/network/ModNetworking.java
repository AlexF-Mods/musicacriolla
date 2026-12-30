package io.github.alexf6.musicacriolla.network;

import io.github.alexf6.musicacriolla.MusicaCriollaConfig;
import java.util.Collection;
import java.util.Set;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;

/**
 * Registro de paquetes personalizados del lado del servidor y utilidades de envío del Picó.
 */
public final class ModNetworking {

    /** Se avisa un poco antes de llegar al alcance, para que la canción ya esté lista. */
    private static final int RANGE_MARGIN_BLOCKS = 16;

    private ModNetworking() {
    }

    public static void initServer() {
        PayloadTypeRegistry.clientboundPlay().register(PicoSoundPayload.TYPE, PicoSoundPayload.CODEC);
    }

    /** Pone la canción a quien no la esté oyendo ya: {@code listeners} se actualiza con quienes la oyen. */
    public static void startPicoSound(BlockEntity pico, Identifier soundId, int elapsedTicks, Set<ServerPlayer> listeners) {
        // Solo quien tiene el chunk cargado: su cliente necesita ver el picó. Al alejarse sin descargarlo, la
        // canción le sigue sonando en silencio, así que al volver no hay que enviarla otra vez.
        Collection<ServerPlayer> tracking = PlayerLookup.tracking(pico);
        listeners.removeIf(player -> player.isRemoved() || !tracking.contains(player));
        int range = MusicaCriollaConfig.get().picoAudioRangeBlocks() + RANGE_MARGIN_BLOCKS;
        double rangeSqr = (double) range * range;
        Vec3 center = Vec3.atCenterOf(pico.getBlockPos());
        PicoSoundPayload payload = new PicoSoundPayload(pico.getBlockPos(), soundId, true, elapsedTicks);
        for (ServerPlayer player : tracking) {
            if (player.distanceToSqr(center) <= rangeSqr && listeners.add(player)) {
                ServerPlayNetworking.send(player, payload);
            }
        }
    }

    public static void stopPicoSound(BlockEntity pico, Identifier soundId) {
        PicoSoundPayload payload = new PicoSoundPayload(pico.getBlockPos(), soundId, false, 0);
        for (ServerPlayer player : PlayerLookup.tracking(pico)) {
            ServerPlayNetworking.send(player, payload);
        }
    }
}
