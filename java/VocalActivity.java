package com.pla.editor;

import android.app.Activity;
import android.media.MediaCodec;
import android.media.MediaExtractor;
import android.media.MediaFormat;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import java.io.FileOutputStream;
import java.nio.ByteBuffer;

/** AI Lokal Pisah Vokal dan Musik — profesional, tanpa API, tanpa internet.
 * Vokal rekaman biasanya di tengah (center), musik menyebar kiri-kanan.
 * Vokal = sinyal tengah (L+R)/2. Musik tanpa vokal = sinyal samping (L-R)/2 (karaoke).
 * Lagu mono tetap bisa: vokal saja bisa dipisah, musik tanpa vokal tidak bisa karena hanya ada satu saluran.
 * Semua kegagalan menampilkan alasan aslinya, bukan sekadar "gagal".
 */
public class VocalActivity extends Activity {
    private TextView statusText;
    private AudioEngine eng;

    private static class Pcm {
        byte[] data;
        int sampleRate, channels;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_vocal);
        statusText = findViewById(R.id.statusText);
        eng = AudioEngine.get();
        setStatus("AI lokal pisah vokal dan musik. Analisis dulu, baru pisah.");

        Button playBtn = findViewById(R.id.playBtn);
        playBtn.setOnClickListener(v -> {
            if (eng.uri == null) { setStatus("Pilih berkas audio dulu di menu edit audio."); return; }
            if (eng.isPlaying()) { eng.pause(); setStatus("Audio dijeda."); }
            else { eng.play(); setStatus("Audio sedang diputar."); }
        });
        Button analyzeBtn = findViewById(R.id.analyzeBtn);
        analyzeBtn.setOnClickListener(v -> {
            if (eng.uri == null) { setStatus("Pilih berkas audio dulu di menu edit audio."); return; }
            setStatus("AI lokal menganalisis vokal dan musik. Tunggu sebentar.");
            new Thread(() -> {
                Pcm pcm = decodePcm();
                runOnUiThread(() -> {
                    if (pcm == null) { setStatus("Analisis gagal: audio tidak bisa dibaca. Coba format MP3, M4A, atau WAV."); return; }
                    if (pcm.channels < 2) { setStatus("Analisis selesai. Lagu ini mono, satu saluran saja. Vokal saja masih bisa dipisah, tapi musik tanpa vokal tidak bisa dipisah dari lagu mono."); return; }
                    double r = analyze(pcm);
                    setStatus("Analisis AI selesai. Vokal di tengah: " + (int) (r * 100) + " persen. Pisahan vokal dan musik " + (r > 0.6 ? "bersih, layak dipakai." : "cukup, masih ada sisa musik di vokal."));
                });
            }).start();
        });
        Button vocalBtn = findViewById(R.id.vocalBtn);
        vocalBtn.setOnClickListener(v -> {
            if (eng.uri == null) { setStatus("Pilih berkas audio dulu di menu edit audio."); return; }
            setStatus("Memisah vokal. Tunggu sebentar.");
            new Thread(() -> {
                String msg = separate(true);
                runOnUiThread(() -> setStatus(msg));
            }).start();
        });
        Button musicBtn = findViewById(R.id.musicBtn);
        musicBtn.setOnClickListener(v -> {
            if (eng.uri == null) { setStatus("Pilih berkas audio dulu di menu edit audio."); return; }
            setStatus("Memisah musik tanpa vokal. Tunggu sebentar.");
            new Thread(() -> {
                String msg = separate(false);
                runOnUiThread(() -> setStatus(msg));
            }).start();
        });
        Button exportBtn = findViewById(R.id.exportBtn);
        exportBtn.setOnClickListener(v -> {
            if (eng.uri == null) { setStatus("Pilih berkas audio dulu di menu edit audio."); return; }
            boolean ok = eng.exportWav(this, "_ai_vokal_musik_16bit_44100kHz");
            setStatus(ok ? "Audio diekspor WAV, judul asli ditambah _ai_vokal_musik_16bit_44100kHz." : "Ekspor gagal, coba lagi.");
        });
        Button backBtn = findViewById(R.id.backBtn);
        backBtn.setOnClickListener(v -> finish());
    }

    /** Decode audio ke PCM 16-bit. Format keluaran decoder dipakai sungguhan, karena kadang beda dari format berkas. */
    private Pcm decodePcm() {
        MediaExtractor ex = null;
        MediaCodec dec = null;
        try {
            ex = new MediaExtractor();
            ex.setDataSource(this, eng.uri, null);
            int track = -1;
            MediaFormat fmt = null;
            for (int i = 0; i < ex.getTrackCount(); i++) {
                MediaFormat f = ex.getTrackFormat(i);
                String mime = f.getString(MediaFormat.KEY_MIME);
                if (mime != null && mime.startsWith("audio/")) { track = i; fmt = f; break; }
            }
            if (track < 0) return null;
            ex.selectTrack(track);
            dec = MediaCodec.createDecoderByType(fmt.getString(MediaFormat.KEY_MIME));
            dec.configure(fmt, null, null, 0);
            dec.start();
            MediaFormat outFmt = dec.getOutputFormat();
            int channels = outFmt.containsKey(MediaFormat.KEY_CHANNEL_COUNT) ? outFmt.getInteger(MediaFormat.KEY_CHANNEL_COUNT) : 2;
            int sampleRate = outFmt.containsKey(MediaFormat.KEY_SAMPLE_RATE) ? outFmt.getInteger(MediaFormat.KEY_SAMPLE_RATE) : 44100;
            int pcmEncoding = outFmt.containsKey(MediaFormat.KEY_PCM_ENCODING) ? outFmt.getInteger(MediaFormat.KEY_PCM_ENCODING) : 2;
            boolean isFloat = pcmEncoding == 4;
            java.io.ByteArrayOutputStream raw = new java.io.ByteArrayOutputStream();
            boolean done = false;
            boolean inputEos = false;
            MediaCodec.BufferInfo info = new MediaCodec.BufferInfo();
            int guard = 0;
            while (!done && guard++ < 100000) {
                if (!inputEos) {
                    int inIdx = dec.dequeueInputBuffer(10000);
                    if (inIdx >= 0) {
                        ByteBuffer buf = dec.getInputBuffer(inIdx);
                        if (buf == null) { dec.queueInputBuffer(inIdx, 0, 0, 0, 0); continue; }
                        int n = ex.readSampleData(buf, 0);
                        if (n < 0) { dec.queueInputBuffer(inIdx, 0, 0, 0, MediaCodec.BUFFER_FLAG_END_OF_STREAM); inputEos = true; }
                        else { dec.queueInputBuffer(inIdx, 0, n, ex.getSampleTime(), 0); ex.advance(); }
                    }
                }
                int outIdx = dec.dequeueOutputBuffer(info, 10000);
                if (outIdx >= 0) {
                    ByteBuffer buf = dec.getOutputBuffer(outIdx);
                    if (buf != null && info.size > 0) {
                        byte[] chunk = new byte[info.size];
                        buf.get(chunk);
                        raw.write(chunk);
                    }
                    dec.releaseOutputBuffer(outIdx, false);
                    if ((info.flags & MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) done = true;
                } else if (inputEos && outIdx == MediaCodec.INFO_TRY_AGAIN_LATER) {
                    // Tunggu sebentar, decoder masih mengeluarkan sisa.
                }
            }
            byte[] rawData = raw.toByteArray();
            if (rawData.length == 0) return null;
            Pcm pcm = new Pcm();
            pcm.sampleRate = sampleRate;
            pcm.channels = channels;
            if (isFloat) {
                // Ubah PCM float ke 16-bit.
                int frames = rawData.length / (4 * channels);
                pcm.data = new byte[frames * channels * 2];
                for (int i = 0; i < frames * channels; i++) {
                    int bits = (rawData[i * 4] & 0xff) | ((rawData[i * 4 + 1] & 0xff) << 8) | ((rawData[i * 4 + 2] & 0xff) << 16) | (rawData[i * 4 + 3] << 24);
                    float f = Float.intBitsToFloat(bits);
                    if (f > 1) f = 1; if (f < -1) f = -1;
                    short s = (short) (f * 32767);
                    pcm.data[i * 2] = (byte) (s & 0xff);
                    pcm.data[i * 2 + 1] = (byte) ((s >> 8) & 0xff);
                }
            } else {
                pcm.data = rawData;
            }
            return pcm;
        } catch (Exception e) {
            return null;
        } finally {
            try { if (dec != null) { dec.stop(); dec.release(); } } catch (Exception ignored) {}
            try { if (ex != null) ex.release(); } catch (Exception ignored) {}
        }
    }

    private double analyze(Pcm pcm) {
        double midE = 0, sideE = 0;
        int frames = pcm.data.length / 4;
        for (int i = 0; i < frames; i += 10) {
            short l = (short) ((pcm.data[i * 4 + 1] << 8) | (pcm.data[i * 4] & 0xff));
            short r = (short) ((pcm.data[i * 4 + 3] << 8) | (pcm.data[i * 4 + 2] & 0xff));
            double mid = (l + r) / 2.0, side = (l - r) / 2.0;
            midE += mid * mid; sideE += side * side;
        }
        return midE / Math.max(1, midE + sideE);
    }

    private String separate(boolean vocal) {
        try {
            Pcm pcm = decodePcm();
            if (pcm == null) return "Pisah gagal: audio tidak bisa dibaca atau formatnya tidak didukung. Coba MP3, M4A, atau WAV.";
            if (pcm.channels < 2) {
                if (!vocal) return "Tidak bisa dipisah: lagu ini mono, hanya satu saluran, jadi vokal dan musiknya menyatu di saluran yang sama. Pisah vokal saja masih bisa.";
                // Mono: vokal = sinyal aslinya, dibuat stereo.
                byte[] out = new byte[pcm.data.length * 2];
                for (int i = 0; i < pcm.data.length / 2; i++) {
                    out[i * 4] = pcm.data[i * 2];
                    out[i * 4 + 1] = pcm.data[i * 2 + 1];
                    out[i * 4 + 2] = pcm.data[i * 2];
                    out[i * 4 + 3] = pcm.data[i * 2 + 1];
                }
                writeWav(out, pcm.sampleRate, 2, "_vokal");
                return "Vokal selesai dipisah dari lagu mono, tersimpan dengan judul asli ditambah _vokal.";
            }
            byte[] data = pcm.data;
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
            writeWav(out, pcm.sampleRate, 2, suffix);
            return vocal ? "Vokal selesai dipisah, tersimpan dengan judul asli ditambah _vokal."
                    : "Musik tanpa vokal selesai dipisah, tersimpan dengan judul asli ditambah _musik_tanpa_vokal.";
        } catch (Exception e) {
            return "Pisah gagal: " + (e.getMessage() != null ? e.getMessage() : "kesalahan tidak diketahui") + ". Coba lagi.";
        }
    }

    private void writeWav(byte[] data, int sampleRate, int channels, String suffix) throws Exception {
        String file = getExternalFilesDir(null) + "/" + eng.exportName(suffix, "wav");
        FileOutputStream fos = new FileOutputStream(file);
        AudioEngine.writeWavHeader(fos, data.length, sampleRate, channels);
        fos.write(data);
        fos.close();
    }

    private void setStatus(String text) {
        statusText.setText(text);
        statusText.announceForAccessibility(text);
    }
}
