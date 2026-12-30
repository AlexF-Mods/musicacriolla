package io.github.alexf6.musicacriolla.logic;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class DanceTest {

    @Test
    void everyoneLandsOnTheBeat() {
        for (int dancer = -7; dancer < 7; dancer++) {
            for (int beat = 0; beat < 8; beat++) {
                assertEquals(0.0F, DanceMotion.at(beat, dancer, 1.0F).lift(), 1.0E-4F);
            }
        }
    }

    @Test
    void movementStaysSmallAndNeverGoesUnderground() {
        for (int dancer = 0; dancer < 6; dancer++) {
            for (double beat = -4.0; beat < 200.0; beat += 0.13) {
                DanceMotion.Step step = DanceMotion.at(beat, dancer, 1.0F);
                assertTrue(step.lift() >= 0.0F && step.lift() <= 0.2F);
                assertTrue(Math.abs(step.sway()) <= 10.0F && Math.abs(step.twist()) <= 40.0F);
            }
        }
    }

    @Test
    void walkingStopsTheDance() {
        DanceMotion.Step step = DanceMotion.at(0.5, 1, 0.0F);
        assertEquals(0.0F, Math.abs(step.lift()) + Math.abs(step.sway()) + Math.abs(step.twist()));
    }

    @Test
    void neighboursDoNotAllDanceTheSame() {
        assertNotEquals(DanceMotion.at(0.5, 0, 1.0F), DanceMotion.at(0.5, 1, 1.0F));
        assertNotEquals(DanceMotion.at(0.5, 0, 1.0F), DanceMotion.at(0.5, 3, 1.0F));
    }

    @Test
    void beatsFollowTheSong() {
        SongTempo porro = SongTempo.of("musicacriolla:music_disc.porro");
        assertEquals(0.0, porro.beatsAt(porro.firstBeat() * 20.0), 1.0E-9);
        assertEquals(112.0, porro.beatsAt(1200.0 + porro.firstBeat() * 20.0), 1.0E-9);
        assertEquals(SongTempo.of("minecraft:music_disc.cat"), SongTempo.of("x"));
    }
}
