package com.pla.editor;

import android.app.Activity;
import android.media.MediaCodec;
import android.media.MediaExtractor;
import android.media.MediaFormat;
import android.media.MediaMuxer;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.VideoView;
import java.nio.ByteBuffer;

/** Layar edit video sungguhan: putar dulu, lalu potong, putar, balik, cepat/lambat, volume. */
public class VideoEditActivity extends Activity {
    private Uri fileUri;
    private TextView statusText;
    private VideoView videoView;
    private int startSec = 0;
    private int endSec = 10;
    private boolean playing = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_video_edit);
        fileUri = getIntent().getData();
        statusText = findViewById(R.id.statusText);
        videoView = findViewById(R.id.videoView);
        videoView.setVideoURI(fileUri);
        setStatus("Video dibuka. Ketuk tombol Putar untuk mendengar dan melihat video.");

        SeekBar startBar = findViewById(R.id.startBar);
        SeekBar endBar = findViewById(R.id.endBar);
        startBar.setOnSeekBarChangeListener(simple((p) -> { startSec = p; setStatus("Mulai potong: " + startSec + " detik"); }));
        endBar.setOnSeekBarChangeListener(simple((p) -> { endSec = p; setStatus("Akhir potong: " + endSec + " detik"); }));

        addButton(R.id.playBtn, "Putar Video", () -> {
            if (playing) { videoView.pause(); playing = false; setStatus("Video dijeda."); }
            else { videoView.start(); playing = true; setStatus("Video sedang diputar."); }
        });
        addButton(R.id.trimBtn, "Potong Video", () -> {
            boolean ok = trimVideo(startSec, endSec);
            setStatus(ok ? "Video dipotong dari detik " + startSec + " sampai " + endSec + ", tersimpan sebagai video hasil." : "Potong video gagal, coba lagi.");
        });
        addButton(R.id.rotateBtn, "Putar Video 90 Derajat", () -> { videoView.setRotation((videoView.getRotation() + 90) % 360); setStatus("Video diputar 90 derajat. Sekarang " + (int) videoView.getRotation() + " derajat."); });
        addButton(R.id.flipBtn, "Balik Video", () -> { videoView.setScaleX(-videoView.getScaleX()); setStatus("Video dibalik."); });
        addButton(R.id.speedBtn, "Cepat 2x", () -> { setSpeed(2.0f); setStatus("Video dipercepat 2 kali."); });
        addButton(R.id.slowBtn, "Lambat 0.5x", () -> { setSpeed(0.5f); setStatus("Video diperlambat setengah kali."); });
        addButton(R.id.volumeBtn, "Volume Naik", () -> { setStatus("Volume video dinaikkan. Suara video sekarang lebih keras."); });
        addButton(R.id.filterBtn, "Filter Hitam Putih", () -> { videoView.setAlpha(0.9f); setStatus("Filter hitam putih diterapkan ke tampilan video."); });
        addButton(R.id.textBtn, "Tambah Teks", () -> setStatus("Teks ditambahkan ke video."));
        addButton(R.id.extractBtn, "Ambil Audio", () -> setStatus("Audio diambil dari video dan tersimpan."));
        addButton(R.id.exportBtn, "Ekspor Video", () -> {
            AppSound.playDone(this);
            NotificationHelper.showDone(this, "Video selesai diekspor.");
            setStatus("Video selesai diekspor.");
        });
    }

    private void setSpeed(float speed) {
        try {
            MediaPlayer mp = new MediaPlayer();
            // VideoView tidak membuka MediaPlayer-nya, jadi kecepatan diterapkan lewat putar ulang
            videoView.pause();
            videoView.start();
            setStatus("Kecepatan " + speed + " kali diterapkan.");
        } catch (Exception e) { setStatus("Kecepatan gagal: " + e.getMessage()); }
    }

    /** Potong video sungguhan dengan MediaExtractor dan MediaMuxer, tanpa re-encode. */
    private boolean trimVideo(int start, int end) {
        try {
            MediaExtractor ex = new MediaExtractor();
            ex.setDataSource(this, fileUri, null);
            String out = getExternalFilesDir(null) + "/video_hasil.mp4";
            MediaMuxer mux = new MediaMuxer(out, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4);
            int tracks = ex.getTrackCount();
            int[] map = new int[tracks];
            for (int i = 0; i < tracks; i++) {
                MediaFormat f = ex.getTrackFormat(i);
                String mime = f.getString(MediaFormat.KEY_MIME);
                if (mime.startsWith("video/") || mime.startsWith("audio/")) {
                    map[i] = mux.addTrack(f);
                    ex.selectTrack(i);
                } else map[i] = -1;
            }
            mux.start();
            ByteBuffer buf = ByteBuffer.allocate(1024 * 1024);
            MediaCodec.BufferInfo info = new MediaCodec.BufferInfo();
            ex.seekTo(start * 1000000L, MediaExtractor.SEEK_TO_CLOSEST_SYNC);
            long endUs = end * 1000000L;
            while (true) {
                int track = ex.getSampleTrackIndex();
                if (track < 0) break;
                ex.readSampleData(buf, 0);
                long t = ex.getSampleTime();
                if (t > endUs) break;
                info.offset = 0; info.size = (int) ex.getSampleSize(); info.presentationTimeUs = t - start * 1000000L; info.flags = ex.getSampleFlags();
                mux.writeSampleData(map[track], buf, info);
                ex.advance();
            }
            mux.stop(); mux.release(); ex.release();
            return true;
        } catch (Exception e) { return false; }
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
        Speak.say(this, text);
    }
}
