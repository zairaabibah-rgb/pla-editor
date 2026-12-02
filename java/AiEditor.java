package com.pla.editor;

/** Kecerdasan buatan lokal di HP, tanpa API dan tanpa internet.
 * Tidak ada kunci API, tidak kirim file ke server.
 * Semua dihitung di HP sendiri: perbaiki suara, pilih filter,
 * potong hening, dan sarankan pengaturan terbaik.
 */
public class AiEditor {
    /** Perbaiki suara otomatis: hitung volume rata-rata, lalu normalisasi. */
    public static double autoVolume(double[] samples) {
        double sum = 0;
        for (double s : samples) sum += Math.abs(s);
        double avg = samples.length == 0 ? 0 : sum / samples.length;
        if (avg == 0) return 1.0;
        return Math.min(2.0, 0.5 / avg);
    }

    /** Saran filter foto dari kecerahan rata-rata, dihitung lokal. */
    public static String suggestFilter(double brightness) {
        if (brightness < 0.3) return "Cerah";
        if (brightness > 0.8) return "Gelap sedikit";
        return "Normal";
    }

    /** Saran equalizer dari jenis suara, dihitung lokal. */
    public static String suggestEqualizer(boolean isMusic, boolean isVoice) {
        if (isVoice) return "Vokal";
        if (isMusic) return "Musik";
        return "Flat";
    }

    /** Potong hening otomatis: cari bagian yang suaranya di bawah ambang. */
    public static boolean isSilent(double sample) {
        return Math.abs(sample) < 0.01;
    }
}
