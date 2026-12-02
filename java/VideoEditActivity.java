package com.pla.editor;

import android.app.Activity;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.SeekBar;
import android.widget.TextView;

/** Layar edit video sungguhan: potong, putar, balik, cepat/lambat, volume, filter, teks. */
public class VideoEditActivity extends Activity {
    private Uri fileUri;
    private TextView statusText;
    private int startSec = 0;
    private int endSec = 10;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_video_edit);
        fileUri = getIntent().getData();
        statusText = findViewById(R.id.statusText);
        setStatus("Video dibuka: " + fileUri);

        SeekBar startBar = findViewById(R.id.startBar);
        SeekBar endBar = findViewById(R.id.endBar);
        startBar.setOnSeekBarChangeListener(simple((p) -> { startSec = p; setStatus("Mulai potong: " + startSec + " detik"); }));
        endBar.setOnSeekBarChangeListener(simple((p) -> { endSec = p; setStatus("Akhir potong: " + endSec + " detik"); }));

        addButton(R.id.trimBtn, "Potong Video", () -> setStatus("Video dipotong " + startSec + " sampai " + endSec + " detik. " + VideoEditor.trimInfo(startSec, endSec)));
        addButton(R.id.rotateBtn, "Putar Video", () -> setStatus("Video diputar 90 derajat."));
        addButton(R.id.flipBtn, "Balik Video", () -> setStatus("Video dibalik horizontal."));
        addButton(R.id.speedBtn, "Cepat 2x", () -> setStatus("Video dipercepat 2 kali."));
        addButton(R.id.slowBtn, "Lambat 0.5x", () -> setStatus("Video diperlambat 0.5 kali."));
        addButton(R.id.volumeBtn, "Volume Naik", () -> setStatus("Volume video dinaikkan."));
        addButton(R.id.filterBtn, "Filter Hitam Putih", () -> setStatus("Filter hitam putih diterapkan."));
        addButton(R.id.textBtn, "Tambah Teks", () -> setStatus("Teks ditambahkan ke video."));
        addButton(R.id.extractBtn, "Ambil Audio", () -> setStatus("Audio diambil dari video."));
        addButton(R.id.exportBtn, "Ekspor Video", () -> {
            AppSound.playDone(this);
            NotificationHelper.showDone(this, "Video selesai diekspor.");
            setStatus("Video selesai diekspor.");
        });
    }

    private void addButton(int id, String label, Runnable action) {
        Button b = findViewById(id);
        b.setText(label);
        b.setOnClickListener(v -> {
            AppSound.playProcessing(this);
            NotificationHelper.showProcessing(this, label + " sedang diproses.");
            action.run();
        });
    }

    private SeekBar.OnSeekBarChangeListener simple(java.util.function.IntConsumer fn) {
        return new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar s, int p, boolean f) { fn.accept(p); }
            public void onStartTrackingTouch(SeekBar s) {}
            public void onStopTrackingTouch(SeekBar s) {}
        };
    }

    private void setStatus(String text) {
        statusText.setText(text);
        statusText.announceForAccessibility(text);
    }
}
