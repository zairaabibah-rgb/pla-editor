# PLA Editor Video Audio Foto — Android

Editor video, audio, dan foto tingkat menengah sampai lanjut, untuk Android.
Dibuat dari nol dengan Java, tanpa HTML, tanpa kunci API.

## AI lokal, tanpa API
Ada kecerdasan buatan di dalam aplikasi, di file `java/AiEditor.java`.
AI ini bekerja di HP sendiri, tanpa internet, tanpa kunci API,
tanpa kirim file ke server. AI memperbaiki suara, menyarankan
filter dan equalizer, dan memotong hening otomatis.

## Susunan folder — rapi
```
pla-editor/
  java/        semua file Java, masing-masing sendiri-sendiri
  res/         layout dan teks aplikasi
  docs/        panduan aksesibilitas dan fitur
  .github/     workflow GitHub Actions
  AndroidManifest.xml
  settings.gradle
  app/build.gradle
  README.md
```

## Fitur lengkap
Video, audio, dan foto lengkap. Equalizer 10 sampai 32 band,
crossover 1-Way sampai 4-Way, mastering dengan preset dan slider.
Mudah dipakai TalkBack maupun tidak: semua tombol ada label teks,
dan status selalu dibacakan.

## Cara bangun
Buka di Android Studio, lalu Run. Bisa jalan di Android 32-bit dan 64-bit.

## Cara dapat APK (otomatis)
Setiap push ke branch main, GitHub Actions otomatis membangun APK.
Buka tab Actions di repo, pilih run "Build APK" yang berhasil,
lalu download artifact `pla-editor-apk` berisi file `app-debug.apk`.
