package wiredroots.controller;

import wiredroots.model.Choice;
import wiredroots.model.GameState;
import wiredroots.model.StoryData;
import wiredroots.model.StoryNode;

public class GameController {
    private StoryData storyData;
    private GameState gameState;

    // These fields hold a selected response until the player advances.
    private String pendingChoiceDialogue;
    private String pendingDestinationId;

    public GameController(StoryData data, GameState state) {
        storyData = data;
        gameState = state;
        pendingChoiceDialogue = null;
        pendingDestinationId = null;
    }

    public StoryNode getCurrentScene() {
        return storyData.getScene(gameState.getCurrentSceneId());
    }

    public String getPlayerName() {
        return gameState.getPlayerName();
    }

    public void setPlayerName(String name) {
        gameState.setPlayerName(name);
    }

    public String getPlayerGender() {
        return gameState.getPlayerGender();
    }

    public boolean hasPendingChoiceResponse() {
        return pendingDestinationId != null;
    }

    public String getPendingChoiceDialogue() {
        return pendingChoiceDialogue;
    }

    public void cancelChoiceSelection() {
        pendingChoiceDialogue = null;
        pendingDestinationId = null;
        gameState.setPlayerGender("male");
    }

    public boolean advanceToNextScene() {
        // A selected response must be displayed before changing scenes.
        if (hasPendingChoiceResponse()) {
            if (!moveToScene(pendingDestinationId)) {
                return false;
            }

            pendingChoiceDialogue = null;
            pendingDestinationId = null;
            return true;
        }

        StoryNode scene = getCurrentScene();

        if (scene == null || !scene.getChoices().isEmpty()) {
            return false;
        }

        String next = scene.getNextSceneId();

        if (next == null || next.isEmpty()) {
            return false;
        }

        return moveToScene(next);
    }

    public boolean selectChoice(int index) {
        StoryNode scene = getCurrentScene();

        if (scene == null || hasPendingChoiceResponse()) {
            return false;
        }

        if (scene.getNextSceneId() != null
                && !scene.getNextSceneId().isEmpty()) {
            return false;
        }

        if (index < 0 || index >= scene.getChoices().size()) {
            return false;
        }

        Choice choice = scene.getChoices().get(index);

        if (choice == null
                || choice.getNextSceneId() == null
                || choice.getNextSceneId().isEmpty()
                || !storyData.hasScene(choice.getNextSceneId())
                || choice.getDialogue() == null
                || choice.getDialogue().trim().isEmpty()) {
            return false;
        }

        // Remember which protagonist sprite set should be displayed.
        if ("S01_SELECT".equals(scene.getSceneId())) {
            if ("S01_FEMALE".equals(choice.getNextSceneId())) {
                gameState.setPlayerGender("female");
            } else if ("S01_MALE".equals(choice.getNextSceneId())) {
                gameState.setPlayerGender("male");
            }
        }

        pendingChoiceDialogue = choice.getDialogue();
        pendingDestinationId = choice.getNextSceneId();

        String decision = choice.getDecisionId();
        if (decision != null && !decision.isEmpty()) {
            gameState.addDecision(decision);
        }

        // The current scene ID intentionally remains unchanged here.
        return true;
    }

    private boolean moveToScene(String id) {
        if (id == null || id.isEmpty() || !storyData.hasScene(id)) {
            return false;
        }

        gameState.setCurrentSceneId(id);
        return true;
    }
}
