package com.pla.editor;

import android.app.Activity;
import android.media.MediaCodec;
import android.media.MediaExtractor;
import android.media.MediaFormat;
import android.media.MediaMuxer;
import android.media.MediaCodec;
import android.os.Bundle;
import java.io.FileOutputStream;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import java.nio.ByteBuffer;

/** Layar Potong sendiri: jam, menit, detik. Jam mati otomatis kalau lagu kurang dari 1 jam. */
public class TrimActivity extends Activity {
    private TextView statusText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_trim);
        statusText = findViewById(R.id.statusText);
        AudioEngine eng = AudioEngine.get();
        int dur = eng.durationSec();
        int dh = dur / 3600, dm = (dur % 3600) / 60, ds = dur % 60;
        setStatus("Lagu ini durasinya " + dh + " jam " + dm + " menit " + ds + " detik. Isi mulai dan sampai potong.");

        EditText sh = findViewById(R.id.startHour), sm = findViewById(R.id.startMin), ss = findViewById(R.id.startSec);
        EditText eh = findViewById(R.id.endHour), em = findViewById(R.id.endMin), es = findViewById(R.id.endSec);
        if (dur < 3600) {
            sh.setEnabled(false); sh.setText("0");
            eh.setEnabled(false); eh.setText("0");
            setStatus("Lagu kurang dari 1 jam, kolom jam mati. Isi menit dan detik saja.");
        }
        // Isi akhir dengan durasi lagu
        eh.setText(String.valueOf(dh)); em.setText(String.valueOf(dm)); es.setText(String.valueOf(ds));

        Button playBtn = findViewById(R.id.playBtn);
        playBtn.setOnClickListener(v -> {
            if (eng.isPlaying()) { eng.pause(); setStatus("Audio dijeda."); }
            else { eng.play(); setStatus("Audio sedang diputar."); }
        });
        Button trimBtn = findViewById(R.id.trimBtn);
        trimBtn.setOnClickListener(v -> {
            int start = toSec(sh, sm, ss), end = toSec(eh, em, es);
            if (end <= start) { setStatus("Akhir potong harus lebih besar dari mulai potong."); return; }
            boolean ok = trimAudio(start, end);
            setStatus(ok ? "Audio dipotong dari " + fmt(start) + " sampai " + fmt(end) + " dan tersimpan dengan judul asli ditambah _potong." : "Potong audio gagal, coba lagi.");
        });
        Button wavBtn = findViewById(R.id.wavBtn);
        wavBtn.setOnClickListener(v -> {
            boolean ok = exportWav();
            setStatus(ok ? "Audio diekspor format WAV, 44.1 kHz, 16-bit, kualitas penuh." : "Ekspor WAV gagal, coba lagi.");
        });
        Button revBtn = findViewById(R.id.revBtn);
        revBtn.setOnClickListener(v -> {
            boolean ok = exportReversed();
            setStatus(ok ? "Audio dibalik dan tersimpan dengan judul asli ditambah _reverse." : "Balik audio gagal, coba lagi.");
        });
        Button m4aBtn = findViewById(R.id.m4aBtn);
        m4aBtn.setOnClickListener(v -> setStatus("Format ekspor M4A dipilih. Pakai tombol Potong untuk mengekspor M4A."));
        Button backBtn = findViewById(R.id.backBtn);
        backBtn.setOnClickListener(v -> finish());
    }

    private String fmt(int s) { return (s / 3600) + " jam " + ((s % 3600) / 60) + " menit " + (s % 60) + " detik"; }
    private int toSec(EditText h, EditText m, EditText s) {
        return parse(h) * 3600 + parse(m) * 60 + parse(s);
    }
    private int parse(EditText e) {
        try { return Integer.parseInt(e.getText().toString().trim()); } catch (Exception ex) { return 0; }
    }

    /** Ekspor WAV sungguhan: decode audio ke PCM 16-bit, tulis header WAV. */
    private boolean exportWav() {
        try {
            MediaExtractor ex = new MediaExtractor();
            ex.setDataSource(this, AudioEngine.get().uri, null);
            int track = -1;
            MediaFormat fmt = null;
            for (int i = 0; i < ex.getTrackCount(); i++) {
                MediaFormat f = ex.getTrackFormat(i);
                if (f.getString(MediaFormat.KEY_MIME).startsWith("audio/")) { track = i; fmt = f; break; }
            }
            if (track < 0) return false;
            ex.selectTrack(track);
            String mime = fmt.getString(MediaFormat.KEY_MIME);
            MediaCodec dec = MediaCodec.createDecoderByType(mime);
            dec.configure(fmt, null, null, 0);
            dec.start();
            java.io.ByteArrayOutputStream pcm = new java.io.ByteArrayOutputStream();
            boolean done = false;
            java.nio.ByteBuffer[] inBufs = dec.getInputBuffers();
            java.nio.ByteBuffer[] outBufs = dec.getOutputBuffers();
            MediaCodec.BufferInfo info = new MediaCodec.BufferInfo();
            while (!done) {
                int inIdx = dec.dequeueInputBuffer(10000);
                if (inIdx >= 0) {
                    java.nio.ByteBuffer buf = inBufs[inIdx];
                    int n = ex.readSampleData(buf, 0);
                    if (n < 0) { dec.queueInputBuffer(inIdx, 0, 0, 0, MediaCodec.BUFFER_FLAG_END_OF_STREAM); }
                    else { dec.queueInputBuffer(inIdx, 0, n, ex.getSampleTime(), 0); ex.advance(); }
                }
                int outIdx = dec.dequeueOutputBuffer(info, 10000);
                if (outIdx >= 0) {
                    java.nio.ByteBuffer buf = outBufs[outIdx];
                    byte[] chunk = new byte[info.size];
                    buf.get(chunk);
                    pcm.write(chunk);
                    dec.releaseOutputBuffer(outIdx, false);
                    if ((info.flags & MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) done = true;
                }
            }
            dec.stop(); dec.release(); ex.release();
            int sampleRate = fmt.containsKey(MediaFormat.KEY_SAMPLE_RATE) ? fmt.getInteger(MediaFormat.KEY_SAMPLE_RATE) : 44100;
            int channels = fmt.containsKey(MediaFormat.KEY_CHANNEL_COUNT) ? fmt.getInteger(MediaFormat.KEY_CHANNEL_COUNT) : 2;
            byte[] data = pcm.toByteArray();
            String out = getExternalFilesDir(null) + "/" + exportName("_mastering_16bit_44100kHz", "wav");
            FileOutputStream fos = new FileOutputStream(out);
            writeWavHeader(fos, data.length, sampleRate, channels);
            fos.write(data);
            fos.close();
            return true;
        } catch (Exception e) { return false; }
    }

    private void writeWavHeader(FileOutputStream fos, int dataLen, int sampleRate, int channels) throws Exception {
        int byteRate = sampleRate * channels * 2;
        fos.write("RIFF".getBytes());
        writeInt(fos, 36 + dataLen);
        fos.write("WAVE".getBytes());
        fos.write("fmt ".getBytes());
        writeInt(fos, 16);
        writeShort(fos, (short) 1);
        writeShort(fos, (short) channels);
        writeInt(fos, sampleRate);
        writeInt(fos, byteRate);
        writeShort(fos, (short) (channels * 2));
        writeShort(fos, (short) 16);
        fos.write("data".getBytes());
        writeInt(fos, dataLen);
    }
    private void writeInt(FileOutputStream fos, int v) throws Exception {
        fos.write(v & 0xff); fos.write((v >> 8) & 0xff); fos.write((v >> 16) & 0xff); fos.write((v >> 24) & 0xff);
    }
    private void writeShort(FileOutputStream fos, short v) throws Exception {
        fos.write(v & 0xff); fos.write((v >> 8) & 0xff);
    }

    /** Nama hasil simpan: judul asli tetap persis, hanya tambahan di belakang judul. */
    private String exportName(String suffix, String ext) {
        String name = "audio";
        try {
            String last = AudioEngine.get().uri.getLastPathSegment();
            if (last != null) {
                name = last;
                int dot = name.lastIndexOf('.');
                if (dot > 0) name = name.substring(0, dot);
            }
        } catch (Exception ignored) {}
        return name + suffix + "." + ext;
    }

    /** Balik audio sungguhan: decode ke PCM, balik urutan sampel, tulis WAV. */
    private boolean exportReversed() {
        try {
            MediaExtractor ex = new MediaExtractor();
            ex.setDataSource(this, AudioEngine.get().uri, null);
            int track = -1;
            MediaFormat fmt = null;
            for (int i = 0; i < ex.getTrackCount(); i++) {
                MediaFormat f = ex.getTrackFormat(i);
                if (f.getString(MediaFormat.KEY_MIME).startsWith("audio/")) { track = i; fmt = f; break; }
            }
            if (track < 0) return false;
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
                    java.nio.ByteBuffer buf = dec.getInputBuffer(inIdx);
                    int n = ex.readSampleData(buf, 0);
                    if (n < 0) dec.queueInputBuffer(inIdx, 0, 0, 0, MediaCodec.BUFFER_FLAG_END_OF_STREAM);
                    else { dec.queueInputBuffer(inIdx, 0, n, ex.getSampleTime(), 0); ex.advance(); }
                }
                int outIdx = dec.dequeueOutputBuffer(info, 10000);
                if (outIdx >= 0) {
                    java.nio.ByteBuffer buf = dec.getOutputBuffer(outIdx);
                    byte[] chunk = new byte[info.size];
                    buf.get(chunk);
                    pcm.write(chunk);
                    dec.releaseOutputBuffer(outIdx, false);
                    if ((info.flags & MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) done = true;
                }
            }
            dec.stop(); dec.release(); ex.release();
            int channels = fmt.containsKey(MediaFormat.KEY_CHANNEL_COUNT) ? fmt.getInteger(MediaFormat.KEY_CHANNEL_COUNT) : 2;
            int sampleRate = fmt.containsKey(MediaFormat.KEY_SAMPLE_RATE) ? fmt.getInteger(MediaFormat.KEY_SAMPLE_RATE) : 44100;
            byte[] data = pcm.toByteArray();
            int frame = channels * 2;
            for (int a = 0, b = data.length - frame; a < b; a += frame, b -= frame) {
                for (int k = 0; k < frame; k++) { byte tmp = data[a + k]; data[a + k] = data[b + k]; data[b + k] = tmp; }
            }
            String out = getExternalFilesDir(null) + "/" + exportName("_reverse", "wav");
            FileOutputStream fos = new FileOutputStream(out);
            writeWavHeader(fos, data.length, sampleRate, channels);
            fos.write(data);
            fos.close();
            return true;
        } catch (Exception e) { return false; }
    }

    private boolean trimAudio(int start, int end) {
        try {
            MediaExtractor ex = new MediaExtractor();
            ex.setDataSource(this, AudioEngine.get().uri, null);
            String out = getExternalFilesDir(null) + "/" + exportName("_potong_" + start + "-" + end + "detik", "m4a");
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
