package io.github.alexf6.musicacriolla.client;

import io.github.alexf6.musicacriolla.network.BandPayload;
import java.util.HashMap;
import java.util.Map;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

/** Bandas de jugadores que suenan cerca. El servidor las repite mientras sigan tocando. */
public final class BandManager {

    /** Un poco más que lo que tarda el servidor en repetir el aviso, para que el baile no se corte. */
    private static final int LASTS_TICKS = 100;
    /** Los músicos no siguen un reloj: se baila a un pulso medio. */
    private static final double BEATS_PER_TICK = 110.0 / 1200.0;

    /** Posición de cada banda y tick en que se da por terminada. */
    private static final Map<BlockPos, Long> ACTIVE = new HashMap<>();

    private BandManager() {
    }

    public static void handlePayload(BandPayload payload, ClientPlayNetworking.Context context) {
        long now = context.player().level().getGameTime();
        ACTIVE.values().removeIf(end -> end <= now);
        ACTIVE.put(payload.pos().immutable(), now + LASTS_TICKS);
    }

    public static boolean isAnyActive() {
        return !ACTIVE.isEmpty();
    }

    public static boolean isNear(Level level, BlockPos pos, double range) {
        long now = level.getGameTime();
        for (Map.Entry<BlockPos, Long> band : ACTIVE.entrySet()) {
            if (band.getValue() > now && band.getKey().closerThan(pos, range)) {
                return true;
            }
        }
        return false;
    }

    /** Pulsos para bailar con la banda que suena a {@code range} bloques o menos, o {@code null}. O(bandas). */
    public static Double beatsNear(Level level, BlockPos pos, double range, float partialTick) {
        return isNear(level, pos, range) ? (level.getGameTime() + (double) partialTick) * BEATS_PER_TICK : null;
    }

    public static void clear() {
        ACTIVE.clear();
    }
}
