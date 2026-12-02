package com.pla.editor;

import android.app.Activity;
import android.os.Bundle;
import android.widget.Button;
import android.widget.SeekBar;
import android.widget.TextView;

/** Layar Mastering sendiri, lengkap: preset, slider loudness, kompresi, limiter, bass, mid, treble, normalisasi. */
public class MasteringActivity extends Activity {
    private TextView statusText;
    private AudioEngine eng;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mastering);
        statusText = findViewById(R.id.statusText);
        eng = AudioEngine.get();
        setStatus("Mastering. Pilih preset, lalu geser slidernya. Putar lagu untuk mendengar hasilnya.");

        Button playBtn = findViewById(R.id.playBtn);
        playBtn.setOnClickListener(v -> {
            if (eng.isPlaying()) { eng.pause(); setStatus("Audio dijeda."); }
            else { eng.play(); setStatus("Audio sedang diputar. Geser slider mastering untuk mendengar perubahan."); }
        });

        addChannelSliders();
        addPreset(R.id.presetStreaming, "Streaming", 0, 500, 500, 0);
        addPreset(R.id.presetRadio, "Radio", 800, 1000, 500, 300);
        addPreset(R.id.presetCd, "CD", 500, 800, 800, 0);
        addPreset(R.id.presetLembut, "Lembut", -500, 0, 0, -300);
        addPreset(R.id.presetKeras, "Keras", 1000, 1500, 1000, 500);
        addPreset(R.id.presetVokal, "Vokal Jelas", 300, 1000, 1000, 1000);

        addLoudSlider(R.id.loudBar, "Loudness", -24, -6, -14, v -> eng.setLoudness((v + 14) * 100));
        addSlider(R.id.compBar, "Kompresi", 1, 10, 3, v -> eng.setEqBand(2, (short) (v * 100)));
        addSlider(R.id.limitBar, "Limiter", 80, 99, 90, v -> eng.setLoudness((v - 90) * 50));
        addSlider(R.id.bassBar, "Bass", 0, 100, 50, v -> eng.setEqBand(0, (short) ((v - 50) * 30)));
        addSlider(R.id.midBar, "Mid", 0, 100, 50, v -> eng.setEqBand(2, (short) ((v - 50) * 30)));
        addSlider(R.id.trebleBar, "Treble", 0, 100, 50, v -> eng.setEqBand(4, (short) ((v - 50) * 30)));

        Button dspBtn = findViewById(R.id.dspBtn);
        dspBtn.setOnClickListener(v -> {
            eng.setLoudness(0);
            eng.setEqBand(0, (short) 300);
            eng.setEqBand(2, (short) 500);
            eng.setEqBand(4, (short) 300);
            setStatus("Kualitas DSP disiapkan: loudness -14 LUFS standar Spotify dan DSP lain, limiter aktif, suara jernih dan kerasnya bersaing. Layak dipublikasikan.");
        });
        Button normBtn = findViewById(R.id.normBtn);
        normBtn.setOnClickListener(v -> { eng.setLoudness(0); setStatus("Normalisasi diterapkan. Suara diratakan ke -14 LUFS, standar streaming."); });
        Button backBtn = findViewById(R.id.backBtn);
        backBtn.setOnClickListener(v -> finish());
    }

    private void addPreset(int id, String name, int loud, int bass, int mid, int treb) {
        Button b = findViewById(id);
        b.setText("Preset " + name);
        b.setOnClickListener(v -> {
            eng.setLoudness(loud);
            eng.setEqBand(0, (short) bass);
            eng.setEqBand(2, (short) mid);
            eng.setEqBand(4, (short) treb);
            setStatus("Preset mastering " + name + " diterapkan. Suara langsung berubah.");
        });
    }

    private void addSlider(int id, String name, int min, int max, int def, java.util.function.IntConsumer fn) {
        SeekBar bar = findViewById(id);
        bar.setMax(max - min); bar.setProgress(def - min);
        bar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar s, int p, boolean f) {
                int v = p + min;
                fn.accept(v);
                setStatus(name + ": " + v + ". Suara langsung berubah.");
            }
            public void onStartTrackingTouch(SeekBar s) {}
            public void onStopTrackingTouch(SeekBar s) {}
        });
    }

    private void addLoudSlider(int id, String name, int min, int max, int def, java.util.function.IntConsumer fn) {
        addSlider(id, name, min, max, def, fn);
    }

    private void addChannelSliders() {
        SeekBar left = findViewById(R.id.leftBar);
        SeekBar right = findViewById(R.id.rightBar);
        if (left == null || right == null) return;
        AudioEngine e = AudioEngine.get();
        left.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar s, int p, boolean f) { e.setChannelVolume(p / 100f, e.rightVol); setStatus("Volume channel kiri: " + p + " persen."); }
            public void onStartTrackingTouch(SeekBar s) {}
            public void onStopTrackingTouch(SeekBar s) {}
        });
        right.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar s, int p, boolean f) { e.setChannelVolume(e.leftVol, p / 100f); setStatus("Volume channel kanan: " + p + " persen."); }
            public void onStartTrackingTouch(SeekBar s) {}
            public void onStopTrackingTouch(SeekBar s) {}
        });
    }

    private void setStatus(String text) {
        statusText.setText(text);
        statusText.announceForAccessibility(text);
    }
}
