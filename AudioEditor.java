import java.io.IOException;

/** Edit audio lengkap: potong, pisah, gabung, volume, fade, cepat/lambat,
 *  hilangkan noise, equalizer, ubah format.
 * Memakai ffmpeg.
 */
public class AudioEditor {
    private static void run(String... cmd) throws IOException, InterruptedException {
        new ProcessBuilder(cmd).inheritIO().start().waitFor();
    }

    public static String trim(String input, int start, int end) throws IOException, InterruptedException {
        String out = input.replace(".", "_potong.");
        run("ffmpeg", "-y", "-i", input, "-ss", String.valueOf(start), "-to", String.valueOf(end), "-c", "copy", out);
        return out;
    }

    public static String split(String input, int atSecond) throws IOException, InterruptedException {
        String out = input.replace(".", "_bagian2.");
        run("ffmpeg", "-y", "-i", input, "-ss", String.valueOf(atSecond), "-c", "copy", out);
        return out;
    }

    public static String merge(String listFile, String output) throws IOException, InterruptedException {
        run("ffmpeg", "-y", "-f", "concat", "-safe", "0", "-i", listFile, "-c", "copy", output);
        return output;
    }

    public static String changeVolume(String input, double volume) throws IOException, InterruptedException {
        String out = input.replace(".", "_volume.");
        run("ffmpeg", "-y", "-i", input, "-filter:a", "volume=" + volume, out);
        return out;
    }

    public static String fadeIn(String input, int seconds) throws IOException, InterruptedException {
        String out = input.replace(".", "_fadein.");
        run("ffmpeg", "-y", "-i", input, "-af", "afade=t=in:st=0:d=" + seconds, out);
        return out;
    }

    public static String fadeOut(String input, int seconds) throws IOException, InterruptedException {
        String out = input.replace(".", "_fadeout.");
        run("ffmpeg", "-y", "-i", input, "-af", "afade=t=out:st=0:d=" + seconds, out);
        return out;
    }

    public static String speed(String input, double factor) throws IOException, InterruptedException {
        String out = input.replace(".", "_cepat.");
        run("ffmpeg", "-y", "-i", input, "-filter:a", "atempo=" + factor, out);
        return out;
    }

    public static String removeNoise(String input) throws IOException, InterruptedException {
        String out = input.replace(".", "_bersih.");
        run("ffmpeg", "-y", "-i", input, "-af", "afftdn", out);
        return out;
    }

    public static String equalizer(String input, double bass, double treble) throws IOException, InterruptedException {
        String out = input.replace(".", "_eq.");
        run("ffmpeg", "-y", "-i", input, "-af", "equalizer=f=100:width_type=h:width=50:g=" + bass + ",equalizer=f=8000:width_type=h:width=50:g=" + treble, out);
        return out;
    }

    public static String convert(String input, String output) throws IOException, InterruptedException {
        run("ffmpeg", "-y", "-i", input, output);
        return output;
    }
}
