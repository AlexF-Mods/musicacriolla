package io.github.alexf6.musicacriolla;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import io.github.alexf6.musicacriolla.logic.SongTempo;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

/** Referencias rotas entre modelos, texturas y traducciones: se detectan aquí, no jugando. */
class ResourcesTest {

    private static final String ID = "musicacriolla";
    private static final Path ROOT = Path.of("src/main/resources");
    private static final Path ASSETS = ROOT.resolve("assets/" + ID);
    /** "OggS" en little endian. */
    private static final int OGG_PAGE = 0x5367674F;
    /** Tras la cabecera de la primera página, de 28 bytes, empieza la identificación de Vorbis. */
    private static final int FIRST_PACKET = 28;
    private static final Pattern REFERENCE = Pattern.compile("\"" + ID + ":((?:block|item)/[a-z0-9_/]+)\"");

    @Test
    void everyModelAndTextureReferenceExists() throws IOException {
        List<String> missing = new ArrayList<>();
        for (String folder : List.of("items", "blockstates", "models")) {
            for (Path file : jsonFiles(ASSETS.resolve(folder))) {
                Matcher m = REFERENCE.matcher(Files.readString(file));
                while (m.find()) {
                    if (!Files.exists(ASSETS.resolve("models/" + m.group(1) + ".json"))
                            && !Files.exists(ASSETS.resolve("textures/" + m.group(1) + ".png"))) {
                        missing.add(file + " -> " + m.group(1));
                    }
                }
            }
        }
        assertEquals(List.of(), missing);
    }

    @Test
    void everyItemHasANameAndAllLanguagesShareTheSameKeys() throws IOException {
        Set<String> base = keys(ASSETS.resolve("lang/en_us.json"));
        for (Path file : jsonFiles(ASSETS.resolve("lang"))) {
            assertEquals(base, keys(file), file.toString());
        }
        for (Path file : jsonFiles(ASSETS.resolve("items"))) {
            String name = file.getFileName().toString().replace(".json", "");
            assertTrue(base.contains("item." + ID + "." + name) || base.contains("block." + ID + "." + name), name);
        }
    }

    /** Desde 26.3 la lluvia usa esta etiqueta, no la forma del bloque. Todos los bloques de este mod la detienen. */
    @Test
    void rainDoesNotFallThroughAnyBlock() throws IOException {
        String tag = Files.readString(ROOT.resolve("data/minecraft/tags/block/blocks_motion_no_leaves.json"));
        for (Path file : jsonFiles(ASSETS.resolve("blockstates"))) {
            String name = file.getFileName().toString().replace(".json", "");
            assertTrue(tag.contains("\"" + ID + ":" + name + "\""), name);
        }
    }

    @Test
    void everyBlockDropsSomething() throws IOException {
        for (Path file : jsonFiles(ASSETS.resolve("blockstates"))) {
            assertTrue(Files.exists(ROOT.resolve("data/" + ID + "/loot_table/blocks/" + file.getFileName())), file.toString());
        }
    }

    @Test
    void everySoundHasItsFileAndSubtitle() throws IOException {
        Set<String> texts = keys(ASSETS.resolve("lang/en_us.json"));
        JsonObject events = JsonParser.parseString(Files.readString(ASSETS.resolve("sounds.json"))).getAsJsonObject();
        for (String event : events.keySet()) {
            JsonObject definition = events.getAsJsonObject(event);
            for (JsonElement sound : definition.getAsJsonArray("sounds")) {
                String name = sound.isJsonObject() ? sound.getAsJsonObject().get("name").getAsString() : sound.getAsString();
                assertTrue(Files.exists(ASSETS.resolve("sounds/" + name.replace(ID + ":", "") + ".ogg")), name);
            }
            if (definition.has("subtitle")) {
                assertTrue(texts.contains(definition.get("subtitle").getAsString()), event);
            }
        }
    }

    @Test
    void everyDiscHasASongWithItsRealLength() throws IOException {
        for (Path file : jsonFiles(ROOT.resolve("data/" + ID + "/jukebox_song"))) {
            JsonObject song = JsonParser.parseString(Files.readString(file)).getAsJsonObject();
            String name = file.getFileName().toString().replace(".json", "");
            assertEquals(oggSeconds(ASSETS.resolve("sounds/music_disc/" + name + ".ogg")),
                    song.get("length_in_seconds").getAsDouble(), 0.1, name);
            assertTrue(Files.exists(ASSETS.resolve("items/disco_" + name + ".json")), name);
            assertNotEquals(SongTempo.of("otra"), SongTempo.of(ID + ":music_disc." + name), "sin pulso de baile: " + name);
        }
    }

    @Test
    void everyAdvancementIsTranslated() throws IOException {
        Set<String> texts = keys(ASSETS.resolve("lang/en_us.json"));
        for (Path file : jsonFiles(ROOT.resolve("data/" + ID + "/advancement"))) {
            String name = file.getFileName().toString().replace(".json", "");
            assertTrue(texts.contains("advancements." + ID + "." + name + ".title"), name);
            assertTrue(texts.contains("advancements." + ID + "." + name + ".description"), name);
        }
    }

    /** Duración de un Ogg Vorbis: la posición, en muestras, de su última página entre la frecuencia de muestreo. */
    private static double oggSeconds(Path file) throws IOException {
        ByteBuffer data = ByteBuffer.wrap(Files.readAllBytes(file)).order(ByteOrder.LITTLE_ENDIAN);
        int lastPage = data.capacity() - 4;
        while (data.getInt(lastPage) != OGG_PAGE) {
            lastPage--;
        }
        return data.getLong(lastPage + 6) / (double) data.getInt(FIRST_PACKET + 12);
    }

    private static Set<String> keys(Path file) throws IOException {
        return JsonParser.parseString(Files.readString(file)).getAsJsonObject().keySet();
    }

    private static List<Path> jsonFiles(Path folder) throws IOException {
        if (!Files.exists(folder)) {
            return List.of();
        }
        try (Stream<Path> files = Files.walk(folder)) {
            return files.filter(f -> f.toString().endsWith(".json")).toList();
        }
    }
}
