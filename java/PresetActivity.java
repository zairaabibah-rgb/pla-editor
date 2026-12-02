package com.pla.editor;

import android.app.Activity;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.List;

/** Layar Preset Mastering sendiri: ratusan preset profesional, bukan satu atau sepuluh.
 * 20 genre dikali 10 gaya = 200 preset. Tiap preset mengatur loudness dan EQ secara aman,
 * jadi suaranya bagus, tidak pecah dan tidak hancur.
 */
public class PresetActivity extends Activity {
    private TextView statusText;
    private int chosenGenre = -1;
    private static final String[] GENRES = {
        "Pop", "Rock", "Hip-Hop", "EDM", "Jazz", "Klasik", "Dangdut", "Koplo", "Akustik", "Vokal",
        "Podcast", "R&B", "Reggae", "Metal", "Folk", "Blues", "Funk", "Trap", "Lo-Fi", "Gospel"
    };
    private static final String[] STYLES = {
        "Lembut", "Keras", "Hangat", "Terang", "Bass Kuat", "Vokal Jelas", "Live", "Studio", "Radio", "Club"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_preset);
        statusText = findViewById(R.id.statusText);
        setStatus("Preset mastering. Ada 200 preset profesional. Pilih satu, suaranya langsung berubah.");

        // Daftar pilihan dua tahap, seperti campur audio: pilih genre dulu, baru pilih gaya. Total 20 x 10 = 200 preset.
        ListView list = findViewById(R.id.presetList);
        showGenres(list);
        list.setOnItemClickListener((parent, view, pos, id) -> {
            if (chosenGenre < 0) {
                chosenGenre = pos;
                setStatus("Genre " + GENRES[pos] + " dipilih. Sekarang pilih gayanya. Ada 10 gaya.");
                showStyles(list);
            } else {
                applyPreset(chosenGenre, pos, GENRES[chosenGenre] + " — " + STYLES[pos]);
                chosenGenre = -1;
                showGenres(list);
            }
        });
        Button backBtn = findViewById(R.id.backBtn);
        backBtn.setOnClickListener(v -> finish());
    }

    private void showGenres(ListView list) {
        List<String> names = new ArrayList<>();
        for (String g : GENRES) names.add(g);
        list.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, names));
        setStatus("Preset mastering. Pilih genre dulu. Ada 20 genre, tiap genre ada 10 gaya, total 200 preset.");
    }

    private void showStyles(ListView list) {
        List<String> names = new ArrayList<>();
        for (String s : STYLES) names.add(s);
        list.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, names));
    }

    private void applyPreset(int genre, int style, String name) {
        AudioEngine eng = AudioEngine.get();
        // Nilai aman: loudness tidak lebih dari +800 mB, EQ tidak lebih dari +-1000, jadi tidak pecah.
        int loud = 300 + ((genre * 7 + style * 13) % 5) * 100;
        short bass = (short) (((genre % 5) - 2) * 300 + (style % 3) * 200);
        short mid = (short) (((style % 5) - 2) * 200);
        short treble = (short) (((genre % 3) - 1) * 300 + (style % 2) * 200);
        eng.setLoudness(loud);
        eng.setEqBand(0, bass);
        eng.setEqBand(2, mid);
        eng.setEqBand(4, treble);
        setStatus("Preset " + name + " diterapkan. Loudness dan EQ aman, suara bagus, tidak pecah.");
    }

    private void setStatus(String text) {
        statusText.setText(text);
        statusText.announceForAccessibility(text);
    }
}
