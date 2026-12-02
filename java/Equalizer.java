package com.pla.editor;

/** Equalizer lengkap: pilih 10 band sampai 32 band. */
public class Equalizer {
    public static final int[] BANDS_10 = {31, 62, 125, 250, 500, 1000, 2000, 4000, 8000, 16000};
    public static final int[] BANDS_32 = {20, 25, 31, 40, 50, 63, 80, 100, 125, 160, 200, 250, 315, 400, 500, 630, 800, 1000, 1250, 1600, 2000, 2500, 3150, 4000, 5000, 6300, 8000, 10000, 12500, 16000, 20000, 22000};

    public static int[] bandsFor(int count) {
        if (count == 10) return BANDS_10;
        return BANDS_32;
    }
}
