package io.github.alexf6.musicacriolla.logic;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.alexf6.musicacriolla.logic.ModuleNetwork.Cell;
import io.github.alexf6.musicacriolla.logic.PanelLayout.Rect;
import io.github.alexf6.musicacriolla.logic.PanelLayout.Spot;
import io.github.alexf6.musicacriolla.logic.StagePlan.Kind;
import io.github.alexf6.musicacriolla.logic.StagePlan.Piece;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;

class StageLogicTest {

    @Test
    void archIsContinuousAndEndsAtItsBase() {
        assertEquals(4.0, ArchCurve.heightAt(0), 1e-9);
        assertEquals(0.0, ArchCurve.heightAt(10.5), 1e-9);
        assertEquals(0.0, ArchCurve.heightAt(99), 1e-9);
        assertEquals(0, ArchCurve.blockAt(ArchCurve.MAX));
        for (int i = 1; i <= ArchCurve.MAX; i++) {
            assertEquals(ArchCurve.blockAt(i) + ArchCurve.highInBlock(i),
                    ArchCurve.blockAt(i - 1) + ArchCurve.lowInBlock(i - 1), 1e-6, "column " + i);
            assertTrue(ArchCurve.lowInBlock(i) >= 0 && ArchCurve.lowInBlock(i) < 1, "column " + i);
        }
    }

    @Test
    void panelsBecomeRectanglesThatCoverEverySpotOnce() {
        assertEquals(List.of(), PanelLayout.split(Set.of()));
        assertEquals(List.of(new Rect(new Spot(0, 0), 1, 1)), PanelLayout.split(Set.of(new Spot(0, 0))));
        Set<Spot> spots = new HashSet<>();
        for (int u = -3; u < 4; u++) {
            for (int v = 0; v < 3; v++) {
                spots.add(new Spot(u, v));
            }
        }
        assertEquals(List.of(new Rect(new Spot(-3, 0), 7, 3)), PanelLayout.split(spots));
        spots.remove(new Spot(3, 2));
        spots.add(new Spot(0, 3));
        assertEquals(spots.size(), PanelLayout.split(spots).stream().mapToInt(r -> r.width() * r.height()).sum());
    }

    @Test
    void titleUsesTheLinesThatMakeItBiggest() {
        assertEquals(List.of("PICO"), TitleLayout.fit("PICO", 4, 4, 10, String::length).lines());
        assertEquals(List.of("REY DE", "ROCHA"), TitleLayout.fit("REY DE ROCHA", 6, 2, 1, String::length).lines());
        assertEquals(List.of("REY DE ROCHA"), TitleLayout.fit(" REY  DE ROCHA ", 12, 1, 1, String::length).lines());
        assertEquals(1, TitleLayout.fit("", 1, 1, 10, String::length).lines().size());
    }

    @Test
    void beamsAreUnitVectorsThatNeverCrossTheHorizon() {
        for (int t = 0; t < 2000; t += 7) {
            BeamMotion.Direction up = BeamMotion.at(t, 3, -8, false);
            assertEquals(1.0, Math.sqrt(up.x() * up.x() + up.y() * up.y() + up.z() * up.z()), 1e-9);
            assertTrue(up.y() > 0.3);
            assertEquals(-up.y(), BeamMotion.at(t, 3, -8, true).y(), 1e-9);
        }
    }

    @Test
    void planFitsItsBoxAndIsSymmetric() {
        Map<StagePlan.Spot, Piece> plan = StagePlan.pieces();
        plan.forEach((spot, piece) -> {
            assertTrue(Math.abs(spot.x()) <= StagePlan.HALF_WIDTH && spot.y() >= 0 && spot.y() < StagePlan.HEIGHT
                    && spot.z() >= 0 && spot.z() < StagePlan.DEPTH, spot.toString());
            Piece mirrored = plan.get(new StagePlan.Spot(-spot.x(), spot.y(), spot.z()));
            assertEquals(piece.kind(), mirrored == null ? null : mirrored.kind(), spot.toString());
        });
    }

    /** Con el tope por defecto de 64 piezas, el picó enciende todos los bafles y luces de la tarima. */
    @Test
    void everySpeakerIsConnectedToThePico() {
        Set<Kind> modules = Set.of(Kind.BASS, Kind.HORN, Kind.LIGHTS);
        Map<Cell, Kind> cells = StagePlan.pieces().entrySet().stream().collect(Collectors.toMap(
                e -> new Cell(e.getKey().x(), e.getKey().y(), e.getKey().z()), e -> e.getValue().kind()));
        Cell pico = cells.entrySet().stream().filter(e -> e.getValue() == Kind.PICO).findFirst().orElseThrow().getKey();
        long total = cells.values().stream().filter(modules::contains).count();
        assertEquals(total, ModuleNetwork.find(pico, c -> cells.containsKey(c) && modules.contains(cells.get(c)), 64).size());
    }
}
