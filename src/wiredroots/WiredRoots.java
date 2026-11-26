package wiredroots;

import javax.swing.SwingUtilities;
import javax.swing.JOptionPane;
import wiredroots.controller.GameController;
import wiredroots.model.Choice;
import wiredroots.model.GameState;
import wiredroots.model.StoryData;
import wiredroots.model.StoryNode;
import wiredroots.view.GameWindow;

public class WiredRoots {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            // Create and validate story data
            StoryData storyData = createDemoStory();

            try {
                storyData.validateDestinations();

            } catch (IllegalArgumentException e) {

                JOptionPane.showMessageDialog(
                        null,
                        "Story validation failed:\n" + e.getMessage(),
                        "Story Error",
                        JOptionPane.ERROR_MESSAGE);

                return;
            }
            // Initialize player state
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

    // Creates temporary scenes for GUI testing
    private static StoryData createDemoStory() {
        StoryData storyData = new StoryData();
        StoryNode scene1 = new StoryNode(
            "S01",
            "",
            "Narrator",
            "In a quiet forest town, life has always moved "
            + "at its own peaceful pace.",
            "S02"
        );

        StoryNode scene2 = new StoryNode(
            "S02",
            "",
            "Maya",
            "Have you heard? A company wants to build a "
            + "massive data center near our forest.",
            "S03"
        );

        StoryNode scene3 = new StoryNode(
            "S03",
            "",
            "Maya",
            "I don't know what to do. Will you help me "
            + "investigate the project?"
        );

        scene3.addChoice(
            new Choice(
                "Help Maya investigate the project.",
                "S04",
                "SUPPORTED_MAYA"
            )
        );

        scene3.addChoice(
            new Choice(
                "Accept the developer's offer instead.",
                "S05",
                "ACCEPTED_OFFER"
            )
        );

        StoryNode scene4 = new StoryNode(
            "S04",
            "",
            "Maya",
            "Thank you. We need to gather evidence "
            + "before the construction begins."
        );

        StoryNode scene5 = new StoryNode(
            "S05",
            "",
            "Narrator",
            "Your decision has changed the course "
            + "of the investigation."
        );

        // Register scenes
        storyData.addScene(scene1);
        storyData.addScene(scene2);
        storyData.addScene(scene3);
        storyData.addScene(scene4);
        storyData.addScene(scene5);

        return storyData;
    }
}