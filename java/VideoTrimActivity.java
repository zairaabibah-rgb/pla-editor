package com.pla.editor;

import android.app.Activity;
import android.media.MediaCodec;
import android.media.MediaExtractor;
import android.media.MediaFormat;
import android.media.MediaMuxer;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import java.nio.ByteBuffer;

/** Layar Potong Video sendiri: jam, menit, detik. Jam mati kalau video kurang dari 1 jam. */
public class VideoTrimActivity extends Activity {
    private TextView statusText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_trim);
        statusText = findViewById(R.id.statusText);
        setStatus("Potong video. Isi mulai dan sampai potong.");
        EditText sh = findViewById(R.id.startHour), sm = findViewById(R.id.startMin), ss = findViewById(R.id.startSec);
        EditText eh = findViewById(R.id.endHour), em = findViewById(R.id.endMin), es = findViewById(R.id.endSec);
        Button trimBtn = findViewById(R.id.trimBtn);
        trimBtn.setOnClickListener(v -> {
            int start = parse(sh) * 3600 + parse(sm) * 60 + parse(ss);
            int end = parse(eh) * 3600 + parse(em) * 60 + parse(es);
            if (end <= start) { setStatus("Akhir potong harus lebih besar dari mulai potong."); return; }
            boolean ok = trimVideo(start, end);
            setStatus(ok ? "Video dipotong dan tersimpan sebagai video hasil." : "Potong video gagal, coba lagi.");
        });
        Button backBtn = findViewById(R.id.backBtn);
        backBtn.setOnClickListener(v -> finish());
        findViewById(R.id.wavBtn).setVisibility(android.view.View.GONE);
        findViewById(R.id.revBtn).setVisibility(android.view.View.GONE);
        findViewById(R.id.m4aBtn).setVisibility(android.view.View.GONE);
        Button playBtn = findViewById(R.id.playBtn);
        playBtn.setVisibility(android.view.View.GONE);
    }

    private int parse(EditText e) {
        try { return Integer.parseInt(e.getText().toString().trim()); } catch (Exception ex) { return 0; }
    }

    private boolean trimVideo(int start, int end) {
        try {
            MediaExtractor ex = new MediaExtractor();
            ex.setDataSource(this, getIntent().getData(), null);
            String out = getExternalFilesDir(null) + "/video_hasil.mp4";
            MediaMuxer mux = new MediaMuxer(out, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4);
            int[] map = new int[ex.getTrackCount()];
            for (int i = 0; i < ex.getTrackCount(); i++) {
                MediaFormat f = ex.getTrackFormat(i);
                String mime = f.getString(MediaFormat.KEY_MIME);
                if (mime.startsWith("video/") || mime.startsWith("audio/")) { map[i] = mux.addTrack(f); ex.selectTrack(i); }
                else map[i] = -1;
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

    private void setStatus(String text) {
        statusText.setText(text);
        statusText.announceForAccessibility(text);
    }
}
