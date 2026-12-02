package com.pla.editor;

import android.app.Activity;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.List;

/** Ekspor format lengkap: pilih format dulu (WAV, MP3, M4A, FLAC), lalu pilih bitrate
 * untuk MP3 dan M4A (32 sampai 320 kbps). Bebas memilih sesuai kebutuhan. */
public class ExportActivity extends Activity {
    private TextView statusText;
    private int step = 0;
    private String format = "";
    private static final String[] FORMATS = {"WAV", "MP3", "M4A", "FLAC"};
    private static final String[] BITRATES = {"32 kbps", "64 kbps", "96 kbps", "128 kbps", "160 kbps", "192 kbps", "256 kbps", "320 kbps"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_choice);
        statusText = findViewById(R.id.statusText);
        setStatus("Ekspor format lengkap. Pilih format dulu: WAV, MP3, M4A, atau FLAC.");
        ListView list = findViewById(R.id.choiceList);
        showList(list, FORMATS);
        list.setOnItemClickListener((parent, view, pos, id) -> {
            if (step == 0) {
                format = FORMATS[pos];
                if (format.equals("WAV") || format.equals("FLAC")) {
                    runExport(format, 0);
                } else {
                    step = 1;
                    showList(list, BITRATES);
                    setStatus(format + " dipilih. Sekarang pilih bitrate: 32 sampai 320 kbps. Makin besar makin bagus suaranya.");
                }
            } else {
                int kbps = Integer.parseInt(BITRATES[pos].split(" ")[0]);
                runExport(format, kbps);
            }
        });
        Button backBtn = findViewById(R.id.backBtn);
        backBtn.setOnClickListener(v -> finish());
    }

    private void runExport(String fmt, int kbps) {
        setStatus("Mengekspor " + fmt + (kbps > 0 ? " " + kbps + " kbps" : "") + ". Tunggu sebentar.");
        new Thread(() -> {
            String msg = AudioEngine.get().exportFormat(this, fmt, kbps);
            runOnUiThread(() -> setStatus(msg));
        }).start();
    }

    private void showList(ListView list, String[] items) {
        List<String> names = new ArrayList<>();
        for (String s : items) names.add(s);
        list.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, names));
    }

    private void setStatus(String text) {
        statusText.setText(text);
        statusText.announceForAccessibility(text);
    }
}
