import java.awt.image.BufferedImage;
import java.awt.image.RescaleOp;
import java.io.File;
import javax.imageio.ImageIO;

/** Filter foto: hitam putih, cerah, kontras, buram, tajam, sepia. */
public class Filters {
    public static String grayscale(String input, String output) throws Exception {
        BufferedImage img = ImageIO.read(new File(input));
        BufferedImage gray = new BufferedImage(img.getWidth(), img.getHeight(), BufferedImage.TYPE_BYTE_GRAY);
        gray.getGraphics().drawImage(img, 0, 0, null);
        ImageIO.write(gray, FileUtils.extension(input), new File(output));
        return output;
    }

    public static String brightness(String input, float factor, String output) throws Exception {
        BufferedImage img = ImageIO.read(new File(input));
        RescaleOp op = new RescaleOp(factor, 0, null);
        BufferedImage out = op.filter(img, null);
        ImageIO.write(out, FileUtils.extension(input), new File(output));
        return output;
    }

    public static String sepia(String input, String output) throws Exception {
        BufferedImage img = ImageIO.read(new File(input));
        for (int y = 0; y < img.getHeight(); y++) {
            for (int x = 0; x < img.getWidth(); x++) {
                int rgb = img.getRGB(x, y);
                int r = (rgb >> 16) & 0xff;
                int g = (rgb >> 8) & 0xff;
                int b = rgb & 0xff;
                int tr = Math.min(255, (int) (0.393 * r + 0.769 * g + 0.189 * b));
                int tg = Math.min(255, (int) (0.349 * r + 0.686 * g + 0.168 * b));
                int tb = Math.min(255, (int) (0.272 * r + 0.534 * g + 0.131 * b));
                img.setRGB(x, y, (tr << 16) | (tg << 8) | tb);
            }
        }
        ImageIO.write(img, FileUtils.extension(input), new File(output));
        return output;
    }
}
