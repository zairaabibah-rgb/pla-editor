package com.pla.editor;

import android.app.Activity;
import android.content.Intent;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.List;

/** Layar Campur Audio sendiri: pilih dulu mau campur 2, 4, 6, 8, atau 10 audio,
 * baru tiap audio dipilih sendiri-sendiri, tiap audio punya kontrol volume dan durasi.
 * Pilih audio tidak ditaruh di awal, tapi setelah jumlah dipilih.
 */
public class MixActivity extends Activity {
    private TextView statusText;
    private LinearLayout box;
    private int trackCount = 2;
    private List<MediaPlayer> players = new ArrayList<>();
    private List<Uri> uris = new ArrayList<>();
    private List<Float> volumes = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mix);
        statusText = findViewById(R.id.statusText);
        box = findViewById(R.id.mixBox);
        setStatus("Campur audio. Pilih dulu mau campur berapa audio.");

        setCountBtn(R.id.mix2Btn, 2);
        setCountBtn(R.id.mix4Btn, 4);
        setCountBtn(R.id.mix6Btn, 6);
        setCountBtn(R.id.mix8Btn, 8);
        setCountBtn(R.id.mix10Btn, 10);

        buildSlots(2);

        Button playBtn = findViewById(R.id.playAllBtn);
        playBtn.setOnClickListener(v -> {
            for (int i = 0; i < players.size(); i++) {
                MediaPlayer p = players.get(i);
                if (p != null) { p.setVolume(volumes.get(i), volumes.get(i)); p.start(); }
            }
            setStatus("Semua audio yang dipilih diputar bersama.");
        });
        Button stopBtn = findViewById(R.id.stopBtn);
        stopBtn.setOnClickListener(v -> {
            for (MediaPlayer p : players) if (p != null) p.pause();
            setStatus("Semua audio dijeda.");
        });
        Button backBtn = findViewById(R.id.backBtn);
        backBtn.setOnClickListener(v -> finish());
    }

    private void setCountBtn(int id, int count) {
        Button b = findViewById(id);
        b.setOnClickListener(v -> {
            trackCount = count;
            buildSlots(count);
            setStatus("Campur " + count + " audio dipilih. Sekarang pilih tiap audionya satu-satu.");
        });
    }

    private void buildSlots(int count) {
        for (MediaPlayer p : players) if (p != null) p.release();
        players.clear(); uris.clear(); volumes.clear();
        box.removeAllViews();
        for (int i = 0; i < count; i++) {
            final int slot = i;
            players.add(null); uris.add(null); volumes.add(1.0f);
            TextView label = new TextView(this);
            label.setText("Audio ke-" + (i + 1) + ": belum dipilih");
            label.setId(1000 + i);
            box.addView(label);
            Button pickBtn = new Button(this);
            pickBtn.setText("Pilih Audio ke-" + (i + 1));
            pickBtn.setOnClickListener(v -> {
                Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
                intent.setType("audio/*");
                startActivityForResult(intent, slot);
            });
            box.addView(pickBtn);
            TextView volLabel = new TextView(this);
            volLabel.setText("Volume audio ke-" + (i + 1));
            box.addView(volLabel);
            SeekBar vol = new SeekBar(this);
            vol.setMax(100); vol.setProgress(100);
            vol.setContentDescription("Volume audio ke-" + (i + 1));
            vol.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
                public void onProgressChanged(SeekBar s, int p, boolean f) {
                    volumes.set(slot, p / 100f);
                    MediaPlayer mp = players.get(slot);
                    if (mp != null) mp.setVolume(p / 100f, p / 100f);
                    setStatus("Volume audio ke-" + (slot + 1) + ": " + p + " persen.");
                }
                public void onStartTrackingTouch(SeekBar s) {}
                public void onStopTrackingTouch(SeekBar s) {}
            });
            box.addView(vol);
            TextView durLabel = new TextView(this);
            durLabel.setText("Durasi audio ke-" + (i + 1) + ": belum dipilih");
            durLabel.setId(2000 + i);
            box.addView(durLabel);
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == RESULT_OK && data != null && requestCode < trackCount) {
            try {
                Uri uri = data.getData();
                MediaPlayer mp = new MediaPlayer();
                mp.setDataSource(this, uri);
                mp.prepare();
                if (players.get(requestCode) != null) players.get(requestCode).release();
                players.set(requestCode, mp);
                uris.set(requestCode, uri);
                int dur = mp.getDuration() / 1000;
                TextView label = findViewById(1000 + requestCode);
                label.setText("Audio ke-" + (requestCode + 1) + ": " + uri.getLastPathSegment());
                TextView durLabel = findViewById(2000 + requestCode);
                durLabel.setText("Durasi audio ke-" + (requestCode + 1) + ": " + (dur / 60) + " menit " + (dur % 60) + " detik");
                setStatus("Audio ke-" + (requestCode + 1) + " dipilih. Durasinya " + (dur / 60) + " menit " + (dur % 60) + " detik.");
            } catch (Exception e) { setStatus("Pilih audio gagal: " + e.getMessage()); }
        }
    }

    @Override protected void onDestroy() { super.onDestroy(); for (MediaPlayer p : players) if (p != null) p.release(); }

    private void setStatus(String text) {
        statusText.setText(text);
        statusText.announceForAccessibility(text);
    }
}
