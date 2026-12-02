import java.io.IOException;

/** Equalizer lengkap: bisa pilih 10 band sampai 32 band.
 * Setiap band punya frekuensi dan gain sendiri.
 * Dipakai lewat ffmpeg.
 */
public class Equalizer {
    public static final int[] BANDS_10 = {31, 62, 125, 250, 500, 1000, 2000, 4000, 8000, 16000};
    public static final int[] BANDS_15 = {25, 40, 63, 100, 160, 250, 400, 630, 1000, 1600, 2500, 4000, 6300, 10000, 16000};
    public static final int[] BANDS_20 = {31, 50, 80, 125, 200, 315, 500, 800, 1250, 2000, 3150, 5000, 8000, 12500, 16000, 20000, 40, 63, 100, 160};
    public static final int[] BANDS_31 = {20, 25, 31, 40, 50, 63, 80, 100, 125, 160, 200, 250, 315, 400, 500, 630, 800, 1000, 1250, 1600, 2000, 2500, 3150, 4000, 5000, 6300, 8000, 10000, 12500, 16000, 20000};
    public static final int[] BANDS_32 = {20, 25, 31, 40, 50, 63, 80, 100, 125, 160, 200, 250, 315, 400, 500, 630, 800, 1000, 1250, 1600, 2000, 2500, 3150, 4000, 5000, 6300, 8000, 10000, 12500, 16000, 20000, 22000};

    public static int[] bandsFor(int count) {
        if (count == 10) return BANDS_10;
        if (count == 15) return BANDS_15;
        if (count == 20) return BANDS_20;
        if (count == 31) return BANDS_31;
        return BANDS_32;
    }

    public static String apply(String input, int bandCount, double[] gains) throws IOException, InterruptedException {
        int[] freqs = bandsFor(bandCount);
        StringBuilder filter = new StringBuilder();
        for (int i = 0; i < freqs.length && i < gains.length; i++) {
            if (i > 0) filter.append(",");
            filter.append("equalizer=f=").append(freqs[i]).append(":width_type=h:width=50:g=").append(gains[i]);
        }
        String out = input.replace(".", "_eq" + bandCount + ".");
        new ProcessBuilder("ffmpeg", "-y", "-i", input, "-af", filter.toString(), out).inheritIO().start().waitFor();
        return out;
    }
}
