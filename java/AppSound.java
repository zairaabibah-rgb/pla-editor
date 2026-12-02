package com.pla.editor;

import android.content.Context;
import android.media.ToneGenerator;
import android.media.AudioManager;

/** Suara buka aplikasi dan suara saat memproses.
 * Pendek saja, tidak panjang. Tanpa file suara besar.
 */
public class AppSound {
    public static void playOpen(Context context) {
        playBeep(800, 150);
    }

    public static void playProcessing(Context context) {
        playBeep(600, 100);
    }

    public static void playDone(Context context) {
        playBeep(1000, 150);
    }

    private static void playBeep(int freq, int ms) {
        try {
            ToneGenerator tone = new ToneGenerator(AudioManager.STREAM_MUSIC, 80);
            tone.startTone(ToneGenerator.TONE_PROP_BEEP, ms);
            tone.release();
        } catch (Exception e) {
            // Suara gagal tidak boleh menghentikan aplikasi.
        }
    }
}
