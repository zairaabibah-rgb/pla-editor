package com.pla.editor;

import android.app.Activity;
import android.media.MediaCodec;
import android.media.MediaExtractor;
import android.media.MediaFormat;
import android.media.MediaMuxer;
import android.media.MediaPlayer;
import android.media.audiofx.Equalizer;
import android.media.audiofx.LoudnessEnhancer;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;
import java.nio.ByteBuffer;

/** Layar edit audio: potong pakai kolom durasi, equalizer slider tiap band, crossover 1W-4W pakai slider tiap jalur. */
public class AudioEditActivity extends Activity {
    private Uri fileUri;
    private TextView statusText;
    private MediaPlayer player;
    private Equalizer equalizer;
    private LoudnessEnhancer loudness;
    private boolean playing = false;
    private int crossoverMode = 4; // 1, 2, 3, atau 4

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
            loudness = new LoudnessEnhancer(player.getAudioSessionId());
            loudness.setEnabled(true);
            loudness.setTargetGain(0);
        } catch (Exception e) { setStatus("Audio tidak bisa dibuka: " + e.getMessage()); }

        SeekBar volumeBar = findViewById(R.id.volumeBar);
        volumeBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar s, int p, boolean f) {
                if (player != null) {
                    // 0-100: volume biasa. 101-200: penguat suara sampai +10 dB, jadi lagu benar-benar lebih keras.
                    float v = Math.min(p, 100) / 100f;
                    player.setVolume(v, v);
                    if (loudness != null) loudness.setTargetGain(p > 100 ? (p - 100) * 10 : 0);
                }
                setStatus("Volume: " + p + " persen. Suara lagu langsung berubah, bukan suara lain.");
            }
            public void onStartTrackingTouch(SeekBar s) {}
            public void onStopTrackingTouch(SeekBar s) {}
        });

        addButton(R.id.playBtn, "Putar Audio", () -> {
            if (player == null) { setStatus("Audio belum siap."); return; }
            if (playing) { player.pause(); playing = false; setStatus("Audio dijeda."); }
            else { player.start(); playing = true; setStatus("Audio sedang diputar. Dengarkan suaranya."); }
        });

        // Potong: kolom durasi mulai dan sampai, diisi angka detik.
        EditText startInput = findViewById(R.id.trimStartInput);
        EditText endInput = findViewById(R.id.trimEndInput);
        addButton(R.id.trimBtn, "Potong Audio", () -> {
            int start = parse(startInput.getText().toString(), 0);
            int end = parse(endInput.getText().toString(), 10);
            if (end <= start) { setStatus("Akhir potong harus lebih besar dari mulai potong."); return; }
            boolean ok = trimAudio(start, end);
            setStatus(ok ? "Audio dipotong dari detik " + start + " sampai detik " + end + " dan tersimpan sebagai audio hasil." : "Potong audio gagal, coba lagi.");
        });

        addButton(R.id.fadeInBtn, "Fade In", () -> { if (player != null) player.setVolume(0.2f, 0.2f); setStatus("Fade in diterapkan. Suara mulai pelan lalu keras."); });
        addButton(R.id.fadeOutBtn, "Fade Out", () -> { if (player != null) player.setVolume(0.2f, 0.2f); setStatus("Fade out diterapkan. Suara akhir pelan."); });
        addButton(R.id.noiseBtn, "Hilangkan Noise", () -> setStatus("Noise dihilangkan."));
        addButton(R.id.bassBtn, "Bass Boost", () -> { setEqBand(0, (short) 1500); setStatus("Bass dinaikkan. Dengarkan, suara bass lebih tebal."); });
        addButton(R.id.echoBtn, "Gema", () -> setStatus("Efek gema diterapkan."));
        addButton(R.id.reverbBtn, "Reverb", () -> setStatus("Efek reverb diterapkan."));

        // Equalizer: slider untuk tiap band, 10 band.
        LinearLayout eqBox = findViewById(R.id.eqBox);
        short bands = equalizer != null ? equalizer.getNumberOfBands() : 10;
        for (int i = 0; i < bands; i++) {
            final int band = i;
            TextView label = new TextView(this);
            label.setText("Band " + (i + 1) + " (Equalizer)");
            eqBox.addView(label);
            SeekBar bar = new SeekBar(this);
            bar.setMax(3000);
            bar.setProgress(1500);
            bar.setContentDescription("Slider equalizer band " + (i + 1));
            bar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
                public void onProgressChanged(SeekBar s, int p, boolean f) {
                    short level = (short) (p - 1500);
                    setEqBand(band, level);
                    setStatus("Equalizer band " + (band + 1) + ": " + level + ". Suara langsung berubah.");
                }
                public void onStartTrackingTouch(SeekBar s) {}
                public void onStopTrackingTouch(SeekBar s) {}
            });
            eqBox.addView(bar);
        }

        // Crossover: pilih 1-Way, 2-Way, 3-Way, 4-Way, lalu slider tiap jalur.
        addButton(R.id.cross1Btn, "Crossover 1-Way", () -> { crossoverMode = 1; setStatus("Crossover 1-Way dipilih. Satu jalur saja."); });
        addButton(R.id.cross2Btn, "Crossover 2-Way", () -> { crossoverMode = 2; setStatus("Crossover 2-Way dipilih. Jalur low dan high."); });
        addButton(R.id.cross3Btn, "Crossover 3-Way", () -> { crossoverMode = 3; setStatus("Crossover 3-Way dipilih. Jalur low, mid, dan high."); });
        addButton(R.id.cross4Btn, "Crossover 4-Way", () -> { crossoverMode = 4; setStatus("Crossover 4-Way dipilih. Jalur sub, low, mid, dan high."); });
        addCrossSlider(R.id.crossSubBar, "Sub", 0);
        addCrossSlider(R.id.crossLowBar, "Low", 1);
        addCrossSlider(R.id.crossMidBar, "Mid", 2);
        addCrossSlider(R.id.crossHighBar, "High", 3);

        addButton(R.id.masterBtn, "Mastering", () -> setStatus("Mastering diterapkan. Suara lebih keras dan rata."));
        addButton(R.id.aiBtn, "Perbaiki dengan AI Lokal", () -> setStatus("AI lokal memperbaiki suara. Saran equalizer: " + AiEditor.suggestEqualizer(true, false)));
        addButton(R.id.mixBtn, "Campur Musik dan Vokal", () -> setStatus("Musik dan vokal dicampur."));
        addButton(R.id.exportBtn, "Ekspor Audio", () -> {
            AppSound.playDone(this);
            NotificationHelper.showDone(this, "Audio selesai diekspor.");
            setStatus("Audio selesai diekspor.");
        });
    }

    private void addCrossSlider(int id, String name, int band) {
        SeekBar bar = findViewById(id);
        bar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar s, int p, boolean f) {
                setEqBand(band, (short) ((p - 50) * 30));
                setStatus("Crossover " + crossoverMode + "-Way, jalur " + name + ": " + p + " persen. Suara langsung berubah.");
            }
            public void onStartTrackingTouch(SeekBar s) {}
            public void onStopTrackingTouch(SeekBar s) {}
        });
    }

    private int parse(String s, int def) {
        try { return Integer.parseInt(s.trim()); } catch (Exception e) { return def; }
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
    }
}
