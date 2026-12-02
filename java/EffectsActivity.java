package com.pla.editor;

import android.app.Activity;
import android.content.Intent;
import android.media.MediaPlayer;
import android.media.audiofx.PresetReverb;
import android.os.Bundle;
import android.os.Handler;
import android.widget.Button;
import android.widget.TextView;

/** Layar Efek sendiri: fade, gema, reverb, hilangkan noise, bass, campur dua audio. */
public class EffectsActivity extends Activity {
    private TextView statusText;
    private AudioEngine eng;
    private MediaPlayer secondPlayer;
    private Handler fadeHandler = new Handler();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_effects);
        statusText = findViewById(R.id.statusText);
        eng = AudioEngine.get();
        setStatus("Efek audio. Putar lagu dulu, lalu pilih efeknya.");

        Button playBtn = findViewById(R.id.playBtn);
        playBtn.setOnClickListener(v -> {
            if (eng.isPlaying()) { eng.pause(); setStatus("Audio dijeda."); }
            else { eng.play(); setStatus("Audio sedang diputar."); }
        });
        addBtn(R.id.fadeInBtn, () -> { fadeTo(1.0f); setStatus("Fade in berjalan 3 detik. Suara mulai pelan lalu makin keras."); });
        addBtn(R.id.fadeOutBtn, () -> { fadeTo(0.0f); setStatus("Fade out berjalan 3 detik. Suara makin pelan sampai diam."); });
        addBtn(R.id.noiseBtn, () -> { eng.setEqBand(8, (short) -1500); eng.setEqBand(9, (short) -1500); setStatus("Noise dihilangkan. Suara desis tinggi dipotong."); });
        addBtn(R.id.bassBtn, () -> { eng.setEqBand(0, (short) 1500); setStatus("Bass dinaikkan."); });
        addBtn(R.id.echoBtn, () -> { startActivity(new Intent(this, ReverbActivity.class)); setStatus("Buka menu gema. Di sana ada pilihan jenis ruangan dan kualitas mixer."); });
        addBtn(R.id.reverbBtn, () -> { startActivity(new Intent(this, ReverbActivity.class)); setStatus("Buka menu gema. Di sana ada pilihan jenis ruangan dan kualitas mixer."); });
        addBtn(R.id.aiBtn, () -> { eng.setEqBand(2, (short) 1000); eng.setEqBand(3, (short) 1000); eng.setLoudness(500); setStatus("AI lokal memperbaiki suara. Vokal dinaikkan dan suara dikeraskan."); });
        addBtn(R.id.mixBtn, () -> { startActivity(new Intent(this, MixActivity.class)); setStatus("Buka layar campur audio. Pilih dulu mau campur berapa audio."); });
        Button exportBtn = findViewById(R.id.exportBtn);
        exportBtn.setOnClickListener(v -> {
            boolean ok = AudioEngine.get().exportWav(this, "_efek_16bit_44100kHz");
            setStatus(ok ? "Audio diekspor WAV, judul asli ditambah _efek_16bit_44100kHz." : "Ekspor gagal, coba lagi.");
        });
        Button backBtn = findViewById(R.id.backBtn);
        backBtn.setOnClickListener(v -> finish());
    }

    private void addBtn(int id, Runnable r) {
        Button b = findViewById(id);
        b.setOnClickListener(v -> { AppSound.playProcessing(this); r.run(); });
    }

    private void fadeTo(float target) {
        if (eng.player == null) return;
        fadeHandler.removeCallbacksAndMessages(null);
        final float[] v = new float[]{target == 0 ? 1.0f : 0.0f};
        eng.player.setVolume(target == 0 ? 1.0f : 0.0f, target == 0 ? 1.0f : 0.0f);
        Runnable step = new Runnable() {
            public void run() {
                if (target == 0) v[0] -= 0.05f; else v[0] += 0.05f;
                if (target == 0 && v[0] <= 0) { eng.player.setVolume(0, 0); return; }
                if (target != 0 && v[0] >= 1.0f) { eng.player.setVolume(1.0f, 1.0f); return; }
                eng.player.setVolume(v[0], v[0]);
                fadeHandler.postDelayed(this, 150);
            }
        };
        fadeHandler.post(step);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 2 && resultCode == RESULT_OK && data != null) {
            try {
                secondPlayer = new MediaPlayer();
                secondPlayer.setDataSource(this, data.getData());
                secondPlayer.prepare();
                secondPlayer.setVolume(0.5f, 0.5f);
                secondPlayer.start();
                if (eng.player != null) { eng.player.setVolume(1.0f, 1.0f); eng.player.start(); }
                setStatus("Dua audio dicampur dan diputar bersama. Musik pelan, vokal keras.");
            } catch (Exception e) { setStatus("Campur audio gagal: " + e.getMessage()); }
        }
    }

    @Override protected void onDestroy() { super.onDestroy(); if (secondPlayer != null) secondPlayer.release(); }

    private void setStatus(String text) {
        statusText.setText(text);
        statusText.announceForAccessibility(text);
    }
}
