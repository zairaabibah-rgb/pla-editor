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
}
