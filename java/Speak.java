package com.pla.editor;

import android.content.Context;
import android.speech.tts.TextToSpeech;
import java.util.Locale;

/** Suara pengumuman di dalam aplikasi, supaya tiap tombol terasa bereaksi. */
public class Speak {
    private static TextToSpeech tts;

    public static void say(Context ctx, String text) {
        if (tts == null) {
            tts = new TextToSpeech(ctx.getApplicationContext(), status -> {
                if (status == TextToSpeech.SUCCESS) {
                    tts.setLanguage(new Locale("id", "ID"));
                    tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "pla");
                }
            });
        } else {
            tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "pla");
        }
    }
}
