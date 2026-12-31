package io.github.alexf6.musicacriolla.logic;

import java.util.Map;

/**
 * Pulso de baile de una canción, medido sobre la grabación. Sin tipos de Minecraft.
 *
 * @param beatsPerMinute pulsos de baile por minuto; en la salsa, la mitad del tempo, que es como se
 *                       baila; en joropo, bambuco y currulao, la negra con puntillo del 6/8
 * @param firstBeat      segundo en que cae el primer pulso
 */
public record SongTempo(double beatsPerMinute, double firstBeat) {

    private static final double TICKS_PER_MINUTE = 1200.0;
    private static final double TICKS_PER_SECOND = 20.0;

    /** Para los discos de vanilla y de otros mods. */
    private static final SongTempo DEFAULT = new SongTempo(100.0, 0.0);

    private static final Map<String, SongTempo> SONGS = Map.of(
            "musicacriolla:music_disc.cumbia", new SongTempo(97.95, 0.013),
            "musicacriolla:music_disc.vallenato", new SongTempo(125.96, 0.039),
            "musicacriolla:music_disc.porro", new SongTempo(112.0, 0.007),
            "musicacriolla:music_disc.champeta", new SongTempo(104.01, 0.572),
            "musicacriolla:music_disc.mapale", new SongTempo(141.04, 0.284),
            "musicacriolla:music_disc.salsa", new SongTempo(91.98, 0.279),
            "musicacriolla:music_disc.rap_local", new SongTempo(91.96, 0.352),
            "musicacriolla:music_disc.joropo", new SongTempo(124.0, 0.0),
            "musicacriolla:music_disc.bambuco", new SongTempo(96.0, 0.0),
            "musicacriolla:music_disc.currulao", new SongTempo(112.0, 0.0));

    /** @param soundId id completo del sonido, como {@code musicacriolla:music_disc.cumbia} */
    public static SongTempo of(String soundId) {
        return SONGS.getOrDefault(soundId, DEFAULT);
    }

    /** Pulsos transcurridos; los enteros caen justo en el golpe. */
    public double beatsAt(double ticks) {
        return (ticks - firstBeat * TICKS_PER_SECOND) * beatsPerMinute / TICKS_PER_MINUTE;
    }
}
