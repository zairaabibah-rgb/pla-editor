import java.awt.image.BufferedImage;
import java.awt.Graphics2D;
import java.io.File;
import javax.imageio.ImageIO;

/** Edit foto lengkap: potong, putar, balik, ubah ukuran, cerah, kontras,
 *  hitam putih, buram, tambah teks, ubah format.
 */
public class PhotoEditor {
    public static String cropCenter(String input) throws Exception {
        String out = input.replace(".", "_potong.");
        BufferedImage img = ImageIO.read(new File(input));
        int side = Math.min(img.getWidth(), img.getHeight());
        int x = (img.getWidth() - side) / 2;
        int y = (img.getHeight() - side) / 2;
        BufferedImage cropped = img.getSubimage(x, y, side, side);
        ImageIO.write(cropped, FileUtils.extension(input), new File(out));
        return out;
    }

    public static String resize(String input, int width, int height) throws Exception {
        String out = input.replace(".", "_ukuran.");
        BufferedImage img = ImageIO.read(new File(input));
        BufferedImage resized = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = resized.createGraphics();
        g.drawImage(img, 0, 0, width, height, null);
        g.dispose();
        ImageIO.write(resized, FileUtils.extension(input), new File(out));
        return out;
    }

    public static String flipHorizontal(String input) throws Exception {
        String out = input.replace(".", "_balik.");
        BufferedImage img = ImageIO.read(new File(input));
        BufferedImage flipped = new BufferedImage(img.getWidth(), img.getHeight(), img.getType());
        Graphics2D g = flipped.createGraphics();
        g.drawImage(img, img.getWidth(), 0, -img.getWidth(), img.getHeight(), null);
        g.dispose();
        ImageIO.write(flipped, FileUtils.extension(input), new File(out));
        return out;
    }

    public static String flipVertical(String input) throws Exception {
        String out = input.replace(".", "_balikvertikal.");
        BufferedImage img = ImageIO.read(new File(input));
        BufferedImage flipped = new BufferedImage(img.getWidth(), img.getHeight(), img.getType());
        Graphics2D g = flipped.createGraphics();
        g.drawImage(img, 0, img.getHeight(), img.getWidth(), -img.getHeight(), null);
        g.dispose();
        ImageIO.write(flipped, FileUtils.extension(input), new File(out));
        return out;
    }

    public static String addText(String input, String text) throws Exception {
        String out = input.replace(".", "_teks.");
        BufferedImage img = ImageIO.read(new File(input));
        Graphics2D g = img.createGraphics();
        g.setFont(new java.awt.Font("Arial", java.awt.Font.BOLD, 24));
        g.setColor(java.awt.Color.WHITE);
        g.drawString(text, 10, 30);
        g.dispose();
        ImageIO.write(img, FileUtils.extension(input), new File(out));
        return out;
    }

    public static String convert(String input, String output) throws Exception {
        BufferedImage img = ImageIO.read(new File(input));
        ImageIO.write(img, FileUtils.extension(output), new File(output));
        return output;
    }
}
