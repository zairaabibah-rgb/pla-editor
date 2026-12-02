import java.io.File;

/** Buka dan simpan file: cek file ada dan baca ekstensi. */
public class FileUtils {
    public static boolean exists(String path) {
        return new File(path).isFile();
    }

    public static long size(String path) {
        return new File(path).length();
    }

    public static String extension(String path) {
        int dot = path.lastIndexOf('.');
        if (dot < 0) return "";
        return path.substring(dot + 1).toLowerCase();
    }
}
