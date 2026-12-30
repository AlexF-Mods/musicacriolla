package io.github.alexf6.musicacriolla.logic;

/** Vaivén de los haces de las cabezas móviles. Sin tipos de Minecraft. */
public final class BeamMotion {

    /** Dirección unitaria: {@code y} hacia arriba. */
    public record Direction(double x, double y, double z) {
    }

    private static final double SWING_SPEED = 0.045;
    private static final double TILT_SPEED = 0.031;
    /** Apertura desde la vertical, en radianes. */
    private static final double MAX_TILT = 0.75;
    /** Desfase entre cabezas vecinas, para que los haces se abran en abanico. */
    private static final double PHASE_PER_BLOCK = 0.55;

    private BeamMotion() {
    }

    /**
     * O(1), sin estado: todos los jugadores ven lo mismo porque depende solo del reloj del mundo.
     *
     * @param ticks   tiempo del mundo, en ticks
     * @param x       posición de la cabeza, en bloques
     * @param z       posición de la cabeza, en bloques
     * @param hanging si cuelga y apunta hacia abajo
     */
    public static Direction at(double ticks, int x, int z, boolean hanging) {
        double phase = (x + z) * PHASE_PER_BLOCK;
        double tiltX = MAX_TILT * Math.sin(ticks * SWING_SPEED + phase);
        double tiltZ = MAX_TILT * Math.sin(ticks * TILT_SPEED + phase * 0.7);
        double dx = Math.tan(tiltX);
        double dz = Math.tan(tiltZ);
        double length = Math.sqrt(dx * dx + dz * dz + 1.0);
        return new Direction(dx / length, (hanging ? -1.0 : 1.0) / length, dz / length);
    }
}
