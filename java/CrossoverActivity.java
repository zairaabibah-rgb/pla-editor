package com.pla.editor;

import android.app.Activity;
import android.os.Bundle;
import android.widget.Button;
import android.widget.SeekBar;
import android.widget.TextView;

/** Layar Crossover sendiri: pilih 1-Way sampai 4-Way, slider tiap jalur. */
public class CrossoverActivity extends Activity {
    private TextView statusText;
    private int mode = 4;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_crossover);
        statusText = findViewById(R.id.statusText);
        setStatus("Crossover. Pilih mode dulu, lalu geser slider tiap jalur.");

        Button playBtn = findViewById(R.id.playBtn);
        playBtn.setOnClickListener(v -> {
            AudioEngine eng = AudioEngine.get();
            if (eng.isPlaying()) { eng.pause(); setStatus("Audio dijeda."); }
            else { eng.play(); setStatus("Audio sedang diputar."); }
        });
        setModeBtn(R.id.cross1Btn, 1, "Crossover 1-Way dipilih. Hanya slider Sub yang aktif.");
        setModeBtn(R.id.cross2Btn, 2, "Crossover 2-Way dipilih. Slider Low dan High aktif.");
        setModeBtn(R.id.cross3Btn, 3, "Crossover 3-Way dipilih. Slider Low, Mid, dan High aktif.");
        setModeBtn(R.id.cross4Btn, 4, "Crossover 4-Way dipilih. Slider Sub, Low, Mid, dan High aktif.");
        addSlider(R.id.crossSubBar, "Sub", 0);
        addSlider(R.id.crossLowBar, "Low", 1);
        addSlider(R.id.crossMidBar, "Mid", 2);
        addSlider(R.id.crossHighBar, "High", 3);
        applyMode();
        Button backBtn = findViewById(R.id.backBtn);
        backBtn.setOnClickListener(v -> finish());
    }

    private void setModeBtn(int id, int m, String msg) {
        Button b = findViewById(id);
        b.setOnClickListener(v -> { mode = m; applyMode(); setStatus(msg); });
    }

    private void applyMode() {
        findViewById(R.id.crossSubBar).setEnabled(mode == 1 || mode == 4);
        findViewById(R.id.crossLowBar).setEnabled(mode >= 2);
        findViewById(R.id.crossMidBar).setEnabled(mode >= 3);
        findViewById(R.id.crossHighBar).setEnabled(mode >= 2);
    }

    private void addSlider(int id, String name, int band) {
        SeekBar bar = findViewById(id);
        bar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar s, int p, boolean f) {
                AudioEngine.get().setEqBand(band, (short) ((p - 50) * 30));
                setStatus("Crossover " + mode + "-Way, jalur " + name + ": " + p + " persen. Suara langsung berubah.");
            }
            public void onStartTrackingTouch(SeekBar s) {}
            public void onStopTrackingTouch(SeekBar s) {}
        });
    }

    private void setStatus(String text) {
        statusText.setText(text);
        statusText.announceForAccessibility(text);
    }
}
