package io.github.alexf6.musicacriolla.block.entity;

import io.github.alexf6.musicacriolla.MusicaCriollaMod;
import io.github.alexf6.musicacriolla.block.ModBlocks;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.entity.BlockEntityType;

/**
 * Registro de {@link BlockEntityType} de {@code musicacriolla}.
 */
public final class ModBlockEntities {

    public static final BlockEntityType<PicoBlockEntity> PICO = Registry.register(
            BuiltInRegistries.BLOCK_ENTITY_TYPE,
            MusicaCriollaMod.id("pico"),
            FabricBlockEntityTypeBuilder.create(PicoBlockEntity::new, ModBlocks.PICO).build()
    );

    public static final BlockEntityType<PanelBlockEntity> PANEL = Registry.register(
            BuiltInRegistries.BLOCK_ENTITY_TYPE,
            MusicaCriollaMod.id("panel"),
            FabricBlockEntityTypeBuilder.create(PanelBlockEntity::new, ModBlocks.PANTALLA_LED, ModBlocks.PENDON).build()
    );

    public static final BlockEntityType<MovingHeadBlockEntity> CABEZA_MOVIL = Registry.register(
            BuiltInRegistries.BLOCK_ENTITY_TYPE,
            MusicaCriollaMod.id("cabeza_movil"),
            FabricBlockEntityTypeBuilder.create(MovingHeadBlockEntity::new, ModBlocks.CABEZA_MOVIL).build()
    );

    public static void init() {
    }

    private ModBlockEntities() {
    }
}
