package wiredroots.model;

import java.util.ArrayList;
import java.util.List;

public class StoryNode {
    private String sceneId;
    private String backgroundPath;
    private String characterName;
    private String expression;
    private String dialogue;
    private String nextSceneId;
    private List<String> onstage;
    private List<Choice> choices;

    public StoryNode(String id, 
                    String bg, 
                    String character, 
                    String dialogue) {
        this(id, bg, character, "neutral", new ArrayList<String>(), dialogue, null);
    }

    public StoryNode(String id, 
                    String bg, 
                    String character, 
                    String dialogue, 
                    String next) {
        this(id, bg, character, "neutral", new ArrayList<String>(), dialogue, next);
    }

    public StoryNode(String id, 
                    String bg, 
                    String character, 
                    String expression,
                    List<String> onstage, 
                    String dialogue, 
                    String next) {
        this.sceneId = id;
        this.backgroundPath = bg;
        this.characterName = character;
        this.expression = expression;
        this.onstage = new ArrayList<>(onstage);
        this.dialogue = dialogue;
        this.nextSceneId = next;
        this.choices = new ArrayList<>();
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
    public String getExpression() {
        return expression;
    }
    public List<String> getOnstage() {
        return new ArrayList<>(onstage);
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