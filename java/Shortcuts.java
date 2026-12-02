import javax.swing.*;
import java.awt.event.KeyEvent;

/** Pintasan keyboard: Ctrl+O buka, Ctrl+S simpan, Ctrl+Q keluar. */
public class Shortcuts {
    public static void bind(JFrame frame, App app) {
        frame.getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke(KeyEvent.VK_O, KeyEvent.CTRL_DOWN_MASK), "open");
        frame.getRootPane().getActionMap().put("open", new AbstractAction() {
            public void actionPerformed(java.awt.event.ActionEvent e) { app.openFile(); }
        });
        frame.getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke(KeyEvent.VK_S, KeyEvent.CTRL_DOWN_MASK), "save");
        frame.getRootPane().getActionMap().put("save", new AbstractAction() {
            public void actionPerformed(java.awt.event.ActionEvent e) { app.saveFile(); }
        });
        frame.getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke(KeyEvent.VK_Q, KeyEvent.CTRL_DOWN_MASK), "quit");
        frame.getRootPane().getActionMap().put("quit", new AbstractAction() {
            public void actionPerformed(java.awt.event.ActionEvent e) { System.exit(0); }
        });
    }
}
