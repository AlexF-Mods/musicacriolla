package io.github.alexf6.musicacriolla;

import io.github.alexf6.musicacriolla.block.ModBlocks;
import io.github.alexf6.musicacriolla.block.entity.ModBlockEntities;
import io.github.alexf6.musicacriolla.item.ModItems;
import io.github.alexf6.musicacriolla.network.ModNetworking;
import io.github.alexf6.musicacriolla.sound.ModSounds;
import net.fabricmc.api.ModInitializer;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Punto de entrada: el Picó, la tarima, los discos y los instrumentos. */
public class MusicaCriollaMod implements ModInitializer {

    public static final String MOD_ID = "musicacriolla";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        MusicaCriollaConfig.load();
        ModSounds.init();
        ModBlocks.init();
        ModBlockEntities.init();
        ModItems.init();
        ModNetworking.initServer();
        LegacyIds.init();
        LOGGER.info("Música Criolla inicializado correctamente.");
    }

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }
}
