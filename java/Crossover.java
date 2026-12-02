package com.pla.editor;

/** Crossover: 1-Way, 2-Way, 3-Way, 4-Way. Sub, low, mid, high. */
public class Crossover {
    public static final String[] MODES = {"1-Way", "2-Way", "3-Way", "4-Way"};

    public static boolean isLow(int freq, int cutoff) {
        return freq < cutoff;
    }

    public static boolean isHigh(int freq, int cutoff) {
        return freq >= cutoff;
    }
}
