package com.pla.editor;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.SeekBar;
import android.widget.TextView;

/** Efek kecantikan yang benar-benar berfungsi: slider haluskan kulit, cerahkan, putihkan, dan pipi merah.
 * Nilai dikembalikan ke editor foto, lalu diterapkan ke foto asli.
 */
public class BeautyActivity extends Activity {
    private TextView statusText;
    private int smooth = 50, bright = 50, white = 0, blush = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_beauty);
        statusText = findViewById(R.id.statusText);
        setStatus("Efek kecantikan. Geser slidernya, lalu ketuk Terapkan Kecantikan.");
        addSlider(R.id.smoothBar, "Haluskan Kulit", 0, 100, 50, v -> { smooth = v; setStatus("Haluskan kulit: " + v + " persen."); });
        addSlider(R.id.brightBar2, "Cerahkan Kulit", 0, 100, 50, v -> { bright = v; setStatus("Cerahkan kulit: " + v + " persen."); });
        addSlider(R.id.whiteBar, "Putihkan Kulit", 0, 100, 0, v -> { white = v; setStatus("Putihkan kulit: " + v + " persen."); });
        addSlider(R.id.blushBar, "Pipi Merah", 0, 100, 0, v -> { blush = v; setStatus("Pipi merah: " + v + " persen."); });
        Button applyBtn = findViewById(R.id.applyBtn);
        applyBtn.setOnClickListener(v -> {
            Intent r = new Intent();
            r.putExtra("smooth", smooth);
            r.putExtra("bright", bright);
            r.putExtra("white", white);
            r.putExtra("blush", blush);
            setResult(RESULT_OK, r);
            finish();
        });
        Button backBtn = findViewById(R.id.backBtn);
        backBtn.setOnClickListener(v -> finish());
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
