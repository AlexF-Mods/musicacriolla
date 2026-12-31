package io.github.alexf6.musicacriolla.logic;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Melodía corta para aprender a tocar. Composiciones originales de este repositorio. Sin tipos de Minecraft.
 *
 * @param notes  grados de la escala, como en {@link NoteMath}
 * @param starts pulso en que empieza cada nota
 * @param beats  duración total, en pulsos
 */
public record Tune(List<Integer> notes, List<Double> starts, double beats, double beatsPerMinute) {

    private static final double MILLIS_PER_MINUTE = 60_000.0;

    /** Por instrumento. Cada nota es {@code grado:pulsos}. */
    private static final Map<String, Tune> TUNES = Map.of(
            "acordeon", parse(112.0,
                    "9:.5 11:.5 11:.5 12:.5 11:.5 9:.5 7:1 8:.5 10:.5 10:.5 11:.5 10:.5 8:.5 6:1 "
                    + "8:.5 10:.5 11:.5 13:.5 12:.5 10:.5 8:1 9:.5 8:.5 7:.5 9:.5 7:2 "
                    + "12:.5 12:.5 10:.5 12:.5 11:1 9:1 10:.5 10:.5 8:.5 10:.5 9:1 7:1 "
                    + "10:.5 8:.5 6:.5 8:.5 7:2"),
            "gaita", parse(96.0,
                    "5:1 7:.5 8:.5 9:1.5 8:.5 9:.5 11:.5 9:.5 8:.5 7:2 8:1 9:.5 8:.5 7:.5 5:.5 4:1 5:2 9:1 11:1 "
                    + "12:1 11:.5 12:.5 11:.5 9:.5 8:1 9:.5 11:.5 9:.5 8:.5 7:1 8:1 9:.5 8:.5 7:.5 4:.5 5:2"));

    /** @param instrument id del instrumento; los de percusión no tienen melodía */
    public static Optional<Tune> of(String instrument) {
        return Optional.ofNullable(TUNES.get(instrument));
    }

    static Tune parse(double beatsPerMinute, String text) {
        List<Integer> notes = new ArrayList<>();
        List<Double> starts = new ArrayList<>();
        double beat = 0.0;
        for (String token : text.trim().split("\\s+")) {
            int colon = token.indexOf(':');
            notes.add(Integer.parseInt(token.substring(0, colon)));
            starts.add(beat);
            beat += Double.parseDouble(token.substring(colon + 1));
        }
        return new Tune(List.copyOf(notes), List.copyOf(starts), beat, beatsPerMinute);
    }

    public int size() {
        return notes.size();
    }

    /** Milisegundos desde el comienzo hasta la nota {@code index}, o hasta el final si ya no hay más. O(1). */
    public double startMillis(int index) {
        return (index < starts.size() ? starts.get(index) : beats) * MILLIS_PER_MINUTE / beatsPerMinute;
    }
}
