package wiredroots.model;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Properties;

public final class SaveManager {
    private static final Path SAVE_PATH =
            Paths.get("saves", "savegame.properties");
    private static final int SAVE_VERSION = 1;
    private static final int MAX_LIST_SIZE = 1000;

    private SaveManager() {
        // Utility class: instances are not needed.
    }

    public static void save(GameState state, String pendingDialogue,
            String pendingDestination, StoryData storyData) throws IOException {

        if (state == null || storyData == null
                || !storyData.hasScene(state.getCurrentSceneId())) {
            throw new IOException("The current game state is invalid.");
        }

        if ((pendingDialogue == null) != (pendingDestination == null)) {
            throw new IOException("Pending choice information is incomplete.");
        }
        if (pendingDestination != null
                && (pendingDialogue.trim().isEmpty()
                || !storyData.hasScene(pendingDestination))) {
            throw new IOException("Pending choice information is invalid.");
        }

        Properties data = new Properties();
        data.setProperty("saveVersion", String.valueOf(SAVE_VERSION));
        data.setProperty("currentSceneId", state.getCurrentSceneId());
        data.setProperty("playerName", state.getPlayerName());
        data.setProperty("playerGender", state.getPlayerGender());

        ArrayList<String> evidence = state.getEvidenceCollected();
        data.setProperty("evidenceCount", String.valueOf(evidence.size()));
        for (int i = 0; i < evidence.size(); i++) {
            data.setProperty("evidence." + i, evidence.get(i));
        }

        ArrayList<String> decisions = state.getDecisionsMade();
        data.setProperty("decisionCount", String.valueOf(decisions.size()));
        for (int i = 0; i < decisions.size(); i++) {
            data.setProperty("decision." + i, decisions.get(i));
        }

        if (pendingDialogue != null) {
            data.setProperty("pendingChoiceDialogue", pendingDialogue);
            data.setProperty("pendingDestinationId", pendingDestination);
        }

        Path parent = SAVE_PATH.getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }

        // Write to a temporary file first so an interrupted save is less
        // likely to destroy the previous working save.
        Path temporary = Files.createTempFile(parent, "wired-roots-", ".tmp");
        try {
            try (BufferedWriter writer = Files.newBufferedWriter(
                    temporary, StandardCharsets.UTF_8)) {
                data.store(writer, "Wired Roots save file");
            }

            try {
                Files.move(temporary, SAVE_PATH,
                        StandardCopyOption.REPLACE_EXISTING,
                        StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException exception) {
                Files.move(temporary, SAVE_PATH,
                        StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(temporary);
        }
    }

    public static LoadedSave load(StoryData storyData) throws IOException {
        if (storyData == null) {
            throw new IOException("Story data is unavailable.");
        }
        if (!Files.isRegularFile(SAVE_PATH)) {
            throw new IOException("No save file was found.");
        }

        Properties data = new Properties();
        try (BufferedReader reader = Files.newBufferedReader(
                SAVE_PATH, StandardCharsets.UTF_8)) {
            data.load(reader);
        } catch (IllegalArgumentException exception) {
            throw new IOException("The save file is corrupted.", exception);
        }

        int version = readInteger(data, "saveVersion");
        if (version != SAVE_VERSION) {
            throw new IOException("This save file uses an unsupported version.");
        }

        String sceneId = readRequired(data, "currentSceneId");
        if (!storyData.hasScene(sceneId)) {
            throw new IOException("The saved scene is not present in this story.");
        }

        String playerName = readRequired(data, "playerName");
        String gender = readRequired(data, "playerGender");
        if (!"male".equals(gender) && !"female".equals(gender)) {
            throw new IOException("The saved player selection is invalid.");
        }

        GameState restored = new GameState(sceneId);
        restored.setPlayerName(playerName);
        restored.setPlayerGender(gender);

        int evidenceCount = readCount(data, "evidenceCount");
        for (int i = 0; i < evidenceCount; i++) {
            restored.addEvidence(readRequired(data, "evidence." + i));
        }

        int decisionCount = readCount(data, "decisionCount");
        for (int i = 0; i < decisionCount; i++) {
            restored.addDecision(readRequired(data, "decision." + i));
        }

        String pendingDialogue = data.getProperty("pendingChoiceDialogue");
        String pendingDestination = data.getProperty("pendingDestinationId");
        if ((pendingDialogue == null) != (pendingDestination == null)) {
            throw new IOException("The saved choice response is incomplete.");
        }
        if (pendingDestination != null
                && (pendingDialogue.trim().isEmpty()
                || pendingDestination.trim().isEmpty()
                || !storyData.hasScene(pendingDestination))) {
            throw new IOException("The saved choice response is invalid.");
        }

        return new LoadedSave(restored, pendingDialogue, pendingDestination);
    }

    private static String readRequired(Properties data, String key)
            throws IOException {
        String value = data.getProperty(key);
        if (value == null || value.trim().isEmpty()) {
            throw new IOException("Missing or empty save value: " + key);
        }
        return value;
    }

    private static int readInteger(Properties data, String key)
            throws IOException {
        try {
            return Integer.parseInt(readRequired(data, key));
        } catch (NumberFormatException exception) {
            throw new IOException("Invalid number in save file: " + key, exception);
        }
    }

    private static int readCount(Properties data, String key)
            throws IOException {
        int count = readInteger(data, key);
        if (count < 0 || count > MAX_LIST_SIZE) {
            throw new IOException("Invalid list size in save file: " + key);
        }
        return count;
    }

    public static final class LoadedSave {
        private final GameState gameState;
        private final String pendingDialogue;
        private final String pendingDestination;

        private LoadedSave(GameState state, String dialogue, String destination) {
            gameState = state;
            pendingDialogue = dialogue;
            pendingDestination = destination;
        }

        public GameState getGameState() {
            return gameState;
        }

        public String getPendingDialogue() {
            return pendingDialogue;
        }

        public String getPendingDestination() {
            return pendingDestination;
        }
    }
}
