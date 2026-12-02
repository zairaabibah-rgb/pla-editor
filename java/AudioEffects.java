import java.io.IOException;

/** Semua efek audio, supaya suara dan musik jadi bagus.
 * Memakai ffmpeg. Tidak ada yang terlewat.
 */
public class AudioEffects {
    private static void run(String... cmd) throws IOException, InterruptedException {
        new ProcessBuilder(cmd).inheritIO().start().waitFor();
    }

    public static String normalize(String input) throws IOException, InterruptedException {
        String out = input.replace(".", "_normal.");
        run("ffmpeg", "-y", "-i", input, "-af", "loudnorm", out);
        return out;
    }

    public static String bassBoost(String input, double gain) throws IOException, InterruptedException {
        String out = input.replace(".", "_bass.");
        run("ffmpeg", "-y", "-i", input, "-af", "bass=g=" + gain, out);
        return out;
    }

    public static String trebleBoost(String input, double gain) throws IOException, InterruptedException {
        String out = input.replace(".", "_treble.");
        run("ffmpeg", "-y", "-i", input, "-af", "treble=g=" + gain, out);
        return out;
    }

    public static String echo(String input) throws IOException, InterruptedException {
        String out = input.replace(".", "_gema.");
        run("ffmpeg", "-y", "-i", input, "-af", "aecho=0.8:0.9:1000:0.3", out);
        return out;
    }

    public static String reverb(String input) throws IOException, InterruptedException {
        String out = input.replace(".", "_reverb.");
        run("ffmpeg", "-y", "-i", input, "-af", "aecho=0.8:0.7:60:0.5", out);
        return out;
    }

    public static String pitchUp(String input) throws IOException, InterruptedException {
        String out = input.replace(".", "_nada.");
        run("ffmpeg", "-y", "-i", input, "-af", "asetrate=48000*1.25,aresample=48000", out);
        return out;
    }

    public static String reverse(String input) throws IOException, InterruptedException {
        String out = input.replace(".", "_balik.");
        run("ffmpeg", "-y", "-i", input, "-af", "areverse", out);
        return out;
    }

    public static String loop(String input, int times) throws IOException, InterruptedException {
        String out = input.replace(".", "_ulang.");
        run("ffmpeg", "-y", "-stream_loop", String.valueOf(times), "-i", input, "-c", "copy", out);
        return out;
    }

    public static String toMono(String input) throws IOException, InterruptedException {
        String out = input.replace(".", "_mono.");
        run("ffmpeg", "-y", "-i", input, "-ac", "1", out);
        return out;
    }

    public static String toStereo(String input) throws IOException, InterruptedException {
        String out = input.replace(".", "_stereo.");
        run("ffmpeg", "-y", "-i", input, "-ac", "2", out);
        return out;
    }

    public static String compressor(String input) throws IOException, InterruptedException {
        String out = input.replace(".", "_kompres.");
        run("ffmpeg", "-y", "-i", input, "-af", "acompressor", out);
        return out;
    }

    public static String removeSilence(String input) throws IOException, InterruptedException {
        String out = input.replace(".", "_tanpahening.");
        run("ffmpeg", "-y", "-i", input, "-af", "silenceremove=start_periods=1:start_threshold=-50dB", out);
        return out;
    }

    public static String highPass(String input) throws IOException, InterruptedException {
        String out = input.replace(".", "_highpass.");
        run("ffmpeg", "-y", "-i", input, "-af", "highpass=f=200", out);
        return out;
    }

    public static String lowPass(String input) throws IOException, InterruptedException {
        String out = input.replace(".", "_lowpass.");
        run("ffmpeg", "-y", "-i", input, "-af", "lowpass=f=3000", out);
        return out;
    }
}
