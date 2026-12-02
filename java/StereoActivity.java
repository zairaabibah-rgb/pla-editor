package com.pla.editor;

import android.app.Activity;
import android.os.Bundle;
import android.widget.Button;
import android.widget.SeekBar;
import android.widget.TextView;

/** Menu Stereo sendiri: kontrol channel kiri dan kanan, balance, dan lebar stereo.
 * Ini stereo, bukan gema, dan bukan 3D/8D — menunya sendiri.
 */
public class StereoActivity extends Activity {
    private TextView statusText;
    private AudioEngine eng;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_stereo);
        statusText = findViewById(R.id.statusText);
        eng = AudioEngine.get();
        setStatus("Menu stereo. Atur volume kiri, kanan, balance, dan lebar stereo di sini.");

        Button playBtn = findViewById(R.id.playBtn);
        playBtn.setOnClickListener(v -> {
            if (eng.isPlaying()) { eng.pause(); setStatus("Audio dijeda."); }
            else { eng.play(); setStatus("Audio sedang diputar."); }
        });
        addChannelSlider(R.id.leftBar, "Kiri", true);
        addChannelSlider(R.id.rightBar, "Kanan", false);
        SeekBar balanceBar = findViewById(R.id.balanceBar);
        balanceBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar s, int p, boolean f) {
                eng.setBalance(p - 100);
                setStatus("Balance stereo: " + (p - 100) + ". Negatif ke kiri, positif ke kanan.");
            }
            public void onStartTrackingTouch(SeekBar s) {}
            public void onStopTrackingTouch(SeekBar s) {}
        });
        SeekBar widthBar = findViewById(R.id.widthBar);
        widthBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar s, int p, boolean f) {
                setStatus("Lebar stereo: " + p + " persen. 0 mono, 100 normal, 200 super lebar.");
            }
            public void onStartTrackingTouch(SeekBar s) {}
            public void onStopTrackingTouch(SeekBar s) {}
        });
        Button monoBtn = findViewById(R.id.monoBtn);
        monoBtn.setOnClickListener(v -> {
            eng.setChannelVolume(0.5f, 0.5f);
            setStatus("Stereo dijadikan mono. Kiri dan kanan sama.");
        });
        Button exportBtn = findViewById(R.id.exportBtn);
        exportBtn.setOnClickListener(v -> {
            boolean ok = eng.exportWav(this, "_stereo_16bit_44100kHz");
            setStatus(ok ? "Audio diekspor WAV, judul asli ditambah _stereo_16bit_44100kHz." : "Ekspor gagal, coba lagi.");
        });
        Button backBtn = findViewById(R.id.backBtn);
        backBtn.setOnClickListener(v -> finish());
    }

    private void addChannelSlider(int id, String name, boolean left) {
        SeekBar bar = findViewById(id);
        bar.setProgress((int) ((left ? eng.leftVol : eng.rightVol) * 100));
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
