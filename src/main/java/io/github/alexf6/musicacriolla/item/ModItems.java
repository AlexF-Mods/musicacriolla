package io.github.alexf6.musicacriolla.item;

import io.github.alexf6.musicacriolla.MusicaCriollaMod;
import io.github.alexf6.musicacriolla.block.ModBlocks;
import io.github.alexf6.musicacriolla.sound.ModSounds;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.JukeboxSong;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.block.Block;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

/**
 * Registro de ítems: el Picó, la tarima, los discos de música y los instrumentos.
 */
public final class ModItems {

    private static final List<Item> ALL_ITEMS = new ArrayList<>();
    private static final List<Item> FUNCTIONAL_ITEMS = new ArrayList<>();
    private static final List<Item> DISC_ITEMS = new ArrayList<>();
    private static final List<Item> INSTRUMENT_ITEMS = new ArrayList<>();

    private static final ResourceKey<CreativeModeTab> TAB_KEY = ResourceKey.create(
            Registries.CREATIVE_MODE_TAB,
            MusicaCriollaMod.id("musicacriolla")
    );

    public static final Item PICO = registerBlockItem(ModBlocks.PICO, FUNCTIONAL_ITEMS);

    public static final Item BAFLE_BAJOS = registerBlockItem(ModBlocks.BAFLE_BAJOS, FUNCTIONAL_ITEMS);
    public static final Item BAFLE_MEDIOS = registerBlockItem(ModBlocks.BAFLE_MEDIOS, FUNCTIONAL_ITEMS);
    public static final Item LUCES_PICO = registerBlockItem(ModBlocks.LUCES_PICO, FUNCTIONAL_ITEMS);

    public static final Item TARIMA = registerBlockItem(ModBlocks.TARIMA, FUNCTIONAL_ITEMS);
    public static final Item CERCHA = registerBlockItem(ModBlocks.CERCHA, FUNCTIONAL_ITEMS);
    public static final Item ARCO_CERCHA = registerBlockItem(ModBlocks.ARCO_CERCHA, FUNCTIONAL_ITEMS);
    public static final Item LONA_TARIMA = registerBlockItem(ModBlocks.LONA_TARIMA, FUNCTIONAL_ITEMS);
    public static final Item CABEZA_MOVIL = registerBlockItem(ModBlocks.CABEZA_MOVIL, FUNCTIONAL_ITEMS);
    public static final Item PANTALLA_LED = registerBlockItem(ModBlocks.PANTALLA_LED, FUNCTIONAL_ITEMS);
    public static final Item PENDON = registerBlockItem(ModBlocks.PENDON, FUNCTIONAL_ITEMS);
    public static final Item CONSOLA_DJ = registerBlockItem(ModBlocks.CONSOLA_DJ, FUNCTIONAL_ITEMS);
    public static final Item PLANO_TARIMA = register("plano_tarima", props -> new StageBlueprintItem(props.stacksTo(1)));

    // Discos musicales para el Picó y Tocadiscos vanilla
    public static final Item DISCO_CUMBIA = registerMusicDisc("disco_cumbia", ModSounds.SONG_CUMBIA);
    public static final Item DISCO_VALLENATO = registerMusicDisc("disco_vallenato", ModSounds.SONG_VALLENATO);
    public static final Item DISCO_SALSA = registerMusicDisc("disco_salsa", ModSounds.SONG_SALSA);
    public static final Item DISCO_RAP_LOCAL = registerMusicDisc("disco_rap_local", ModSounds.SONG_RAP_LOCAL);
    public static final Item DISCO_PORRO = registerMusicDisc("disco_porro", ModSounds.SONG_PORRO);
    public static final Item DISCO_CHAMPETA = registerMusicDisc("disco_champeta", ModSounds.SONG_CHAMPETA);
    public static final Item DISCO_MAPALE = registerMusicDisc("disco_mapale", ModSounds.SONG_MAPALE);
    public static final Item DISCO_JOROPO = registerMusicDisc("disco_joropo", ModSounds.SONG_JOROPO);
    public static final Item DISCO_BAMBUCO = registerMusicDisc("disco_bambuco", ModSounds.SONG_BAMBUCO);
    public static final Item DISCO_CURRULAO = registerMusicDisc("disco_currulao", ModSounds.SONG_CURRULAO);

    static {
        ALL_ITEMS.add(PLANO_TARIMA);
        FUNCTIONAL_ITEMS.add(PLANO_TARIMA);
        for (InstrumentKind kind : InstrumentKind.values()) {
            Item item = register(kind.id(), props -> new PlayableInstrumentItem(kind, props.stacksTo(1)));
            ALL_ITEMS.add(item);
            INSTRUMENT_ITEMS.add(item);
        }
    }

    private ModItems() {
    }

    private static Item registerBlockItem(Block block, List<Item> categoryList) {
        ResourceKey<Block> blockKey = BuiltInRegistries.BLOCK.getResourceKey(block).orElseThrow();
        ResourceKey<Item> itemKey = ResourceKey.create(Registries.ITEM, blockKey.identifier());
        Item item = Registry.register(
                BuiltInRegistries.ITEM,
                itemKey,
                new BlockItem(block, new Item.Properties().setId(itemKey).useBlockDescriptionPrefix())
        );
        ALL_ITEMS.add(item);
        categoryList.add(item);
        return item;
    }

    private static Item registerMusicDisc(String name, ResourceKey<JukeboxSong> songKey) {
        Item item = register(
                name,
                props -> new Item(props.stacksTo(1).rarity(Rarity.RARE).jukeboxPlayable(songKey))
        );
        ALL_ITEMS.add(item);
        DISC_ITEMS.add(item);
        return item;
    }

    private static Item register(String name, Function<Item.Properties, Item> factory) {
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, MusicaCriollaMod.id(name));
        return Registry.register(BuiltInRegistries.ITEM, key, factory.apply(new Item.Properties().setId(key)));
    }

    public static void init() {
        Registry.register(
                BuiltInRegistries.CREATIVE_MODE_TAB,
                TAB_KEY,
                FabricCreativeModeTab.builder()
                        .icon(() -> new ItemStack(PICO))
                        .title(Component.translatable("itemGroup.musicacriolla.musicacriolla"))
                        .displayItems((params, output) -> ALL_ITEMS.forEach(output::accept))
                        .build()
        );

        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.FUNCTIONAL_BLOCKS)
                .register(tab -> FUNCTIONAL_ITEMS.forEach(tab::accept));
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.TOOLS_AND_UTILITIES)
                .register(tab -> {
                    DISC_ITEMS.forEach(tab::accept);
                    INSTRUMENT_ITEMS.forEach(tab::accept);
                });
    }
}
