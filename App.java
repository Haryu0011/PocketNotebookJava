package gradle_noteapp;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

import gradle_noteapp.ui.MainFrame;

public class App {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
                // Use Swing's default look and feel if the system one is unavailable.
            }
            new MainFrame().setVisible(true);
        });
    }
}
