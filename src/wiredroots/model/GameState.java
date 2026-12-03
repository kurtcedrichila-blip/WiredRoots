package wiredroots.model;

import java.util.ArrayList;

public class GameState {
    private String currentSceneId;
    private String playerName = "Protagonist";
    private String playerGender = "male";
    private ArrayList<String> evidenceCollected = new ArrayList<>();
    private ArrayList<String> decisionsMade = new ArrayList<>();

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

    public String getPlayerGender() {
        return playerGender;
    }

    public void setPlayerGender(String gender) {
        if ("female".equalsIgnoreCase(gender)) {
            playerGender = "female";
        } else {
            playerGender = "male";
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

    // Return copies so other classes cannot modify the internal lists.
    public ArrayList<String> getEvidenceCollected() {
        return new ArrayList<>(evidenceCollected);
    }

    public ArrayList<String> getDecisionsMade() {
        return new ArrayList<>(decisionsMade);
    }
}
