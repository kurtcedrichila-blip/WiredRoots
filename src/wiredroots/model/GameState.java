package wiredroots.model;

import java.util.ArrayList;

public class GameState {
    // Current scene
    private String currentSceneId;

    // Player progress
    private ArrayList<String> evidenceCollected;
    private ArrayList<String> decisionsMade;

    // Constructor
    public GameState(String startingSceneId) {
        currentSceneId = startingSceneId;
        evidenceCollected = new ArrayList<>();
        decisionsMade = new ArrayList<>();
    }

    // Getters and setter for current scene
    public String getCurrentSceneId() {
        return currentSceneId;
    }
    public void setCurrentSceneId(String currentSceneId) {
        this.currentSceneId = currentSceneId;
    }

    // Evidence methods
    public void addEvidence(String evidenceId) {
        if (!evidenceCollected.contains(evidenceId)) {
            evidenceCollected.add(evidenceId);
        }
    }
    public boolean hasEvidence(String evidenceId) {
        return evidenceCollected.contains(evidenceId);
    }

    // Decision methods
    public void addDecision(String decisionId) {
        if (!decisionsMade.contains(decisionId)) {
            decisionsMade.add(decisionId);
        }
    }
    public boolean hasDecision(String decisionId) {
        return decisionsMade.contains(decisionId);
    }
}