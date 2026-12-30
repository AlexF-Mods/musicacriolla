package io.github.alexf6.musicacriolla.block.entity;

import io.github.alexf6.musicacriolla.MusicaCriollaMod;
import io.github.alexf6.musicacriolla.block.ModBlocks;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.entity.BlockEntityType;

/**
 * Registro de {@link BlockEntityType} de {@code musicacriolla} (Picó).
 */
public final class ModBlockEntities {

    public static final BlockEntityType<PicoBlockEntity> PICO = Registry.register(
            BuiltInRegistries.BLOCK_ENTITY_TYPE,
            MusicaCriollaMod.id("pico"),
            FabricBlockEntityTypeBuilder.create(PicoBlockEntity::new, ModBlocks.PICO).build()
    );

    public static void init() {
    }

    private ModBlockEntities() {
    }
}
