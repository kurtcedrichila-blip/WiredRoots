package wiredroots;

import javax.swing.SwingUtilities;
import wiredroots.view.GameWindow;

public class WiredRoots {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            GameWindow gameWindow = new GameWindow();
            gameWindow.setVisible(true);
        });
    }
}
