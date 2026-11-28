package wiredroots.model;

import java.util.ArrayList;
import java.util.List;

public class StoryNode {
    private String sceneId, backgroundPath, characterName, dialogue, nextSceneId;
    private List<Choice> choices;

    public StoryNode(String id, String bg, String character, String dialogue) {
        this(id,bg,character,dialogue,null);
    }

    public StoryNode(String id, String bg, String character, String dialogue, String next) {
        this.sceneId=id; this.backgroundPath=bg; this.characterName=character; this.dialogue=dialogue; this.nextSceneId=next; choices=new ArrayList<>();
    }

    public void addChoice(Choice choice) {
        choices.add(choice);
    }

    public String getSceneId(){
        return sceneId;
    }
    public String getBackgroundPath(){
        return backgroundPath;
    }
    public String getCharacterName(){
        return characterName;
    }
    public String getDialogue(){
        return dialogue;
    }
    public String getNextSceneId(){
        return nextSceneId;
    }
    public List<Choice> getChoices(){
        return choices;
    }
}
