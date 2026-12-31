package io.github.alexf6.musicacriolla.logic;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class TuneTest {

    @Test
    void everyTuneFitsTheKeyboardAndFillsWholeBars() {
        for (String instrument : new String[] {"acordeon", "gaita"}) {
            Tune tune = Tune.of(instrument).orElseThrow();
            assertTrue(tune.size() >= 20);
            assertEquals(tune.size(), tune.starts().size());
            assertTrue(tune.notes().stream().allMatch(note -> note >= 0 && note < NoteMath.MELODIC_NOTES));
            assertEquals(0.0, tune.beats() % 4.0, 1.0E-9);
        }
        assertTrue(Tune.of("maracas").isEmpty());
    }

    @Test
    void timesTheNotes() {
        Tune tune = Tune.parse(120.0, "0:1 4:.5 2:.5");
        assertEquals(0.0, tune.startMillis(0));
        assertEquals(500.0, tune.startMillis(1));
        assertEquals(750.0, tune.startMillis(2));
        assertEquals(1000.0, tune.startMillis(3));
        assertEquals(1000.0, tune.startMillis(99));
    }

    @Test
    void theGuideWaitsForTheRightNote() {
        TuneGuide guide = new TuneGuide(Tune.parse(120.0, "3:1 3:1 5:1"));
        assertEquals(3, guide.expected());
        assertFalse(guide.press(5));
        assertEquals(0, guide.position());
        assertTrue(guide.press(3));
        assertTrue(guide.press(3));
        assertFalse(guide.isFinished());
        assertTrue(guide.press(5));
        assertTrue(guide.isFinished());
        assertEquals(-1, guide.expected());
        assertEquals(1, guide.misses());
        assertFalse(guide.press(5));
        assertEquals(1, guide.misses());
    }

    @Test
    void theBudgetAllowsAChordButNotAFlood() {
        NoteBudget budget = new NoteBudget();
        int played = 0;
        for (int i = 0; i < 50; i++) {
            played += budget.spend(1000) ? 1 : 0;
        }
        assertEquals(NoteBudget.BURST, played);
        assertTrue(budget.spend(1001));
        assertFalse(budget.spend(1001));
        assertFalse(budget.spend(500));
        assertTrue(budget.spend(Long.MAX_VALUE));
    }
}
