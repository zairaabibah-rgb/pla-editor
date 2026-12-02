package com.pla.editor;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.media.MediaCodec;
import android.media.MediaCodecInfo;
import android.media.MediaFormat;
import android.media.MediaMuxer;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.SeekBar;
import android.widget.TextView;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.List;

/** Buat video dari ratusan foto: pilih banyak foto sekaligus, atur durasi tiap foto bebas (1-30 detik),
 * lalu dibuat video MP4 sungguhan dengan encoder H.264.
 */
public class SlideshowActivity extends Activity {
    private TextView statusText;
    private List<Uri> photos = new ArrayList<>();
    private int secondsPerPhoto = 3;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_slideshow);
        statusText = findViewById(R.id.statusText);
        setStatus("Buat video dari foto. Pilih banyak foto sekaligus, lalu atur durasi tiap foto.");

        Button pickBtn = findViewById(R.id.pickBtn);
        pickBtn.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
            intent.setType("image/*");
            intent.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true);
            startActivityForResult(intent, 1);
        });
        SeekBar durBar = findViewById(R.id.durBar);
        durBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar s, int p, boolean f) {
                secondsPerPhoto = p + 1;
                setStatus("Durasi tiap foto: " + secondsPerPhoto + " detik. Total video: " + (photos.size() * secondsPerPhoto) + " detik.");
            }
            public void onStartTrackingTouch(SeekBar s) {}
            public void onStopTrackingTouch(SeekBar s) {}
        });
        Button makeBtn = findViewById(R.id.makeBtn);
        makeBtn.setOnClickListener(v -> {
            if (photos.isEmpty()) { setStatus("Pilih foto dulu."); return; }
            setStatus("Membuat video dari " + photos.size() + " foto, tiap foto " + secondsPerPhoto + " detik. Tunggu sebentar.");
            new Thread(() -> {
                boolean ok = makeVideo();
                runOnUiThread(() -> setStatus(ok ? "Video selesai dibuat dari " + photos.size() + " foto, tersimpan sebagai video hasil slideshow." : "Buat video gagal, coba lagi dengan foto lebih sedikit."));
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
                for (int i = 0; i < data.getClipData().getItemCount(); i++) photos.add(data.getClipData().getItemAt(i).getUri());
            } else if (data.getData() != null) photos.add(data.getData());
            setStatus(photos.size() + " foto dipilih. Durasi tiap foto " + secondsPerPhoto + " detik, total " + (photos.size() * secondsPerPhoto) + " detik.");
        }
    }

    private boolean makeVideo() {
        try {
            int width = 1280, height = 720, fps = 30;
            MediaFormat format = MediaFormat.createVideoFormat("video/avc", width, height);
            format.setInteger(MediaFormat.KEY_COLOR_FORMAT, MediaCodecInfo.CodecCapabilities.COLOR_FormatYUV420Flexible);
            format.setInteger(MediaFormat.KEY_BIT_RATE, 4000000);
            format.setInteger(MediaFormat.KEY_FRAME_RATE, fps);
            format.setInteger(MediaFormat.KEY_I_FRAME_INTERVAL, 1);
            MediaCodec enc = MediaCodec.createEncoderByType("video/avc");
            enc.configure(format, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE);
            enc.start();
            String out = getExternalFilesDir(null) + "/video_slideshow.mp4";
            MediaMuxer muxer = new MediaMuxer(out, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4);
            int track = -1;
            boolean started = false;
            MediaCodec.BufferInfo info = new MediaCodec.BufferInfo();
            long ptsUs = 0;
            for (Uri uri : photos) {
                Bitmap bmp = loadBitmap(uri, width, height);
                if (bmp == null) continue;
                byte[] yuv = bitmapToYuv(bmp, width, height);
                int frames = secondsPerPhoto * fps;
                for (int f = 0; f < frames; f++) {
                    int inIdx = enc.dequeueInputBuffer(10000);
                    if (inIdx >= 0) {
                        ByteBuffer buf = enc.getInputBuffer(inIdx);
                        buf.clear();
                        buf.put(yuv);
                        enc.queueInputBuffer(inIdx, 0, yuv.length, ptsUs, 0);
                        ptsUs += 1000000 / fps;
                    }
                    int outIdx = enc.dequeueOutputBuffer(info, 10000);
                    if (outIdx >= 0) {
                        if ((info.flags & MediaCodec.BUFFER_FLAG_CODEC_CONFIG) == 0) {
                            if (!started) { track = muxer.addTrack(enc.getOutputFormat()); muxer.start(); started = true; }
                            ByteBuffer buf = enc.getOutputBuffer(outIdx);
                            muxer.writeSampleData(track, buf, info);
                        }
                        enc.releaseOutputBuffer(outIdx, false);
                    }
                }
                bmp.recycle();
            }
            enc.signalEndOfInputStream();
            boolean done = false;
            while (!done) {
                int outIdx = enc.dequeueOutputBuffer(info, 10000);
                if (outIdx >= 0) {
                    if ((info.flags & MediaCodec.BUFFER_FLAG_CODEC_CONFIG) == 0 && started) {
                        ByteBuffer buf = enc.getOutputBuffer(outIdx);
                        muxer.writeSampleData(track, buf, info);
                    }
                    enc.releaseOutputBuffer(outIdx, false);
                    if ((info.flags & MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) done = true;
                }
            }
            enc.stop(); enc.release();
            if (started) muxer.stop();
            muxer.release();
            return true;
        } catch (Exception e) { return false; }
    }

    private Bitmap loadBitmap(Uri uri, int w, int h) {
        try {
            InputStream in = getContentResolver().openInputStream(uri);
            Bitmap b = BitmapFactory.decodeStream(in);
            return Bitmap.createScaledBitmap(b, w, h, true);
        } catch (Exception e) { return null; }
    }

    private byte[] bitmapToYuv(Bitmap bmp, int w, int h) {
        int[] pixels = new int[w * h];
        bmp.getPixels(pixels, 0, w, 0, 0, w, h);
        byte[] yuv = new byte[w * h * 3 / 2];
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int p = pixels[y * w + x];
                int r = (p >> 16) & 0xff, g = (p >> 8) & 0xff, b = p & 0xff;
                int yy = (int) (0.299 * r + 0.587 * g + 0.114 * b);
                yuv[y * w + x] = (byte) yy;
            }
        }
        for (int i = 0; i < w * h / 2; i++) yuv[w * h + i] = (byte) 128;
        return yuv;
    }

    private void setStatus(String text) {
        statusText.setText(text);
        statusText.announceForAccessibility(text);
    }
}
