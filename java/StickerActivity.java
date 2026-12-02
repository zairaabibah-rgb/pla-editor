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

/** Daftar pilihan stiker: ratusan stiker. Pilih kategori dulu, baru pilih stikernya. */
public class StickerActivity extends Activity {
    private TextView statusText;
    private int chosenCat = -1;
    private static final String[] CATS = {
        "Bintang dan Langit", "Hati dan Cinta", "Wajah Senyum", "Hewan", "Makanan", "Bunga dan Alam",
        "Musik", "Olahraga", "Api dan Petir", "Air dan Laut", "Buah", "Kendaraan",
        "Pesta", "Hadiah", "Tangan", "Matahari dan Bulan", "Salju dan Hujan", "Permata", "Emoji Acak", "Simbol"
    };
    private static final String[][] STICKERS = {
        {"⭐","🌟","✨","💫","🌠","☄️","🌌","🌙","🌛","🌜"},
        {"❤️","💖","💕","💓","💗","💘","💝","💞","💟","♥️"},
        {"😀","😁","😂","😊","😍","😎","🤩","🥰","😜","🤗"},
        {"🐶","🐱","🦁","🐯","🐼","🦊","🐰","🐸","🦄","🐘"},
        {"🍕","🍔","🍟","🌮","🍩","🍰","🍎","🍇","🍓","☕"},
        {"🌸","🌹","🌻","🌷","🌺","🍀","🌿","🌳","🌵","🍁"},
        {"🎵","🎶","🎤","🎧","🎸","🎹","🥁","🎺","🎻","📻"},
        {"⚽","🏀","🏈","⚾","🎾","🏐","🏓","🏸","🥊","🚴"},
        {"🔥","⚡","💥","🌋","☀️","🌤️","⛈️","🌩️","❄️","💧"},
        {"🌊","🐬","🐳","🐠","🐚","🏖️","⛵","🚤","💦","🧜"},
        {"🍊","🍋","🍉","🍌","🍒","🍑","🥝","🥭","🍍","🥥"},
        {"🚗","🚕","🚌","🚙","🏍️","🚲","✈️","🚀","🚢","🚁"},
        {"🎉","🎊","🎈","🎁","🎂","🍾","🥂","🎆","🎇","🪩"},
        {"🎁","🎀","💝","🎗️","🏆","🥇","🥈","🥉","🎖️","👑"},
        {"👍","👏","🙏","✌️","🤟","👌","✋","🖐️","🤝","💪"},
        {"☀️","🌞","🌝","🌚","🌕","🌖","🌗","🌘","🌑","⭐"},
        {"❄️","⛄","🌨️","☃️","💨","🌧️","⛈️","🌦️","☔","💧"},
        {"💎","💍","👑","🔮","🪙","💰","🏺","⚜️","🔱","💠"},
        {"😀","🎉","⭐","❤️","🔥","🌈","🦄","🍕","🎵","⚽"},
        {"✅","❌","⚠️","❗","❓","💯","🔔","📌","🔑","🧲"}
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_choice);
        statusText = findViewById(R.id.statusText);
        setStatus("Pilih stiker. Ada 200 stiker. Pilih kategori dulu, baru stikernya.");
        ListView list = findViewById(R.id.choiceList);
        showCats(list);
        list.setOnItemClickListener((parent, view, pos, id) -> {
            if (chosenCat < 0) {
                chosenCat = pos;
                setStatus("Kategori " + CATS[pos] + " dipilih. Sekarang pilih stikernya.");
                List<String> names = new ArrayList<>();
                for (String s : STICKERS[pos]) names.add(s);
                list.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, names));
            } else {
                Intent r = new Intent();
                r.putExtra("sticker", STICKERS[chosenCat][pos]);
                setResult(RESULT_OK, r);
                finish();
            }
        });
        Button backBtn = findViewById(R.id.backBtn);
        backBtn.setOnClickListener(v -> finish());
    }

    private void showCats(ListView list) {
        List<String> names = new ArrayList<>();
        for (String c : CATS) names.add(c);
        list.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, names));
    }

    private void setStatus(String text) {
        statusText.setText(text);
        statusText.announceForAccessibility(text);
    }
}
