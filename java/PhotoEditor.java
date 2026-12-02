package com.pla.editor;

/** Edit foto Android: potong, putar, balik, ubah ukuran. */
public class PhotoEditor {
    public static int[] cropCenter(int width, int height) {
        int side = Math.min(width, height);
        int x = (width - side) / 2;
        int y = (height - side) / 2;
        return new int[]{x, y, side, side};
    }
}
