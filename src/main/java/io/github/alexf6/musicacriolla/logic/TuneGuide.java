package io.github.alexf6.musicacriolla.logic;

/** Sigue a quien aprende una melodía: avanza con la nota correcta y espera si se equivoca. Sin tipos de Minecraft. O(1). */
public final class TuneGuide {

    private final Tune tune;
    private int position;
    private int misses;

    public TuneGuide(Tune tune) {
        this.tune = tune;
    }

    /** @return si era la nota que tocaba */
    public boolean press(int note) {
        if (isFinished()) {
            return false;
        }
        if (tune.notes().get(position) != note) {
            misses++;
            return false;
        }
        position++;
        return true;
    }

    /** La nota que sigue, o {@code -1} si ya terminó. */
    public int expected() {
        return isFinished() ? -1 : tune.notes().get(position);
    }

    public boolean isFinished() {
        return position >= tune.size();
    }

    public int position() {
        return position;
    }

    public int misses() {
        return misses;
    }
}
