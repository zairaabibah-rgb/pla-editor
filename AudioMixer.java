import java.io.IOException;

/** Campur banyak track audio jadi satu lagu yang bagus.
 * Rekam suara, gabung musik dan vokal, atur volume tiap track.
 */
public class AudioMixer {
    private static void run(String... cmd) throws IOException, InterruptedException {
        new ProcessBuilder(cmd).inheritIO().start().waitFor();
    }

    public static String mixTwo(String first, String second, String output) throws IOException, InterruptedException {
        run("ffmpeg", "-y", "-i", first, "-i", second, "-filter_complex", "amix=inputs=2:duration=longest", output);
        return output;
    }

    public static String mixMusicAndVoice(String music, String voice, String output) throws IOException, InterruptedException {
        run("ffmpeg", "-y", "-i", music, "-i", voice, "-filter_complex",
                "[0:a]volume=0.5[music];[1:a]volume=1.0[voice];[music][voice]amix=inputs=2:duration=longest", output);
        return output;
    }

    public static String record(String output, int seconds) throws IOException, InterruptedException {
        run("ffmpeg", "-y", "-f", "dshow", "-i", "audio=Microphone", "-t", String.valueOf(seconds), output);
        return output;
    }
}
