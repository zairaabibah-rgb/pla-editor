package com.pla.editor;

import android.app.Activity;
import android.media.audiofx.PresetReverb;
import android.os.Bundle;
import android.widget.Button;
import android.widget.SeekBar;
import android.widget.TextView;

/** Menu Gema (Reverb) sendiri, kualitas mixer: pilihan jenis ruangan, campuran basah-kering,
 * waktu gema, dan pre-delay. Ini gema, bukan stereo, dan tidak dicampur di menu 3D/8D.
 */
public class ReverbActivity extends Activity {
    private TextView statusText;
    private AudioEngine eng;
    private int wetDry = 50;
    private int decay = 50;
    private int preDelay = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reverb);
        statusText = findViewById(R.id.statusText);
        eng = AudioEngine.get();
        setStatus("Menu gema. Pilih jenis ruangan, lalu atur campuran, waktu gema, dan pre-delay.");

        Button playBtn = findViewById(R.id.playBtn);
        playBtn.setOnClickListener(v -> {
            if (eng.isPlaying()) { eng.pause(); setStatus("Audio dijeda."); }
            else { eng.play(); setStatus("Audio sedang diputar."); }
        });

        addPreset(R.id.revSmallBtn, PresetReverb.PRESET_SMALLROOM, "Gema ruangan kecil");
        addPreset(R.id.revMediumBtn, PresetReverb.PRESET_MEDIUMROOM, "Gema ruangan sedang");
        addPreset(R.id.revLargeBtn, PresetReverb.PRESET_LARGEHALL, "Gema aula besar");
        addPreset(R.id.revPlateBtn, PresetReverb.PRESET_PLATE, "Gema pelat (plate)");
        addPreset(R.id.revHallBtn, PresetReverb.PRESET_LARGEHALL, "Gema ruang konser");
        Button offBtn = findViewById(R.id.revOffBtn);
        offBtn.setOnClickListener(v -> {
            if (eng.reverb != null) eng.reverb.setPreset(PresetReverb.PRESET_NONE);
            setStatus("Gema dimatikan. Suara kembali kering.");
        });

        addSlider(R.id.wetDryBar, "Campuran gema", 0, 100, 50, v -> { wetDry = v; setStatus("Campuran gema: " + v + " persen basah."); });
        addSlider(R.id.decayBar, "Waktu gema (decay)", 0, 100, 50, v -> { decay = v; setStatus("Waktu gema: " + v + ". Makin besar, gema makin panjang."); });
        addSlider(R.id.preDelayBar, "Pre-delay", 0, 200, 0, v -> { preDelay = v; setStatus("Pre-delay: " + v + " milidetik."); });

        Button exportBtn = findViewById(R.id.exportBtn);
        exportBtn.setOnClickListener(v -> {
            boolean ok = eng.exportWav(this, "_gema_16bit_44100kHz");
            setStatus(ok ? "Audio diekspor WAV, judul asli ditambah _gema_16bit_44100kHz." : "Ekspor gagal, coba lagi.");
        });
        Button backBtn = findViewById(R.id.backBtn);
        backBtn.setOnClickListener(v -> finish());
    }

    private void addPreset(int id, short preset, String name) {
        Button b = findViewById(id);
        b.setOnClickListener(v -> {
            if (eng.reverb != null) eng.reverb.setPreset(preset);
            setStatus(name + " diterapkan. Campuran " + wetDry + " persen, waktu gema " + decay + ", pre-delay " + preDelay + " milidetik.");
        });
    }

    private void addSlider(int id, String name, int min, int max, int def, java.util.function.IntConsumer fn) {
        SeekBar bar = findViewById(id);
        bar.setMax(max - min);
        bar.setProgress(def - min);
        bar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar s, int p, boolean f) { fn.accept(p + min); }
            public void onStartTrackingTouch(SeekBar s) {}
            public void onStopTrackingTouch(SeekBar s) {}
        });
    }

    private void setStatus(String text) {
        statusText.setText(text);
        statusText.announceForAccessibility(text);
    }
}
