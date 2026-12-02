# PLA Editor Video Audio Foto

Editor video, audio, dan foto tingkat menengah sampai lanjut.
Dibuat dari nol dengan Java, tanpa HTML.
Semua file Java ada di folder root, masing-masing sendiri-sendiri,
tidak dalam seperti App / src / main / java / res.
Tujuannya supaya kalau ada pembaruan atau tambah fitur,
tidak tercampur dan tidak panjang.

Mudah digunakan oleh pengguna pembaca layar maupun tidak:
semua tombol punya label teks, semua aksi bisa lewat keyboard,
dan semua pesan status dibacakan lewat teks status.

## Cara jalan
```
cd java
javac *.java
java Main
```
Butuh Java 17+ dan ffmpeg untuk video dan audio.

## Susunan folder — rapi
```
pla-editor/
  java/        semua file Java, masing-masing sendiri-sendiri
  .github/     workflow GitHub Actions
  docs/        panduan aksesibilitas dan fitur
  README.md
  build.bat
  build.sh
```

## 32-bit dan 64-bit
Wajib bisa dipakai di 32-bit dan 64-bit.
Kode Java ini tidak memakai kode khusus 64-bit.
File hasil kompilasi Java bisa jalan di Java 32-bit maupun 64-bit,
asal Java yang terpasang sesuai dengan sistemnya.
Untuk video dan audio, pasang ffmpeg yang sesuai:
ffmpeg 32-bit untuk Windows 32-bit, ffmpeg 64-bit untuk Windows 64-bit.

## Fitur lengkap — wajib sudah ada semua
Video: potong, pisah, gabung, putar, balik, cepat/lambat, ubah ukuran,
ubah volume, fade in/out, hitam putih, cerah, tambah teks, tambah subtitle,
ambil audio, bisukan suara, ubah format.
Audio: potong, pisah, gabung, volume, fade in/out, cepat/lambat,
hilangkan noise, equalizer, ubah format.
Audio tambahan, supaya suara dan musik jadi bagus, tidak ada yang terlewat:
normalisasi suara, bass boost, treble boost, gema, reverb, ubah nada,
balik arah, ulang, mono, stereo, kompresor, hapus hening,
high pass, low pass, rekam suara, campur musik dan vokal,
campur banyak track jadi satu.
Foto: potong, putar, balik horizontal/vertikal, ubah ukuran,
cerah, kontras, hitam putih, buram, sepia, tambah teks, ubah format.
Tidak tambah fitur lain, kecuali Bintang minta nanti.

## Equalizer, Crossover, dan Mastering — file terpisah, tidak dijadikan satu
- `Equalizer.java` — pilih 10, 15, 20, 31, sampai 32 band
- `EqualizerPresets.java` — preset Flat, Rock, Pop, Jazz, Klasik, Bass, Treble, Vokal, Dance, Akustik
- `EqualizerSlider.java` — slider geser per band, -12 sampai +12 dB
- `Crossover.java` — 1-Way, 2-Way, 3-Way, 4-Way: sub, low, mid, high
- `Mastering.java` — preset Streaming, Radio, CD, Lembut, Keras, Vokal Jelas
- `MasteringSlider.java` — slider loudness, kompresi, dan limiter

## File di root
- `Main.java` — titik masuk
- `App.java` — jendela utama dan menu
- `Accessibility.java` — bantuan pembaca layar
- `VideoEditor.java` — potong, gabung, ubah ukuran video
- `AudioEditor.java` — potong, ubah volume audio
- `PhotoEditor.java` — potong, putar, ubah ukuran foto
- `Filters.java` — filter foto
- `Exporter.java` — ekspor hasil
- `FileUtils.java` — buka dan simpan file
- `Shortcuts.java` — pintasan keyboard
