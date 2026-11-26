package wiredroots.model;

import java.util.ArrayList;
import java.util.List;

public class StoryNode {
    private String sceneId;
    private String backgroundPath;
    private String characterName;
    private String dialogue;
    private String nextSceneId;
    private List<Choice> choices;

    // Constructor for a node with no automatic next scene
    public StoryNode(String sceneId, String backgroundPath, String characterName, String dialogue) {
        this(sceneId, backgroundPath, characterName, dialogue, null);
    }

    // Constructor for a node with an automatic next scene
    public StoryNode(String sceneId, String backgroundPath, String characterName, String dialogue, String nextSceneId) {
        this.sceneId = sceneId;
        this.backgroundPath = backgroundPath;
        this.characterName = characterName;
        this.dialogue = dialogue;
        this.nextSceneId = nextSceneId;
        choices = new ArrayList<>();
    }

    public void addChoice(Choice choice) {
        choices.add(choice);
    }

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
    public String getNextSceneId() {
        return nextSceneId;
    }
    public List<Choice> getChoices() {
        return choices;
    }
}