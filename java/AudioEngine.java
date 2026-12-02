package com.pla.editor;

import android.content.Context;
import android.media.MediaPlayer;
import android.media.audiofx.Equalizer;
import android.media.audiofx.LoudnessEnhancer;
import android.media.audiofx.PresetReverb;
import android.net.Uri;

/** Mesin audio bersama: satu MediaPlayer dipakai semua layar edit audio, jadi efek tidak hilang saat pindah menu. */
public class AudioEngine {
    private static AudioEngine instance;
    public MediaPlayer player;
    public Equalizer equalizer;
    public LoudnessEnhancer loudness;
    public PresetReverb reverb;
    public Uri uri;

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
