package com.pla.editor;

/** Semua efek audio, supaya suara dan musik jadi bagus. */
public class AudioEffects {
    public static double bassBoost(double sample, double gain) {
        return sample * (1.0 + gain);
    }

    public static double echo(double sample, double delayed) {
        return sample + delayed * 0.3;
    }

    public static double reverb(double sample, double delayed) {
        return sample + delayed * 0.5;
    }
}
