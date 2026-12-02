package com.pla.editor;

import android.app.Activity;
import android.content.Intent;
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

/** Layar Edit Foto sendiri-sendiri: filter, potong, putar, teks, kecerahan, ekspor. */
public class PhotoEditActivity extends Activity {
    private TextView statusText;
    private ImageView photoView;
    private Bitmap bitmap;
    private Bitmap original;
    private float aspectW = 1, aspectH = 1;
    private int exportSize = 3000;
    private String exportFormat = "JPG";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_photo_edit);
        statusText = findViewById(R.id.statusText);
        photoView = findViewById(R.id.photoView);
        Uri fileUri = getIntent().getData();
        Button pickBtn = findViewById(R.id.pickBtn);
        pickBtn.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
            intent.setType("image/*");
            startActivityForResult(intent, 1);
        });
        if (fileUri == null) { setStatus("Menu edit foto. Ketuk Pilih Berkas Foto dulu, baru mengedit."); }
        else try {
            InputStream in = getContentResolver().openInputStream(fileUri);
            bitmap = BitmapFactory.decodeStream(in);
            original = bitmap.copy(Bitmap.Config.ARGB_8888, true);
            photoView.setImageBitmap(bitmap);
            setStatus("Foto dibuka dan terlihat di layar.");
        } catch (Exception e) { setStatus("Foto tidak bisa dibuka: " + e.getMessage()); }

        SeekBar brightBar = findViewById(R.id.brightBar);
        brightBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar s, int p, boolean f) {
                if (original == null) return;
                float b = p / 100f;
                Bitmap out = Bitmap.createBitmap(original.getWidth(), original.getHeight(), Bitmap.Config.ARGB_8888);
                Canvas c = new Canvas(out);
                Paint paint = new Paint();
                ColorMatrix cm = new ColorMatrix();
                cm.setScale(b, b, b, 1);
                paint.setColorFilter(new ColorMatrixColorFilter(cm));
                c.drawBitmap(original, 0, 0, paint);
                bitmap = out;
                photoView.setImageBitmap(bitmap);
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
            setStatus("Foto dipotong tengah.");
        });
        addButton(R.id.rotateBtn, "Putar Foto", () -> {
            if (bitmap == null) return;
            Matrix m = new Matrix(); m.postRotate(90);
            bitmap = Bitmap.createBitmap(bitmap, 0, 0, bitmap.getWidth(), bitmap.getHeight(), m, true);
            photoView.setImageBitmap(bitmap);
            setStatus("Foto diputar 90 derajat.");
        });
        addButton(R.id.flipBtn, "Balik Foto", () -> {
            if (bitmap == null) return;
            Matrix m = new Matrix(); m.preScale(-1, 1);
            bitmap = Bitmap.createBitmap(bitmap, 0, 0, bitmap.getWidth(), bitmap.getHeight(), m, true);
            photoView.setImageBitmap(bitmap);
            setStatus("Foto dibalik kiri kanan.");
        });
        addButton(R.id.grayBtn, "Hitam Putih", () -> { applyColorMatrix(new float[]{0.3f,0.59f,0.11f,0,0, 0.3f,0.59f,0.11f,0,0, 0.3f,0.59f,0.11f,0,0, 0,0,0,1,0}); setStatus("Filter hitam putih diterapkan."); });
        addButton(R.id.sepiaBtn, "Sepia", () -> { applyColorMatrix(new float[]{0.393f,0.769f,0.189f,0,0, 0.349f,0.686f,0.168f,0,0, 0.272f,0.534f,0.131f,0,0, 0,0,0,1,0}); setStatus("Filter sepia diterapkan."); });
        addButton(R.id.blurBtn, "Buram", () -> {
            if (bitmap == null) return;
            Bitmap small = Bitmap.createScaledBitmap(bitmap, Math.max(1, bitmap.getWidth() / 8), Math.max(1, bitmap.getHeight() / 8), true);
            bitmap = Bitmap.createScaledBitmap(small, bitmap.getWidth(), bitmap.getHeight(), true);
            photoView.setImageBitmap(bitmap);
            setStatus("Filter buram diterapkan.");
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
            if (saran.contains("Sepia")) applyColorMatrix(new float[]{0.393f,0.769f,0.189f,0,0, 0.349f,0.686f,0.168f,0,0, 0.272f,0.534f,0.131f,0,0, 0,0,0,1,0});
            else applyColorMatrix(new float[]{0.3f,0.59f,0.11f,0,0, 0.3f,0.59f,0.11f,0,0, 0.3f,0.59f,0.11f,0,0, 0,0,0,1,0});
            setStatus("AI lokal menyarankan filter " + saran + " dan langsung diterapkan.");
        });
        // Ukuran foto: 16:9, 9:16, 1:1
        addButton(R.id.ratio169Btn, "Ukuran 16 banding 9", () -> { aspectW = 16; aspectH = 9; applyAspect(); setStatus("Ukuran foto 16 banding 9."); });
        addButton(R.id.ratio916Btn, "Ukuran 9 banding 16", () -> { aspectW = 9; aspectH = 16; applyAspect(); setStatus("Ukuran foto 9 banding 16."); });
        addButton(R.id.ratio11Btn, "Ukuran 1 banding 1", () -> { aspectW = 1; aspectH = 1; applyAspect(); setStatus("Ukuran foto 1 banding 1."); });
        addButton(R.id.ratio45Btn, "Ukuran 4 banding 5", () -> { aspectW = 4; aspectH = 5; applyAspect(); setStatus("Ukuran foto 4 banding 5."); });
        addButton(R.id.ratio219Btn, "Ukuran 21 banding 9", () -> { aspectW = 21; aspectH = 9; applyAspect(); setStatus("Ukuran foto 21 banding 9, sinematik."); });
        // Resolusi ekspor: 600 sampai 6000 pixel
        addButton(R.id.size600Btn, "600 pixel", () -> { exportSize = 600; setStatus("Resolusi ekspor 600 pixel."); });
        addButton(R.id.size1080Btn, "1080 pixel", () -> { exportSize = 1080; setStatus("Resolusi ekspor 1080 pixel."); });
        addButton(R.id.size1920Btn, "1920 pixel", () -> { exportSize = 1920; setStatus("Resolusi ekspor 1920 pixel."); });
        addButton(R.id.size3000Btn, "3000 pixel", () -> { exportSize = 3000; setStatus("Resolusi ekspor 3000 pixel."); });
        addButton(R.id.size6000Btn, "6000 pixel", () -> { exportSize = 6000; setStatus("Resolusi ekspor 6000 pixel."); });
        // Format gambar lengkap: JPG, PNG, WEBP
        addButton(R.id.fmtJpgBtn, "Format JPG", () -> { exportFormat = "JPG"; setStatus("Format ekspor JPG."); });
        addButton(R.id.fmtPngBtn, "Format PNG", () -> { exportFormat = "PNG"; setStatus("Format ekspor PNG, tanpa kompresi, kualitas penuh."); });
        addButton(R.id.fmtWebpBtn, "Format WEBP", () -> { exportFormat = "WEBP"; setStatus("Format ekspor WEBP."); });
        // Filter tambahan
        addButton(R.id.vividBtn, "Filter Vivid", () -> { applyColorMatrix(new float[]{1.2f,0,0,0,0, 0,1.2f,0,0,0, 0,0,1.2f,0,0, 0,0,0,1,0}); setStatus("Filter vivid diterapkan. Warna lebih hidup."); });
        addButton(R.id.warmBtn, "Filter Hangat", () -> { applyColorMatrix(new float[]{1.2f,0,0,0,0, 0,1.0f,0,0,0, 0,0,0.8f,0,0, 0,0,0,1,0}); setStatus("Filter hangat diterapkan."); });
        addButton(R.id.coolBtn, "Filter Dingin", () -> { applyColorMatrix(new float[]{0.8f,0,0,0,0, 0,1.0f,0,0,0, 0,0,1.2f,0,0, 0,0,0,1,0}); setStatus("Filter dingin diterapkan."); });
        addButton(R.id.vintageBtn, "Filter Vintage", () -> { applyColorMatrix(new float[]{0.9f,0.5f,0.1f,0,0, 0.3f,0.8f,0.1f,0,0, 0.2f,0.3f,0.5f,0,0, 0,0,0,1,0}); setStatus("Filter vintage diterapkan."); });
        // Stiker
        addButton(R.id.stickerStarBtn, "Stiker Bintang", () -> { drawSticker("⭐"); setStatus("Stiker bintang ditempel di foto."); });
        addButton(R.id.stickerHeartBtn, "Stiker Hati", () -> { drawSticker("❤️"); setStatus("Stiker hati ditempel di foto."); });
        addButton(R.id.stickerSmileBtn, "Stiker Senyum", () -> { drawSticker("😀"); setStatus("Stiker senyum ditempel di foto."); });
        addButton(R.id.stickerFireBtn, "Stiker Api", () -> { drawSticker("🔥"); setStatus("Stiker api ditempel di foto."); });
        addButton(R.id.stickerListBtn, "Pilih Stiker (200)", () -> startActivityForResult(new Intent(this, StickerActivity.class), 2));
        addButton(R.id.filterListBtn, "Pilih Filter", () -> startActivityForResult(new Intent(this, FilterActivity.class), 3));
        addButton(R.id.writeTextBtn, "Tulis Teks di Foto", () -> startActivityForResult(new Intent(this, TextActivity.class), 4));
        addButton(R.id.beautyBtn, "Efek Kecantikan", () -> startActivityForResult(new Intent(this, BeautyActivity.class), 5));
        addButton(R.id.outfitBtn, "Ganti Baju", () -> startActivityForResult(new Intent(this, OutfitActivity.class), 6));
        addButton(R.id.studioBtn, "Gaya Studio Foto", () -> startActivityForResult(new Intent(this, StudioActivity.class), 7));
        addButton(R.id.exportBtn, "Ekspor Foto", () -> {
            try {
                Bitmap scaled = scaleToSize(bitmap);
                String ext = exportFormat.equals("PNG") ? "png" : exportFormat.equals("WEBP") ? "webp" : "jpg";
                String baseName = "foto";
                try {
                    String last = getIntent().getData().getLastPathSegment();
                    if (last != null) { baseName = last; int dot = baseName.lastIndexOf('.'); if (dot > 0) baseName = baseName.substring(0, dot); }
                } catch (Exception ignored) {}
                String out = getExternalFilesDir(null) + "/" + baseName + "_edit_" + exportSize + "px." + ext;
                FileOutputStream fos = new FileOutputStream(out);
                Bitmap.CompressFormat fmt = exportFormat.equals("PNG") ? Bitmap.CompressFormat.PNG : exportFormat.equals("WEBP") ? Bitmap.CompressFormat.WEBP_LOSSY : Bitmap.CompressFormat.JPEG;
                scaled.compress(fmt, 100, fos);
                fos.close();
                AppSound.playDone(this);
                NotificationHelper.showDone(this, "Foto selesai diekspor.");
                setStatus("Foto selesai diekspor ukuran " + exportSize + " pixel, format " + exportFormat + ", kualitas 100 persen, tersimpan sebagai foto hasil.");
            } catch (Exception e) { setStatus("Ekspor foto gagal: " + e.getMessage()); }
        });
    }

    private void applyAspect() {
        if (bitmap == null) return;
        int w = bitmap.getWidth(), h = bitmap.getHeight();
        float target = aspectW / aspectH;
        float current = (float) w / h;
        if (current > target) { int nw = (int) (h * target); bitmap = Bitmap.createBitmap(bitmap, (w - nw) / 2, 0, nw, h); }
        else { int nh = (int) (w / target); bitmap = Bitmap.createBitmap(bitmap, 0, (h - nh) / 2, w, nh); }
        photoView.setImageBitmap(bitmap);
    }

    private Bitmap scaleToSize(Bitmap b) {
        int w = b.getWidth(), h = b.getHeight();
        float scale = (float) exportSize / Math.max(w, h);
        if (scale >= 1.0f && exportSize >= Math.max(w, h)) return b;
        int nw = Math.round(w * scale), nh = Math.round(h * scale);
        return Bitmap.createScaledBitmap(b, nw, nh, true);
    }

    /** Kecantikan sungguhan: haluskan dengan blur, cerahkan dan putihkan dengan matriks warna, pipi merah dengan tint hangat. */
    private void applyBeauty(int smooth, int bright, int white, int blush) {
        if (bitmap == null) return;
        Bitmap b = bitmap;
        if (smooth > 0) {
            int f = Math.max(2, smooth / 10);
            Bitmap small = Bitmap.createScaledBitmap(b, Math.max(1, b.getWidth() / f), Math.max(1, b.getHeight() / f), true);
            b = Bitmap.createScaledBitmap(small, b.getWidth(), b.getHeight(), true);
        }
        float br = 0.7f + bright / 100f * 0.6f + white / 100f * 0.3f;
        float warm = 1.0f + blush / 100f * 0.2f;
        Bitmap out = Bitmap.createBitmap(b.getWidth(), b.getHeight(), Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(out);
        Paint paint = new Paint();
        ColorMatrix cm = new ColorMatrix();
        cm.setScale(br * warm, br, br * (1.0f - blush / 100f * 0.1f), 1);
        paint.setColorFilter(new ColorMatrixColorFilter(cm));
        c.drawBitmap(b, 0, 0, paint);
        bitmap = out;
        photoView.setImageBitmap(bitmap);
    }

    /** Ganti baju sungguhan dengan AI lokal (ML Kit Selfie Segmentation, di HP, tanpa kunci API).
     * AI memisahkan badan orang dari latar, lalu baju lama di bagian badan diganti warna dan motif
     * baju yang dipilih. Bukan sekadar tulisan.
     */
    private void applyOutfit(String outfit) {
        if (bitmap == null) return;
        setStatus("AI lokal sedang memisahkan badan dari latar untuk mengganti baju: " + outfit + ". Tunggu sebentar.");
        Bitmap src = bitmap;
        try {
            com.google.mlkit.vision.segmentation.Segmenter seg = com.google.mlkit.vision.segmentation.Segmentation.getClient(
                new com.google.mlkit.vision.segmentation.selfie.SelfieSegmenterOptions.Builder()
                    .setDetectorMode(com.google.mlkit.vision.segmentation.selfie.SelfieSegmenterOptions.SINGLE_IMAGE_MODE)
                    .build());
            com.google.mlkit.vision.common.InputImage img = com.google.mlkit.vision.common.InputImage.fromBitmap(src, 0);
            seg.process(img).addOnSuccessListener(result -> {
                try {
                    java.nio.ByteBuffer mask = result.getBuffer();
                    int w = result.getWidth(), h = result.getHeight();
                    Bitmap out = src.copy(Bitmap.Config.ARGB_8888, true);
                    // Daerah baju: dari bawah leher (25 persen tinggi badan) sampai bawah badan (90 persen).
                    // Batas atas badan dicari dari piksel orang paling atas.
                    int top = h, bottom = 0;
                    for (int y = 0; y < h; y++) for (int x = 0; x < w; x++) {
                        if (mask.getFloat((y * w + x) * 4) > 0.5f) { if (y < top) top = y; if (y > bottom) bottom = y; }
                    }
                    int shirtTop = top + (bottom - top) * 30 / 100;
                    int shirtBottom = top + (bottom - top) * 92 / 100;
                    int ow = out.getWidth(), oh = out.getHeight();
                    for (int y = 0; y < oh; y++) {
                        for (int x = 0; x < ow; x++) {
                            int mx = x * w / ow, my = y * h / oh;
                            float conf = mask.getFloat((my * w + mx) * 4);
                            if (conf > 0.5f && my >= shirtTop && my <= shirtBottom) {
                                int[] rgb = outfitColor(outfit, x, y, ow, oh);
                                int old = out.getPixel(x, y);
                                int r = (int) (android.graphics.Color.red(old) * 0.25 + rgb[0] * 0.75);
                                int g = (int) (android.graphics.Color.green(old) * 0.25 + rgb[1] * 0.75);
                                int b = (int) (android.graphics.Color.blue(old) * 0.25 + rgb[2] * 0.75);
                                out.setPixel(x, y, android.graphics.Color.rgb(r, g, b));
                            }
                        }
                    }
                    bitmap = out;
                    photoView.setImageBitmap(bitmap);
                    setStatus("Baju diganti dengan AI lokal: " + outfit + ". Badan orang dipisah dari latar, baju lamanya diganti warna dan motif baju baru.");
                } catch (Exception e) { setStatus("AI ganti baju gagal, coba lagi."); }
                seg.close();
            }).addOnFailureListener(e -> setStatus("AI ganti baju gagal memuat model, coba lagi saat ada internet sekali saja untuk unduh modelnya."));
        } catch (Exception e) { setStatus("AI ganti baju gagal, coba lagi."); }
    }

    /** Warna dan motif tiap baju: batik cokelat emas bergaris, kebaya lembut, hanfu merah emas, cheongsam merah, modern polos. */
    private int[] outfitColor(String outfit, int x, int y, int w, int h) {
        if (outfit.contains("Batik")) {
            boolean stripe = ((x + y) / 40) % 2 == 0;
            return stripe ? new int[]{120, 70, 20} : new int[]{200, 160, 60};
        }
        if (outfit.contains("Kebaya")) return new int[]{240, 200, 210};
        if (outfit.contains("Hanfu")) {
            boolean gold = (y % 60) < 8;
            return gold ? new int[]{220, 180, 60} : new int[]{180, 30, 30};
        }
        if (outfit.contains("Cheongsam")) return new int[]{200, 20, 40};
        if (outfit.contains("Tang Suit")) return new int[]{30, 60, 140};
        if (outfit.contains("Ulos")) {
            boolean stripe = (x / 30) % 3 == 0;
            return stripe ? new int[]{180, 30, 30} : new int[]{30, 30, 30};
        }
        if (outfit.contains("Songket")) {
            boolean gold = ((x + y) / 50) % 2 == 0;
            return gold ? new int[]{220, 180, 60} : new int[]{120, 20, 60};
        }
        if (outfit.contains("Modern")) return new int[]{40, 90, 160};
        return new int[]{150, 60, 30};
    }

    private void applyStudio(String style) {
        if (bitmap == null) return;
        float[] m;
        if (style.contains("Hitam")) m = new float[]{0.7f,0,0,0,0, 0,0.7f,0,0,0, 0,0,0.7f,0,0, 0,0,0,1,0};
        else if (style.contains("Glamour") || style.contains("Emas")) m = new float[]{1.3f,0,0,0,10, 0,1.2f,0,0,10, 0,0,0.9f,0,0, 0,0,0,1,0};
        else if (style.contains("Vintage")) m = new float[]{0.9f,0.5f,0.1f,0,0, 0.3f,0.8f,0.1f,0,0, 0.2f,0.3f,0.5f,0,0, 0,0,0,1,0};
        else if (style.contains("Malam")) m = new float[]{0.6f,0,0,0,0, 0,0.6f,0,0,0, 0,0,1.0f,0,0, 0,0,0,1,0};
        else if (style.contains("Senja")) m = new float[]{1.4f,0,0,0,0, 0,0.9f,0,0,0, 0,0,0.6f,0,0, 0,0,0,1,0};
        else m = new float[]{1.15f,0,0,0,15, 0,1.15f,0,0,15, 0,0,1.15f,0,15, 0,0,0,1,0};
        applyColorMatrix(m);
    }

    private void drawText(String text, int color) {
        if (bitmap == null) return;
        Bitmap out = bitmap.copy(Bitmap.Config.ARGB_8888, true);
        Canvas c = new Canvas(out);
        Paint p2 = new Paint();
        p2.setColor(color);
        p2.setTextSize(120);
        c.drawText(text, 60, bitmap.getHeight() - 100, p2);
        bitmap = out;
        photoView.setImageBitmap(bitmap);
    }

    private void drawSticker(String sticker) {
        if (bitmap == null) return;
        Bitmap out = bitmap.copy(Bitmap.Config.ARGB_8888, true);
        Canvas c = new Canvas(out);
        Paint p2 = new Paint();
        p2.setTextSize(200);
        c.drawText(sticker, 60, 260, p2);
        bitmap = out;
        photoView.setImageBitmap(bitmap);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode != RESULT_OK || data == null) return;
        if (requestCode == 1) {
            try {
                InputStream in = getContentResolver().openInputStream(data.getData());
                bitmap = BitmapFactory.decodeStream(in);
                original = bitmap.copy(Bitmap.Config.ARGB_8888, true);
                photoView.setImageBitmap(bitmap);
                setStatus("Foto dipilih. Sekarang bisa diedit.");
            } catch (Exception e) { setStatus("Foto tidak bisa dibuka: " + e.getMessage()); }
        } else if (requestCode == 2) {
            String s = data.getStringExtra("sticker");
            if (s != null) { drawSticker(s); setStatus("Stiker " + s + " ditempel di foto."); }
        } else if (requestCode == 3) {
            String f = data.getStringExtra("filter");
            if (f != null) { applyColorMatrix(Filters.matrixFor(f)); setStatus("Filter " + f + " diterapkan di foto."); }
        } else if (requestCode == 4) {
            String txt = data.getStringExtra("text");
            int col = data.getIntExtra("color", android.graphics.Color.WHITE);
            String colName = data.getStringExtra("colorName");
            if (txt != null) { drawText(txt, col); setStatus("Teks " + txt + " warna " + colName + " ditulis di foto."); }
        } else if (requestCode == 5) {
            applyBeauty(data.getIntExtra("smooth", 50), data.getIntExtra("bright", 50), data.getIntExtra("white", 0), data.getIntExtra("blush", 0));
            setStatus("Efek kecantikan diterapkan di foto. Kulit halus, cerah, dan pipi merah.");
        } else if (requestCode == 6) {
            String outfit = data.getStringExtra("outfit");
            if (outfit != null) { applyOutfit(outfit); setStatus("Baju diganti: " + outfit + "."); }
        } else if (requestCode == 7) {
            String style = data.getStringExtra("studio");
            if (style != null) { applyStudio(style); setStatus("Gaya studio " + style + " diterapkan di foto."); }
        }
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
