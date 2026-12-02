/** Bantuan aksesibilitas untuk pembaca layar.
 * Semua pesan status ditulis sebagai teks biasa,
 * supaya pembaca layar bisa membacanya.
 */
public class Accessibility {
    public static String announce(String text) {
        System.out.println("[PLA Editor] " + text);
        return text;
    }

    public static String describeAction(String action, String target) {
        return action + " " + target + " selesai.";
    }
}
