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

        // Stereo dan gema punya menu sendiri: StereoActivity dan ReverbActivity. Di sini hanya 3D dan 8D.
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

        Button exportBtn = findViewById(R.id.exportBtn);
        exportBtn.setOnClickListener(v -> {
            boolean ok = eng.exportWav(this, "_3d8d_16bit_44100kHz");
            setStatus(ok ? "Audio diekspor WAV, judul asli ditambah _3d8d_16bit_44100kHz." : "Ekspor gagal, coba lagi.");
        });
        Button backBtn = findViewById(R.id.backBtn);
        backBtn.setOnClickListener(v -> finish());
    }


    private void setStatus(String text) {
        statusText.setText(text);
        statusText.announceForAccessibility(text);
    }
}
