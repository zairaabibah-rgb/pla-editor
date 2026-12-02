package com.pla.editor;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

/** Layar utama PLA Editor Android. Mudah dipakai TalkBack. */
public class MainActivity extends Activity {
    private TextView statusText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        statusText = findViewById(R.id.statusText);
        setStatus("Siap. Pilih video, audio, atau foto.");
        AppSound.playOpen(this);
        NotificationHelper.createChannel(this);

        Button videoBtn = findViewById(R.id.videoBtn);
        videoBtn.setOnClickListener(v -> pickFile("video/*"));
        Button audioBtn = findViewById(R.id.audioBtn);
        audioBtn.setOnClickListener(v -> pickFile("audio/*"));
        Button photoBtn = findViewById(R.id.photoBtn);
        photoBtn.setOnClickListener(v -> pickFile("image/*"));
        Button aiBtn = findViewById(R.id.aiBtn);
        aiBtn.setOnClickListener(v -> {
            setStatus("AI lokal aktif. Tidak pakai internet dan tidak pakai kunci API.");
        });
    }

    private void pickFile(String type) {
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.setType(type);
        startActivityForResult(intent, 1);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == RESULT_OK && data != null) {
            Uri uri = data.getData();
            setStatus("File dipilih: " + uri);
        }
    }

    private void setStatus(String text) {
        statusText.setText(text);
        statusText.announceForAccessibility(text);
    }
}
