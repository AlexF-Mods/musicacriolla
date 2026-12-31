package io.github.alexf6.musicacriolla.sound;

import io.github.alexf6.musicacriolla.MusicaCriollaMod;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.JukeboxSong;

/**
 * Registro de eventos de sonido personalizados y claves de {@link JukeboxSong}
 * para las canciones del mod.
 */
public final class ModSounds {

    public static final SoundEvent MUSIC_CUMBIA = register("music_disc.cumbia");
    public static final SoundEvent MUSIC_VALLENATO = register("music_disc.vallenato");
    public static final SoundEvent MUSIC_SALSA = register("music_disc.salsa");
    public static final SoundEvent MUSIC_RAP_LOCAL = register("music_disc.rap_local");
    public static final SoundEvent MUSIC_PORRO = register("music_disc.porro");
    public static final SoundEvent MUSIC_CHAMPETA = register("music_disc.champeta");
    public static final SoundEvent MUSIC_MAPALE = register("music_disc.mapale");
    public static final SoundEvent MUSIC_JOROPO = register("music_disc.joropo");
    public static final SoundEvent MUSIC_BAMBUCO = register("music_disc.bambuco");
    public static final SoundEvent MUSIC_CURRULAO = register("music_disc.currulao");

    public static final ResourceKey<JukeboxSong> SONG_CUMBIA = songKey("cumbia");
    public static final ResourceKey<JukeboxSong> SONG_VALLENATO = songKey("vallenato");
    public static final ResourceKey<JukeboxSong> SONG_SALSA = songKey("salsa");
    public static final ResourceKey<JukeboxSong> SONG_RAP_LOCAL = songKey("rap_local");
    public static final ResourceKey<JukeboxSong> SONG_PORRO = songKey("porro");
    public static final ResourceKey<JukeboxSong> SONG_CHAMPETA = songKey("champeta");
    public static final ResourceKey<JukeboxSong> SONG_MAPALE = songKey("mapale");
    public static final ResourceKey<JukeboxSong> SONG_JOROPO = songKey("joropo");
    public static final ResourceKey<JukeboxSong> SONG_BAMBUCO = songKey("bambuco");
    public static final ResourceKey<JukeboxSong> SONG_CURRULAO = songKey("currulao");

    public static SoundEvent register(String path) {
        Identifier id = MusicaCriollaMod.id(path);
        return Registry.register(BuiltInRegistries.SOUND_EVENT, id, SoundEvent.createVariableRangeEvent(id));
    }

    private static ResourceKey<JukeboxSong> songKey(String name) {
        return ResourceKey.create(Registries.JUKEBOX_SONG, MusicaCriollaMod.id(name));
    }

    public static void init() {
        // Dispara inicialización estática de SoundEvents y claves de JukeboxSong.
    }

    private ModSounds() {
    }
}
