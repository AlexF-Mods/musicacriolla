package io.github.alexf6.musicacriolla.item;

import io.github.alexf6.musicacriolla.logic.NoteMath;
import io.github.alexf6.musicacriolla.sound.ModSounds;
import java.util.List;
import java.util.stream.Stream;
import net.minecraft.sounds.SoundEvent;

/** Instrumentos que se pueden tocar. Añadir uno es añadir una entrada aquí, sus sonidos y sus recursos. */
public enum InstrumentKind {

    ACORDEON("acordeon", true, "low", "high"),
    GAITA("gaita", true, "low", "high"),
    CAJA_VALLENATA("caja_vallenata", false, "bajo", "abierto", "quemado"),
    GUACHARACA("guacharaca", false, "corto", "largo"),
    MARACAS("maracas", false, "suave", "fuerte");

    private static final String[] NOTE_NAMES = {"do", "re", "mi", "fa", "sol", "la", "si"};

    private final String id;
    private final boolean melodic;
    private final List<String> samples;
    private final List<SoundEvent> sounds;

    /** @param samples muestras de grave a aguda; en los de percusión, un golpe por zona de la vista de abajo arriba */
    InstrumentKind(String id, boolean melodic, String... samples) {
        this.id = id;
        this.melodic = melodic;
        this.samples = List.of(samples);
        this.sounds = Stream.of(samples).map(sample -> ModSounds.register("instrument." + id + "." + sample)).toList();
    }

    public String id() {
        return id;
    }

    public boolean melodic() {
        return melodic;
    }

    /** Cuántas notas o golpes distintos tiene. */
    public int notes() {
        return melodic ? NoteMath.MELODIC_NOTES : sounds.size();
    }

    /** Nombre de la nota, sin octava, o del golpe. Sirve para las claves de traducción. */
    public String noteId(int note) {
        return melodic ? NOTE_NAMES[note % NOTE_NAMES.length] : samples.get(note);
    }

    public SoundEvent sound(int note) {
        return sounds.get(melodic ? NoteMath.playback(note).sample() : note);
    }

    public float pitch(int note) {
        return melodic ? NoteMath.playback(note).pitch() : 1.0F;
    }
}
