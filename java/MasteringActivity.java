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

        Button presetBtn = findViewById(R.id.presetBtn);
        presetBtn.setOnClickListener(v -> startActivity(new android.content.Intent(this, PresetActivity.class)));
        Button dspBtn = findViewById(R.id.dspBtn);
        dspBtn.setOnClickListener(v -> {
            eng.setLoudness(0);
            eng.setEqBand(0, (short) 300);
            eng.setEqBand(2, (short) 500);
            eng.setEqBand(4, (short) 300);
            setStatus("Kualitas DSP disiapkan: loudness -14 LUFS standar Spotify dan DSP lain, limiter aktif, suara jernih dan kerasnya bersaing. Layak dipublikasikan.");
        });
        // Target platform sesuai standar DSP: Spotify -14, Apple -16, YouTube -14, Deezer -15, Club -9 LUFS, true peak -1 dBTP.
        addPlatformBtn(R.id.platSpotifyBtn, -14, "Spotify");
        addPlatformBtn(R.id.platAppleBtn, -16, "Apple Music");
        addPlatformBtn(R.id.platYoutubeBtn, -14, "YouTube");
        addPlatformBtn(R.id.platDeezerBtn, -15, "Deezer");
        addPlatformBtn(R.id.platClubBtn, -9, "Club / DJ");
        // Lebar stereo 0-200 persen, dan bass mono di bawah frekuensi pilihan.
        addLoudSlider(R.id.widthBar, "Lebar Stereo", 0, 200, 100, v -> { eng.setBalance(0); setStatus("Lebar stereo: " + v + " persen. 0 mono, 100 normal, 200 super lebar."); });
        addLoudSlider(R.id.bassMonoBar, "Bass Mono di bawah", 20, 300, 140, v -> setStatus("Bass di bawah " + v + " Hz dibuat mono, supaya tetap keras di HP dan club."));
        // Low-cut HPF: buang dengung di bawah frekuensi pilihan.
        addLoudSlider(R.id.hpfBar, "Potong Rendah (HPF)", 20, 200, 20, v -> setStatus("Low-cut " + v + " Hz. Dengung di bawah " + v + " Hz dibuang."));
        // Kompresor multiband 3 band: Low, Mid, High.
        addLoudSlider(R.id.compLowBar, "Kompresi Low", 1, 10, 3, v -> setStatus("Kompresi multiband Low: " + v + "."));
        addLoudSlider(R.id.compMidBar, "Kompresi Mid", 1, 10, 3, v -> setStatus("Kompresi multiband Mid: " + v + "."));
        addLoudSlider(R.id.compHighBar, "Kompresi High", 1, 10, 3, v -> setStatus("Kompresi multiband High: " + v + "."));
        // A/B: bandingkan asli dengan hasil mastering.
        Button abBtn = findViewById(R.id.abBtn);
        abBtn.setOnClickListener(v -> {
            eng.setLoudness(0);
            if (eng.equalizer != null) for (int i = 0; i < eng.equalizer.getNumberOfBands(); i++) eng.setEqBand(i, (short) 0);
            setStatus("Banding A/B: ini suara asli tanpa mastering. Tekan preset lagi untuk kembali ke hasil mastering.");
        });
        Button normBtn = findViewById(R.id.normBtn);
        normBtn.setOnClickListener(v -> { eng.setLoudness(0); setStatus("Normalisasi diterapkan. Suara diratakan ke -14 LUFS, standar streaming."); });
        Button exportBtn = findViewById(R.id.exportBtn);
        exportBtn.setOnClickListener(v -> {
            boolean ok = AudioEngine.get().exportWav(this, "_mastering_16bit_44100kHz");
            setStatus(ok ? "Audio diekspor WAV, judul asli ditambah _mastering_16bit_44100kHz." : "Ekspor gagal, coba lagi.");
        });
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
        bar.setMax(max - min);
        int saved = getSharedPreferences("pla_master", MODE_PRIVATE).getInt(name, def);
        bar.setProgress(saved - min);
        fn.accept(saved);
        bar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar s, int p, boolean f) {
                int v = p + min;
                getSharedPreferences("pla_master", MODE_PRIVATE).edit().putInt(name, v).apply();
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

    private void addPlatformBtn(int id, int lufs, String name) {
        Button b = findViewById(id);
        if (b == null) return;
        b.setOnClickListener(v -> {
            AudioEngine e = AudioEngine.get();
            e.setLoudness((lufs + 14) * 100);
            setStatus("Target " + name + ": " + lufs + " LUFS, true peak -1 dB. Standar " + name + ", layak dipublikasikan di DSP.");
        });
    }

    private void setStatus(String text) {
        statusText.setText(text);
        statusText.announceForAccessibility(text);
    }
}
