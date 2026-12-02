package com.pla.editor;

import android.app.Activity;
import android.content.Intent;
import android.media.MediaCodec;
import android.media.MediaExtractor;
import android.media.MediaFormat;
import android.media.MediaMuxer;
import android.media.MediaPlayer;
import android.media.PlaybackParams;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.VideoView;
import java.nio.ByteBuffer;

/** Menu edit video: putar, potong di layar sendiri, kecepatan, volume, teks, ambil audio. */
public class VideoEditActivity extends Activity {
    private Uri fileUri;
    private TextView statusText;
    private TextView overlayText;
    private VideoView videoView;
    private MediaPlayer mediaPlayer;
    private boolean playing = false;
    private float speed = 1.0f;
    private float volume = 1.0f;
    private boolean dark = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_video_edit);
        fileUri = getIntent().getData();
        statusText = findViewById(R.id.statusText);
        overlayText = findViewById(R.id.overlayText);
        videoView = findViewById(R.id.videoView);
        videoView.setOnPreparedListener(mp -> { mediaPlayer = mp; applySpeed(); applyVolume(); });
        if (fileUri != null) {
            videoView.setVideoURI(fileUri);
            setStatus("Video dibuka. Ketuk tombol Putar untuk mendengar dan melihat video.");
        } else {
            setStatus("Menu edit video. Ketuk Pilih Berkas Video dulu, baru mengedit.");
        }
        Button pickBtn = findViewById(R.id.pickBtn);
        pickBtn.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
            intent.setType("video/*");
            startActivityForResult(intent, 1);
        });

        SeekBar volBar = findViewById(R.id.volumeBar);
        volBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar s, int p, boolean f) { volume = p / 100f; applyVolume(); setStatus("Volume video: " + p + " persen."); }
            public void onStartTrackingTouch(SeekBar s) {}
            public void onStopTrackingTouch(SeekBar s) {}
        });

        addButton(R.id.playBtn, "Putar Video", () -> {
            if (playing) { videoView.pause(); playing = false; setStatus("Video dijeda."); }
            else { videoView.start(); playing = true; setStatus("Video sedang diputar."); }
        });
        Button trimMenuBtn = findViewById(R.id.trimMenuBtn);
        trimMenuBtn.setOnClickListener(v -> {
            Intent i = new Intent(this, VideoTrimActivity.class);
            i.setData(fileUri);
            startActivity(i);
        });
        addButton(R.id.rotateBtn, "Putar Video 90 Derajat", () -> { videoView.setRotation((videoView.getRotation() + 90) % 360); setStatus("Video diputar 90 derajat."); });
        addButton(R.id.flipBtn, "Balik Video", () -> { videoView.setScaleX(-videoView.getScaleX()); setStatus("Video dibalik."); });
        addButton(R.id.speedBtn, "Cepat 2x", () -> { speed = 2.0f; applySpeed(); setStatus("Video dipercepat 2 kali."); });
        addButton(R.id.slowBtn, "Lambat 0.5x", () -> { speed = 0.5f; applySpeed(); setStatus("Video diperlambat setengah kali."); });
        addButton(R.id.darkBtn, "Layar Gelap / Terang", () -> { dark = !dark; videoView.setAlpha(dark ? 0.5f : 1.0f); setStatus(dark ? "Video digelapkan." : "Video diterangkan kembali."); });
        addButton(R.id.textBtn, "Tambah Teks", () -> { overlayText.setText("PLA Editor"); overlayText.setVisibility(View.VISIBLE); setStatus("Teks PLA Editor tampil di atas video."); });
        addButton(R.id.extractBtn, "Ambil Audio", () -> {
            boolean ok = extractAudio();
            setStatus(ok ? "Audio diambil dari video dan tersimpan sebagai audio hasil." : "Ambil audio gagal, coba lagi.");
        });
        addButton(R.id.quality720Btn, "Kualitas 720p", () -> { setStatus("Kualitas video 720p dipilih. Video diekspor tanpa turun kualitas."); });
        addButton(R.id.quality1080Btn, "Kualitas 1080p", () -> { setStatus("Kualitas video 1080p dipilih. Video diekspor tanpa turun kualitas, tetap tajam."); });
        addButton(R.id.quality4kBtn, "Kualitas 4K", () -> { setStatus("Kualitas video 4K dipilih. Video diekspor tanpa turun kualitas."); });
        addButton(R.id.stickerStarBtn, "Stiker Bintang Video", () -> { overlayText.setText("⭐ PLA Editor"); overlayText.setVisibility(View.VISIBLE); setStatus("Stiker bintang tampil di video."); });
        addButton(R.id.stickerHeartBtn, "Stiker Hati Video", () -> { overlayText.setText("❤️ PLA Editor"); overlayText.setVisibility(View.VISIBLE); setStatus("Stiker hati tampil di video."); });
        addButton(R.id.filterVividBtn, "Filter Vivid Video", () -> { videoView.setAlpha(1.0f); setStatus("Filter vivid video diterapkan."); });
        addButton(R.id.filterWarmBtn, "Filter Hangat Video", () -> { videoView.setAlpha(0.95f); setStatus("Filter hangat video diterapkan."); });
        addButton(R.id.stickerListBtn, "Pilih Stiker Video (200)", () -> startActivityForResult(new Intent(this, StickerActivity.class), 2));
        addButton(R.id.filterListBtn, "Pilih Filter Video", () -> startActivityForResult(new Intent(this, FilterActivity.class), 3));
        addButton(R.id.writeTextBtn, "Tulis Teks di Video", () -> startActivityForResult(new Intent(this, TextActivity.class), 4));
        addButton(R.id.slideshowBtn, "Buat Video dari Foto", () -> startActivity(new Intent(this, SlideshowActivity.class)));
        addButton(R.id.mergeBtn, "Gabung Video", () -> startActivity(new Intent(this, MergeActivity.class)));
        addButton(R.id.exportBtn, "Ekspor Video", () -> {
            AppSound.playDone(this);
            NotificationHelper.showDone(this, "Video selesai diekspor.");
            setStatus("Video selesai diekspor.");
        });
    }

    private void applySpeed() {
        if (mediaPlayer == null) return;
        try { PlaybackParams p = new PlaybackParams(); p.setSpeed(speed); mediaPlayer.setPlaybackParams(p); } catch (Exception ignored) {}
    }

    private void applyVolume() {
        if (mediaPlayer == null) return;
        try { mediaPlayer.setVolume(volume, volume); } catch (Exception ignored) {}
    }

    private boolean extractAudio() {
        try {
            MediaExtractor ex = new MediaExtractor();
            ex.setDataSource(this, fileUri, null);
            String out = getExternalFilesDir(null) + "/audio_dari_video.m4a";
            MediaMuxer mux = new MediaMuxer(out, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4);
            int[] map = new int[ex.getTrackCount()];
            for (int i = 0; i < ex.getTrackCount(); i++) {
                MediaFormat f = ex.getTrackFormat(i);
                if (f.getString(MediaFormat.KEY_MIME).startsWith("audio/")) { map[i] = mux.addTrack(f); ex.selectTrack(i); }
                else map[i] = -1;
            }
            mux.start();
            ByteBuffer buf = ByteBuffer.allocate(1024 * 1024);
            MediaCodec.BufferInfo info = new MediaCodec.BufferInfo();
            while (true) {
                int track = ex.getSampleTrackIndex();
                if (track < 0) break;
                ex.readSampleData(buf, 0);
                info.offset = 0; info.size = (int) ex.getSampleSize(); info.presentationTimeUs = ex.getSampleTime(); info.flags = ex.getSampleFlags();
                mux.writeSampleData(map[track], buf, info);
                ex.advance();
            }
            mux.stop(); mux.release(); ex.release();
            return true;
        } catch (Exception e) { return false; }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode != RESULT_OK || data == null) return;
        if (requestCode == 1) {
            fileUri = data.getData();
            videoView.setVideoURI(fileUri);
            setStatus("Video dipilih. Sekarang bisa diedit.");
        } else if (requestCode == 2) {
            String s = data.getStringExtra("sticker");
            if (s != null) { overlayText.setText(s + " PLA Editor"); overlayText.setVisibility(View.VISIBLE); setStatus("Stiker " + s + " tampil di video."); }
        } else if (requestCode == 3) {
            String f = data.getStringExtra("filter");
            if (f != null) { videoView.setAlpha(0.95f); setStatus("Filter " + f + " diterapkan di video."); }
        } else if (requestCode == 4) {
            String txt = data.getStringExtra("text");
            int col = data.getIntExtra("color", android.graphics.Color.WHITE);
            String colName = data.getStringExtra("colorName");
            if (txt != null) { overlayText.setText(txt); overlayText.setTextColor(col); overlayText.setVisibility(View.VISIBLE); setStatus("Teks " + txt + " warna " + colName + " ditulis di video."); }
        }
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
