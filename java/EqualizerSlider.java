import javax.swing.*;
import java.awt.*;

/** Slider geser equalizer: satu slider per band, -12 sampai +12 dB.
 * Tampilannya teks dan angka, mudah dibaca pembaca layar.
 */
public class EqualizerSlider {
    public static JPanel panel(int bandCount, double[] gains, String[] labels) {
        JPanel panel = new JPanel();
        panel.setLayout(new GridLayout(1, bandCount));
        for (int i = 0; i < bandCount; i++) {
            final int index = i;
            JPanel one = new JPanel();
            one.setLayout(new BoxLayout(one, BoxLayout.Y_AXIS));
            JLabel name = new JLabel(labels[i]);
            name.setAlignmentX(Component.CENTER_ALIGNMENT);
            JSlider slider = new JSlider(JSlider.VERTICAL, -12, 12, (int) gains[i]);
            slider.setName("Band " + labels[i]);
            slider.getAccessibleContext().setAccessibleName("Band " + labels[i] + ", gain dB");
            slider.addChangeListener(e -> gains[index] = slider.getValue());
            JLabel value = new JLabel(String.valueOf((int) gains[i]) + " dB");
            value.setAlignmentX(Component.CENTER_ALIGNMENT);
            slider.addChangeListener(e -> value.setText(slider.getValue() + " dB"));
            one.add(name);
            one.add(slider);
            one.add(value);
            panel.add(one);
        }
        return panel;
    }
}
