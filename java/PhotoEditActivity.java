package com.pla.editor;

import android.app.Activity;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.SeekBar;
import android.widget.TextView;
import java.io.FileOutputStream;
import java.io.InputStream;

/** Layar edit foto sungguhan: filter dan putar benar-benar mengubah foto yang tampil. */
public class PhotoEditActivity extends Activity {
    private Uri fileUri;
    private TextView statusText;
    private ImageView photoView;
    private Bitmap bitmap;
    private Bitmap original;
    private float brightness = 1.0f;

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
            original = bitmap.copy(Bitmap.Config.ARGB_8888, true);
            photoView.setImageBitmap(bitmap);
            setStatus("Foto dibuka dan terlihat di layar.");
        } catch (Exception e) { setStatus("Foto tidak bisa dibuka: " + e.getMessage()); }

        SeekBar brightBar = findViewById(R.id.brightBar);
        brightBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar s, int p, boolean f) {
                brightness = p / 100f;
                applyBrightness();
                setStatus("Kecerahan: " + p + " persen. Foto langsung berubah.");
            }
            public void onStartTrackingTouch(SeekBar s) {}
            public void onStopTrackingTouch(SeekBar s) {}
        });

        addButton(R.id.cropBtn, "Potong Foto", () -> {
            if (bitmap == null) return;
            int w = bitmap.getWidth() / 2, h = bitmap.getHeight() / 2;
            bitmap = Bitmap.createBitmap(bitmap, w / 2, h / 2, w, h);
            photoView.setImageBitmap(bitmap);
            setStatus("Foto dipotong tengah. Foto di layar sekarang lebih kecil.");
        });
        addButton(R.id.rotateBtn, "Putar Foto", () -> {
            if (bitmap == null) return;
            Matrix m = new Matrix(); m.postRotate(90);
            bitmap = Bitmap.createBitmap(bitmap, 0, 0, bitmap.getWidth(), bitmap.getHeight(), m, true);
            photoView.setImageBitmap(bitmap);
            setStatus("Foto diputar 90 derajat. Foto di layar sekarang miring ke kanan.");
        });
        addButton(R.id.flipBtn, "Balik Foto", () -> {
            if (bitmap == null) return;
            Matrix m = new Matrix(); m.preScale(-1, 1);
            bitmap = Bitmap.createBitmap(bitmap, 0, 0, bitmap.getWidth(), bitmap.getHeight(), m, true);
            photoView.setImageBitmap(bitmap);
            setStatus("Foto dibalik kiri kanan.");
        });
        addButton(R.id.grayBtn, "Hitam Putih", () -> { applyColorMatrix(new float[]{0.3f,0.59f,0.11f,0,0, 0.3f,0.59f,0.11f,0,0, 0.3f,0.59f,0.11f,0,0, 0,0,0,1,0}); setStatus("Filter hitam putih diterapkan. Foto sekarang hitam putih."); });
        addButton(R.id.sepiaBtn, "Sepia", () -> { applyColorMatrix(new float[]{0.393f,0.769f,0.189f,0,0, 0.349f,0.686f,0.168f,0,0, 0.272f,0.534f,0.131f,0,0, 0,0,0,1,0}); setStatus("Filter sepia diterapkan. Foto sekarang warna coklat tua."); });
        addButton(R.id.blurBtn, "Buram", () -> {
            if (bitmap == null) return;
            Bitmap small = Bitmap.createScaledBitmap(bitmap, Math.max(1, bitmap.getWidth() / 8), Math.max(1, bitmap.getHeight() / 8), true);
            bitmap = Bitmap.createScaledBitmap(small, bitmap.getWidth(), bitmap.getHeight(), true);
            photoView.setImageBitmap(bitmap);
            setStatus("Filter buram diterapkan. Foto sekarang buram.");
        });
        addButton(R.id.textBtn, "Tambah Teks", () -> {
            if (bitmap == null) return;
            Bitmap out = bitmap.copy(Bitmap.Config.ARGB_8888, true);
            Canvas c = new Canvas(out);
            Paint p2 = new Paint();
            p2.setColor(android.graphics.Color.WHITE);
            p2.setTextSize(80);
            p2.setShadowLayer(5, 2, 2, android.graphics.Color.BLACK);
            c.drawText("PLA Editor", 40, 120, p2);
            bitmap = out;
            photoView.setImageBitmap(bitmap);
            setStatus("Teks PLA Editor ditulis di atas foto.");
        });
        addButton(R.id.aiBtn, "Saran Filter AI Lokal", () -> {
            String saran = AiEditor.suggestFilter(0.5);
            if (saran.contains("Sepia")) { applyColorMatrix(new float[]{0.393f,0.769f,0.189f,0,0, 0.349f,0.686f,0.168f,0,0, 0.272f,0.534f,0.131f,0,0, 0,0,0,1,0}); }
            else { applyColorMatrix(new float[]{0.3f,0.59f,0.11f,0,0, 0.3f,0.59f,0.11f,0,0, 0.3f,0.59f,0.11f,0,0, 0,0,0,1,0}); }
            setStatus("AI lokal menyarankan filter " + saran + " dan langsung diterapkan ke foto.");
        });
        addButton(R.id.exportBtn, "Ekspor Foto", () -> {
            try {
                String out = getExternalFilesDir(null) + "/foto_hasil.jpg";
                FileOutputStream fos = new FileOutputStream(out);
                bitmap.compress(Bitmap.CompressFormat.JPEG, 90, fos);
                fos.close();
                AppSound.playDone(this);
                NotificationHelper.showDone(this, "Foto selesai diekspor.");
                setStatus("Foto selesai diekspor dan tersimpan sebagai foto hasil.");
            } catch (Exception e) { setStatus("Ekspor foto gagal: " + e.getMessage()); }
        });
    }

    private void applyBrightness() {
        if (original == null) return;
        Bitmap out = Bitmap.createBitmap(original.getWidth(), original.getHeight(), Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(out);
        Paint p = new Paint();
        ColorMatrix cm = new ColorMatrix();
        cm.setScale(brightness, brightness, brightness, 1);
        p.setColorFilter(new ColorMatrixColorFilter(cm));
        c.drawBitmap(original, 0, 0, p);
        bitmap = out;
        photoView.setImageBitmap(bitmap);
    }

    private void applyColorMatrix(float[] m) {
        if (bitmap == null) return;
        Bitmap out = Bitmap.createBitmap(bitmap.getWidth(), bitmap.getHeight(), Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(out);
        Paint p = new Paint();
        p.setColorFilter(new ColorMatrixColorFilter(new ColorMatrix(m)));
        c.drawBitmap(bitmap, 0, 0, p);
        bitmap = out;
        photoView.setImageBitmap(bitmap);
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
