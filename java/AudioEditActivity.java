package com.pla.editor;

import android.app.Activity;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

/** Menu edit audio: tiap menu punya layar sendiri, seperti AudioLab. */
public class AudioEditActivity extends Activity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_audio_menu);
        TextView statusText = findViewById(R.id.statusText);
        AudioEngine.get().open(this, getIntent().getData());
        statusText.setText("Menu edit audio. Pilih satu menu, tiap menu punya layar sendiri.");
        statusText.announceForAccessibility("Menu edit audio. Pilih satu menu.");

        openBtn(R.id.trimMenuBtn, TrimActivity.class);
        openBtn(R.id.eqMenuBtn, EqualizerActivity.class);
        openBtn(R.id.crossMenuBtn, CrossoverActivity.class);
        openBtn(R.id.masterMenuBtn, MasteringActivity.class);
        openBtn(R.id.effectsMenuBtn, EffectsActivity.class);
        openBtn(R.id.mixMenuBtn, MixActivity.class);
        openBtn(R.id.spatialMenuBtn, SpatialActivity.class);
        Button playBtn = findViewById(R.id.playBtn);
        playBtn.setOnClickListener(v -> {
            AudioEngine eng = AudioEngine.get();
            if (eng.isPlaying()) { eng.pause(); statusText.setText("Audio dijeda."); }
            else { eng.play(); statusText.setText("Audio sedang diputar."); }
        });
    }

    private void openBtn(int id, Class<?> target) {
        Button b = findViewById(id);
        b.setOnClickListener(v -> startActivity(new android.content.Intent(this, target)));
    }
}
