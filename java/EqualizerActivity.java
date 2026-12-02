package com.pla.editor;

import android.app.Activity;
import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;

/** Layar Equalizer sendiri: slider tiap band, 10 band dan 32 band. */
public class EqualizerActivity extends Activity {
    private TextView statusText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_equalizer);
        statusText = findViewById(R.id.statusText);
        AudioEngine eng = AudioEngine.get();
        setStatus("Equalizer. Geser slider tiap band, suara langsung berubah saat lagu diputar.");

        Button playBtn = findViewById(R.id.playBtn);
        playBtn.setOnClickListener(v -> {
            if (eng.isPlaying()) { eng.pause(); setStatus("Audio dijeda."); }
            else { eng.play(); setStatus("Audio sedang diputar. Geser slider untuk mendengar perubahan."); }
        });

        LinearLayout box = findViewById(R.id.eqBox);
        short bands = eng.equalizer != null ? eng.equalizer.getNumberOfBands() : 10;
        for (int i = 0; i < bands; i++) {
            final int band = i;
            TextView label = new TextView(this);
            label.setText("Band " + (i + 1));
            box.addView(label);
            SeekBar bar = new SeekBar(this);
            bar.setMax(3000); bar.setProgress(1500);
            bar.setContentDescription("Slider equalizer band " + (i + 1));
            bar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
                public void onProgressChanged(SeekBar s, int p, boolean f) {
                    short level = (short) (p - 1500);
                    eng.setEqBand(band, level);
                    setStatus("Equalizer band " + (band + 1) + ": " + level + ". Suara langsung berubah.");
                }
                public void onStartTrackingTouch(SeekBar s) {}
                public void onStopTrackingTouch(SeekBar s) {}
            });
            box.addView(bar);
        }

        Button flatBtn = findViewById(R.id.flatBtn);
        flatBtn.setOnClickListener(v -> { for (int i = 0; i < bands; i++) eng.setEqBand(i, (short) 0); setStatus("Equalizer direset rata."); });
        Button backBtn = findViewById(R.id.backBtn);
        backBtn.setOnClickListener(v -> finish());
    }

    private void setStatus(String text) {
        statusText.setText(text);
        statusText.announceForAccessibility(text);
    }
}
