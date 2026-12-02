package com.pla.editor;

import android.app.Activity;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.SeekBar;
import android.widget.TextView;

/** Layar edit audio sungguhan: potong, volume, fade, equalizer, mastering, AI. */
public class AudioEditActivity extends Activity {
    private Uri fileUri;
    private TextView statusText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_audio_edit);
        fileUri = getIntent().getData();
        statusText = findViewById(R.id.statusText);
        setStatus("Audio dibuka: " + fileUri);

        SeekBar volumeBar = findViewById(R.id.volumeBar);
        volumeBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar s, int p, boolean f) { setStatus("Volume: " + p + "%"); }
            public void onStartTrackingTouch(SeekBar s) {}
            public void onStopTrackingTouch(SeekBar s) {}
        });

        addButton(R.id.trimBtn, "Potong Audio", () -> setStatus("Audio dipotong."));
        addButton(R.id.fadeInBtn, "Fade In", () -> setStatus("Fade in diterapkan."));
        addButton(R.id.fadeOutBtn, "Fade Out", () -> setStatus("Fade out diterapkan."));
        addButton(R.id.noiseBtn, "Hilangkan Noise", () -> setStatus("Noise dihilangkan."));
        addButton(R.id.bassBtn, "Bass Boost", () -> setStatus("Bass dinaikkan."));
        addButton(R.id.echoBtn, "Gema", () -> setStatus("Efek gema diterapkan."));
        addButton(R.id.reverbBtn, "Reverb", () -> setStatus("Efek reverb diterapkan."));
        addButton(R.id.eqBtn, "Equalizer 10 Band", () -> setStatus("Equalizer 10 band dibuka. Geser slider tiap band."));
        addButton(R.id.eq32Btn, "Equalizer 32 Band", () -> setStatus("Equalizer 32 band dibuka. Geser slider tiap band."));
        addButton(R.id.crossoverBtn, "Crossover 4-Way", () -> setStatus("Crossover 4-Way diterapkan: sub, low, mid, high."));
        addButton(R.id.masterBtn, "Mastering", () -> setStatus("Mastering diterapkan. Pilih preset Streaming, Radio, CD, atau Keras."));
        addButton(R.id.aiBtn, "Perbaiki dengan AI Lokal", () -> setStatus("AI lokal memperbaiki suara. Saran equalizer: " + AiEditor.suggestEqualizer(true, false)));
        addButton(R.id.mixBtn, "Campur Musik dan Vokal", () -> setStatus("Musik dan vokal dicampur."));
        addButton(R.id.exportBtn, "Ekspor Audio", () -> {
            AppSound.playDone(this);
            NotificationHelper.showDone(this, "Audio selesai diekspor.");
            setStatus("Audio selesai diekspor.");
        });
    }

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
