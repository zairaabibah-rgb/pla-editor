package com.pla.editor;

/** Campur musik dan vokal jadi satu, di HP. */
public class AudioMixer {
    public static double mix(double music, double voice) {
        return music * 0.5 + voice * 1.0;
    }
}
