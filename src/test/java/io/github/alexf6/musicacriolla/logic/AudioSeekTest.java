package io.github.alexf6.musicacriolla.logic;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class AudioSeekTest {

    @Test
    void convertsTicksToBytes() {
        assertEquals(0, AudioSeek.bytesFor(0, 44100.0F, 2));
        assertEquals(88200, AudioSeek.bytesFor(20, 44100.0F, 2));
        assertEquals(176400, AudioSeek.bytesFor(20, 44100.0F, 4));
    }

    @Test
    void neverSplitsAFrame() {
        for (int ticks = 0; ticks < 200; ticks++) {
            assertEquals(0, AudioSeek.bytesFor(ticks, 22050.0F, 4) % 4);
        }
    }

    @Test
    void survivesNegativeAndHugeTimes() {
        assertEquals(0, AudioSeek.bytesFor(-5, 44100.0F, 2));
        assertEquals((long) (Integer.MAX_VALUE / 20.0 * 48000.0) * 4, AudioSeek.bytesFor(Integer.MAX_VALUE, 48000.0F, 4));
    }
}
