package wiredroots.model;

public class Choice {
    private String choiceText;
    private String nextSceneId;
    private String decisionId;

    // Constructor for choices without a recorded decision
    public Choice(String choiceText, String nextSceneId) {
        this(choiceText, nextSceneId, null);
    }

    // Constructor for choices with a recorded decision
    public Choice(String choiceText, String nextSceneId, String decisionId) {
        this.choiceText = choiceText;
        this.nextSceneId = nextSceneId;
        this.decisionId = decisionId;
    }

    public String getChoiceText() {
        return choiceText;
    }
    public String getNextSceneId() {
        return nextSceneId;
    }
    public String getDecisionId() {
        return decisionId;
    }
}