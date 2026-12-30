package io.github.alexf6.musicacriolla.logic;

/** Qué nota o golpe corresponde a la inclinación de la vista. Sin tipos de Minecraft. O(1). */
public final class NoteMath {

    /** Notas de los instrumentos melódicos: dos octavas de Do mayor, el tono en que están las canciones del mod. */
    public static final int MELODIC_NOTES = 15;

    /** Mirar más arriba o más abajo de este ángulo, en grados, ya no cambia la nota. */
    private static final double MAX_ANGLE = 60.0;
    private static final int[] MAJOR_SCALE = {0, 2, 4, 5, 7, 9, 11};
    private static final int SEMITONES_PER_OCTAVE = 12;

    /** Semitonos sobre la nota más grave en que está grabada cada muestra, y desde cuál se usa la aguda. */
    private static final int LOW_SAMPLE = 5;
    private static final int HIGH_SAMPLE = LOW_SAMPLE + SEMITONES_PER_OCTAVE;
    private static final int HIGH_SAMPLE_FROM = 11;

    /**
     * Cómo hacer sonar una nota.
     *
     * @param sample 0 para la muestra grave, 1 para la aguda
     * @param pitch  velocidad de reproducción de la muestra
     */
    public record Playback(int sample, float pitch) {
    }

    private NoteMath() {
    }

    /**
     * Divide la vista en {@code count} zonas iguales.
     *
     * @param xRot  inclinación en grados: −90 es arriba y 90, abajo
     * @param count número de zonas, al menos 1
     * @return de 0 (abajo) a {@code count - 1} (arriba)
     */
    public static int zone(float xRot, int count) {
        double angle = Float.isNaN(xRot) ? 0.0 : Math.clamp(xRot, -MAX_ANGLE, MAX_ANGLE);
        int zone = (int) ((MAX_ANGLE - angle) / (2.0 * MAX_ANGLE) * count);
        return Math.min(zone, count - 1);
    }

    /** Semitonos de un grado de la escala mayor sobre su primera nota. */
    public static int semitones(int degree) {
        return Math.floorDiv(degree, MAJOR_SCALE.length) * SEMITONES_PER_OCTAVE
                + MAJOR_SCALE[Math.floorMod(degree, MAJOR_SCALE.length)];
    }

    /** Usa la muestra más cercana para que la nota no suene deformada. */
    public static Playback playback(int degree) {
        int semitones = semitones(degree);
        boolean high = semitones >= HIGH_SAMPLE_FROM;
        int offset = semitones - (high ? HIGH_SAMPLE : LOW_SAMPLE);
        return new Playback(high ? 1 : 0, (float) Math.pow(2.0, offset / (double) SEMITONES_PER_OCTAVE));
    }
}
