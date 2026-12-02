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

/** Daftar pilihan filter: puluhan filter warna. Pilih dulu, baru diterapkan ke foto atau video. */
public class FilterActivity extends Activity {
    private TextView statusText;
    private static final String[] FILTERS = {
        "Hitam Putih", "Sepia", "Vivid", "Hangat", "Dingin", "Vintage",
        "Vivid Kuat", "Vivid Lembut", "Hangat Kuat", "Hangat Lembut", "Dingin Kuat", "Dingin Lembut",
        "Merah Kuat", "Hijau Kuat", "Biru Kuat", "Kuning Kuat", "Ungu Kuat", "Oranye Kuat",
        "Kontras Tinggi", "Kontras Rendah", "Terang", "Gelap", "Pudar", "Film Lama",
        "Biru Langit", "Hijau Daun", "Merah Muda", "Emas", "Perak", "Tembaga",
        "Senja", "Fajar", "Malam", "Siang", "Hujan", "Salju",
        "Retro 70an", "Retro 80an", "Retro 90an", "Klasik", "Modern", "Drama",
        "Sinematik", "Dokumenter", "Potret", "Lanskap", "Makanan", "Produk",
        "Neon", "Pastel", "Monokrom Biru", "Monokrom Merah", "Monokrom Hijau", "Sepia Tua",
        "Vivid Ekstra", "Hangat Ekstra", "Dingin Ekstra", "Vintage Ekstra", "Hitam Putih Kontras", "Pudar Lembut"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_choice);
        statusText = findViewById(R.id.statusText);
        setStatus("Pilih filter. Ada " + FILTERS.length + " filter. Ketuk satu untuk memakai.");
        ListView list = findViewById(R.id.choiceList);
        List<String> names = new ArrayList<>();
        for (String f : FILTERS) names.add(f);
        list.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, names));
        list.setOnItemClickListener((parent, view, pos, id) -> {
            Intent r = new Intent();
            r.putExtra("filter", FILTERS[pos]);
            r.putExtra("filterIndex", pos);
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
