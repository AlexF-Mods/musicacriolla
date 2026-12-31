package io.github.alexf6.musicacriolla.logic;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Quiénes están tocando juntos: dos o más músicos cercanos, con instrumentos distintos y sin parar. Sin tipos de
 * Minecraft.
 *
 * @param <K> identidad de cada músico
 */
public final class Band<K> {

    /** Distancia entre músicos, en bloques. */
    public static final double RANGE = 12.0;
    /** Notas que hay que tocar dentro de la ventana para contar como músico. */
    public static final int NOTES = 4;
    /** Ventana, en ticks. */
    public static final int WINDOW = 120;

    /** Dónde está un músico. {@code place} es el mundo. */
    public record Spot(Object place, double x, double y, double z) {

        boolean isNear(Spot other) {
            double dx = x - other.x;
            double dy = y - other.y;
            double dz = z - other.z;
            return place.equals(other.place) && dx * dx + dy * dy + dz * dz <= RANGE * RANGE;
        }
    }

    private static final class Musician {
        private final String instrument;
        private final long[] ticks = new long[NOTES];
        private int count;
        private Spot spot;

        private Musician(String instrument) {
            this.instrument = instrument;
        }

        private void play(long tick, Spot spot) {
            this.ticks[count++ % NOTES] = tick;
            this.spot = spot;
        }

        private long latest() {
            return ticks[(count - 1) % NOTES];
        }

        /** La posición que se escribiría ahora guarda la nota más vieja de las últimas {@link #NOTES}. */
        private boolean isPlaying(long tick) {
            return count >= NOTES && tick - ticks[count % NOTES] <= WINDOW;
        }
    }

    private final Map<K, Musician> musicians = new HashMap<>();

    /**
     * Anota una nota. O(músicos).
     *
     * @return quienes forman banda con {@code who}, incluido; vacío si toca solo
     */
    public List<K> play(K who, String instrument, Spot spot, long tick) {
        musicians.values().removeIf(musician -> tick - musician.latest() > WINDOW);
        Musician self = musicians.get(who);
        if (self == null || !self.instrument.equals(instrument)) {
            self = new Musician(instrument);
            musicians.put(who, self);
        }
        self.play(tick, spot);
        if (!self.isPlaying(tick)) {
            return List.of();
        }
        List<Map.Entry<K, Musician>> near = musicians.entrySet().stream()
                .filter(entry -> entry.getValue().isPlaying(tick) && entry.getValue().spot.isNear(spot)).toList();
        Set<String> instruments = new HashSet<>();
        near.forEach(entry -> instruments.add(entry.getValue().instrument));
        return instruments.size() < 2 ? List.of() : near.stream().map(Map.Entry::getKey).toList();
    }

    public void forget(K who) {
        musicians.remove(who);
    }

    public void clear() {
        musicians.clear();
    }
}
