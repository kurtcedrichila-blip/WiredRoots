package wiredroots.model;

import java.util.HashMap;

public class StoryData {
    private HashMap<String, StoryNode> scenes = new HashMap<>();

    public void addScene(StoryNode scene) {
        if (scene == null){
            throw new IllegalArgumentException("Scene cannot be null.");
        }
        String id = scene.getSceneId();
        if (id == null || id.isEmpty()){
            throw new IllegalArgumentException("Scene ID cannot be empty.");
        }
        if (scenes.containsKey(id)){
            throw new IllegalArgumentException("Duplicate scene ID: " + id);

        }
        scenes.put(id, scene);
    }
    public StoryNode getScene(String id) {
        return scenes.get(id);
    }
    public boolean hasScene(String id) {
        return scenes.containsKey(id);
    }
    public void validateDestinations() {
        for (StoryNode scene : scenes.values()) {
            if (scene.getNextSceneId() != null){
                checkDestination(scene.getNextSceneId(), scene.getSceneId());
            }
            for (Choice choice : scene.getChoices()){
                checkDestination(choice.getNextSceneId(), scene.getSceneId());
            }
        }
    }
    private void checkDestination(String destinationId, String sourceSceneId) {
        if (destinationId == null || destinationId.isEmpty() || !scenes.containsKey(destinationId)){
            throw new IllegalArgumentException(
                "Invalid destination '" + 
                destinationId + 
                "' referenced by scene '" + 
                sourceSceneId + 
                "'.");
        }
    }
}