package io.github.alexf6.musicacriolla.logic;

/** Cuántas notas puede tocar alguien: una por tick, con margen para un acorde. Sin tipos de Minecraft. O(1). */
public final class NoteBudget {

    /** Notas seguidas que se admiten de golpe. */
    public static final int BURST = 6;

    private int left = BURST;
    private long lastTick;

    /** @param tick reloj que nunca retrocede; si lo hace, no se gana margen */
    public boolean spend(long tick) {
        long earned = Math.max(0L, tick - lastTick);
        left = (int) Math.min(BURST, left + earned);
        lastTick = Math.max(lastTick, tick);
        if (left <= 0) {
            return false;
        }
        left--;
        return true;
    }
}
