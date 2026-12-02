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
        ChoiceBuilder currentChoice = null;
        StringBuilder activeDialogue = null;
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
                    currentChoice = null;
                    readingDialogue = false;
                    activeDialogue = null;
                    dialogueLineCount = 0;
                    continue;
                }

                if (readingDialogue) {
                    if (trimmed.equals(">>DIALOGUE")) {
                        readingDialogue = false;
                        activeDialogue = null;
                        continue;
                    }

                    if (dialogueLineCount > 0) {
                        activeDialogue.append('\n');
                    }

                    activeDialogue.append(line);
                    dialogueLineCount++;
                    continue;
                }

                if (trimmed.equals("[/NODE]")) {
                    if (currentChoice != null) {
                        throw formatError(lineNumber,
                                "Choice block was not closed with [/CHOICE].");
                    }

                    addNode(storyData, currentNode, lineNumber);
                    loadedNodeCount++;
                    currentNode = null;
                    continue;
                }

                if (trimmed.isEmpty() || trimmed.startsWith("#")) {
                    continue;
                }

                if (trimmed.equals("[CHOICE]")) {
                    if (currentChoice != null) {
                        throw formatError(lineNumber,
                                "Choice blocks cannot be nested.");
                    }
                    currentChoice = new ChoiceBuilder();
                    continue;
                }

                if (trimmed.equals("[/CHOICE]")) {
                    if (currentChoice == null) {
                        throw formatError(lineNumber,
                                "[/CHOICE] found without [CHOICE].");
                    }
                    addChoice(currentNode, currentChoice, lineNumber);
                    currentChoice = null;
                    continue;
                }

                if (trimmed.equals("dialogue<<")) {
                    if (currentChoice != null) {
                        if (currentChoice.dialogueStarted) {
                            throw formatError(lineNumber,
                                    "A choice can only have one dialogue block.");
                        }
                        currentChoice.dialogueStarted = true;
                        activeDialogue = currentChoice.dialogue;
                    } else {
                        if (currentNode.dialogueStarted) {
                            throw formatError(lineNumber,
                                    "A scene can only have one dialogue block.");
                        }
                        currentNode.dialogueStarted = true;
                        activeDialogue = currentNode.dialogue;
                    }

                    readingDialogue = true;
                    dialogueLineCount = 0;
                    continue;
                }

                int equalsIndex = trimmed.indexOf('=');
                if (equalsIndex < 0) {
                    throw formatError(lineNumber,
                            "Expected a property in key=value format.");
                }

                String key = trimmed.substring(0, equalsIndex).trim();
                String value = trimmed.substring(equalsIndex + 1).trim();

                if (currentChoice != null) {
                    if (key.equals("label")) {
                        if (currentChoice.labelSeen) {
                            throw formatError(lineNumber,
                                    "Duplicate choice label property.");
                        }
                        currentChoice.labelSeen = true;
                        currentChoice.label = value;
                    } else if (key.equals("destination")) {
                        if (currentChoice.destinationSeen) {
                            throw formatError(lineNumber,
                                    "Duplicate choice destination property.");
                        }
                        currentChoice.destinationSeen = true;
                        currentChoice.destination = value;
                    } else if (key.equals("decision")) {
                        if (currentChoice.decisionSeen) {
                            throw formatError(lineNumber,
                                    "Duplicate choice decision property.");
                        }
                        currentChoice.decisionSeen = true;
                        currentChoice.decision = value;
                    } else {
                        throw formatError(lineNumber,
                                "Unknown choice property: " + key);
                    }
                    continue;
                }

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

                } else if (key.equals("expression")) {
                    if (currentNode.expressionSeen) {
                        throw formatError(lineNumber,
                                "Duplicate expression property.");
                    }
                    currentNode.expressionSeen = true;
                    currentNode.expression = value;

                } else if (key.equals("onstage")) {
                    if (currentNode.onstageSeen) {
                        throw formatError(lineNumber,
                                "Duplicate onstage property.");
                    }
                    currentNode.onstageSeen = true;
                    currentNode.onstage = parseOnstage(value, lineNumber);

                } else if (key.equals("next")) {
                    if (currentNode.nextSeen) {
                        throw formatError(lineNumber, "Duplicate next property.");
                    }
                    currentNode.nextSeen = true;
                    currentNode.nextSceneId = value.isEmpty() ? null : value;

                } else if (key.equals("choice")) {
                    addLegacyChoice(currentNode, value, lineNumber);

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

        if (currentChoice != null) {
            throw formatError(lineNumber,
                    "Choice block was not closed with [/CHOICE].");
        }

        if (currentNode != null) {
            throw formatError(lineNumber,
                    "Scene block was not closed with [/NODE].");
        }

        if (loadedNodeCount == 0) {
            throw new IllegalArgumentException(
                    "Story file does not contain any [NODE] blocks.");
        }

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

        String expression = builder.expressionSeen
                ? builder.expression : "neutral";
        if (!isValidExpression(expression)) {
            throw formatError(lineNumber,
                    "Unsupported expression '" + expression + "' in scene "
                    + builder.sceneId + ".");
        }

        ArrayList<String> onstage = builder.onstageSeen
                ? builder.onstage : new ArrayList<String>();
        StoryNode node = new StoryNode(
                builder.sceneId,
                builder.backgroundPath,
                builder.characterName,
                expression,
                onstage,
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
            NodeBuilder node, ChoiceBuilder choice, int lineNumber) {

        if (!choice.labelSeen || choice.label.isEmpty()) {
            throw formatError(lineNumber,
                    "Every choice must have a non-empty label property.");
        }

        if (!choice.destinationSeen || choice.destination.isEmpty()) {
            throw formatError(lineNumber,
                    "Choice " + choice.label
                    + " must have a non-empty destination property.");
        }

        if (!choice.dialogueStarted || choice.dialogue.toString().trim().isEmpty()) {
            throw formatError(lineNumber,
                    "Choice " + choice.label
                    + " must contain a non-empty dialogue<< block.");
        }

        String decision = choice.decision;
        if (decision != null && decision.trim().isEmpty()) {
            decision = null;
        }

        node.choices.add(new Choice(
                choice.label, choice.destination, decision,
                choice.dialogue.toString()
        ));
    }

    // Keeps older story files readable while the new format is adopted.
    private static void addLegacyChoice(
            NodeBuilder builder, String value, int lineNumber) {

        String[] parts = value.split("\\|", -1);

        if (parts.length < 2 || parts.length > 3) {
            throw formatError(lineNumber,
                    "Legacy choice format must be text|destination|optionalDecisionId.");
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

        builder.choices.add(new Choice(
                choiceText, destinationId, decisionId, choiceText
        ));
    }

    private static ArrayList<String> parseOnstage(
            String value, int lineNumber) {
        ArrayList<String> characters = new ArrayList<>();
        if (value.trim().isEmpty()) {
            throw formatError(lineNumber,
                    "The onstage property cannot be empty.");
        }

        String[] names = value.split("\\|", -1);
        for (String name : names) {
            String trimmedName = name.trim();
            if (trimmedName.isEmpty()) {
                throw formatError(lineNumber,
                        "The onstage property contains an empty character name.");
            }
            if (characters.contains(trimmedName)) {
                throw formatError(lineNumber,
                        "Duplicate character in onstage property: " + trimmedName);
            }
            characters.add(trimmedName);
        }
        return characters;
    }

    private static boolean isValidExpression(String expression) {
        return expression.equals("neutral")
                || expression.equals("happy")
                || expression.equals("sad")
                || expression.equals("angry")
                || expression.equals("surprised")
                || expression.equals("thinking")
                || expression.equals("amazed");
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
        private String expression = "neutral";
        private ArrayList<String> onstage = new ArrayList<>();
        private String nextSceneId;
        private StringBuilder dialogue = new StringBuilder();
        private ArrayList<Choice> choices = new ArrayList<>();
        private boolean idSeen;
        private boolean backgroundSeen;
        private boolean characterSeen;
        private boolean expressionSeen;
        private boolean onstageSeen;
        private boolean nextSeen;
        private boolean dialogueStarted;
    }

    private static class ChoiceBuilder {
        private String label = "";
        private String destination = "";
        private String decision;
        private StringBuilder dialogue = new StringBuilder();
        private boolean labelSeen;
        private boolean destinationSeen;
        private boolean decisionSeen;
        private boolean dialogueStarted;
    }
}
