
package wiredroots.model;

import java.util.HashMap;

public class StoryData {

    private HashMap<String, StoryNode> scenes;

    public StoryData() {
        scenes = new HashMap<>();
    }

    // Add a scene
    public void addScene(StoryNode scene) {

        if (scene == null) {
            throw new IllegalArgumentException("Scene cannot be null.");
        }

        String sceneId = scene.getSceneId();

        if (sceneId == null || sceneId.isEmpty()) {
            throw new IllegalArgumentException("Scene ID cannot be empty.");
        }

        if (scenes.containsKey(sceneId)) {
            throw new IllegalArgumentException("Duplicate scene ID: " + sceneId);
        }

        scenes.put(sceneId, scene);
    }

    // Retrieve a scene using its ID
    public StoryNode getScene(String sceneId) {
        return scenes.get(sceneId);
    }

    // Check if a scene exists
    public boolean hasScene(String sceneId) {
        return scenes.containsKey(sceneId);
    }

    // Validate all scene destinations
    public void validateDestinations() {

        for (StoryNode scene : scenes.values()) {

            String nextSceneId = scene.getNextSceneId();

            // Validate automatic next scene, if one exists
            if (nextSceneId != null) {
                checkDestination(nextSceneId, scene.getSceneId());
            }

            // Validate all player choice destinations
            for (Choice choice : scene.getChoices()) {
                checkDestination(choice.getNextSceneId(), scene.getSceneId());
            }
        }
    }

    // Check whether a destination exists
    private void checkDestination(String destinationId, String sourceSceneId) {

        if (destinationId == null || destinationId.isEmpty()
                || !scenes.containsKey(destinationId)) {

            throw new IllegalArgumentException(
                "Invalid destination '" + destinationId
                + "' referenced by scene '" + sourceSceneId + "'."
            );
        }
    }
}