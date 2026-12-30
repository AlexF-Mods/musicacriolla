package io.github.alexf6.musicacriolla.client;

import io.github.alexf6.musicacriolla.network.PicoSoundPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import io.github.alexf6.musicacriolla.block.ModBlocks;
import io.github.alexf6.musicacriolla.block.PicoBlock;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvent;

import java.util.HashMap;
import java.util.Map;

/**
 * Administrador cliente de pistas activas en bloques Picó.
 */
public final class PicoSoundManager {

    private static final Map<BlockPos, PicoSoundInstance> ACTIVE = new HashMap<>();

    private PicoSoundManager() {
    }

    public static void handlePayload(PicoSoundPayload payload, ClientPlayNetworking.Context context) {
        context.client().execute(() -> {
            stopAt(payload.pos());
            if (!payload.playing()) {
                return;
            }
            SoundEvent sound = BuiltInRegistries.SOUND_EVENT.getValue(payload.soundId());
            if (sound == null) {
                return;
            }
            float volume = Math.max(1.0F, payload.range() / 16.0F);
            PicoSoundInstance instance = new PicoSoundInstance(payload.pos(), sound, volume, payload.elapsedTicks(),
                    context.player().level().getGameTime());
            ACTIVE.put(payload.pos().immutable(), instance);
            Minecraft.getInstance().getSoundManager().play(instance);
        });
    }

    public static void stopAt(BlockPos pos) {
        PicoSoundInstance prev = ACTIVE.remove(pos);
        if (prev != null) {
            prev.stopNow();
            Minecraft.getInstance().getSoundManager().stop(prev);
        }
    }

    /** Si hay un picó sonando a {@code range} bloques o menos. O(picós sonando). */
    public static boolean isMusicNear(Level level, BlockPos pos, double range) {
        return musicNear(level, pos, range) != null;
    }

    public static boolean isAnyActive() {
        return !ACTIVE.isEmpty();
    }

    /** Pulsos que lleva la canción que suena a {@code range} bloques o menos, o {@code null}. O(picós sonando). */
    public static Double beatsNear(Level level, BlockPos pos, double range, float partialTick) {
        PicoSoundInstance music = musicNear(level, pos, range);
        return music == null ? null : music.beatsAt(level.getGameTime() + (double) partialTick);
    }

    private static PicoSoundInstance musicNear(Level level, BlockPos pos, double range) {
        for (Map.Entry<BlockPos, PicoSoundInstance> music : ACTIVE.entrySet()) {
            if (music.getKey().closerThan(pos, range)) {
                BlockState state = level.getBlockState(music.getKey());
                if (state.is(ModBlocks.PICO) && state.getValue(PicoBlock.PLAYING)) {
                    return music.getValue();
                }
            }
        }
        return null;
    }

    public static void stopAll() {
        for (PicoSoundInstance inst : ACTIVE.values()) {
            inst.stopNow();
            Minecraft.getInstance().getSoundManager().stop(inst);
        }
        ACTIVE.clear();
    }
}
