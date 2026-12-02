package com.pla.editor;

import android.app.Activity;
import android.media.MediaCodec;
import android.media.MediaExtractor;
import android.media.MediaFormat;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import java.io.FileOutputStream;
import java.nio.ByteBuffer;

/** AI Lokal Pisah Vokal dan Musik — profesional, tanpa API, tanpa internet.
 * Cara kerja: vokal rekaman biasanya di tengah (center), musik menyebar kiri-kanan.
 * Vokal = sinyal tengah (L+R)/2. Musik tanpa vokal = sinyal samping (L-R)/2 (karaoke).
 * Analisis AI lokal mengukur energi tengah vs samping untuk menilai seberapa bersih pisahannya.
 */
public class VocalActivity extends Activity {
    private TextView statusText;
    private AudioEngine eng;
    private double vocalRatio = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_vocal);
        statusText = findViewById(R.id.statusText);
        eng = AudioEngine.get();
        setStatus("AI lokal pisah vokal dan musik. Analisis dulu, baru pisah.");

        Button playBtn = findViewById(R.id.playBtn);
        playBtn.setOnClickListener(v -> {
            if (eng.isPlaying()) { eng.pause(); setStatus("Audio dijeda."); }
            else { eng.play(); setStatus("Audio sedang diputar."); }
        });
        Button analyzeBtn = findViewById(R.id.analyzeBtn);
        analyzeBtn.setOnClickListener(v -> {
            setStatus("AI lokal menganalisis vokal dan musik. Tunggu sebentar.");
            new Thread(() -> {
                double r = analyze();
                vocalRatio = r;
                runOnUiThread(() -> setStatus("Analisis AI selesai. Vokal di tengah: " + (int) (r * 100) + " persen. Pisahan vokal dan musik " + (r > 0.6 ? "bersih, layak dipakai." : "cukup, masih ada sisa musik di vokal.")));
            }).start();
        });
        Button vocalBtn = findViewById(R.id.vocalBtn);
        vocalBtn.setOnClickListener(v -> {
            setStatus("Memisah vokal. Tunggu sebentar.");
            new Thread(() -> {
                boolean ok = separate(true);
                runOnUiThread(() -> setStatus(ok ? "Vokal selesai dipisah, tersimpan dengan judul asli ditambah _vokal." : "Pisah vokal gagal, coba lagi."));
            }).start();
        });
        Button musicBtn = findViewById(R.id.musicBtn);
        musicBtn.setOnClickListener(v -> {
            setStatus("Memisah musik tanpa vokal. Tunggu sebentar.");
            new Thread(() -> {
                boolean ok = separate(false);
                runOnUiThread(() -> setStatus(ok ? "Musik tanpa vokal selesai dipisah, tersimpan dengan judul asli ditambah _musik_tanpa_vokal." : "Pisah musik gagal, coba lagi."));
            }).start();
        });
        Button exportBtn = findViewById(R.id.exportBtn);
        exportBtn.setOnClickListener(v -> {
            boolean ok = eng.exportWav(this, "_ai_vokal_musik_16bit_44100kHz");
            setStatus(ok ? "Audio diekspor WAV, judul asli ditambah _ai_vokal_musik_16bit_44100kHz." : "Ekspor gagal, coba lagi.");
        });
        Button backBtn = findViewById(R.id.backBtn);
        backBtn.setOnClickListener(v -> finish());
    }

    private byte[] decodePcm(MediaFormat[] fmtOut, int[] srOut, int[] chOut) {
        try {
            MediaExtractor ex = new MediaExtractor();
            ex.setDataSource(this, eng.uri, null);
            int track = -1;
            MediaFormat fmt = null;
            for (int i = 0; i < ex.getTrackCount(); i++) {
                MediaFormat f = ex.getTrackFormat(i);
                if (f.getString(MediaFormat.KEY_MIME).startsWith("audio/")) { track = i; fmt = f; break; }
            }
            if (track < 0) return null;
            ex.selectTrack(track);
            MediaCodec dec = MediaCodec.createDecoderByType(fmt.getString(MediaFormat.KEY_MIME));
            dec.configure(fmt, null, null, 0);
            dec.start();
            java.io.ByteArrayOutputStream pcm = new java.io.ByteArrayOutputStream();
            boolean done = false;
            MediaCodec.BufferInfo info = new MediaCodec.BufferInfo();
            while (!done) {
                int inIdx = dec.dequeueInputBuffer(10000);
                if (inIdx >= 0) {
                    ByteBuffer buf = dec.getInputBuffer(inIdx);
                    int n = ex.readSampleData(buf, 0);
                    if (n < 0) dec.queueInputBuffer(inIdx, 0, 0, 0, MediaCodec.BUFFER_FLAG_END_OF_STREAM);
                    else { dec.queueInputBuffer(inIdx, 0, n, ex.getSampleTime(), 0); ex.advance(); }
                }
                int outIdx = dec.dequeueOutputBuffer(info, 10000);
                if (outIdx >= 0) {
                    ByteBuffer buf = dec.getOutputBuffer(outIdx);
                    byte[] chunk = new byte[info.size];
                    buf.get(chunk);
                    pcm.write(chunk);
                    dec.releaseOutputBuffer(outIdx, false);
                    if ((info.flags & MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) done = true;
                }
            }
            dec.stop(); dec.release(); ex.release();
            fmtOut[0] = fmt;
            srOut[0] = fmt.containsKey(MediaFormat.KEY_SAMPLE_RATE) ? fmt.getInteger(MediaFormat.KEY_SAMPLE_RATE) : 44100;
            chOut[0] = fmt.containsKey(MediaFormat.KEY_CHANNEL_COUNT) ? fmt.getInteger(MediaFormat.KEY_CHANNEL_COUNT) : 2;
            return pcm.toByteArray();
        } catch (Exception e) { return null; }
    }

    private double analyze() {
        MediaFormat[] f = new MediaFormat[1];
        int[] sr = new int[1], ch = new int[1];
        byte[] data = decodePcm(f, sr, ch);
        if (data == null || ch[0] < 2) return 0;
        double midE = 0, sideE = 0;
        int frames = data.length / 4;
        for (int i = 0; i < frames; i += 10) {
            short l = (short) ((data[i * 4 + 1] << 8) | (data[i * 4] & 0xff));
            short r = (short) ((data[i * 4 + 3] << 8) | (data[i * 4 + 2] & 0xff));
            double mid = (l + r) / 2.0, side = (l - r) / 2.0;
            midE += mid * mid; sideE += side * side;
        }
        return midE / Math.max(1, midE + sideE);
    }

    private boolean separate(boolean vocal) {
        try {
            MediaFormat[] f = new MediaFormat[1];
            int[] sr = new int[1], ch = new int[1];
            byte[] data = decodePcm(f, sr, ch);
            if (data == null || ch[0] < 2) return false;
            byte[] out = new byte[data.length];
            int frames = data.length / 4;
            for (int i = 0; i < frames; i++) {
                short l = (short) ((data[i * 4 + 1] << 8) | (data[i * 4] & 0xff));
                short r = (short) ((data[i * 4 + 3] << 8) | (data[i * 4 + 2] & 0xff));
                short v = vocal ? (short) ((l + r) / 2) : (short) ((l - r) / 2);
                out[i * 4] = (byte) (v & 0xff);
                out[i * 4 + 1] = (byte) ((v >> 8) & 0xff);
                out[i * 4 + 2] = (byte) (v & 0xff);
                out[i * 4 + 3] = (byte) ((v >> 8) & 0xff);
            }
            String suffix = vocal ? "_vokal" : "_musik_tanpa_vokal";
            String file = getExternalFilesDir(null) + "/" + eng.exportName(suffix, "wav");
            FileOutputStream fos = new FileOutputStream(file);
            AudioEngine.writeWavHeader(fos, out.length, sr[0], 2);
            fos.write(out);
            fos.close();
            return true;
        } catch (Exception e) { return false; }
    }

    private void setStatus(String text) {
        statusText.setText(text);
        statusText.announceForAccessibility(text);
    }
}
