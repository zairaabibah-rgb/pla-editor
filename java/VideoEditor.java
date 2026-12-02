import java.io.IOException;

/** Edit video lengkap: potong, pisah, gabung, putar, balik, cepat/lambat,
 *  ubah ukuran, ubah volume, filter, teks, subtitle, ambil audio, ubah format.
 * Memakai ffmpeg.
 */
public class VideoEditor {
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

    public static String resize(String input, int width, int height) throws IOException, InterruptedException {
        String out = input.replace(".", "_ukuran.");
        run("ffmpeg", "-y", "-i", input, "-vf", "scale=" + width + ":" + height, out);
        return out;
    }

    public static String rotate(String input, int degrees) throws IOException, InterruptedException {
        String out = input.replace(".", "_putar.");
        String filter = degrees == 90 ? "transpose=1" : degrees == 180 ? "transpose=1,transpose=1" : "transpose=2";
        run("ffmpeg", "-y", "-i", input, "-vf", filter, out);
        return out;
    }

    public static String flipHorizontal(String input) throws IOException, InterruptedException {
        String out = input.replace(".", "_balik.");
        run("ffmpeg", "-y", "-i", input, "-vf", "hflip", out);
        return out;
    }

    public static String speed(String input, double factor) throws IOException, InterruptedException {
        String out = input.replace(".", "_cepat.");
        run("ffmpeg", "-y", "-i", input, "-filter:v", "setpts=" + (1.0 / factor) + "*PTS", "-filter:a", "atempo=" + factor, out);
        return out;
    }

    public static String changeVolume(String input, double volume) throws IOException, InterruptedException {
        String out = input.replace(".", "_volume.");
        run("ffmpeg", "-y", "-i", input, "-filter:a", "volume=" + volume, out);
        return out;
    }

    public static String fadeIn(String input, int seconds) throws IOException, InterruptedException {
        String out = input.replace(".", "_fadein.");
        run("ffmpeg", "-y", "-i", input, "-vf", "fade=t=in:st=0:d=" + seconds, "-af", "afade=t=in:st=0:d=" + seconds, out);
        return out;
    }

    public static String fadeOut(String input, int seconds) throws IOException, InterruptedException {
        String out = input.replace(".", "_fadeout.");
        run("ffmpeg", "-y", "-i", input, "-vf", "fade=t=out:st=0:d=" + seconds, "-af", "afade=t=out:st=0:d=" + seconds, out);
        return out;
    }

    public static String grayscale(String input) throws IOException, InterruptedException {
        String out = input.replace(".", "_hitamputih.");
        run("ffmpeg", "-y", "-i", input, "-vf", "format=gray", out);
        return out;
    }

    public static String brightness(String input, double value) throws IOException, InterruptedException {
        String out = input.replace(".", "_cerah.");
        run("ffmpeg", "-y", "-i", input, "-vf", "eq=brightness=" + value, out);
        return out;
    }

    public static String addText(String input, String text) throws IOException, InterruptedException {
        String out = input.replace(".", "_teks.");
        run("ffmpeg", "-y", "-i", input, "-vf", "drawtext=text='" + text + "':x=10:y=10:fontsize=24:fontcolor=white", out);
        return out;
    }

    public static String addSubtitles(String input, String subtitleFile) throws IOException, InterruptedException {
        String out = input.replace(".", "_subtitle.");
        run("ffmpeg", "-y", "-i", input, "-vf", "subtitles=" + subtitleFile, out);
        return out;
    }

    public static String extractAudio(String input, String output) throws IOException, InterruptedException {
        run("ffmpeg", "-y", "-i", input, "-vn", output);
        return output;
    }

    public static String mute(String input) throws IOException, InterruptedException {
        String out = input.replace(".", "_bisur.");
        run("ffmpeg", "-y", "-i", input, "-an", out);
        return out;
    }

    public static String convert(String input, String output) throws IOException, InterruptedException {
        run("ffmpeg", "-y", "-i", input, output);
        return output;
    }
}
