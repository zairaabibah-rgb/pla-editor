package com.pla.editor;

import android.app.Activity;
import android.os.Bundle;
import android.widget.Button;
import android.widget.SeekBar;
import android.widget.TextView;

/** Layar Suara 3D dan 8D sendiri.
 * Stereo (kiri-kanan) dipisah jelas dari Gema (reverb, ruangan) — tidak tertukar.
 * 3D pakai Virtualizer. 8D suara bergerak kiri-kanan otomatis, kecepatan diatur pengguna.
 */
public class SpatialActivity extends Activity {
    private TextView statusText;
    private AudioEngine eng;
    private boolean eightD = false;
    private float speed = 0.05f;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_spatial);
        statusText = findViewById(R.id.statusText);
        eng = AudioEngine.get();
        setStatus("Suara 3D dan 8D. Bagian stereo di atas, bagian gema di bawah, tidak dicampur.");

        Button playBtn = findViewById(R.id.playBtn);
        playBtn.setOnClickListener(v -> {
            if (eng.isPlaying()) { eng.pause(); setStatus("Audio dijeda."); }
            else { eng.play(); setStatus("Audio sedang diputar."); }
        });

        // --- STEREO: kiri-kanan, bukan gema ---
        addChannelSlider(R.id.leftBar, "Kiri", true);
        addChannelSlider(R.id.rightBar, "Kanan", false);
        SeekBar balanceBar = findViewById(R.id.balanceBar);
        balanceBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar s, int p, boolean f) {
                eng.setBalance(p - 100);
                setStatus("Balance stereo: " + (p - 100) + ". Negatif ke kiri, positif ke kanan. Ini stereo, bukan gema.");
            }
            public void onStartTrackingTouch(SeekBar s) {}
            public void onStopTrackingTouch(SeekBar s) {}
        });

        // --- 3D ---
        SeekBar d3Bar = findViewById(R.id.d3Bar);
        d3Bar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar s, int p, boolean f) {
                eng.set3dStrength(p);
                setStatus("Suara 3D: " + p + " persen. Suara terasa mengelilingi kepala.");
            }
            public void onStartTrackingTouch(SeekBar s) {}
            public void onStopTrackingTouch(SeekBar s) {}
        });

        // --- 8D ---
        Button d8Btn = findViewById(R.id.d8Btn);
        d8Btn.setOnClickListener(v -> {
            eightD = !eightD;
            eng.set8d(eightD, speed);
            setStatus(eightD ? "Suara 8D aktif. Suara bergerak kiri-kanan otomatis." : "Suara 8D dimatikan.");
        });
        SeekBar d8SpeedBar = findViewById(R.id.d8SpeedBar);
        d8SpeedBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar s, int p, boolean f) {
                speed = 0.01f + p * 0.001f;
                if (eightD) eng.set8d(true, speed);
                setStatus("Kecepatan 8D: " + p + ".");
            }
            public void onStartTrackingTouch(SeekBar s) {}
            public void onStopTrackingTouch(SeekBar s) {}
        });

        // --- GEMA: ruangan, bukan stereo ---
        Button reverbBtn = findViewById(R.id.reverbBtn);
        reverbBtn.setOnClickListener(v -> {
            if (eng.reverb != null) eng.reverb.setPreset(android.media.audiofx.PresetReverb.PRESET_SMALLROOM);
            setStatus("Gema ruangan kecil diterapkan. Ini gema, bukan stereo.");
        });
        Button echoBtn = findViewById(R.id.echoBtn);
        echoBtn.setOnClickListener(v -> {
            if (eng.reverb != null) eng.reverb.setPreset(android.media.audiofx.PresetReverb.PRESET_LARGEHALL);
            setStatus("Gema aula besar diterapkan. Ini gema, bukan stereo.");
        });
        Button reverbOffBtn = findViewById(R.id.reverbOffBtn);
        reverbOffBtn.setOnClickListener(v -> {
            if (eng.reverb != null) eng.reverb.setPreset(android.media.audiofx.PresetReverb.PRESET_NONE);
            setStatus("Gema dimatikan. Suara kembali kering.");
        });

        Button backBtn = findViewById(R.id.backBtn);
        backBtn.setOnClickListener(v -> finish());
    }

    private void addChannelSlider(int id, String name, boolean left) {
        SeekBar bar = findViewById(id);
        bar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar s, int p, boolean f) {
                if (left) eng.setChannelVolume(p / 100f, eng.rightVol);
                else eng.setChannelVolume(eng.leftVol, p / 100f);
                setStatus("Volume channel " + name + ": " + p + " persen.");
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
