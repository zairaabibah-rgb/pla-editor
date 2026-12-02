package com.pla.editor;

/** Filter foto: hitam putih, cerah, sepia. */
public class Filters {
    public static int grayscale(int r, int g, int b) {
        return (r + g + b) / 3;
    }

    public static int[] sepia(int r, int g, int b) {
        int tr = Math.min(255, (int) (0.393 * r + 0.769 * g + 0.189 * b));
        int tg = Math.min(255, (int) (0.349 * r + 0.686 * g + 0.168 * b));
        int tb = Math.min(255, (int) (0.272 * r + 0.534 * g + 0.131 * b));
        return new int[]{tr, tg, tb};
    }

    /** Matriks 4x5 untuk nama filter dari daftar pilihan. */
    public static float[] matrixFor(String name) {
        switch (name) {
            case "Hitam Putih": return new float[]{0.3f,0.59f,0.11f,0,0, 0.3f,0.59f,0.11f,0,0, 0.3f,0.59f,0.11f,0,0, 0,0,0,1,0};
            case "Sepia": return new float[]{0.393f,0.769f,0.189f,0,0, 0.349f,0.686f,0.168f,0,0, 0.272f,0.534f,0.131f,0,0, 0,0,0,1,0};
            case "Vivid": case "Vivid Kuat": case "Vivid Ekstra": return new float[]{1.3f,0,0,0,0, 0,1.3f,0,0,0, 0,0,1.3f,0,0, 0,0,0,1,0};
            case "Vivid Lembut": return new float[]{1.1f,0,0,0,0, 0,1.1f,0,0,0, 0,0,1.1f,0,0, 0,0,0,1,0};
            case "Hangat": case "Hangat Kuat": case "Hangat Ekstra": return new float[]{1.3f,0,0,0,0, 0,1.0f,0,0,0, 0,0,0.7f,0,0, 0,0,0,1,0};
            case "Hangat Lembut": return new float[]{1.1f,0,0,0,0, 0,1.0f,0,0,0, 0,0,0.9f,0,0, 0,0,0,1,0};
            case "Dingin": case "Dingin Kuat": case "Dingin Ekstra": return new float[]{0.7f,0,0,0,0, 0,1.0f,0,0,0, 0,0,1.3f,0,0, 0,0,0,1,0};
            case "Dingin Lembut": return new float[]{0.9f,0,0,0,0, 0,1.0f,0,0,0, 0,0,1.1f,0,0, 0,0,0,1,0};
            case "Vintage": case "Vintage Ekstra": return new float[]{0.9f,0.5f,0.1f,0,0, 0.3f,0.8f,0.1f,0,0, 0.2f,0.3f,0.5f,0,0, 0,0,0,1,0};
            case "Merah Kuat": return new float[]{1.5f,0,0,0,0, 0,0.8f,0,0,0, 0,0,0.8f,0,0, 0,0,0,1,0};
            case "Hijau Kuat": return new float[]{0.8f,0,0,0,0, 0,1.5f,0,0,0, 0,0,0.8f,0,0, 0,0,0,1,0};
            case "Biru Kuat": return new float[]{0.8f,0,0,0,0, 0,0.8f,0,0,0, 0,0,1.5f,0,0, 0,0,0,1,0};
            case "Kuning Kuat": return new float[]{1.3f,0,0,0,0, 0,1.3f,0,0,0, 0,0,0.7f,0,0, 0,0,0,1,0};
            case "Ungu Kuat": return new float[]{1.2f,0,0,0,0, 0,0.8f,0,0,0, 0,0,1.2f,0,0, 0,0,0,1,0};
            case "Oranye Kuat": return new float[]{1.4f,0,0,0,0, 0,1.0f,0,0,0, 0,0,0.6f,0,0, 0,0,0,1,0};
            case "Kontras Tinggi": case "Hitam Putih Kontras": return new float[]{1.5f,0,0,0,-20, 0,1.5f,0,0,-20, 0,0,1.5f,0,-20, 0,0,0,1,0};
            case "Kontras Rendah": return new float[]{0.8f,0,0,0,20, 0,0.8f,0,0,20, 0,0,0.8f,0,20, 0,0,0,1,0};
            case "Terang": return new float[]{1.2f,0,0,0,30, 0,1.2f,0,0,30, 0,0,1.2f,0,30, 0,0,0,1,0};
            case "Gelap": return new float[]{0.8f,0,0,0,-10, 0,0.8f,0,0,-10, 0,0,0.8f,0,-10, 0,0,0,1,0};
            case "Pudar": case "Pudar Lembut": return new float[]{0.9f,0,0,0,25, 0,0.9f,0,0,25, 0,0,0.9f,0,25, 0,0,0,1,0};
            case "Emas": return new float[]{1.3f,0,0,0,0, 0,1.1f,0,0,0, 0,0,0.6f,0,0, 0,0,0,1,0};
            case "Film Lama": return new float[]{0.85f,0.45f,0.1f,0,0, 0.3f,0.75f,0.1f,0,0, 0.2f,0.3f,0.45f,0,0, 0,0,0,1,0};
            case "Biru Langit": return new float[]{0.8f,0,0,0,0, 0,1.0f,0,0,0, 0,0,1.4f,0,0, 0,0,0,1,0};
            case "Hijau Daun": return new float[]{0.8f,0,0,0,0, 0,1.4f,0,0,0, 0,0,0.8f,0,0, 0,0,0,1,0};
            case "Merah Muda": return new float[]{1.3f,0,0,0,10, 0,0.9f,0,0,10, 0,0,1.1f,0,0, 0,0,0,1,0};
            case "Perak": return new float[]{0.3f,0.59f,0.11f,0,30, 0.3f,0.59f,0.11f,0,30, 0.3f,0.59f,0.11f,0,30, 0,0,0,1,0};
            case "Tembaga": return new float[]{1.2f,0.3f,0,0,0, 0,0.8f,0.2f,0,0, 0,0,0.5f,0,0, 0,0,0,1,0};
            case "Fajar": return new float[]{1.4f,0,0,0,20, 0,1.1f,0,0,10, 0,0,0.8f,0,0, 0,0,0,1,0};
            case "Siang": return new float[]{1.2f,0,0,0,20, 0,1.2f,0,0,20, 0,0,1.2f,0,20, 0,0,0,1,0};
            case "Hujan": return new float[]{0.8f,0,0,0,0, 0,0.9f,0,0,0, 0,0,1.1f,0,0, 0,0,0,1,0};
            case "Salju": return new float[]{1.0f,0,0,0,40, 0,1.0f,0,0,40, 0,0,1.0f,0,40, 0,0,0,1,0};
            case "Retro 70an": return new float[]{1.1f,0.2f,0,0,10, 0,0.9f,0.1f,0,0, 0,0,0.7f,0,0, 0,0,0,1,0};
            case "Retro 80an": return new float[]{1.3f,0,0,0,0, 0,0.9f,0,0,0, 0,0,1.3f,0,0, 0,0,0,1,0};
            case "Retro 90an": return new float[]{1.2f,0,0,0,0, 0,1.1f,0,0,0, 0,0,0.9f,0,0, 0,0,0,1,0};
            case "Klasik": return new float[]{1.1f,0.1f,0,0,5, 0,1.0f,0,0,5, 0,0,0.9f,0,5, 0,0,0,1,0};
            case "Modern": return new float[]{1.1f,0,0,0,0, 0,1.1f,0,0,0, 0,0,1.2f,0,0, 0,0,0,1,0};
            case "Drama": return new float[]{1.4f,0,0,0,-30, 0,1.4f,0,0,-30, 0,0,1.4f,0,-30, 0,0,0,1,0};
            case "Sinematik": return new float[]{1.1f,0,0,0,0, 0,1.0f,0.1f,0,0, 0,0.1f,1.2f,0,0, 0,0,0,1,0};
            case "Dokumenter": return new float[]{0.95f,0,0,0,5, 0,0.95f,0,0,5, 0,0,0.95f,0,5, 0,0,0,1,0};
            case "Potret": return new float[]{1.2f,0,0,0,10, 0,1.0f,0,0,5, 0,0,0.95f,0,0, 0,0,0,1,0};
            case "Lanskap": return new float[]{0.9f,0,0,0,0, 0,1.3f,0,0,0, 0,0,1.2f,0,0, 0,0,0,1,0};
            case "Makanan": return new float[]{1.3f,0,0,0,10, 0,1.1f,0,0,0, 0,0,0.8f,0,0, 0,0,0,1,0};
            case "Produk": return new float[]{1.15f,0,0,0,25, 0,1.15f,0,0,25, 0,0,1.15f,0,25, 0,0,0,1,0};
            case "Neon": return new float[]{1.4f,0,0,0,0, 0,1.4f,0,0,0, 0,0,1.4f,0,0, 0,0,0,1,0};
            case "Pastel": return new float[]{0.85f,0,0,0,35, 0,0.85f,0,0,35, 0,0,0.85f,0,35, 0,0,0,1,0};
            case "Monokrom Biru": return new float[]{0.03f,0.06f,0.01f,0,0, 0.06f,0.12f,0.02f,0,0, 0.24f,0.47f,0.09f,0,0, 0,0,0,1,0};
            case "Monokrom Merah": return new float[]{0.24f,0.47f,0.09f,0,0, 0.06f,0.12f,0.02f,0,0, 0.03f,0.06f,0.01f,0,0, 0,0,0,1,0};
            case "Monokrom Hijau": return new float[]{0.06f,0.12f,0.02f,0,0, 0.24f,0.47f,0.09f,0,0, 0.03f,0.06f,0.01f,0,0, 0,0,0,1,0};
            case "Sepia Tua": return new float[]{0.3f,0.6f,0.15f,0,0, 0.25f,0.5f,0.12f,0,0, 0.18f,0.4f,0.1f,0,0, 0,0,0,1,0};
            case "Senja": return new float[]{1.4f,0,0,0,0, 0,0.9f,0,0,0, 0,0,0.6f,0,0, 0,0,0,1,0};
            case "Malam": return new float[]{0.7f,0,0,0,0, 0,0.7f,0,0,0, 0,0,1.0f,0,0, 0,0,0,1,0};
            default: return new float[]{1,0,0,0,0, 0,1,0,0,0, 0,0,1,0,0, 0,0,0,1,0};
        }
    }
}
