package wiredroots;

import javax.swing.SwingUtilities;
import javax.swing.JOptionPane;
import java.io.IOException;
import wiredroots.controller.GameController;
import wiredroots.model.GameState;
import wiredroots.model.StoryData;
import wiredroots.view.GameWindow;
import wiredroots.model.StoryLoader;

public class WiredRoots {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            StoryData storyData;
            try {
                storyData = StoryLoader.load("assets/story/Chapter1_Pilot.story");
                if (!storyData.hasScene("S01")) {
                    throw new IllegalArgumentException("Story is missing starting scene S01.");
                }
            } catch (IOException | IllegalArgumentException e) {
                JOptionPane.showMessageDialog(
                        null,
                        "Unable to load story:\n" + e.getMessage(),
                        "Story Loading Error",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            GameState gameState = new GameState("S01");
            // Initialize controller
            GameController controller = new GameController(
                storyData,
                gameState
            );
            // Initialize game window
            GameWindow gameWindow = new GameWindow(controller);
            gameWindow.setVisible(true);
        });
    }
}