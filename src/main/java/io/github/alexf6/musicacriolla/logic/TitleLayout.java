package io.github.alexf6.musicacriolla.logic;

import java.util.List;
import java.util.function.ToIntFunction;

/** Elige en cuántas líneas cabe más grande un título. Sin tipos de Minecraft. */
public final class TitleLayout {

    /** @param scale bloques por píxel de letra */
    public record Fit(List<String> lines, double scale) {
    }

    private TitleLayout() {
    }

    /**
     * Prueba el título en 1, 2 y 3 líneas, cortando solo entre palabras. O(palabras²).
     *
     * @param width      ancho disponible, en bloques
     * @param height     alto disponible, en bloques
     * @param lineHeight alto de una línea, en píxeles
     * @param measure    ancho de un texto, en píxeles
     */
    public static Fit fit(String title, double width, double height, int lineHeight, ToIntFunction<String> measure) {
        String[] words = title.strip().split("\\s+");
        Fit best = fitOf(List.of(String.join(" ", words)), width, height, lineHeight, measure);
        for (int i = 1; i < words.length; i++) {
            Fit two = fitOf(List.of(join(words, 0, i), join(words, i, words.length)), width, height, lineHeight, measure);
            best = larger(best, two);
            for (int j = i + 1; j < words.length; j++) {
                best = larger(best, fitOf(List.of(join(words, 0, i), join(words, i, j), join(words, j, words.length)),
                        width, height, lineHeight, measure));
            }
        }
        return best;
    }

    private static Fit larger(Fit a, Fit b) {
        return b.scale > a.scale ? b : a;
    }

    private static String join(String[] words, int from, int to) {
        return String.join(" ", List.of(words).subList(from, to));
    }

    private static Fit fitOf(List<String> lines, double width, double height, int lineHeight, ToIntFunction<String> measure) {
        int widest = Math.max(1, lines.stream().mapToInt(measure).max().orElse(1));
        return new Fit(lines, Math.min(width / widest, height / (lines.size() * lineHeight)));
    }
}
