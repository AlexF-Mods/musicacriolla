package io.github.alexf6.musicacriolla.client;

import io.github.alexf6.musicacriolla.MusicaCriollaMod;
import io.github.alexf6.musicacriolla.block.ModBlocks;
import io.github.alexf6.musicacriolla.block.PicoBlock;
import io.github.alexf6.musicacriolla.logic.AudioSeek;
import io.github.alexf6.musicacriolla.logic.SongTempo;
import java.io.IOException;
import java.util.concurrent.CompletableFuture;
import javax.sound.sampled.AudioFormat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.AudioStream;
import net.minecraft.client.sounds.SoundBufferLibrary;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Util;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Instancia de audio espacial vinculada a un bloque Picó activo.
 * Se detiene automáticamente si el bloque se apaga, se rompe o cambia de mundo.
 */
public class PicoSoundInstance extends AbstractTickableSoundInstance {

    private static final int SKIP_CHUNK_BYTES = 1 << 16;

    private final BlockPos picoPos;
    private final int elapsedTicks;
    private final SongTempo tempo;
    /** Momento del mundo en que empezó la canción, en ticks. */
    private final long startedAt;

    public PicoSoundInstance(BlockPos picoPos, SoundEvent soundEvent, float volume, int elapsedTicks, long gameTime) {
        super(soundEvent, SoundSource.RECORDS, SoundInstance.createUnseededRandom());
        this.picoPos = picoPos.immutable();
        this.elapsedTicks = elapsedTicks;
        this.tempo = SongTempo.of(soundEvent.location().toString());
        this.startedAt = gameTime - elapsedTicks;
        this.looping = false;
        this.delay = 0;
        this.volume = volume;
        this.pitch = 1.0F;
        this.x = picoPos.getX() + 0.5;
        this.y = picoPos.getY() + 0.5;
        this.z = picoPos.getZ() + 0.5;
    }

    /** Pulsos que lleva la canción en {@code gameTime}, en ticks con fracción. */
    public double beatsAt(double gameTime) {
        return tempo.beatsAt(gameTime - startedAt);
    }

    public void stopNow() {
        this.stop();
    }

    @Override
    public boolean canStartSilent() {
        return true;
    }

    /** Entrega la canción desde el punto por el que va, para quien llega con ella empezada. */
    @Override
    public CompletableFuture<AudioStream> getAudioStream(SoundBufferLibrary loader, Identifier id, boolean repeatInstantly) {
        CompletableFuture<AudioStream> stream = loader.getStream(id, repeatInstantly);
        return elapsedTicks > 0 ? stream.thenApplyAsync(this::skipElapsed, Util.nonCriticalIoPool()) : stream;
    }

    /** Ogg Vorbis no trae índice: hay que descomprimir lo que se salta. O(tiempo transcurrido), fuera del hilo del juego. */
    private AudioStream skipElapsed(AudioStream stream) {
        AudioFormat format = stream.getFormat();
        long remaining = AudioSeek.bytesFor(elapsedTicks, format.getSampleRate(), format.getFrameSize());
        try {
            while (remaining > 0) {
                int read = stream.read((int) Math.min(remaining, SKIP_CHUNK_BYTES)).remaining();
                if (read == 0) {
                    break;
                }
                remaining -= read;
            }
        } catch (IOException e) {
            MusicaCriollaMod.LOGGER.warn("No se pudo adelantar la canción del picó en {}", picoPos, e);
        }
        return stream;
    }

    @Override
    public void tick() {
        Level level = Minecraft.getInstance().level;
        if (level == null) {
            this.stop();
            return;
        }
        BlockState state = level.getBlockState(picoPos);
        if (!state.is(ModBlocks.PICO) || !state.getValue(PicoBlock.PLAYING)) {
            this.stop();
        }
    }
}
