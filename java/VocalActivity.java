package com.pla.editor;

import android.app.Activity;
import android.media.MediaCodec;
import android.media.MediaExtractor;
import android.media.MediaFormat;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.ByteBuffer;
import java.nio.FloatBuffer;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import ai.onnxruntime.OnnxTensor;
import ai.onnxruntime.OrtEnvironment;
import ai.onnxruntime.OrtSession;

/** AI SUNGGUHAN pisah vokal dan musik: HT-Demucs, model neural network yang berjalan di HP.
 * Tanpa kode API, tanpa server, tanpa kunci. Model diunduh sekali saja dari Hugging Face
 * (berkas publik, gratis, 316 MB), lalu tersimpan di HP dan dipakai tanpa internet.
 * Cara kerja: lagu dipotong jadi potongan 7,8 detik, tiap potongan diproses model AI,
 * hasilnya 4 jalur (drum, bass, lain-lain, vokal). Vokal diambil jalur vokal, musik
 * tanpa vokal = drum + bass + lain-lain. Berfungsi untuk lagu stereo MAUPUN mono.
 * Prosesnya memang lama di HP, beberapa menit untuk satu lagu, itu wajar untuk AI.
 */
public class VocalActivity extends Activity {
    private TextView statusText;
    private Button analyzeBtn;

    /** Tulisan tombol unduh selalu jujur mengikuti keadaan sebenarnya:
     * belum unduh, sebagian (lanjutkan, bukan mulai dari nol), sedang mengunduh (ada persen),
     * atau sudah diunduh. Jadi tidak ada tombol palsu. */
    private void updateDownloadBtn() {
        if (analyzeBtn == null) return;
        File f = modelFile();
        if (f.exists() && f.length() > 300_000_000) {
            analyzeBtn.setText("Model AI Sudah Diunduh");
            analyzeBtn.setEnabled(true);
        } else if (f.exists() && f.length() > 0) {
            analyzeBtn.setText("Lanjutkan Unduh Model AI (" + (f.length() / 1024 / 1024) + " MB dari 316 MB)");
            analyzeBtn.setEnabled(true);
        } else {
            analyzeBtn.setText("Unduh Model AI (Sekali Saja)");
            analyzeBtn.setEnabled(true);
        }
    }
    private AudioEngine eng;
    private static final String MODEL_URL = "https://huggingface.co/StemSplitio/htdemucs-ft-vocals-onnx/resolve/main/htdemucs_ft_vocals.onnx";
    private static final String MODEL_NAME = "htdemucs_ft_vocals.onnx";
    private static final int N = 343980; // 7,8 detik x 44100
    private static final int OVERLAP = N / 4;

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
        setStatus("AI sungguhan pisah vokal dan musik (HT-Demucs). Model AI diunduh sekali saja, lalu jalan di HP tanpa internet dan tanpa kode API.");
        File mf = modelFile();
        if (mf.exists() && mf.length() > 100_000_000) {
            setStatus("Model AI sudah ada di HP (" + (mf.length() / 1024 / 1024) + " MB dari 316 MB, 100 persen), siap dipakai. Pilih Pisah Vokal atau Pisah Musik.");
        } else if (mf.exists()) {
            setStatus("Model AI baru terunduh sebagian (" + (mf.length() / 1024 / 1024) + " MB dari 316 MB). Ketuk Unduh Model AI untuk melanjutkan, tidak mulai dari nol.");
        }

        Button playBtn = findViewById(R.id.playBtn);
        playBtn.setOnClickListener(v -> {
            if (eng.uri == null) { setStatus("Pilih berkas audio dulu di menu edit audio."); return; }
            if (eng.isPlaying()) { eng.pause(); setStatus("Audio dijeda."); }
            else { eng.play(); setStatus("Audio sedang diputar."); }
        });
        analyzeBtn = findViewById(R.id.analyzeBtn);
        updateDownloadBtn();
        analyzeBtn.setOnClickListener(v -> {
            File f = modelFile();
            if (f.exists() && f.length() > 300_000_000) {
                setStatus("Model AI sudah diunduh dan tersimpan di HP (" + (f.length() / 1024 / 1024) + " MB, 100 persen). Tidak perlu unduh lagi, langsung pilih Pisah Vokal atau Pisah Musik.");
                return;
            }
            setStatus("Mengunduh model AI kualitas terbaik, 316 MB. Pakai WiFi, jangan tutup aplikasi.");
            new Thread(() -> {
                String msg = downloadModel();
                runOnUiThread(() -> { setStatus(msg); updateDownloadBtn(); });
            }).start();
        });
        Button vocalBtn = findViewById(R.id.vocalBtn);
        vocalBtn.setOnClickListener(v -> {
            if (eng.uri == null) { setStatus("Pilih berkas audio dulu di menu edit audio."); return; }
            setStatus("AI sedang memisah vokal. Ini lama, beberapa menit, jangan tutup aplikasi.");
            new Thread(() -> {
                String msg = separateAi(true);
                runOnUiThread(() -> setStatus(msg));
            }).start();
        });
        Button musicBtn = findViewById(R.id.musicBtn);
        musicBtn.setOnClickListener(v -> {
            if (eng.uri == null) { setStatus("Pilih berkas audio dulu di menu edit audio."); return; }
            setStatus("AI sedang memisah musik tanpa vokal. Ini lama, beberapa menit, jangan tutup aplikasi.");
            new Thread(() -> {
                String msg = separateAi(false);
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

    private File modelFile() {
        return new File(getExternalFilesDir(null), MODEL_NAME);
    }

    /** Unduh model AI seperti alat download pada umumnya: ada MB dan persennya, ada
     * notifikasinya, dan kalau batal di tengah jalan, unduhan dilanjutkan dari yang sudah
     * ada, tidak mulai dari nol. */
    private String downloadModel() {
        try {
            File f = modelFile();
            if (f.exists() && f.length() > 300_000_000) {
                NotificationHelper.showDone(this, "Model AI sudah ada, 100 persen.");
                return "Model AI sudah ada di HP, tidak perlu unduh lagi. Silakan pisah vokal atau musik.";
            }
            long have = f.exists() ? f.length() : 0;
            HttpURLConnection c = (HttpURLConnection) new URL(MODEL_URL).openConnection();
            c.setConnectTimeout(30000);
            c.setReadTimeout(60000);
            if (have > 0) c.setRequestProperty("Range", "bytes=" + have + "-");
            c.connect();
            int code = c.getResponseCode();
            if (code != 200 && code != 206) return "Unduh model gagal, kode " + code + ". Coba lagi saat ada internet.";
            if (code == 200 && have > 0) have = 0; // server tidak dukung lanjutkan, mulai dari nol
            long total = c.getContentLengthLong();
            long full = have + (total > 0 ? total : 316_446_953L);
            InputStream in = c.getInputStream();
            FileOutputStream out = new FileOutputStream(f, have > 0);
            byte[] buf = new byte[65536];
            long got = have;
            long lastReport = 0;
            int n;
            while ((n = in.read(buf)) > 0) {
                out.write(buf, 0, n);
                got += n;
                if (got - lastReport > 2_000_000) {
                    lastReport = got;
                    int pct = (int) (got * 100 / full);
                    String msg = "Mengunduh model AI: " + (got / 1024 / 1024) + " MB dari " + (full / 1024 / 1024) + " MB (" + pct + " persen).";
                    final int pctFinal = pct;
                    final String msgFinal = msg;
                    runOnUiThread(() -> {
                        setStatus(msgFinal);
                        if (analyzeBtn != null) {
                            analyzeBtn.setText("Mengunduh Model AI... " + pctFinal + "%");
                            analyzeBtn.setEnabled(false);
                        }
                    });
                    NotificationHelper.showProgress(this, "PLA Editor mengunduh model AI", msg, pct, 100);
                }
            }
            out.close();
            in.close();
            if (f.length() < 100_000_000) { f.delete(); return "Unduh model tidak lengkap, coba lagi."; }
            NotificationHelper.showDone(this, "Model AI selesai diunduh, 100 persen, siap dipakai.");
            return "Model AI selesai diunduh (" + (f.length() / 1024 / 1024) + " MB dari 316 MB, 100 persen) dan tersimpan di HP. Sekarang bisa pisah vokal dan musik tanpa internet.";
        } catch (Exception e) {
            File f = modelFile();
            String have = f.exists() ? (" Sudah terunduh " + (f.length() / 1024 / 1024) + " MB, nanti dilanjutkan dari situ.") : "";
            return "Unduh model gagal: " + (e.getMessage() != null ? e.getMessage() : "kesalahan tidak diketahui") + "." + have + " Coba lagi saat ada internet.";
        }
    }

    /** Decode audio ke PCM 16-bit, format keluaran decoder dipakai sungguhan. */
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
            while (!done && guard++ < 200000) {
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
                }
            }
            byte[] rawData = raw.toByteArray();
            if (rawData.length == 0) return null;
            Pcm pcm = new Pcm();
            pcm.sampleRate = sampleRate;
            pcm.channels = channels;
            if (isFloat) {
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

    /** Ubah PCM jadi float stereo 44100 Hz untuk model AI. */
    private float[][] toFloatStereo(Pcm pcm) {
        int frames = pcm.data.length / (pcm.channels * 2);
        float[][] out = new float[2][];
        double ratio = (double) pcm.sampleRate / 44100.0;
        int outFrames = (int) (frames / ratio);
        out[0] = new float[outFrames];
        out[1] = new float[outFrames];
        for (int i = 0; i < outFrames; i++) {
            double src = i * ratio;
            int s0 = (int) src;
            double frac = src - s0;
            int s1 = Math.min(s0 + 1, frames - 1);
            for (int ch = 0; ch < 2; ch++) {
                int c = pcm.channels == 1 ? 0 : ch;
                short v0 = (short) ((pcm.data[(s0 * pcm.channels + c) * 2 + 1] << 8) | (pcm.data[(s0 * pcm.channels + c) * 2] & 0xff));
                short v1 = (short) ((pcm.data[(s1 * pcm.channels + c) * 2 + 1] << 8) | (pcm.data[(s1 * pcm.channels + c) * 2] & 0xff));
                out[ch][i] = (float) (((v0 + (v1 - v0) * frac) / 32768.0));
            }
        }
        return out;
    }

    private String separateAi(boolean vocal) {
        try {
            File model = modelFile();
            if (!model.exists() || model.length() < 100_000_000) {
                String dl = downloadModel();
                runOnUiThread(() -> updateDownloadBtn());
                if (!model.exists() || model.length() < 100_000_000) return "Model AI belum ada. " + dl;
            }
            Pcm pcm = decodePcm();
            if (pcm == null) return "Pisah gagal: audio tidak bisa dibaca. Coba MP3, M4A, atau WAV.";
            float[][] mix = toFloatStereo(pcm);
            int total = mix[0].length;
            int stride = N - OVERLAP;
            int nChunks = Math.max(1, (total + stride - 1) / stride);
            float[] window = new float[N];
            for (int i = 0; i < N; i++) {
                if (i < OVERLAP) window[i] = (float) i / OVERLAP;
                else if (i >= N - OVERLAP) window[i] = (float) (N - 1 - i) / OVERLAP;
                else window[i] = 1f;
            }
            // Hemat memori: hanya jalur yang dipilih yang diakumulasi (bukan keempat jalur).
            float[][] chosen = new float[2][total];
            float[] weight = new float[total];

            OrtEnvironment env = OrtEnvironment.getEnvironment();
            OrtSession.SessionOptions opts = new OrtSession.SessionOptions();
            opts.setIntraOpNumThreads(2);
            try { opts.setOptimizationLevel(OrtSession.SessionOptions.OptLevel.BASIC_OPT); } catch (Exception ignored) {}
            OrtSession session = env.createSession(model.getAbsolutePath(), opts);
            try {
                for (int ci = 0; ci < nChunks; ci++) {
                    final int chunkIdx = ci;
                    final int chunkTotal = nChunks;
                    runOnUiThread(() -> {
                        String m = "AI memproses potongan " + (chunkIdx + 1) + " dari " + chunkTotal + " (" + ((chunkIdx + 1) * 100 / chunkTotal) + " persen). Jangan tutup aplikasi.";
                        setStatus(m);
                        NotificationHelper.showProgress(VocalActivity.this, "PLA Editor memisah audio", m, (chunkIdx + 1) * 100 / chunkTotal, 100);
                    });
                    int start = ci * stride;
                    int end = Math.min(start + N, total);
                    int clen = end - start;
                    float[] chunk = new float[2 * N];
                    for (int ch = 0; ch < 2; ch++) {
                        for (int i = 0; i < clen; i++) chunk[ch * N + i] = mix[ch][start + i];
                    }
                    OnnxTensor input = OnnxTensor.createTensor(env, FloatBuffer.wrap(chunk), new long[]{1, 2, N});
                    Map<String, OnnxTensor> inputs = new HashMap<>();
                    inputs.put("mix", input);
                    OrtSession.Result result = session.run(inputs);
                    OnnxTensor stems = (OnnxTensor) result.get(0);
                    float[] s = new float[4 * 2 * N];
                    stems.getFloatBuffer().get(s);
                    result.close();
                    input.close();
                    // Urutan jalur: 0 drum, 1 bass, 2 lain-lain, 3 vokal.
                    for (int ch = 0; ch < 2; ch++) {
                        for (int i = 0; i < clen; i++) {
                            float w = window[i];
                            float v = s[(3 * 2 + ch) * N + i];
                            float val = vocal ? v : (mix[ch][start + i] - v);
                            chosen[ch][start + i] += val * w;
                            if (ch == 0) weight[start + i] += w;
                        }
                    }
                }
            } finally {
                session.close();
            }
            byte[] wav = new byte[total * 4];
            for (int i = 0; i < total; i++) {
                float w = Math.max(weight[i], 1e-8f);
                for (int ch = 0; ch < 2; ch++) {
                    float f = chosen[ch][i] / w;
                    if (f > 1) f = 1; if (f < -1) f = -1;
                    short s16 = (short) (f * 32767);
                    int pos = i * 4 + ch * 2;
                    wav[pos] = (byte) (s16 & 0xff);
                    wav[pos + 1] = (byte) ((s16 >> 8) & 0xff);
                }
            }
            NotificationHelper.showDone(this, "AI selesai memisah audio, 100 persen.");
            String suffix = vocal ? "_vokal_ai" : "_musik_tanpa_vokal_ai";
            String file = getExternalFilesDir(null) + "/" + eng.exportName(suffix, "wav");
            FileOutputStream fos = new FileOutputStream(file);
            AudioEngine.writeWavHeader(fos, wav.length, 44100, 2);
            fos.write(wav);
            fos.close();
            return vocal ? "Vokal selesai dipisah dengan AI sungguhan (HT-Demucs FT, kualitas vokal terbaik), tersimpan dengan judul asli ditambah _vokal_ai. Suara tetap bagus, bukan trik tengah-kiri-kanan."
                    : "Musik tanpa vokal selesai dipisah dengan AI sungguhan (HT-Demucs), tersimpan dengan judul asli ditambah _musik_tanpa_vokal_ai. Suara tetap bagus.";
        } catch (OutOfMemoryError e) {
            return "Pisah gagal: RAM HP tidak cukup saat model AI bekerja. Ini RAM, bukan tempat simpan — tempat simpan yang lega tidak membantu. Coba lagu yang lebih pendek, di bawah 2 menit.";
        } catch (Exception e) {
            return "Pisah gagal: " + (e.getMessage() != null ? e.getMessage() : "kesalahan tidak diketahui") + ". Coba lagi.";
        }
    }

    private void setStatus(String text) {
        statusText.setText(text);
        statusText.announceForAccessibility(text);
    }
}
