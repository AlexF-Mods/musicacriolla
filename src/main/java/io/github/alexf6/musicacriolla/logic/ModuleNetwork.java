package io.github.alexf6.musicacriolla.logic;

import java.util.ArrayDeque;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Queue;
import java.util.Set;
import java.util.function.Predicate;

/** Módulos unidos al picó, cara con cara, en cualquier forma. Sin tipos de Minecraft. */
public final class ModuleNetwork {

    /** Posición en bloques. */
    public record Cell(int x, int y, int z) {

        private List<Cell> neighbors() {
            return List.of(new Cell(x + 1, y, z), new Cell(x - 1, y, z), new Cell(x, y + 1, z),
                    new Cell(x, y - 1, z), new Cell(x, y, z + 1), new Cell(x, y, z - 1));
        }
    }

    private ModuleNetwork() {
    }

    /**
     * Recorre en anchura desde {@code start}, así que si se llega al tope quedan dentro los más cercanos.
     * O(limit): mira como mucho seis vecinos por módulo.
     *
     * @param isModule si en esa posición hay un módulo
     * @param limit    máximo de módulos
     * @return los módulos encontrados, sin {@code start}
     */
    public static Set<Cell> find(Cell start, Predicate<Cell> isModule, int limit) {
        Set<Cell> found = new LinkedHashSet<>();
        Queue<Cell> pending = new ArrayDeque<>(List.of(start));
        while (!pending.isEmpty() && found.size() < limit) {
            for (Cell next : pending.remove().neighbors()) {
                if (found.size() < limit && !next.equals(start) && !found.contains(next) && isModule.test(next)) {
                    found.add(next);
                    pending.add(next);
                }
            }
        }
        return found;
    }
}
