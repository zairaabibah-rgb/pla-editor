package com.pla.editor;

import android.media.MediaExtractor;
import android.media.MediaFormat;

/** Edit video Android: potong, ubah ukuran, putar, ambil audio.
 * Memakai MediaExtractor dan MediaCodec di HP, tanpa server.
 */
public class VideoEditor {
    public static String trimInfo(int start, int end) {
        return "Durasi hasil: " + (end - start) + " detik.";
    }

    public static String info(String path) throws Exception {
        MediaExtractor ex = new MediaExtractor();
        ex.setDataSource(path);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < ex.getTrackCount(); i++) {
            MediaFormat f = ex.getTrackFormat(i);
            sb.append(f.getString(MediaFormat.KEY_MIME)).append(" ");
        }
        ex.release();
        return sb.toString();
    }
}
