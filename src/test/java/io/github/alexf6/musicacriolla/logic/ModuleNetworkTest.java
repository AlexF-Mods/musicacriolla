package io.github.alexf6.musicacriolla.logic;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.alexf6.musicacriolla.logic.ModuleNetwork.Cell;
import java.util.Set;
import org.junit.jupiter.api.Test;

class ModuleNetworkTest {

    private static final Cell PICO = new Cell(0, 0, 0);

    @Test
    void findsNothingAlone() {
        assertEquals(Set.of(), ModuleNetwork.find(PICO, cell -> false, 64));
    }

    @Test
    void followsAnyShapeButNotDiagonalsOrGaps() {
        Set<Cell> placed = Set.of(new Cell(1, 0, 0), new Cell(1, 1, 0), new Cell(1, 1, -1), new Cell(2, 2, 0), new Cell(5, 0, 0));
        assertEquals(Set.of(new Cell(1, 0, 0), new Cell(1, 1, 0), new Cell(1, 1, -1)),
                ModuleNetwork.find(PICO, placed::contains, 64));
    }

    @Test
    void neverReturnsThePicoItself() {
        assertFalse(ModuleNetwork.find(PICO, cell -> Math.abs(cell.x()) < 3 && cell.y() == 0 && cell.z() == 0, 64).contains(PICO));
    }

    @Test
    void stopsAtTheLimitKeepingTheClosest() {
        Set<Cell> found = ModuleNetwork.find(PICO, cell -> true, 6);
        assertEquals(6, found.size());
        assertTrue(found.stream().allMatch(cell -> Math.abs(cell.x()) + Math.abs(cell.y()) + Math.abs(cell.z()) == 1));
        assertEquals(Set.of(), ModuleNetwork.find(PICO, cell -> true, 0));
    }
}
