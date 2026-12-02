import java.io.IOException;

/** Mastering: tahap akhir supaya lagu jadi bagus dan kerasnya rata.
 * Ada preset, ada slider, dan ada rantai lengkap:
 * normalisasi, kompresor, limiter, stereo, dan loudness.
 */
public class Mastering {
    public static final String[] PRESETS = {"Streaming", "Radio", "CD", "Lembut", "Keras", "Vokal Jelas"};

    private static void run(String... cmd) throws IOException, InterruptedException {
        new ProcessBuilder(cmd).inheritIO().start().waitFor();
    }

    public static String applyPreset(String input, String preset) throws IOException, InterruptedException {
        String out = input.replace(".", "_master.");
        String filter;
        switch (preset) {
            case "Radio": filter = "loudnorm,acompressor,alimiter=limit=0.9"; break;
            case "CD": filter = "loudnorm=I=-14:TP=-1,alimiter=limit=0.95"; break;
            case "Lembut": filter = "loudnorm=I=-16:TP=-1.5,acompressor=threshold=-20dB:ratio=2"; break;
            case "Keras": filter = "loudnorm=I=-8:TP=-0.5,acompressor=threshold=-12dB:ratio=4,alimiter=limit=0.99"; break;
            case "Vokal Jelas": filter = "loudnorm,acompressor,highpass=f=80,equalizer=f=3000:width_type=h:width=50:g=2"; break;
            default: filter = "loudnorm=I=-14:TP=-1,alimiter=limit=0.9"; break;
        }
        run("ffmpeg", "-y", "-i", input, "-af", filter, out);
        return out;
    }

    public static String withSliders(String input, double loudness, double compression, double limiter) throws IOException, InterruptedException {
        String out = input.replace(".", "_master_slider.");
        String filter = "loudnorm=I=" + loudness + ":TP=-1,acompressor=threshold=-18dB:ratio=" + compression + ",alimiter=limit=" + limiter;
        run("ffmpeg", "-y", "-i", input, "-af", filter, out);
        return out;
    }
}
