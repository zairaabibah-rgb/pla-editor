import javax.swing.*;
import java.awt.*;

/** Slider geser mastering: loudness, kompresi, dan limiter.
 * Nilainya tertulis sebagai teks, mudah dibaca pembaca layar.
 */
public class MasteringSlider {
    public static JPanel panel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.add(sliderRow("Loudness", -24, -6, -14, " LUFS"));
        panel.add(sliderRow("Kompresi", 1, 10, 3, " : 1"));
        panel.add(sliderRow("Limiter", 80, 99, 90, " %"));
        return panel;
    }

    private static JPanel sliderRow(String name, int min, int max, int value, String unit) {
        JPanel row = new JPanel();
        JLabel label = new JLabel(name);
        JSlider slider = new JSlider(min, max, value);
        slider.getAccessibleContext().setAccessibleName(name);
        JLabel out = new JLabel(value + unit);
        slider.addChangeListener(e -> out.setText(slider.getValue() + unit));
        row.add(label);
        row.add(slider);
        row.add(out);
        return row;
    }
}
