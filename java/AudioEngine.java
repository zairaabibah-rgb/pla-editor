package com.pla.editor;

import android.content.Context;
import android.media.MediaPlayer;
import android.media.audiofx.Equalizer;
import android.media.audiofx.LoudnessEnhancer;
import android.media.audiofx.PresetReverb;
import android.media.MediaCodec;
import android.media.MediaExtractor;
import android.media.MediaFormat;
import android.media.audiofx.Virtualizer;
import java.io.ByteArrayOutputStream;
import java.io.FileOutputStream;
import android.os.Handler;
import android.net.Uri;

/** Mesin audio bersama: satu MediaPlayer dipakai semua layar edit audio, jadi efek tidak hilang saat pindah menu. */
public class AudioEngine {
    private static AudioEngine instance;
    public MediaPlayer player;
    public Equalizer equalizer;
    public LoudnessEnhancer loudness;
    public PresetReverb reverb;
    public Virtualizer virtualizer;
    public Uri uri;
    public float leftVol = 0.5f;
    public float rightVol = 0.5f;
    private Handler panHandler = new Handler();
    private boolean pan8d = false;
    private float panPhase = 0f;
    private float panSpeed = 0.05f;

    public static AudioEngine get() {
        if (instance == null) instance = new AudioEngine();
        return instance;
    }

    public void open(Context ctx, Uri u) {
        try {
            if (player != null) player.release();
            uri = u;
            player = new MediaPlayer();
            player.setDataSource(ctx, u);
            player.prepare();
            equalizer = new Equalizer(0, player.getAudioSessionId());
            equalizer.setEnabled(true);
            loudness = new LoudnessEnhancer(player.getAudioSessionId());
            loudness.setEnabled(true);
            loudness.setTargetGain(0);
            reverb = new PresetReverb(0, player.getAudioSessionId());
            reverb.setEnabled(true);
            try {
                virtualizer = new Virtualizer(0, player.getAudioSessionId());
                virtualizer.setEnabled(true);
                virtualizer.setStrength((short) 0);
            } catch (Exception ignored) {}
        } catch (Exception ignored) {}
    }

    public int durationSec() {
        return player == null ? 0 : player.getDuration() / 1000;
    }

    public void setEqBand(int band, short level) {
        try { if (equalizer != null && band < equalizer.getNumberOfBands()) equalizer.setBandLevel((short) band, level); } catch (Exception ignored) {}
    }

    public void setLoudness(int gainMb) {
        try { if (loudness != null) loudness.setTargetGain(gainMb); } catch (Exception ignored) {}
    }

    public void play() { try { if (player != null) player.start(); } catch (Exception ignored) {} }
    public void pause() { try { if (player != null) player.pause(); } catch (Exception ignored) {} }
    public boolean isPlaying() { try { return player != null && player.isPlaying(); } catch (Exception e) { return false; } }
    public void setVolume(float v) { try { if (player != null) player.setVolume(v, v); } catch (Exception ignored) {} }

    /** Nama hasil simpan: judul asli tetap persis, hanya tambahan di belakang judul. */
    public String exportName(String suffix, String ext) {
        String name = "audio";
        try {
            String last = uri.getLastPathSegment();
            if (last != null) { name = last; int dot = name.lastIndexOf('.'); if (dot > 0) name = name.substring(0, dot); }
        } catch (Exception ignored) {}
        return name + suffix + "." + ext;
    }

    /** Ekspor WAV sungguhan, dipakai semua layar audio: decode ke PCM 16-bit, tulis header WAV. */
    public boolean exportWav(Context ctx, String suffix) {
        try {
            MediaExtractor ex = new MediaExtractor();
            ex.setDataSource(ctx, uri, null);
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
            ByteArrayOutputStream pcm = new ByteArrayOutputStream();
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
            int sampleRate = fmt.containsKey(MediaFormat.KEY_SAMPLE_RATE) ? fmt.getInteger(MediaFormat.KEY_SAMPLE_RATE) : 44100;
            int channels = fmt.containsKey(MediaFormat.KEY_CHANNEL_COUNT) ? fmt.getInteger(MediaFormat.KEY_CHANNEL_COUNT) : 2;
            byte[] data = pcm.toByteArray();
            String out = ctx.getExternalFilesDir(null) + "/" + exportName(suffix, "wav");
            FileOutputStream fos = new FileOutputStream(out);
            writeWavHeader(fos, data.length, sampleRate, channels);
            fos.write(data);
            fos.close();
            return true;
        } catch (Exception e) { return false; }
    }

    public static void writeWavHeader(FileOutputStream fos, int dataLen, int sampleRate, int channels) throws Exception {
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
    private static void writeInt(FileOutputStream fos, int v) throws Exception {
        fos.write(v & 0xff); fos.write((v >> 8) & 0xff); fos.write((v >> 16) & 0xff); fos.write((v >> 24) & 0xff);
    }
    private static void writeShort(FileOutputStream fos, short v) throws Exception {
        fos.write(v & 0xff); fos.write((v >> 8) & 0xff);
    }

    /** Volume tiap channel: kiri dan kanan diatur sendiri-sendiri. Berlaku di equalizer, crossover, dan mastering. */
    public void setChannelVolume(float left, float right) {
        leftVol = left; rightVol = right;
        applyChannelVolume();
    }
    public void applyChannelVolume() {
        try { if (player != null && !pan8d) player.setVolume(leftVol, rightVol); } catch (Exception ignored) {}
    }
    /** Balance stereo: -100 kiri penuh, 0 tengah, +100 kanan penuh. Ini stereo, bukan gema. */
    public void setBalance(int balance) {
        // Normal kiri/kanan = 50 (0.5). Balance 0 = 50/50, -100 = kiri penuh 50/0, +100 = 0/50.
        float l = balance < 0 ? 0.5f : 0.5f * (100 - balance) / 100f;
        float r = balance > 0 ? 0.5f : 0.5f * (100 + balance) / 100f;
        setChannelVolume(l, r);
    }
    /** 3D: Virtualizer, kekuatan 0-1000. */
    public void set3dStrength(int strength) {
        try { if (virtualizer != null) virtualizer.setStrength((short) (strength * 10)); } catch (Exception ignored) {}
    }
    /** 8D: suara bergerak kiri-kanan otomatis, kecepatan diatur pengguna. */
    public void set8d(boolean on, float speed) {
        pan8d = on; panSpeed = speed;
        panHandler.removeCallbacksAndMessages(null);
        if (!on) { applyChannelVolume(); return; }
        Runnable step = new Runnable() {
            public void run() {
                if (!pan8d) return;
                panPhase += panSpeed;
                float pan = (float) Math.sin(panPhase);
                float l = pan < 0 ? 1.0f : 1.0f - pan;
                float r = pan > 0 ? 1.0f : 1.0f + pan;
                try { if (player != null) player.setVolume(l * leftVol, r * rightVol); } catch (Exception ignored) {}
                panHandler.postDelayed(this, 50);
            }
        };
        panHandler.post(step);
    }
}
