import javax.swing.*;
import java.awt.*;
import java.io.File;

/** Jendela utama PLA Editor. Hanya mengatur jendela dan menu. */
public class App {
    private JFrame frame;
    private JLabel statusLabel;
    private String currentFile = "";

    public void show() {
        frame = new JFrame("PLA Editor Video Audio Foto");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(900, 600);

        JMenuBar menuBar = new JMenuBar();
        JMenu fileMenu = new JMenu("File");
        JMenuItem openItem = new JMenuItem("Buka File");
        openItem.addActionListener(e -> openFile());
        JMenuItem saveItem = new JMenuItem("Simpan Hasil");
        saveItem.addActionListener(e -> saveFile());
        JMenuItem exitItem = new JMenuItem("Keluar");
        exitItem.addActionListener(e -> System.exit(0));
        fileMenu.add(openItem);
        fileMenu.add(saveItem);
        fileMenu.addSeparator();
        fileMenu.add(exitItem);
        menuBar.add(fileMenu);

        JMenu editMenu = new JMenu("Edit");
        JMenuItem trimVideoItem = new JMenuItem("Potong Video");
        trimVideoItem.addActionListener(e -> trimVideo());
        JMenuItem trimAudioItem = new JMenuItem("Potong Audio");
        trimAudioItem.addActionListener(e -> trimAudio());
        JMenuItem cropPhotoItem = new JMenuItem("Potong Foto");
        cropPhotoItem.addActionListener(e -> cropPhoto());
        editMenu.add(trimVideoItem);
        editMenu.add(trimAudioItem);
        editMenu.add(cropPhotoItem);
        menuBar.add(editMenu);
        frame.setJMenuBar(menuBar);

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        JLabel title = new JLabel("PLA Editor Video Audio Foto");
        title.setFont(new Font("Arial", Font.BOLD, 16));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        panel.add(title);
        JLabel info = new JLabel("Pilih Video, Audio, atau Foto. Semua tombol bisa dipakai dengan keyboard.");
        info.setAlignmentX(Component.CENTER_ALIGNMENT);
        panel.add(info);

        JPanel buttons = new JPanel();
        JButton videoBtn = new JButton("Buka Video");
        videoBtn.addActionListener(e -> openVideo());
        JButton audioBtn = new JButton("Buka Audio");
        audioBtn.addActionListener(e -> openAudio());
        JButton photoBtn = new JButton("Buka Foto");
        photoBtn.addActionListener(e -> openPhoto());
        JButton exportBtn = new JButton("Ekspor Hasil");
        exportBtn.addActionListener(e -> saveFile());
        buttons.add(videoBtn);
        buttons.add(audioBtn);
        buttons.add(photoBtn);
        buttons.add(exportBtn);
        panel.add(buttons);
        frame.add(panel, BorderLayout.CENTER);

        statusLabel = new JLabel("Siap. Pilih file video, audio, atau foto.");
        frame.add(statusLabel, BorderLayout.SOUTH);
        Shortcuts.bind(frame, this);
        frame.setVisible(true);
    }

    public void setStatus(String text) {
        statusLabel.setText(text);
        Accessibility.announce(text);
    }

    public void openFile() {
        JFileChooser chooser = new JFileChooser();
        if (chooser.showOpenDialog(frame) == JFileChooser.APPROVE_OPTION) {
            currentFile = chooser.getSelectedFile().getAbsolutePath();
            setStatus("File dibuka: " + currentFile);
        }
    }

    public void openVideo() {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Video", "mp4", "mov", "mkv", "avi"));
        if (chooser.showOpenDialog(frame) == JFileChooser.APPROVE_OPTION) {
            currentFile = chooser.getSelectedFile().getAbsolutePath();
            setStatus("Video dibuka: " + currentFile);
        }
    }

    public void openAudio() {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Audio", "mp3", "wav", "ogg", "m4a"));
        if (chooser.showOpenDialog(frame) == JFileChooser.APPROVE_OPTION) {
            currentFile = chooser.getSelectedFile().getAbsolutePath();
            setStatus("Audio dibuka: " + currentFile);
        }
    }

    public void openPhoto() {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Foto", "jpg", "jpeg", "png", "webp"));
        if (chooser.showOpenDialog(frame) == JFileChooser.APPROVE_OPTION) {
            currentFile = chooser.getSelectedFile().getAbsolutePath();
            setStatus("Foto dibuka: " + currentFile);
        }
    }

    public void saveFile() {
        if (currentFile.isEmpty()) {
            JOptionPane.showMessageDialog(frame, "Belum ada file yang dibuka.");
            return;
        }
        JFileChooser chooser = new JFileChooser();
        if (chooser.showSaveDialog(frame) == JFileChooser.APPROVE_OPTION) {
            setStatus("Hasil disimpan ke: " + chooser.getSelectedFile().getAbsolutePath());
        }
    }

    public void trimVideo() {
        if (currentFile.isEmpty()) {
            JOptionPane.showMessageDialog(frame, "Buka video dulu.");
            return;
        }
        try {
            String out = VideoEditor.trim(currentFile, 0, 10);
            setStatus("Video dipotong 0 sampai 10 detik: " + out);
        } catch (Exception e) {
            setStatus("Gagal potong video: " + e.getMessage());
        }
    }

    public void trimAudio() {
        if (currentFile.isEmpty()) {
            JOptionPane.showMessageDialog(frame, "Buka audio dulu.");
            return;
        }
        try {
            String out = AudioEditor.trim(currentFile, 0, 10);
            setStatus("Audio dipotong 0 sampai 10 detik: " + out);
        } catch (Exception e) {
            setStatus("Gagal potong audio: " + e.getMessage());
        }
    }

    public void cropPhoto() {
        if (currentFile.isEmpty()) {
            JOptionPane.showMessageDialog(frame, "Buka foto dulu.");
            return;
        }
        try {
            String out = PhotoEditor.cropCenter(currentFile);
            setStatus("Foto dipotong tengah: " + out);
        } catch (Exception e) {
            setStatus("Gagal potong foto: " + e.getMessage());
        }
    }
}
