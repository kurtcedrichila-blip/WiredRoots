package wiredroots.model;

public class Choice {
    private String choiceText, nextSceneId, decisionId;

    public Choice(String text,String next){
        this(text,next,null);
    }

    public Choice(String text,String next,String decision){
        choiceText=text;nextSceneId=next;decisionId=decision;
    }

    public String getChoiceText(){
        return choiceText;
    }
    public String getNextSceneId(){
        return nextSceneId;
    }
    public String getDecisionId(){
        return decisionId;
    }
}
