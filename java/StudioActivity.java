package com.pla.editor;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.List;

/** Gaya gambar seperti studio foto profesional: daftar pilihan lengkap. */
public class StudioActivity extends Activity {
    private TextView statusText;
    private static final String[] STYLES = {
        "Studio Putih", "Studio Hitam", "Studio Abu-abu", "Studio Cokelat", "Studio Biru",
        "Pas Foto", "Pas Foto Merah", "Pas Foto Biru", "Glamour", "Glamour Emas",
        "Vintage Studio", "Klasik Studio", "Modern Studio", "Minimalis", "Elegan",
        "Outdoor Pagi", "Outdoor Senja", "Pantai", "Kota Malam", "Hutan",
        "Potret Keluarga", "Potret Wisuda", "Potret Pernikahan", "Potret Bayi", "Potret Profil",
        "Cahaya Lembut", "Cahaya Keras", "Cahaya Jendela", "Cahaya Neon", "Cahaya Lilin"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_choice);
        statusText = findViewById(R.id.statusText);
        setStatus("Gaya studio foto. Ada " + STYLES.length + " gaya. Ketuk satu untuk memakai.");
        ListView list = findViewById(R.id.choiceList);
        List<String> names = new ArrayList<>();
        for (String s : STYLES) names.add(s);
        list.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, names));
        list.setOnItemClickListener((parent, view, pos, id) -> {
            Intent r = new Intent();
            r.putExtra("studio", STYLES[pos]);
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
