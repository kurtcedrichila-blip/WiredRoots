package wiredroots.model;

import java.util.ArrayList;

public class GameState {
    private String currentSceneId;
    private String playerName = "Protagonist";
    private ArrayList<String> evidenceCollected = new ArrayList<>(),
            decisionsMade = new ArrayList<>();

    public GameState(String start) {
        currentSceneId = start;
    }

    public String getCurrentSceneId() {
        return currentSceneId;
    }

    public void setCurrentSceneId(String id) {
        currentSceneId = id;
    }

    public String getPlayerName() {
        return playerName;
    }

    public void setPlayerName(String name) {
        if (name == null || name.trim().isEmpty()) {
            playerName = "Protagonist";
        } else {
            playerName = name.trim();
        }
    }

    public void addEvidence(String id) {
        if (!evidenceCollected.contains(id)) {
            evidenceCollected.add(id);
        }
    }

    public boolean hasEvidence(String id) {
        return evidenceCollected.contains(id);
    }

    public void addDecision(String id) {
        if (!decisionsMade.contains(id)) {
            decisionsMade.add(id);
        }
    }

    public boolean hasDecision(String id) {
        return decisionsMade.contains(id);
    }
}
