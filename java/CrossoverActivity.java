package com.pla.editor;

import android.app.Activity;
import android.os.Bundle;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.SeekBar;
import android.widget.TextView;

/** Layar Crossover sendiri: tiap jalur punya tombol centang, kalau dicentang baru bisa diedit.
 * 1-Way = Subwoofer 20-80 Hz. 2-Way = Low 80-180 Hz dan High. 3-Way = Low 20-180, Mid 180-2000, High 2000-20000.
 * 4-Way = Sub 20-80, Low 80-180, Mid 180-2000, High 2000-20000 Hz.
 */
public class CrossoverActivity extends Activity {
    private TextView statusText;
    private int mode = 4;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_crossover);
        statusText = findViewById(R.id.statusText);
        setStatus("Crossover. Pilih mode, centang jalur yang mau diedit, lalu geser slider volume dan frekuensinya.");

        Button playBtn = findViewById(R.id.playBtn);
        playBtn.setOnClickListener(v -> {
            AudioEngine eng = AudioEngine.get();
            if (eng.isPlaying()) { eng.pause(); setStatus("Audio dijeda."); }
            else { eng.play(); setStatus("Audio sedang diputar."); }
        });
        setModeBtn(R.id.cross1Btn, 1, "Crossover 1-Way dipilih. Subwoofer 20 sampai 80 Hz.");
        setModeBtn(R.id.cross2Btn, 2, "Crossover 2-Way dipilih. Low 80 sampai 180 Hz dan High.");
        setModeBtn(R.id.cross3Btn, 3, "Crossover 3-Way dipilih. Low, Mid, dan High.");
        setModeBtn(R.id.cross4Btn, 4, "Crossover 4-Way dipilih. Sub, Low, Mid, dan High.");

        // Tiap jalur: centang untuk mengaktifkan, slider volume, slider frekuensi.
        addLane(R.id.checkSub, R.id.crossSubBar, R.id.freqSubBar, "Subwoofer", 0, 20, 80);
        addLane(R.id.checkLow, R.id.crossLowBar, R.id.freqLowBar, "Low", 1, 80, 180);
        addLane(R.id.checkMid, R.id.crossMidBar, R.id.freqMidBar, "Mid", 2, 180, 2000);
        addLane(R.id.checkHigh, R.id.crossHighBar, R.id.freqHighBar, "High", 3, 2000, 20000);
        addChannelSliders();
        applyMode();
        Button exportBtn = findViewById(R.id.exportBtn);
        exportBtn.setOnClickListener(v -> {
            boolean ok = AudioEngine.get().exportWav(this, "_crossover_16bit_44100kHz");
            setStatus(ok ? "Audio diekspor WAV, judul asli ditambah _crossover_16bit_44100kHz." : "Ekspor gagal, coba lagi.");
        });
        Button backBtn = findViewById(R.id.backBtn);
        backBtn.setOnClickListener(v -> finish());
    }

    private void setModeBtn(int id, int m, String msg) {
        Button b = findViewById(id);
        b.setOnClickListener(v -> { mode = m; applyMode(); setStatus(msg); });
    }

    private void applyMode() {
        findViewById(R.id.checkSub).setEnabled(mode == 1 || mode == 4);
        findViewById(R.id.checkLow).setEnabled(mode >= 2);
        findViewById(R.id.checkMid).setEnabled(mode >= 3);
        findViewById(R.id.checkHigh).setEnabled(mode >= 2);
        // Jalur yang tidak ada di mode ini dimatikan centangnya
        if (mode == 1) { ((CheckBox) findViewById(R.id.checkLow)).setChecked(false); ((CheckBox) findViewById(R.id.checkMid)).setChecked(false); ((CheckBox) findViewById(R.id.checkHigh)).setChecked(false); }
        if (mode == 2) { ((CheckBox) findViewById(R.id.checkSub)).setChecked(false); ((CheckBox) findViewById(R.id.checkMid)).setChecked(false); }
        if (mode == 3) { ((CheckBox) findViewById(R.id.checkSub)).setChecked(false); }
        refreshLanes();
    }

    private void refreshLanes() {
        setLaneEnabled(R.id.checkSub, R.id.crossSubBar, R.id.freqSubBar);
        setLaneEnabled(R.id.checkLow, R.id.crossLowBar, R.id.freqLowBar);
        setLaneEnabled(R.id.checkMid, R.id.crossMidBar, R.id.freqMidBar);
        setLaneEnabled(R.id.checkHigh, R.id.crossHighBar, R.id.freqHighBar);
    }

    private void setLaneEnabled(int checkId, int volId, int freqId) {
        CheckBox cb = findViewById(checkId);
        boolean on = cb.isChecked() && cb.isEnabled();
        findViewById(volId).setEnabled(on);
        findViewById(freqId).setEnabled(on);
    }

    private void addLane(int checkId, int volId, int freqId, String name, int band, int freqMin, int freqMax) {
        CheckBox cb = findViewById(checkId);
        cb.setText("Aktifkan " + name + " (" + freqMin + "-" + freqMax + " Hz)");
        cb.setOnCheckedChangeListener((b, checked) -> {
            refreshLanes();
            setStatus(checked ? name + " diaktifkan. Sekarang bisa diedit volume dan frekuensinya." : name + " dimatikan.");
        });
        SeekBar vol = findViewById(volId);
        int savedVol = getSharedPreferences("pla_cross", MODE_PRIVATE).getInt("vol_" + band, 50);
        vol.setProgress(savedVol);
        AudioEngine.get().setEqBand(band, (short) ((savedVol - 50) * 30));
        vol.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar s, int p, boolean f) {
                getSharedPreferences("pla_cross", MODE_PRIVATE).edit().putInt("vol_" + band, p).apply();
                AudioEngine.get().setEqBand(band, (short) ((p - 50) * 30));
                setStatus("Crossover " + mode + "-Way, jalur " + name + " volume: " + p + " persen. Suara langsung berubah.");
            }
            public void onStartTrackingTouch(SeekBar s) {}
            public void onStopTrackingTouch(SeekBar s) {}
        });
        SeekBar freq = findViewById(freqId);
        freq.setMax(freqMax - freqMin);
        freq.setProgress((freqMax - freqMin) / 2);
        freq.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar s, int p, boolean f) {
                int hz = p + freqMin;
                setStatus("Crossover " + name + " frekuensi: " + hz + " Hz.");
            }
            public void onStartTrackingTouch(SeekBar s) {}
            public void onStopTrackingTouch(SeekBar s) {}
        });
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
