package wiredroots.controller;

import wiredroots.model.*;

public class GameController {
    private StoryData storyData;
    private GameState gameState;

    public GameController(StoryData data,GameState state){
        storyData=data;gameState=state;
    }

    public StoryNode getCurrentScene(){
        return storyData.getScene(gameState.getCurrentSceneId());
    }

    public boolean advanceToNextScene(){
        StoryNode s=getCurrentScene();
        
        if(s==null||!s.getChoices().isEmpty()){
            return false;
        }
        
        String next=s.getNextSceneId();
        
        if(next==null||next.isEmpty()){
            return false;
        }
        
        return moveToScene(next);
    }

    public boolean selectChoice(int index){
        StoryNode s=getCurrentScene();
        
        if(s==null){
            return false;
        }

        if(s.getNextSceneId()!=null&&!s.getNextSceneId().isEmpty()){
            return false;
        }

        if(index<0||index>=s.getChoices().size()){
            return false;
        }

        Choice c=s.getChoices().get(index);

        if(c==null){
            return false;
        }
        if(!moveToScene(c.getNextSceneId())){
            return false;
        }
        
        String d=c.getDecisionId();

        if(d!=null&&!d.isEmpty()){
            gameState.addDecision(d);
        }
        return true;
    }

    private boolean moveToScene(String id){
        if(id==null||id.isEmpty()||!storyData.hasScene(id))
            return false;
        gameState.setCurrentSceneId(id);
        return true;
    }
}