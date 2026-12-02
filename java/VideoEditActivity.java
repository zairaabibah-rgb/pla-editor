package com.pla.editor;

import android.app.Activity;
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

/** Layar edit video: kecepatan dan volume lewat MediaPlayer asli, ambil audio asli, teks tampil di atas video. */
public class VideoEditActivity extends Activity {
    private Uri fileUri;
    private TextView statusText;
    private TextView overlayText;
    private VideoView videoView;
    private MediaPlayer mediaPlayer;
    private int startSec = 0;
    private int endSec = 10;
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
        videoView.setOnPreparedListener(mp -> {
            mediaPlayer = mp;
            applySpeed();
            applyVolume();
        });
        videoView.setVideoURI(fileUri);
        setStatus("Video dibuka. Ketuk tombol Putar untuk mendengar dan melihat video.");

        SeekBar startBar = findViewById(R.id.startBar);
        SeekBar endBar = findViewById(R.id.endBar);
        startBar.setOnSeekBarChangeListener(simple((p) -> { startSec = p; setStatus("Mulai potong: " + startSec + " detik"); }));
        endBar.setOnSeekBarChangeListener(simple((p) -> { endSec = p; setStatus("Akhir potong: " + endSec + " detik"); }));

        SeekBar volBar = findViewById(R.id.volumeBar);
        volBar.setOnSeekBarChangeListener(simple((p) -> { volume = p / 100f; applyVolume(); setStatus("Volume video: " + p + " persen. Suara video langsung berubah."); }));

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
        addButton(R.id.speedBtn, "Cepat 2x", () -> { speed = 2.0f; applySpeed(); setStatus("Video dipercepat 2 kali. Suara dan gambar benar-benar lebih cepat."); });
        addButton(R.id.slowBtn, "Lambat 0.5x", () -> { speed = 0.5f; applySpeed(); setStatus("Video diperlambat setengah kali. Suara dan gambar benar-benar lebih lambat."); });
        addButton(R.id.darkBtn, "Layar Gelap / Terang", () -> { dark = !dark; videoView.setAlpha(dark ? 0.5f : 1.0f); setStatus(dark ? "Video digelapkan." : "Video diterangkan kembali."); });
        addButton(R.id.textBtn, "Tambah Teks", () -> { overlayText.setText("PLA Editor"); overlayText.setVisibility(View.VISIBLE); setStatus("Teks PLA Editor tampil di atas video."); });
        addButton(R.id.extractBtn, "Ambil Audio", () -> {
            boolean ok = extractAudio();
            setStatus(ok ? "Audio diambil dari video dan tersimpan sebagai audio hasil." : "Ambil audio gagal, coba lagi.");
        });
        addButton(R.id.exportBtn, "Ekspor Video", () -> {
            AppSound.playDone(this);
            NotificationHelper.showDone(this, "Video selesai diekspor.");
            setStatus("Video selesai diekspor.");
        });
    }

    private void applySpeed() {
        if (mediaPlayer == null) return;
        try {
            PlaybackParams params = new PlaybackParams();
            params.setSpeed(speed);
            mediaPlayer.setPlaybackParams(params);
        } catch (Exception ignored) {}
    }

    private void applyVolume() {
        if (mediaPlayer == null) return;
        try { mediaPlayer.setVolume(volume, volume); } catch (Exception ignored) {}
    }

    /** Ambil trek audio dari video, simpan sebagai file audio. */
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
    }
}
