package io.github.alexf6.musicacriolla;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;

/**
 * Ids que este contenido tenía cuando vivía en otro mod. Los alias hacen que los mundos guardados con el id viejo
 * carguen el nuevo; al volver a guardar queda escrito el nuevo. No se deben quitar.
 */
final class LegacyIds {

    private LegacyIds() {
    }

    /** Llamar después de registrar todo el contenido. */
    static void init() {
        alias(BuiltInRegistries.BLOCK, "puebloyparamo",
                "pico");
        alias(BuiltInRegistries.BLOCK_ENTITY_TYPE, "puebloyparamo",
                "pico");
        alias(BuiltInRegistries.ITEM, "puebloyparamo",
                "pico",
                "disco_cumbia",
                "disco_vallenato",
                "disco_salsa",
                "disco_rap_local");
    }

    private static void alias(Registry<?> registry, String oldNamespace, String... paths) {
        for (String path : paths) {
            registry.addAlias(
                    Identifier.fromNamespaceAndPath(oldNamespace, path),
                    Identifier.fromNamespaceAndPath(MusicaCriollaMod.MOD_ID, path));
        }
    }
}
