package io.github.alexf6.musicacriolla.logic;

/** Baile de quien oye un picó. Sin tipos de Minecraft y sin estado: depende solo del pulso y de quién baila. */
public final class DanceMotion {

    /**
     * @param lift  salto, en bloques; nunca negativo
     * @param sway  inclinación hacia los lados, en grados
     * @param twist giro del cuerpo, en grados
     */
    public record Step(float lift, float sway, float twist) {
    }

    private record Style(double lift, double sway, double twist) {
    }

    /** Pasito, brinco y vuelta. */
    private static final Style[] STYLES = {new Style(0.04, 9.0, 12.0), new Style(0.16, 4.0, 8.0), new Style(0.07, 6.0, 38.0)};

    private DanceMotion() {
    }

    /**
     * O(1). Los pies tocan el suelo en cada pulso entero; el vaivén dura dos pulsos y el giro, cuatro.
     *
     * @param beats  pulsos desde el comienzo de la canción
     * @param dancer número de quien baila: decide el paso y hacia qué lado empieza
     * @param energy de 0 (quieto) a 1
     */
    public static Step at(double beats, int dancer, float energy) {
        Style style = STYLES[Math.floorMod(dancer, STYLES.length)];
        double side = Math.floorMod(dancer / STYLES.length, 2) == 0 ? energy : -energy;
        double swing = Math.sin(beats * Math.PI);
        return new Step(
                (float) (Math.abs(swing) * style.lift * energy),
                (float) (swing * style.sway * side),
                (float) (Math.sin(beats * Math.PI / 2.0) * style.twist * side));
    }
}
