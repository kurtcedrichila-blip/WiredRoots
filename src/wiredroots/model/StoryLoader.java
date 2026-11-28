package wiredroots.model;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;

public class StoryLoader {
    public static StoryData load(String filePath) throws IOException {
        StoryData storyData = new StoryData();
        NodeBuilder currentNode = null;
        boolean readingDialogue = false;
        int dialogueLineCount = 0;
        int lineNumber = 0;
        int loadedNodeCount = 0;

        try (BufferedReader reader = Files.newBufferedReader(
                Paths.get(filePath), StandardCharsets.UTF_8)) {

            String line;

            while ((line = reader.readLine()) != null) {
                lineNumber++;
                String trimmed = line.trim();

                if (currentNode == null) {
                    if (trimmed.isEmpty() || trimmed.startsWith("#")) {
                        continue;
                    }

                    if (!trimmed.equals("[NODE]")) {
                        throw formatError(lineNumber,
                                "Expected [NODE] to begin a scene.");
                    }

                    currentNode = new NodeBuilder();
                    readingDialogue = false;
                    dialogueLineCount = 0;
                    continue;
                }

                if (readingDialogue) {
                    if (trimmed.equals(">>DIALOGUE")) {
                        readingDialogue = false;
                        continue;
                    }

                    if (dialogueLineCount > 0) {
                        currentNode.dialogue.append('\n');
                    }

                    currentNode.dialogue.append(line);
                    dialogueLineCount++;
                    continue;
                }

                if (trimmed.equals("[/NODE]")) {
                    addNode(storyData, currentNode, lineNumber);
                    loadedNodeCount++;
                    currentNode = null;
                    continue;
                }

                if (trimmed.isEmpty() || trimmed.startsWith("#")) {
                    continue;
                }

                if (trimmed.equals("dialogue<<")) {
                    if (currentNode.dialogueStarted) {
                        throw formatError(lineNumber,
                                "A scene can only have one dialogue block.");
                    }
                    currentNode.dialogueStarted = true;
                    readingDialogue = true;
                    continue;
                }

                int equalsIndex = trimmed.indexOf('=');
                if (equalsIndex < 0) {
                    throw formatError(lineNumber,
                            "Expected a property in key=value format.");
                }

                String key = trimmed.substring(0, equalsIndex).trim();
                String value = trimmed.substring(equalsIndex + 1).trim();

                if (key.equals("id")) {
                    if (currentNode.idSeen) {
                        throw formatError(lineNumber, "Duplicate id property.");
                    }
                    currentNode.idSeen = true;
                    currentNode.sceneId = value;

                } else if (key.equals("background")) {
                    if (currentNode.backgroundSeen) {
                        throw formatError(lineNumber,
                                "Duplicate background property.");
                    }
                    currentNode.backgroundSeen = true;
                    currentNode.backgroundPath = value;

                } else if (key.equals("character")) {
                    if (currentNode.characterSeen) {
                        throw formatError(lineNumber,
                                "Duplicate character property.");
                    }
                    currentNode.characterSeen = true;
                    currentNode.characterName = value;

                } else if (key.equals("next")) {
                    if (currentNode.nextSeen) {
                        throw formatError(lineNumber, "Duplicate next property.");
                    }
                    currentNode.nextSeen = true;
                    currentNode.nextSceneId = value.isEmpty() ? null : value;

                } else if (key.equals("choice")) {
                    addChoice(currentNode, value, lineNumber);

                } else {
                    throw formatError(lineNumber,
                            "Unknown property: " + key);
                }
            }
        }

        if (readingDialogue) {
            throw formatError(lineNumber,
                    "Dialogue block was not closed with >>DIALOGUE.");
        }

        if (currentNode != null) {
            throw formatError(lineNumber,
                    "Scene block was not closed with [/NODE].");
        }

        if (loadedNodeCount == 0) {
            throw new IllegalArgumentException(
                    "Story file does not contain any [NODE] blocks.");
        }

        // Check every automatic and choice destination after all nodes exist.
        storyData.validateDestinations();

        return storyData;
    }

    private static void addNode(
            StoryData storyData, NodeBuilder builder, int lineNumber) {

        if (!builder.idSeen || builder.sceneId.isEmpty()) {
            throw formatError(lineNumber,
                    "Every scene must have a non-empty id property.");
        }

        if (!builder.characterSeen || builder.characterName.isEmpty()) {
            throw formatError(lineNumber,
                    "Scene " + builder.sceneId
                    + " must have a non-empty character property.");
        }

        if (!builder.dialogueStarted) {
            throw formatError(lineNumber,
                    "Scene " + builder.sceneId
                    + " must contain a dialogue<< block.");
        }

        if (!builder.choices.isEmpty() && builder.nextSceneId != null) {
            throw formatError(lineNumber,
                    "Scene " + builder.sceneId
                    + " cannot have both choices and an automatic next scene.");
        }

        StoryNode node = new StoryNode(
                builder.sceneId,
                builder.backgroundPath,
                builder.characterName,
                builder.dialogue.toString(),
                builder.nextSceneId
        );

        for (Choice choice : builder.choices) {
            node.addChoice(choice);
        }

        try {
            storyData.addScene(node);
        } catch (IllegalArgumentException e) {
            throw formatError(lineNumber, e.getMessage());
        }
    }

    private static void addChoice(
            NodeBuilder builder, String value, int lineNumber) {

        String[] parts = value.split("\\|", -1);

        if (parts.length < 2 || parts.length > 3) {
            throw formatError(lineNumber,
                    "Choice format must be text|destination|optionalDecisionId.");
        }

        String choiceText = parts[0].trim();
        String destinationId = parts[1].trim();
        String decisionId = parts.length == 3 ? parts[2].trim() : null;

        if (choiceText.isEmpty() || destinationId.isEmpty()) {
            throw formatError(lineNumber,
                    "Choice text and destination ID cannot be empty.");
        }

        if (decisionId != null && decisionId.isEmpty()) {
            decisionId = null;
        }

        builder.choices.add(
                new Choice(choiceText, destinationId, decisionId)
        );
    }

    private static IllegalArgumentException formatError(
            int lineNumber, String message) {
        return new IllegalArgumentException(
                "Story file line " + lineNumber + ": " + message
        );
    }

    private static class NodeBuilder {
        private String sceneId = "";
        private String backgroundPath = "";
        private String characterName = "";
        private String nextSceneId;
        private StringBuilder dialogue = new StringBuilder();
        private ArrayList<Choice> choices = new ArrayList<>();
        private boolean idSeen;
        private boolean backgroundSeen;
        private boolean characterSeen;
        private boolean nextSeen;
        private boolean dialogueStarted;
    }
}
