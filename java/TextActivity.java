package com.pla.editor;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.List;

/** Tulis teks di foto atau video, warnanya dipilih sendiri dari daftar pilihan lengkap. */
public class TextActivity extends Activity {
    private TextView statusText;
    private EditText textInput;
    private int chosenColor = Color.WHITE;
    private String chosenColorName = "Putih";
    private static final String[] COLOR_NAMES = {
        "Putih", "Hitam", "Merah", "Kuning", "Hijau", "Biru", "Merah Muda", "Oranye",
        "Ungu", "Cyan", "Emas", "Perak", "Cokelat", "Abu-abu", "Biru Muda", "Hijau Muda",
        "Merah Tua", "Biru Tua", "Hijau Tua", "Magenta"
    };
    private static final int[] COLORS = {
        Color.WHITE, Color.BLACK, Color.RED, Color.YELLOW, Color.GREEN, Color.BLUE, Color.MAGENTA, 0xFFFFA500,
        0xFF800080, Color.CYAN, 0xFFFFD700, 0xFFC0C0C0, 0xFF8B4513, Color.GRAY, 0xFFADD8E6, 0xFF90EE90,
        0xFF8B0000, 0xFF00008B, 0xFF006400, 0xFFFF00FF
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_text);
        statusText = findViewById(R.id.statusText);
        textInput = findViewById(R.id.textInput);
        setStatus("Tulis teks, lalu pilih warnanya dari daftar. Ada 20 warna.");
        ListView list = findViewById(R.id.colorList);
        List<String> names = new ArrayList<>();
        for (String c : COLOR_NAMES) names.add(c);
        list.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, names));
        list.setOnItemClickListener((parent, view, pos, id) -> {
            chosenColor = COLORS[pos];
            chosenColorName = COLOR_NAMES[pos];
            setStatus("Warna teks: " + chosenColorName + ".");
        });
        Button doneBtn = findViewById(R.id.doneBtn);
        doneBtn.setOnClickListener(v -> {
            String text = textInput.getText().toString();
            if (text.isEmpty()) text = "PLA Editor";
            Intent r = new Intent();
            r.putExtra("text", text);
            r.putExtra("color", chosenColor);
            r.putExtra("colorName", chosenColorName);
            setResult(RESULT_OK, r);
            finish();
        });
        Button backBtn = findViewById(R.id.backBtn);
        backBtn.setOnClickListener(v -> finish());
    }

    private void setStatus(String text) {
        statusText.setText(text);
        statusText.announceForAccessibility(text);
    }
}
