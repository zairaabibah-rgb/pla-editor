package com.pla.editor;

/** Mastering: preset Streaming, Radio, CD, Lembut, Keras, Vokal Jelas.
 * Ada slider loudness, kompresi, dan limiter.
 */
public class Mastering {
    public static final String[] PRESETS = {"Streaming", "Radio", "CD", "Lembut", "Keras", "Vokal Jelas"};

    public static double applyLimiter(double sample, double limit) {
        if (sample > limit) return limit;
        if (sample < -limit) return -limit;
        return sample;
    }
}
