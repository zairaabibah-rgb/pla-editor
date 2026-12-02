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

/** Ganti baju di foto: daftar pilihan dua tahap. Pilih karakter dulu (Indonesia atau Cina),
 * lalu pilih zaman (klasik atau modern), baru pilih bajunya.
 */
public class OutfitActivity extends Activity {
    private TextView statusText;
    private int step = 0;
    private String country = "";
    private String era = "";
    private static final String[] COUNTRIES = {"Karakter Indonesia", "Karakter Cina"};
    private static final String[] ERAS = {"Klasik", "Modern"};
    private static final String[] ID_CLASSIC = {"Batik Klasik", "Kebaya Klasik", "Baju Kurung Klasik", "Ulos Batak", "Songket Palembang", "Baju Adat Jawa", "Baju Adat Bali", "Baju Adat Minang"};
    private static final String[] ID_MODERN = {"Batik Modern", "Kebaya Modern", "Kemeja Batik Modern", "Dress Batik Modern", "Blazer Batik", "Kaos Batik", "Jaket Batik", "Gamis Modern"};
    private static final String[] CN_CLASSIC = {"Hanfu Klasik", "Cheongsam Klasik", "Tang Suit Klasik", "Baju Dinasti Ming", "Baju Dinasti Qing", "Hanfu Song", "Baju Kaisar", "Gaun Istana"};
    private static final String[] CN_MODERN = {"Hanfu Modern", "Cheongsam Modern", "Tang Suit Modern", "Streetwear Cina", "Jaket Mandarin Modern", "Dress Cina Modern", "Kemeja Mandarin", "Setelan Cina Modern"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_choice);
        statusText = findViewById(R.id.statusText);
        ListView list = findViewById(R.id.choiceList);
        showList(list, COUNTRIES);
        setStatus("Ganti baju. Pilih karakter dulu: Indonesia atau Cina.");
        list.setOnItemClickListener((parent, view, pos, id) -> {
            if (step == 0) {
                country = COUNTRIES[pos];
                step = 1;
                showList(list, ERAS);
                setStatus(country + " dipilih. Sekarang pilih zaman: klasik atau modern.");
            } else if (step == 1) {
                era = ERAS[pos];
                step = 2;
                showList(list, outfits());
                setStatus(era + " dipilih. Sekarang pilih bajunya.");
            } else {
                Intent r = new Intent();
                r.putExtra("outfit", country + " — " + era + " — " + outfits()[pos]);
                setResult(RESULT_OK, r);
                finish();
            }
        });
        Button backBtn = findViewById(R.id.backBtn);
        backBtn.setOnClickListener(v -> finish());
    }

    private String[] outfits() {
        if (country.equals(COUNTRIES[0])) return era.equals("Klasik") ? ID_CLASSIC : ID_MODERN;
        return era.equals("Klasik") ? CN_CLASSIC : CN_MODERN;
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
