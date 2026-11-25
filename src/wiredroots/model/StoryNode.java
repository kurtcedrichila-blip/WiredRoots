package wiredroots.model;

import java.util.ArrayList;
import java.util.List;

public class StoryNode {
    // Attributes
    private String sceneId;
    private String backgroundPath;
    private String characterName;
    private String dialogue;
    private List<Choice> choices;

    // Constructor
    public StoryNode(
            String sceneId,
            String backgroundPath,
            String characterName,
            String dialogue) {
        this.sceneId = sceneId;
        this.backgroundPath = backgroundPath;
        this.characterName = characterName;
        this.dialogue = dialogue;
        choices = new ArrayList<>();
    }

    // Add a choice to the scene
    public void addChoice(Choice choice) {
        choices.add(choice);
    }

    // Getters
    public String getSceneId() {
        return sceneId;
    }
    public String getBackgroundPath() {
        return backgroundPath;
    }
    public String getCharacterName() {
        return characterName;
    }
    public String getDialogue() {
        return dialogue;
    }
    public List<Choice> getChoices() {
        return choices;
    }
}