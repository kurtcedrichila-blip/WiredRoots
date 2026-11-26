package wiredroots.controller;

import wiredroots.model.Choice;
import wiredroots.model.GameState;
import wiredroots.model.StoryData;
import wiredroots.model.StoryNode;

public class GameController {
    private StoryData storyData;
    private GameState gameState;

    public GameController(StoryData storyData, GameState gameState) {
        this.storyData = storyData;
        this.gameState = gameState;
    }

    // Returns the currently displayed dialogue node
    public StoryNode getCurrentScene() {
        return storyData.getScene(gameState.getCurrentSceneId());
    }

    // Handles automatic dialogue progression
    public boolean advanceToNextScene() {
        StoryNode currentScene = getCurrentScene();
        if (currentScene == null) {
            return false;
        }
        // A node with choices must wait for player input
        if (!currentScene.getChoices().isEmpty()) {
            return false;
        }
        String nextSceneId = currentScene.getNextSceneId();
        // No next scene means this sequence has ended
        if (nextSceneId == null || nextSceneId.isEmpty()) {
            return false;
        }
        return moveToScene(nextSceneId);
    }

    // Handles player choice selection
    
    public boolean selectChoice(int choiceIndex) {
        StoryNode currentScene = getCurrentScene();
        if (currentScene == null) {
            return false;
        }
        // Choices and automatic progression cannot coexist
        if (currentScene.getNextSceneId() != null
                && !currentScene.getNextSceneId().isEmpty()) {
            return false;
        }
        if (choiceIndex < 0
                || choiceIndex >= currentScene.getChoices().size()) {
            return false;
        }
        Choice selectedChoice = currentScene.getChoices().get(choiceIndex);
        if (selectedChoice == null) {
            return false;
        }
        // Move to the destination first
        boolean moved = moveToScene(selectedChoice.getNextSceneId());
        if (!moved) {
            return false;
        }
        // Record the decision if one was assigned
        String decisionId = selectedChoice.getDecisionId();
        if (decisionId != null && !decisionId.isEmpty()) {
            gameState.addDecision(decisionId);
        }
        return true;
    }

    // Validates the destination before changing the current scene
    private boolean moveToScene(String sceneId) {
        if (sceneId == null || sceneId.isEmpty()) {
            return false;
        }
        if (!storyData.hasScene(sceneId)) {
            return false;
        }
        gameState.setCurrentSceneId(sceneId);
        return true;
    }
}