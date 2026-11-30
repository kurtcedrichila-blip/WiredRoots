package wiredroots.model;

public class Choice {
    private String choiceText;
    private String nextSceneId;
    private String decisionId;
    private String dialogue;

    public Choice(String text, String next) {
        this(text, next, null, text);
    }

    public Choice(String text, String next, String decision) {
        this(text, next, decision, text);
    }

    public Choice(String text, String next, String decision, String response) {
        choiceText = text;
        nextSceneId = next;
        decisionId = decision;
        dialogue = response;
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

    public String getDialogue() {
        return dialogue;
    }
}
