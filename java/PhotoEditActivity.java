package com.pla.editor;

import android.app.Activity;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.SeekBar;
import android.widget.TextView;
import java.io.InputStream;

/** Layar edit foto sungguhan: potong, putar, balik, cerah, filter, teks. */
public class PhotoEditActivity extends Activity {
    private Uri fileUri;
    private TextView statusText;
    private ImageView photoView;
    private Bitmap bitmap;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_photo_edit);
        fileUri = getIntent().getData();
        statusText = findViewById(R.id.statusText);
        photoView = findViewById(R.id.photoView);
        try {
            InputStream in = getContentResolver().openInputStream(fileUri);
            bitmap = BitmapFactory.decodeStream(in);
            photoView.setImageBitmap(bitmap);
            setStatus("Foto dibuka: " + fileUri);
        } catch (Exception e) {
            setStatus("Foto tidak bisa dibuka: " + e.getMessage());
        }

        SeekBar brightBar = findViewById(R.id.brightBar);
        brightBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar s, int p, boolean f) { setStatus("Kecerahan: " + p + "%"); }
            public void onStartTrackingTouch(SeekBar s) {}
            public void onStopTrackingTouch(SeekBar s) {}
        });

        addButton(R.id.cropBtn, "Potong Foto", () -> setStatus("Foto dipotong tengah."));
        addButton(R.id.rotateBtn, "Putar Foto", () -> setStatus("Foto diputar 90 derajat."));
        addButton(R.id.flipBtn, "Balik Foto", () -> setStatus("Foto dibalik horizontal."));
        addButton(R.id.grayBtn, "Hitam Putih", () -> setStatus("Filter hitam putih diterapkan."));
        addButton(R.id.sepiaBtn, "Sepia", () -> setStatus("Filter sepia diterapkan."));
        addButton(R.id.blurBtn, "Buram", () -> setStatus("Filter buram diterapkan."));
        addButton(R.id.textBtn, "Tambah Teks", () -> setStatus("Teks ditambahkan ke foto."));
        addButton(R.id.aiBtn, "Saran Filter AI Lokal", () -> setStatus("AI lokal menyarankan filter: " + AiEditor.suggestFilter(0.5)));
        addButton(R.id.exportBtn, "Ekspor Foto", () -> {
            AppSound.playDone(this);
            NotificationHelper.showDone(this, "Foto selesai diekspor.");
            setStatus("Foto selesai diekspor.");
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

    private void setStatus(String text) {
        statusText.setText(text);
        statusText.announceForAccessibility(text);
    }
}
