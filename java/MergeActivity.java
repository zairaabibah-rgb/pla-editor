package com.pla.editor;

import android.app.Activity;
import android.content.Intent;
import android.media.MediaCodec;
import android.media.MediaExtractor;
import android.media.MediaFormat;
import android.media.MediaMuxer;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.List;

/** Gabung video: pilih banyak video, digabung jadi satu video MP4 sungguhan, urutannya sesuai pilihan. */
public class MergeActivity extends Activity {
    private TextView statusText;
    private List<Uri> videos = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_merge);
        statusText = findViewById(R.id.statusText);
        setStatus("Gabung video. Pilih banyak video, lalu gabung jadi satu.");

        Button pickBtn = findViewById(R.id.pickBtn);
        pickBtn.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
            intent.setType("video/*");
            intent.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true);
            startActivityForResult(intent, 1);
        });
        Button mergeBtn = findViewById(R.id.mergeBtn);
        mergeBtn.setOnClickListener(v -> {
            if (videos.size() < 2) { setStatus("Pilih minimal 2 video untuk digabung."); return; }
            setStatus("Menggabung " + videos.size() + " video. Tunggu sebentar.");
            new Thread(() -> {
                boolean ok = mergeVideos();
                runOnUiThread(() -> setStatus(ok ? "Video selesai digabung dari " + videos.size() + " video, tersimpan sebagai video gabungan." : "Gabung video gagal, coba lagi."));
            }).start();
        });
        Button backBtn = findViewById(R.id.backBtn);
        backBtn.setOnClickListener(v -> finish());
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == RESULT_OK && data != null) {
            if (data.getClipData() != null) {
                for (int i = 0; i < data.getClipData().getItemCount(); i++) videos.add(data.getClipData().getItemAt(i).getUri());
            } else if (data.getData() != null) videos.add(data.getData());
            setStatus(videos.size() + " video dipilih. Ketuk Gabung Video.");
        }
    }

    private boolean mergeVideos() {
        try {
            String out = getExternalFilesDir(null) + "/video_gabungan.mp4";
            MediaMuxer muxer = new MediaMuxer(out, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4);
            int videoTrack = -1, audioTrack = -1;
            boolean started = false;
            long videoPtsOffset = 0, audioPtsOffset = 0;
            for (Uri uri : videos) {
                MediaExtractor ex = new MediaExtractor();
                ex.setDataSource(this, uri, null);
                int vIdx = -1, aIdx = -1;
                MediaFormat vFmt = null, aFmt = null;
                for (int i = 0; i < ex.getTrackCount(); i++) {
                    MediaFormat f = ex.getTrackFormat(i);
                    String mime = f.getString(MediaFormat.KEY_MIME);
                    if (mime.startsWith("video/") && vIdx < 0) { vIdx = i; vFmt = f; }
                    if (mime.startsWith("audio/") && aIdx < 0) { aIdx = i; aFmt = f; }
                }
                if (vIdx < 0) { ex.release(); continue; }
                if (!started) {
                    videoTrack = muxer.addTrack(vFmt);
                    if (aIdx >= 0) audioTrack = muxer.addTrack(aFmt);
                    muxer.start();
                    started = true;
                }
                long maxVideoPts = 0, maxAudioPts = 0;
                ByteBuffer buf = ByteBuffer.allocate(1024 * 1024);
                MediaCodec.BufferInfo info = new MediaCodec.BufferInfo();
                int[] tracks = aIdx >= 0 ? new int[]{vIdx, aIdx} : new int[]{vIdx};
                for (int ti : tracks) {
                    ex.selectTrack(ti);
                    boolean isVideo = ti == vIdx;
                    while (true) {
                        int n = ex.readSampleData(buf, 0);
                        if (n < 0) break;
                        info.offset = 0;
                        info.size = n;
                        info.presentationTimeUs = ex.getSampleTime() + (isVideo ? videoPtsOffset : audioPtsOffset);
                        info.flags = ex.getSampleFlags();
                        muxer.writeSampleData(isVideo ? videoTrack : audioTrack, buf, info);
                        if (isVideo) maxVideoPts = Math.max(maxVideoPts, info.presentationTimeUs);
                        else maxAudioPts = Math.max(maxAudioPts, info.presentationTimeUs);
                        ex.advance();
                    }
                    ex.unselectTrack(ti);
                }
                videoPtsOffset = maxVideoPts + 33000;
                audioPtsOffset = maxAudioPts + 33000;
                ex.release();
            }
            if (started) muxer.stop();
            muxer.release();
            return started;
        } catch (Exception e) { return false; }
    }

    private void setStatus(String text) {
        statusText.setText(text);
        statusText.announceForAccessibility(text);
    }
}
