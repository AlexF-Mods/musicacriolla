package io.github.alexf6.musicacriolla.logic;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class NoteMathTest {

    @Test
    void lookingUpPlaysHigherNotes() {
        assertEquals(0, NoteMath.zone(90.0F, NoteMath.MELODIC_NOTES));
        assertEquals(NoteMath.MELODIC_NOTES / 2, NoteMath.zone(0.0F, NoteMath.MELODIC_NOTES));
        assertEquals(NoteMath.MELODIC_NOTES - 1, NoteMath.zone(-90.0F, NoteMath.MELODIC_NOTES));
        int previous = 0;
        for (float angle = 90.0F; angle >= -90.0F; angle -= 0.5F) {
            int zone = NoteMath.zone(angle, NoteMath.MELODIC_NOTES);
            assertTrue(zone == previous || zone == previous + 1, "salto en " + angle);
            previous = zone;
        }
    }

    @Test
    void invalidAnglesStayInRange() {
        for (float angle : new float[]{Float.NaN, Float.POSITIVE_INFINITY, Float.NEGATIVE_INFINITY, 1.0E9F}) {
            int zone = NoteMath.zone(angle, 3);
            assertTrue(zone >= 0 && zone < 3, String.valueOf(angle));
        }
        assertEquals(0, NoteMath.zone(-90.0F, 1));
    }

    @Test
    void degreesFollowTheMajorScale() {
        int[] expected = {0, 2, 4, 5, 7, 9, 11, 12, 14, 16, 17, 19, 21, 23, 24};
        for (int degree = 0; degree < expected.length; degree++) {
            assertEquals(expected[degree], NoteMath.semitones(degree));
        }
    }

    @Test
    void playbackReachesEveryNoteWithoutStretchingTheSampleTooMuch() {
        for (int degree = 0; degree < NoteMath.MELODIC_NOTES; degree++) {
            NoteMath.Playback playback = NoteMath.playback(degree);
            double heard = 5 + 12 * playback.sample() + 12 * Math.log(playback.pitch()) / Math.log(2);
            assertEquals(NoteMath.semitones(degree), heard, 1.0E-4);
            assertTrue(playback.pitch() >= 0.7F && playback.pitch() <= 1.5F, "grado " + degree);
        }
    }
}
