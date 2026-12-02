package com.pla.editor;

/** Preset equalizer: Flat, Rock, Pop, Jazz, Klasik, Bass, Treble, Vokal, Dance, Akustik. */
public class EqualizerPresets {
    public static final String[] NAMES = {"Flat", "Rock", "Pop", "Jazz", "Klasik", "Bass", "Treble", "Vokal", "Dance", "Akustik"};

    public static double[] preset10(String name) {
        switch (name) {
            case "Rock": return new double[]{5, 4, 3, 0, -2, -1, 2, 4, 5, 6};
            case "Bass": return new double[]{8, 7, 6, 4, 2, 0, -1, -1, 0, 0};
            case "Vokal": return new double[]{-2, -1, 0, 2, 4, 5, 4, 2, 1, 0};
            default: return new double[]{0, 0, 0, 0, 0, 0, 0, 0, 0, 0};
        }
    }
}
