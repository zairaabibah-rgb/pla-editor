package com.pla.editor;

/** Ekspor hasil: cek format yang didukung. */
public class Exporter {
    public static boolean isSupported(String ext) {
        return ext.equals("mp4") || ext.equals("mp3") || ext.equals("wav")
                || ext.equals("ogg") || ext.equals("jpg") || ext.equals("png");
    }
}
