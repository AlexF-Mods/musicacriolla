package io.github.alexf6.musicacriolla.logic;

/**
 * Perfil del techo curvo de la tarima: un arco de circunferencia. Sin tipos de Minecraft.
 * <p>
 * Los modelos {@code arco_cercha_N} y {@code lona_tarima_N} están dibujados con estas mismas medidas.
 */
public final class ArchCurve {

    /** Columnas a cada lado de la central. */
    public static final int MAX = 10;

    private static final double HALF_WIDTH = MAX + 0.5;
    private static final double RISE = 4.0;
    private static final double RADIUS = (HALF_WIDTH * HALF_WIDTH + RISE * RISE) / (2.0 * RISE);
    private static final double ROUNDING = 1.0e-6;

    private ArchCurve() {
    }

    /** Altura del arco sobre su arranque, en bloques, a {@code distance} bloques del centro. O(1). */
    public static double heightAt(double distance) {
        double d = Math.min(Math.abs(distance), HALF_WIDTH);
        return Math.sqrt(RADIUS * RADIUS - d * d) - (RADIUS - RISE);
    }

    /** Bloque, contado desde el arranque, en el que va la columna {@code column} (0 es la central). */
    public static int blockAt(int column) {
        return (int) Math.floor(low(column) + ROUNDING);
    }

    /** Punto más bajo de la columna dentro de su bloque, de 0 a 1. */
    public static double lowInBlock(int column) {
        return Math.max(0.0, low(column) - blockAt(column));
    }

    /** Punto más alto de la columna, medido desde la base de su bloque. Puede pasar de 1. */
    public static double highInBlock(int column) {
        return heightAt(column == 0 ? 0.0 : column - 0.5) - blockAt(column);
    }

    private static double low(int column) {
        return heightAt(column + 0.5);
    }
}
