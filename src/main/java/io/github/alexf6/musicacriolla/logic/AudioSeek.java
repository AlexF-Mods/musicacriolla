package io.github.alexf6.musicacriolla.logic;

/** Cuánto audio hay que saltar para empezar una canción por la mitad. Sin tipos de Minecraft. O(1). */
public final class AudioSeek {

    private static final double TICKS_PER_SECOND = 20.0;

    private AudioSeek() {
    }

    /**
     * Bytes de audio sin comprimir que duran {@code ticks}, sin partir ninguna muestra.
     *
     * @param ticks      tiempo que ya ha sonado, en ticks; si es negativo cuenta como 0
     * @param sampleRate muestras por segundo
     * @param frameSize  bytes por muestra, sumando todos los canales
     */
    public static long bytesFor(int ticks, float sampleRate, int frameSize) {
        return (long) (Math.max(0, ticks) / TICKS_PER_SECOND * sampleRate) * frameSize;
    }
}
