package io.github.alexf6.musicacriolla.logic;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

class BandTest {

    private final Band<String> band = new Band<>();

    private static Band.Spot at(double x) {
        return new Band.Spot("overworld", x, 64.0, 0.0);
    }

    private List<String> playMany(String who, String instrument, Band.Spot spot, long from) {
        List<String> result = List.of();
        for (int i = 0; i < Band.NOTES; i++) {
            result = band.play(who, instrument, spot, from + i * 10L);
        }
        return result;
    }

    @Test
    void twoDifferentInstrumentsNearbyMakeABand() {
        assertTrue(playMany("ana", "acordeon", at(0), 0).isEmpty());
        assertEquals(Set.of("ana", "beto"), Set.copyOf(playMany("beto", "caja_vallenata", at(5), 5)));
    }

    @Test
    void theSameInstrumentTooFarOrInAnotherWorldDoesNot() {
        playMany("ana", "acordeon", at(0), 0);
        assertTrue(playMany("beto", "acordeon", at(1), 0).isEmpty());
        band.forget("beto");
        assertTrue(playMany("caro", "maracas", at(Band.RANGE + 0.1), 0).isEmpty());
        assertTrue(playMany("dani", "gaita", new Band.Spot("nether", 0.0, 64.0, 0.0), 0).isEmpty());
    }

    @Test
    void aFewNotesOrAnOldTuneDoNotCount() {
        playMany("ana", "acordeon", at(0), 0);
        assertTrue(band.play("beto", "maracas", at(0), 31).isEmpty());
        assertTrue(playMany("beto", "maracas", at(0), 31 + Band.WINDOW).isEmpty());
        // Notas demasiado separadas.
        for (int i = 0; i < 10; i++) {
            assertTrue(band.play("ana", "acordeon", at(0), 1000 + i * 60L).isEmpty());
            assertTrue(band.play("beto", "maracas", at(0), 1000 + i * 60L).isEmpty());
        }
    }

    @Test
    void changingInstrumentOrLeavingStartsOver() {
        playMany("ana", "acordeon", at(0), 0);
        assertEquals(2, playMany("beto", "maracas", at(0), 0).size());
        assertTrue(band.play("beto", "gaita", at(0), 32).isEmpty());
        band.forget("ana");
        assertTrue(playMany("beto", "gaita", at(0), 33).isEmpty());
    }
}
