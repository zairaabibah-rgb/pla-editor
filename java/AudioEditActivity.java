package com.pla.editor;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

/** Menu edit audio: tiap menu punya layar sendiri, seperti AudioLab.
 * Pilih berkas ada tombolnya sendiri di sini, tidak langsung masuk ke pilihan berkas.
 * Tiap menu menyimpan pengaturannya sendiri, jadi mengedit di satu menu tidak mengubah menu lain.
 */
public class AudioEditActivity extends Activity {
    private TextView statusText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_audio_menu);
        statusText = findViewById(R.id.statusText);
        if (getIntent().getData() != null) {
            AudioEngine.get().open(this, getIntent().getData());
            setStatus("Audio sudah dipilih. Menu edit audio. Pilih satu menu, tiap menu punya layar sendiri.");
        } else {
            setStatus("Menu edit audio. Ketuk Pilih Berkas Audio dulu, baru pilih menunya.");
        }

        Button pickBtn = findViewById(R.id.pickBtn);
        pickBtn.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
            intent.setType("audio/*");
            startActivityForResult(intent, 1);
        });

        openBtn(R.id.trimMenuBtn, TrimActivity.class);
        openBtn(R.id.eqMenuBtn, EqualizerActivity.class);
        openBtn(R.id.crossMenuBtn, CrossoverActivity.class);
        openBtn(R.id.masterMenuBtn, MasteringActivity.class);
        openBtn(R.id.effectsMenuBtn, EffectsActivity.class);
        openBtn(R.id.mixMenuBtn, MixActivity.class);
        openBtn(R.id.spatialMenuBtn, SpatialActivity.class);
        openBtn(R.id.stereoMenuBtn, StereoActivity.class);
        openBtn(R.id.reverbMenuBtn, ReverbActivity.class);
        openBtn(R.id.vocalMenuBtn, VocalActivity.class);
        openBtn(R.id.exportFormatMenuBtn, ExportActivity.class);
        Button playBtn = findViewById(R.id.playBtn);
        playBtn.setOnClickListener(v -> {
            AudioEngine eng = AudioEngine.get();
            if (eng.uri == null) { setStatus("Pilih berkas audio dulu."); return; }
            if (eng.isPlaying()) { eng.pause(); setStatus("Audio dijeda."); }
            else { eng.play(); setStatus("Audio sedang diputar."); }
        });
        Button exportBtn = findViewById(R.id.exportBtn);
        exportBtn.setOnClickListener(v -> {
            AudioEngine eng = AudioEngine.get();
            if (eng.uri == null) { setStatus("Pilih berkas audio dulu sebelum mengekspor."); return; }
            boolean ok = eng.exportWav(this, "_edit_16bit_44100kHz");
            setStatus(ok ? "Audio diekspor WAV 16-bit 44.1 kHz, judul asli ditambah _edit_16bit_44100kHz." : "Ekspor audio gagal, coba lagi.");
        });
        Button backBtn = findViewById(R.id.backBtn);
        backBtn.setOnClickListener(v -> finish());
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == RESULT_OK && data != null) {
            Uri uri = data.getData();
            AudioEngine.get().open(this, uri);
            setStatus("Audio dipilih. Sekarang pilih menunya.");
        }
    }

    private void openBtn(int id, Class<?> target) {
        Button b = findViewById(id);
        b.setOnClickListener(v -> {
            if (AudioEngine.get().uri == null) { setStatus("Pilih berkas audio dulu."); return; }
            startActivity(new Intent(this, target));
        });
    }

    private void setStatus(String text) {
        statusText.setText(text);
        statusText.announceForAccessibility(text);
    }
}
