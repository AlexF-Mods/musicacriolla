package io.github.alexf6.musicacriolla.logic;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Reparte paneles contiguos en rectángulos, para dibujar una sola imagen en cada uno. Sin tipos de Minecraft. */
public final class PanelLayout {

    /** Casilla del plano del panel: {@code u} hacia la derecha y {@code v} hacia arriba. */
    public record Spot(int u, int v) {
    }

    /** Rectángulo cuya esquina inferior izquierda es {@code origin}. */
    public record Rect(Spot origin, int width, int height) {
    }

    private PanelLayout() {
    }

    /**
     * De abajo arriba y de izquierda a derecha, cada casilla libre crece primero a lo ancho y luego a lo alto.
     * Cubre todas las casillas una sola vez. O(n log n).
     */
    public static List<Rect> split(Set<Spot> spots) {
        List<Rect> rects = new ArrayList<>();
        Set<Spot> free = new HashSet<>(spots);
        for (Spot spot : spots.stream().sorted(Comparator.comparingInt(Spot::v).thenComparingInt(Spot::u)).toList()) {
            if (!free.contains(spot)) {
                continue;
            }
            int width = 1;
            while (free.contains(new Spot(spot.u + width, spot.v))) {
                width++;
            }
            int height = 1;
            while (rowIsFree(free, spot.u, spot.v + height, width)) {
                height++;
            }
            for (int u = 0; u < width; u++) {
                for (int v = 0; v < height; v++) {
                    free.remove(new Spot(spot.u + u, spot.v + v));
                }
            }
            rects.add(new Rect(spot, width, height));
        }
        return rects;
    }

    private static boolean rowIsFree(Set<Spot> free, int u, int v, int width) {
        for (int i = 0; i < width; i++) {
            if (!free.contains(new Spot(u + i, v))) {
                return false;
            }
        }
        return true;
    }
}
