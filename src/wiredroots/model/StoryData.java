package wiredroots.model;

import java.util.ArrayList;

public class StoryData {
    // Stores all story scenes
    private ArrayList<StoryNode> scenes;

    // Constructor
    public StoryData() {
        scenes = new ArrayList<>();
    }

    // Add a scene
    public void addScene(StoryNode scene) {
        scenes.add(scene);
    }

    // Retrieve a scene using its ID
    public StoryNode getScene(String sceneId) {
        for (StoryNode scene : scenes) {
            if (scene.getSceneId().equals(sceneId)) {
                return scene;
            }
        }
        return null;
    }

    // Check if a scene exists
    public boolean hasScene(String sceneId) {
        return getScene(sceneId) != null;
    }
}