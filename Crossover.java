import java.io.IOException;

/** Crossover: pisah suara jadi jalur frekuensi.
 * 1-Way, 2-Way, 3-Way, dan 4-Way.
 * 1-Way: satu jalur penuh.
 * 2-Way: low dan high.
 * 3-Way: low, mid, high.
 * 4-Way: sub, low, mid, high.
 */
public class Crossover {
    private static void run(String... cmd) throws IOException, InterruptedException {
        new ProcessBuilder(cmd).inheritIO().start().waitFor();
    }

    public static String oneWay(String input) throws IOException, InterruptedException {
        String out = input.replace(".", "_x1w.");
        run("ffmpeg", "-y", "-i", input, "-c", "copy", out);
        return out;
    }

    public static String twoWayLow(String input, int freq) throws IOException, InterruptedException {
        String out = input.replace(".", "_x2w_low.");
        run("ffmpeg", "-y", "-i", input, "-af", "lowpass=f=" + freq, out);
        return out;
    }

    public static String twoWayHigh(String input, int freq) throws IOException, InterruptedException {
        String out = input.replace(".", "_x2w_high.");
        run("ffmpeg", "-y", "-i", input, "-af", "highpass=f=" + freq, out);
        return out;
    }

    public static String threeWayLow(String input, int freq) throws IOException, InterruptedException {
        String out = input.replace(".", "_x3w_low.");
        run("ffmpeg", "-y", "-i", input, "-af", "lowpass=f=" + freq, out);
        return out;
    }

    public static String threeWayMid(String input, int low, int high) throws IOException, InterruptedException {
        String out = input.replace(".", "_x3w_mid.");
        run("ffmpeg", "-y", "-i", input, "-af", "highpass=f=" + low + ",lowpass=f=" + high, out);
        return out;
    }

    public static String threeWayHigh(String input, int freq) throws IOException, InterruptedException {
        String out = input.replace(".", "_x3w_high.");
        run("ffmpeg", "-y", "-i", input, "-af", "highpass=f=" + freq, out);
        return out;
    }

    public static String fourWaySub(String input, int freq) throws IOException, InterruptedException {
        String out = input.replace(".", "_x4w_sub.");
        run("ffmpeg", "-y", "-i", input, "-af", "lowpass=f=" + freq, out);
        return out;
    }

    public static String fourWayLow(String input, int low, int high) throws IOException, InterruptedException {
        String out = input.replace(".", "_x4w_low.");
        run("ffmpeg", "-y", "-i", input, "-af", "highpass=f=" + low + ",lowpass=f=" + high, out);
        return out;
    }

    public static String fourWayMid(String input, int low, int high) throws IOException, InterruptedException {
        String out = input.replace(".", "_x4w_mid.");
        run("ffmpeg", "-y", "-i", input, "-af", "highpass=f=" + low + ",lowpass=f=" + high, out);
        return out;
    }

    public static String fourWayHigh(String input, int freq) throws IOException, InterruptedException {
        String out = input.replace(".", "_x4w_high.");
        run("ffmpeg", "-y", "-i", input, "-af", "highpass=f=" + freq, out);
        return out;
    }
}
