/** Preset equalizer, 10 band dan 32 band.
 * Gain dalam dB, dari -12 sampai +12.
 */
public class EqualizerPresets {
    public static final String[] NAMES = {"Flat", "Rock", "Pop", "Jazz", "Klasik", "Bass", "Treble", "Vokal", "Dance", "Akustik"};

    public static double[] preset10(String name) {
        switch (name) {
            case "Rock": return new double[]{5, 4, 3, 0, -2, -1, 2, 4, 5, 6};
            case "Pop": return new double[]{-1, 1, 3, 4, 3, 0, -1, 1, 3, 4};
            case "Jazz": return new double[]{3, 2, 1, 2, 3, 2, 1, 2, 3, 4};
            case "Klasik": return new double[]{4, 3, 2, 1, 0, 0, 1, 2, 3, 4};
            case "Bass": return new double[]{8, 7, 6, 4, 2, 0, -1, -1, 0, 0};
            case "Treble": return new double[]{0, 0, -1, -1, 0, 2, 4, 6, 7, 8};
            case "Vokal": return new double[]{-2, -1, 0, 2, 4, 5, 4, 2, 1, 0};
            case "Dance": return new double[]{6, 5, 3, 0, -2, -1, 1, 3, 5, 6};
            case "Akustik": return new double[]{2, 1, 1, 2, 3, 3, 2, 1, 2, 3};
            default: return new double[]{0, 0, 0, 0, 0, 0, 0, 0, 0, 0};
        }
    }

    public static double[] preset32(String name) {
        double[] base = preset10(name);
        double[] out = new double[32];
        for (int i = 0; i < 32; i++) {
            out[i] = base[Math.min(i * 10 / 32, 9)];
        }
        return out;
    }
}
