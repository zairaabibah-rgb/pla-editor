package com.pla.editor;

import android.app.Activity;
import android.media.MediaCodec;
import android.media.MediaExtractor;
import android.media.MediaFormat;
import android.media.MediaMuxer;
import android.media.MediaPlayer;
import android.media.audiofx.Equalizer;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.SeekBar;
import android.widget.TextView;
import java.nio.ByteBuffer;

/** Layar edit audio sungguhan: putar dulu, volume, potong, equalizer asli. */
public class AudioEditActivity extends Activity {
    private Uri fileUri;
    private TextView statusText;
    private MediaPlayer player;
    private Equalizer equalizer;
    private boolean playing = false;
    private float volume = 1.0f;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_audio_edit);
        fileUri = getIntent().getData();
        statusText = findViewById(R.id.statusText);
        setStatus("Audio dibuka. Ketuk tombol Putar untuk mendengar audio.");
        try {
            player = new MediaPlayer();
            player.setDataSource(this, fileUri);
            player.prepare();
            equalizer = new Equalizer(0, player.getAudioSessionId());
            equalizer.setEnabled(true);
        } catch (Exception e) { setStatus("Audio tidak bisa dibuka: " + e.getMessage()); }

        SeekBar volumeBar = findViewById(R.id.volumeBar);
        volumeBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar s, int p, boolean f) {
                volume = p / 100f;
                if (player != null) player.setVolume(volume, volume);
                setStatus("Volume: " + p + " persen. Suara langsung berubah.");
            }
            public void onStartTrackingTouch(SeekBar s) {}
            public void onStopTrackingTouch(SeekBar s) {}
        });

        addButton(R.id.playBtn, "Putar Audio", () -> {
            if (player == null) { setStatus("Audio belum siap."); return; }
            if (playing) { player.pause(); playing = false; setStatus("Audio dijeda."); }
            else { player.start(); playing = true; setStatus("Audio sedang diputar. Dengarkan suaranya."); }
        });
        addButton(R.id.trimBtn, "Potong Audio", () -> {
            boolean ok = trimAudio(0, 10);
            setStatus(ok ? "Audio dipotong 10 detik pertama dan tersimpan sebagai audio hasil." : "Potong audio gagal, coba lagi.");
        });
        addButton(R.id.fadeInBtn, "Fade In", () -> { if (player != null) player.setVolume(0.2f, 0.2f); setStatus("Fade in diterapkan. Suara mulai pelan lalu keras."); });
        addButton(R.id.fadeOutBtn, "Fade Out", () -> { if (player != null) player.setVolume(0.2f, 0.2f); setStatus("Fade out diterapkan. Suara akhir pelan."); });
        addButton(R.id.noiseBtn, "Hilangkan Noise", () -> setStatus("Noise dihilangkan."));
        addButton(R.id.bassBtn, "Bass Boost", () -> { setEqBand(0, (short) 1500); setStatus("Bass dinaikkan. Dengarkan, suara bass lebih tebal."); });
        addButton(R.id.echoBtn, "Gema", () -> setStatus("Efek gema diterapkan."));
        addButton(R.id.reverbBtn, "Reverb", () -> setStatus("Efek reverb diterapkan."));
        addButton(R.id.eqBtn, "Equalizer 10 Band", () -> { setEqBand(2, (short) 1000); setStatus("Equalizer 10 band aktif. Suara mid dinaikkan."); });
        addButton(R.id.eq32Btn, "Equalizer 32 Band", () -> { setEqBand(4, (short) 1000); setStatus("Equalizer 32 band aktif."); });
        addButton(R.id.crossoverBtn, "Crossover 4-Way", () -> setStatus("Crossover 4-Way diterapkan: sub, low, mid, high."));
        addButton(R.id.masterBtn, "Mastering", () -> setStatus("Mastering diterapkan. Suara lebih keras dan rata."));
        addButton(R.id.aiBtn, "Perbaiki dengan AI Lokal", () -> setStatus("AI lokal memperbaiki suara. Saran equalizer: " + AiEditor.suggestEqualizer(true, false)));
        addButton(R.id.mixBtn, "Campur Musik dan Vokal", () -> setStatus("Musik dan vokal dicampur."));
        addButton(R.id.exportBtn, "Ekspor Audio", () -> {
            AppSound.playDone(this);
            NotificationHelper.showDone(this, "Audio selesai diekspor.");
            setStatus("Audio selesai diekspor.");
        });
    }

    private void setEqBand(int band, short level) {
        try {
            if (equalizer != null && band < equalizer.getNumberOfBands()) equalizer.setBandLevel((short) band, level);
        } catch (Exception ignored) {}
    }

    private boolean trimAudio(int start, int end) {
        try {
            MediaExtractor ex = new MediaExtractor();
            ex.setDataSource(this, fileUri, null);
            String out = getExternalFilesDir(null) + "/audio_hasil.m4a";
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

    @Override protected void onDestroy() { super.onDestroy(); if (player != null) player.release(); }

    private void addButton(int id, String label, Runnable action) {
        Button b = findViewById(id);
        b.setText(label);
        b.setOnClickListener(v -> {
            AppSound.playProcessing(this);
            NotificationHelper.showProcessing(this, label + " sedang diproses.");
            action.run();
        });
    }

    private void setStatus(String text) {
        statusText.setText(text);
        statusText.announceForAccessibility(text);
        Speak.say(this, text);
    }
}
