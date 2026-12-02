package com.pla.editor;

import android.app.Activity;
import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;

/** Layar Equalizer sendiri: pilih dulu 10, 16, 24, atau 32 band, baru slidernya muncul sebanyak itu. */
public class EqualizerActivity extends Activity {
    private TextView statusText;
    private LinearLayout box;
    private int bandCount = 10;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_equalizer);
        statusText = findViewById(R.id.statusText);
        box = findViewById(R.id.eqBox);
        AudioEngine eng = AudioEngine.get();
        setStatus("Equalizer. Pilih dulu jumlah bandnya, lalu geser slidernya.");

        Button playBtn = findViewById(R.id.playBtn);
        playBtn.setOnClickListener(v -> {
            if (eng.isPlaying()) { eng.pause(); setStatus("Audio dijeda."); }
            else { eng.play(); setStatus("Audio sedang diputar. Geser slider untuk mendengar perubahan."); }
        });

        addChannelSliders();
        setCountBtn(R.id.band10Btn, 10);
        setCountBtn(R.id.band16Btn, 16);
        setCountBtn(R.id.band24Btn, 24);
        setCountBtn(R.id.band32Btn, 32);

        buildSliders(10);

        Button flatBtn = findViewById(R.id.flatBtn);
        flatBtn.setOnClickListener(v -> {
            AudioEngine e = AudioEngine.get();
            if (e.equalizer != null) for (int i = 0; i < e.equalizer.getNumberOfBands(); i++) e.setEqBand(i, (short) 0);
            buildSliders(bandCount);
            setStatus("Equalizer direset rata.");
        });
        Button exportBtn = findViewById(R.id.exportBtn);
        exportBtn.setOnClickListener(v -> {
            boolean ok = AudioEngine.get().exportWav(this, "_equalizer_16bit_44100kHz");
            setStatus(ok ? "Audio diekspor WAV, judul asli ditambah _equalizer_16bit_44100kHz." : "Ekspor gagal, coba lagi.");
        });
        Button backBtn = findViewById(R.id.backBtn);
        backBtn.setOnClickListener(v -> finish());
    }

    private void setCountBtn(int id, int count) {
        Button b = findViewById(id);
        b.setOnClickListener(v -> {
            bandCount = count;
            buildSliders(count);
            setStatus("Equalizer " + count + " band dipilih. Ada " + count + " slider yang bisa diatur.");
        });
    }

    /** Frekuensi awal tiap jumlah band: 10 band mulai 60 Hz, 16 band mulai 44 Hz, 24 band mulai 31 Hz, 32 band mulai 20 Hz sampai 16.000 Hz. */
    private int startFreq(int count) {
        if (count == 10) return 60;
        if (count == 16) return 44;
        if (count == 24) return 31;
        return 20;
    }

    private void buildSliders(int count) {
        box.removeAllViews();
        AudioEngine eng = AudioEngine.get();
        short realBands = eng.equalizer != null ? eng.equalizer.getNumberOfBands() : 5;
        int start = startFreq(count);
        for (int i = 0; i < count; i++) {
            final int slider = i;
            // Slider virtual dipetakan ke band asli terdekat, supaya suaranya benar-benar berubah.
            final int realBand = (int) ((long) i * realBands / count);
            // Frekuensi tiap band, tersebar logaritmik dari frekuensi awal sampai 20.000 Hz.
            int end = count == 32 ? 16000 : 20000;
            int freq = (int) (start * Math.pow((double) end / start, (double) i / Math.max(1, count - 1)));
            TextView label = new TextView(this);
            label.setText("Band " + (i + 1) + " dari " + count + " — " + freq + " Hz");
            box.addView(label);
            SeekBar bar = new SeekBar(this);
            bar.setMax(3000);
            int saved = getSharedPreferences("pla_eq", MODE_PRIVATE).getInt("band_" + realBand, 0);
            bar.setProgress(1500 + saved);
            eng.setEqBand(realBand, (short) saved);
            bar.setContentDescription("Slider equalizer band " + (i + 1) + " dari " + count);
            bar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
                public void onProgressChanged(SeekBar s, int p, boolean f) {
                    short level = (short) (p - 1500);
                    getSharedPreferences("pla_eq", MODE_PRIVATE).edit().putInt("band_" + realBand, level).apply();
                    eng.setEqBand(realBand, level);
                    setStatus("Equalizer band " + (slider + 1) + " dari " + bandCount + ": " + level + ". Suara langsung berubah.");
                }
                public void onStartTrackingTouch(SeekBar s) {}
                public void onStopTrackingTouch(SeekBar s) {}
            });
            box.addView(bar);
        }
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
