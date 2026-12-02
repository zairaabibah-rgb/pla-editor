package com.pla.editor;

/** Edit audio Android lengkap, file terpisah per tindakan.
 * Potong, volume, fade, cepat/lambat, normalisasi, hilangkan noise.
 */
public class AudioEditor {
    public static double changeVolume(double sample, double volume) {
        return sample * volume;
    }

    public static double fadeIn(double sample, double progress) {
        return sample * progress;
    }

    public static double fadeOut(double sample, double progress) {
        return sample * (1.0 - progress);
    }
}
