package wiredroots.model;

public class Choice {
    // Attributes
    private String choiceText;
    private String nextSceneId;

    // Constructor
    public Choice(String choiceText, String nextSceneId) {
        this.choiceText = choiceText;
        this.nextSceneId = nextSceneId;
    }

    // Getters
    public String getChoiceText() {
        return choiceText;
    }
    public String getNextSceneId() {
        return nextSceneId;
    }
}