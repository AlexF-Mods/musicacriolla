package io.github.alexf6.musicacriolla;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import net.fabricmc.loader.api.FabricLoader;

/**
 * Configuración de {@code musicacriolla} ({@code config/musicacriolla.json}). Los valores fuera de rango se corrigen al construirla.
 * <p>
 * Estas opciones vivían en {@code config/puebloyparamo.json}: una clave que falte aquí toma el valor que tuviera allí.
 */
public record MusicaCriollaConfig(
        boolean enablePicoPartyBuff,
        int picoAudioRangeBlocks,
        int picoMaxRangeBlocks,
        int picoMaxModules,
        boolean enableStageBlueprint,
        boolean enableDancing,
        boolean enableBandBonus
) {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final String FILE_NAME = "musicacriolla.json";
    private static final String LEGACY_FILE_NAME = "puebloyparamo.json";

    public MusicaCriollaConfig {
        picoAudioRangeBlocks = Math.clamp(picoAudioRangeBlocks, 16, 96);
        picoMaxRangeBlocks = Math.clamp(picoMaxRangeBlocks, picoAudioRangeBlocks, 192);
        picoMaxModules = Math.clamp(picoMaxModules, 0, 256);
    }

    public static MusicaCriollaConfig defaults() {
        return new MusicaCriollaConfig(true, 48, 128, 64, true, true, true);
    }

    public static MusicaCriollaConfig get() {
        return Holder.instance;
    }

    public static void load() {
        Path dir = FabricLoader.getInstance().getConfigDir();
        Holder.instance = loadOrCreate(dir.resolve(FILE_NAME), dir.resolve(LEGACY_FILE_NAME));
    }

    /** Lee {@code path} y lo reescribe saneado. Si está dañado, lo guarda como {@code .bak} y lo regenera. */
    static MusicaCriollaConfig loadOrCreate(Path path, Path legacyPath) {
        MusicaCriollaConfig config = defaults();
        try {
            config = read(legacyPath, config);
        } catch (IOException | JsonParseException e) {
            MusicaCriollaMod.LOGGER.warn("No se pudo leer {}; no se migran sus valores.", legacyPath, e);
        }
        try {
            config = read(path, config);
        } catch (IOException | JsonParseException e) {
            MusicaCriollaMod.LOGGER.warn("Configuración dañada en {}; se guarda como .bak y se regenera.", path, e);
            backup(path);
        }
        write(path, config);
        return config;
    }

    private static MusicaCriollaConfig read(Path path, MusicaCriollaConfig fallback) throws IOException {
        if (!Files.exists(path)) {
            return fallback;
        }
        try (Reader reader = Files.newBufferedReader(path)) {
            Raw raw = GSON.fromJson(reader, Raw.class);
            return raw == null ? fallback : raw.over(fallback);
        }
    }

    private static void backup(Path path) {
        try {
            Files.copy(path, path.resolveSibling(path.getFileName() + ".bak"), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            MusicaCriollaMod.LOGGER.warn("No se pudo respaldar {}", path, e);
        }
    }

    private static void write(Path path, MusicaCriollaConfig config) {
        try {
            Files.createDirectories(path.toAbsolutePath().getParent());
            try (Writer writer = Files.newBufferedWriter(path)) {
                GSON.toJson(config, writer);
            }
        } catch (IOException e) {
            MusicaCriollaMod.LOGGER.warn("No se pudo guardar {}", path, e);
        }
    }

    private static final class Holder {
        private static volatile MusicaCriollaConfig instance = defaults();
    }

    /** Claves tal como vienen en el JSON; {@code null} si faltan. */
    private static final class Raw {
        Boolean enablePicoPartyBuff;
        Integer picoAudioRangeBlocks;
        Integer picoMaxRangeBlocks;
        Integer picoMaxModules;
        Boolean enableStageBlueprint;
        Boolean enableDancing;
        Boolean enableBandBonus;

        MusicaCriollaConfig over(MusicaCriollaConfig base) {
            return new MusicaCriollaConfig(
                    enablePicoPartyBuff != null ? enablePicoPartyBuff : base.enablePicoPartyBuff,
                    picoAudioRangeBlocks != null ? picoAudioRangeBlocks : base.picoAudioRangeBlocks,
                    picoMaxRangeBlocks != null ? picoMaxRangeBlocks : base.picoMaxRangeBlocks,
                    picoMaxModules != null ? picoMaxModules : base.picoMaxModules,
                    enableStageBlueprint != null ? enableStageBlueprint : base.enableStageBlueprint,
                    enableDancing != null ? enableDancing : base.enableDancing,
                    enableBandBonus != null ? enableBandBonus : base.enableBandBonus);
        }
    }
}
