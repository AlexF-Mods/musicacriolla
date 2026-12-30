package io.github.alexf6.musicacriolla.logic;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Plano de la tarima completa. Sin tipos de Minecraft.
 * <p>
 * Coordenadas vistas por el público: {@code x} a la derecha desde el centro, {@code y} arriba desde el suelo
 * y {@code z} hacia el fondo desde la fila de bafles.
 */
public final class StagePlan {

    public enum Kind {
        BASS, HORN, PICO, LIGHTS, DECK, TRUSS_ACROSS, TRUSS_UP, TRUSS_DEEP, ARCH, CANOPY, HEAD_UP, HEAD_DOWN, SCREEN, BANNER, CONSOLE
    }

    public record Spot(int x, int y, int z) {
    }

    /** @param variant columna con signo en {@code ARCH} y {@code CANOPY}; número de color en las cabezas; si no, 0 */
    public record Piece(Kind kind, int variant) {
    }

    public static final int HALF_WIDTH = 14;
    public static final int HEIGHT = 15;
    public static final int DEPTH = 9;

    private static final int DECK_HALF = 11;
    private static final int DECK_TOP = 2;
    private static final int FRONT = 1;
    private static final int BACK = 7;
    private static final int BEAM = 8;
    private static final int ARCH_START = 9;
    private static final int BANNER_TOP = 10;
    private static final int SCREEN_HALF = 6;

    private static final Map<Spot, Piece> PIECES = build();

    private StagePlan() {
    }

    /** Las piezas, en orden de colocación: del suelo hacia arriba. */
    public static Map<Spot, Piece> pieces() {
        return PIECES;
    }

    private static Map<Spot, Piece> build() {
        Map<Spot, Piece> plan = new LinkedHashMap<>();
        speakers(plan);
        deck(plan);
        frame(plan);
        roof(plan);
        bannerTowers(plan);
        performance(plan);
        heads(plan);
        return Collections.unmodifiableMap(plan);
    }

    /** Parlantes gigantes separados por columnas de medios, con el picó en el centro. */
    private static void speakers(Map<Spot, Piece> plan) {
        for (int y = 0; y < DECK_TOP; y++) {
            for (int x = -HALF_WIDTH; x <= HALF_WIDTH; x++) {
                put(plan, x, y, 0, (x + HALF_WIDTH) % 3 == 2 ? Kind.HORN : Kind.BASS);
            }
        }
        put(plan, 0, 1, 0, Kind.PICO);
        for (int x : List.of(-10, -6, -3, 3, 6, 10)) {
            put(plan, x, DECK_TOP, 0, Kind.LIGHTS);
        }
    }

    private static void deck(Map<Spot, Piece> plan) {
        for (int x = -DECK_HALF; x <= DECK_HALF; x++) {
            for (int z = FRONT; z <= BACK; z++) {
                if (Math.abs(x) == DECK_HALF || z == BACK) {
                    put(plan, x, 0, z, Kind.DECK);
                }
                put(plan, x, 1, z, Kind.DECK);
            }
        }
        for (int x : List.of(-9, -8, 8, 9)) {
            put(plan, x, 0, BACK + 1, Kind.DECK);
        }
    }

    private static void frame(Map<Spot, Piece> plan) {
        for (int side : List.of(-DECK_HALF, DECK_HALF)) {
            for (int y = DECK_TOP; y <= ARCH_START; y++) {
                put(plan, side, y, FRONT, Kind.TRUSS_UP);
                put(plan, side, y, BACK, Kind.TRUSS_UP);
            }
            for (int z = FRONT + 1; z < BACK; z++) {
                put(plan, side, ARCH_START, z, Kind.TRUSS_DEEP);
            }
        }
        for (int x = -DECK_HALF + 1; x < DECK_HALF; x++) {
            put(plan, x, BEAM, FRONT, Kind.TRUSS_ACROSS);
            put(plan, x, BEAM, BACK, Kind.TRUSS_ACROSS);
        }
    }

    private static void roof(Map<Spot, Piece> plan) {
        for (int x = -ArchCurve.MAX; x <= ArchCurve.MAX; x++) {
            int y = ARCH_START + ArchCurve.blockAt(Math.abs(x));
            for (int z = FRONT; z <= BACK; z++) {
                plan.put(new Spot(x, y, z), new Piece(z == FRONT || z == BACK ? Kind.ARCH : Kind.CANOPY, x));
            }
        }
    }

    private static void bannerTowers(Map<Spot, Piece> plan) {
        for (int side : List.of(-1, 1)) {
            for (int y = 0; y <= BANNER_TOP + 1; y++) {
                put(plan, side * HALF_WIDTH, y, FRONT, Kind.TRUSS_UP);
                if (y > ARCH_START) {
                    put(plan, side * DECK_HALF, y, FRONT, Kind.TRUSS_UP);
                }
                for (int x = DECK_HALF + 1; x < HALF_WIDTH; x++) {
                    put(plan, side * x, y, FRONT, y < DECK_TOP || y > BANNER_TOP ? Kind.TRUSS_ACROSS : Kind.BANNER);
                }
            }
        }
    }

    /** Pantalla del fondo y mesa del DJ con su propia pantalla delante. */
    private static void performance(Map<Spot, Piece> plan) {
        for (int x = -SCREEN_HALF; x <= SCREEN_HALF; x++) {
            put(plan, x, DECK_TOP, BACK - 1, Kind.TRUSS_ACROSS);
            for (int y = DECK_TOP + 1; y < BEAM; y++) {
                put(plan, x, y, BACK - 1, Kind.SCREEN);
            }
        }
        for (int x = -2; x <= 2; x++) {
            put(plan, x, DECK_TOP, FRONT + 1, Kind.SCREEN);
        }
        for (int x = -1; x <= 1; x++) {
            put(plan, x, DECK_TOP, FRONT + 2, Kind.CONSOLE);
        }
    }

    private static void heads(Map<Spot, Piece> plan) {
        int color = 0;
        for (int x = -9; x <= 9; x += 3) {
            plan.put(new Spot(x, BEAM - 1, FRONT), new Piece(Kind.HEAD_DOWN, color++));
        }
        for (int side : List.of(-1, 1)) {
            plan.put(new Spot(side * HALF_WIDTH, BANNER_TOP + 2, FRONT), new Piece(Kind.HEAD_UP, 0));
            plan.put(new Spot(side * DECK_HALF, BANNER_TOP + 2, FRONT), new Piece(Kind.HEAD_UP, 1));
            plan.put(new Spot(side * 9, DECK_TOP, FRONT + 1), new Piece(Kind.HEAD_UP, 1));
            plan.put(new Spot(side * 9, DECK_TOP, BACK - 1), new Piece(Kind.HEAD_UP, 2));
        }
    }

    private static void put(Map<Spot, Piece> plan, int x, int y, int z, Kind kind) {
        plan.put(new Spot(x, y, z), new Piece(kind, 0));
    }
}
