package io.github.alexf6.musicacriolla;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class MusicaCriollaConfigTest {

    @TempDir
    Path dir;

    private MusicaCriollaConfig load() {
        return MusicaCriollaConfig.loadOrCreate(dir.resolve("musicacriolla.json"), dir.resolve("puebloyparamo.json"));
    }

    @Test
    void createsTheFileWithDefaults() {
        assertEquals(MusicaCriollaConfig.defaults(), load());
        assertTrue(Files.exists(dir.resolve("musicacriolla.json")));
    }

    @Test
    void takesTheValuesFromTheOldModOnlyUntilItHasItsOwn() throws IOException {
        Files.writeString(dir.resolve("puebloyparamo.json"), "{\"enablePicoPartyBuff\": false, \"picoAudioRangeBlocks\": 32}");
        assertEquals(new MusicaCriollaConfig(false, 32, 128, 64, true, true, true), load());
        Files.writeString(dir.resolve("puebloyparamo.json"), "{}");
        assertEquals(new MusicaCriollaConfig(false, 32, 128, 64, true, true, true), load());
    }

    @Test
    void brokenFileIsBackedUpAndRegenerated() throws IOException {
        Path file = dir.resolve("musicacriolla.json");
        Files.writeString(file, "{no es json");
        assertEquals(MusicaCriollaConfig.defaults(), load());
        assertEquals("{no es json", Files.readString(dir.resolve("musicacriolla.json.bak")));
        assertEquals(MusicaCriollaConfig.defaults(), load());
    }

    @Test
    void theBandBonusCanBeTurnedOff() throws IOException {
        Files.writeString(dir.resolve("musicacriolla.json"), "{\"enableBandBonus\": false}");
        assertEquals(new MusicaCriollaConfig(true, 48, 128, 64, true, true, false), load());
    }

    @Test
    void outOfRangeValuesAreClamped() {
        assertEquals(new MusicaCriollaConfig(true, 96, 192, 256, true, true, true), new MusicaCriollaConfig(true, 250, 900, 5000, true, true, true));
        assertEquals(new MusicaCriollaConfig(true, 16, 16, 0, true, true, true), new MusicaCriollaConfig(true, -2, -2, -2, true, true, true));
    }
}
