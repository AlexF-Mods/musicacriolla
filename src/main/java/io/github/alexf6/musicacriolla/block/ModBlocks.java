package io.github.alexf6.musicacriolla.block;

import io.github.alexf6.musicacriolla.MusicaCriollaMod;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

import java.util.function.Function;

/**
 * Registro centralizado de bloques de {@code musicacriolla}.
 */
public final class ModBlocks {

    public static final Block PICO = register(
            "pico",
            PicoBlock::new,
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_CYAN)
                    .strength(2.0F, 6.0F)
                    .sound(SoundType.WOOD)
    );

    public static final Block BAFLE_BAJOS = register("bafle_bajos", p -> new BassSpeakerBlock(4, p), speaker());
    public static final Block BAFLE_MEDIOS = register("bafle_medios", p -> new PicoModuleBlock(3, p), speaker());
    public static final Block LUCES_PICO = register("luces_pico", PicoLightsBlock::new, speaker()
            .sound(SoundType.METAL)
            .noOcclusion()
            .lightLevel(state -> state.getValue(PicoModuleBlock.PLAYING) ? 13 : 0));

    private static BlockBehaviour.Properties speaker() {
        return BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_PURPLE).strength(2.0F, 6.0F).sound(SoundType.WOOD);
    }

    private static Block register(
            String name,
            Function<BlockBehaviour.Properties, Block> factory,
            BlockBehaviour.Properties properties
    ) {
        ResourceKey<Block> key = ResourceKey.create(Registries.BLOCK, MusicaCriollaMod.id(name));
        Block block = factory.apply(properties.setId(key));
        return Registry.register(BuiltInRegistries.BLOCK, key, block);
    }

    public static void init() {
        // Dispara inicialización estática de bloques.
        Blocks.AIR.defaultBlockState();
    }

    private ModBlocks() {
    }
}
