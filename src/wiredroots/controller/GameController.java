
package wiredroots.controller;

import wiredroots.model.Choice;
import wiredroots.model.GameState;
import wiredroots.model.StoryData;
import wiredroots.model.StoryNode;

public class GameController {
    // Attributes
    private StoryData storyData;
    private GameState gameState;

    // Constructor
    public GameController(StoryData storyData, GameState gameState) {
        this.storyData = storyData;
        this.gameState = gameState;
    }

    // Retrieve the current scene
    public StoryNode getCurrentScene() {
        return storyData.getScene(
            gameState.getCurrentSceneId()
        );
    }

    // Process the player's selected choice
    public boolean selectChoice(int choiceIndex) {
        // Get the current scene
        StoryNode currentScene = getCurrentScene();

        // Check if the current scene exists
        if (currentScene == null) {
            return false;
        }

        // Check if the selected choice is valid
        if (choiceIndex < 0 || choiceIndex >= currentScene.getChoices().size()) {
            return false;
        }

        // Retrieve the selected choice
        Choice selectedChoice = currentScene.getChoices().get(choiceIndex);

        // Retrieve the destination scene
        StoryNode nextScene = storyData.getScene(selectedChoice.getNextSceneId());

        // Check if the destination scene exists
        if (nextScene == null) {
            return false;
        }

        // Update the player's current scene
        gameState.setCurrentSceneId(nextScene.getSceneId());
        return true;
    }
}