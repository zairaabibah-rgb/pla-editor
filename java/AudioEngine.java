package com.pla.editor;

import android.content.Context;
import android.media.MediaPlayer;
import android.media.audiofx.Equalizer;
import android.media.audiofx.LoudnessEnhancer;
import android.media.audiofx.PresetReverb;
import android.media.audiofx.Virtualizer;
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
    public float leftVol = 1.0f;
    public float rightVol = 1.0f;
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
        float l = balance < 0 ? 1.0f : (100 - balance) / 100f;
        float r = balance > 0 ? 1.0f : (100 + balance) / 100f;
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
