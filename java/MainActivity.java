package com.pla.editor;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

/** Layar utama PLA Editor Android. Mudah dipakai TalkBack.
 * Buka editor dulu sebagai menu, pilih berkas ada tombolnya sendiri di dalam tiap editor.
 * Jadi tidak langsung masuk ke pilihan berkas.
 */
public class MainActivity extends Activity {
    private TextView statusText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        statusText = findViewById(R.id.statusText);
        setStatus("Siap. Pilih edit video, edit audio, atau edit foto. Pilih berkas ada di dalam tiap editor.");
        AppSound.playOpen(this);
        NotificationHelper.createChannel(this);

        Button videoBtn = findViewById(R.id.videoBtn);
        videoBtn.setOnClickListener(v -> startActivity(new Intent(this, VideoEditActivity.class)));
        Button audioBtn = findViewById(R.id.audioBtn);
        audioBtn.setOnClickListener(v -> startActivity(new Intent(this, AudioEditActivity.class)));
        Button photoBtn = findViewById(R.id.photoBtn);
        photoBtn.setOnClickListener(v -> startActivity(new Intent(this, PhotoEditActivity.class)));
        Button aiBtn = findViewById(R.id.aiBtn);
        aiBtn.setOnClickListener(v -> {
            setStatus("AI lokal aktif. Tidak pakai internet dan tidak pakai kunci API.");
        });
    }

    private void setStatus(String text) {
        statusText.setText(text);
        statusText.announceForAccessibility(text);
    }
}
