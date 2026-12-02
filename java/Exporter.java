/** Ekspor hasil: cek format yang didukung. */
public class Exporter {
    public static boolean isSupported(String path) {
        String ext = FileUtils.extension(path);
        return ext.equals("mp4") || ext.equals("mov") || ext.equals("mkv")
                || ext.equals("mp3") || ext.equals("wav") || ext.equals("ogg")
                || ext.equals("jpg") || ext.equals("jpeg") || ext.equals("png") || ext.equals("webp");
    }

    public static String exportName(String input, String suffix) {
        int dot = input.lastIndexOf('.');
        return input.substring(0, dot) + "_" + suffix + input.substring(dot);
    }
}
