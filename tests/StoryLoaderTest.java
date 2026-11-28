package wiredroots.model;

import wiredroots.controller.GameController;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public class StoryLoaderTest {

    public static void main(String[] args) throws Exception {
        StoryData storyData = StoryLoader.load(
                "assets/story/Chapter1_Pilot.story"
        );

        check(storyData.hasScene("S01"), "Starting scene should load.");
        check(storyData.hasScene("S02_CHOICE"),
                "Arrival choice scene should load.");
        check(storyData.hasScene("S02_HOME"),
                "Final pilot scene should load.");

        GameState state = new GameState("S01");
        GameController controller = new GameController(storyData, state);

        check(controller.advanceToNextScene(),
                "S01 should advance to protagonist selection.");
        check("S01_SELECT".equals(state.getCurrentSceneId()),
                "Current scene should be S01_SELECT.");

        check(controller.selectChoice(0),
                "Male protagonist choice should be accepted.");
        check(state.hasDecision("PROTAGONIST_MALE"),
                "Male protagonist decision should be recorded.");
        check("S01_AFTER_SELECTION".equals(state.getCurrentSceneId()),
                "Both protagonist options should converge.");

        check(controller.advanceToNextScene(), "Should advance to S02.");
        check(controller.advanceToNextScene(), "Should advance to S02 line 1.");
        check(controller.advanceToNextScene(), "Should advance to S02 line 2.");
        check(controller.advanceToNextScene(), "Should reach S02 choice.");
        check("S02_CHOICE".equals(state.getCurrentSceneId()),
                "Current scene should be S02_CHOICE.");

        StoryNode arrivalChoice = controller.getCurrentScene();
        check(arrivalChoice.getChoices().size() == 3,
                "S02 should have three player choices.");
        check(!controller.advanceToNextScene(),
                "A scene with choices must not advance automatically.");

        check(controller.selectChoice(2),
                "Third arrival response should be accepted.");
        check(state.hasDecision("ARRIVAL_REACTION_C"),
                "Arrival response decision should be recorded.");
        check("S02_C".equals(state.getCurrentSceneId()),
                "Third choice should reach S02_C.");
        check(controller.advanceToNextScene(),
                "Choice response should converge to S02_CONTINUE.");
        check("S02_CONTINUE".equals(state.getCurrentSceneId()),
                "All arrival responses should converge.");

        testInvalidDestination();
        testDuplicateSceneId();

        System.out.println("ALL STORY LOADER TESTS PASSED.");
    }

    private static void testInvalidDestination() throws Exception {
        Path tempFile = Files.createTempFile("wiredroots-invalid-destination", ".story");
        String content = "[NODE]\n"
                + "id=BAD_START\n"
                + "character=Narrator\n"
                + "dialogue<<\nMissing destination test.\n>>DIALOGUE\n"
                + "next=DOES_NOT_EXIST\n"
                + "[/NODE]\n";
        Files.write(tempFile, content.getBytes(StandardCharsets.UTF_8));

        boolean rejected = false;
        try {
            StoryLoader.load(tempFile.toString());
        } catch (IllegalArgumentException e) {
            rejected = e.getMessage().contains("Invalid destination");
        } finally {
            Files.deleteIfExists(tempFile);
        }

        check(rejected, "Loader should reject an unknown destination.");
    }

    private static void testDuplicateSceneId() throws Exception {
        Path tempFile = Files.createTempFile("wiredroots-duplicate-id", ".story");
        String content = "[NODE]\n"
                + "id=DUPLICATE\ncharacter=Narrator\n"
                + "dialogue<<\nFirst node.\n>>DIALOGUE\n[/NODE]\n"
                + "[NODE]\n"
                + "id=DUPLICATE\ncharacter=Narrator\n"
                + "dialogue<<\nSecond node.\n>>DIALOGUE\n[/NODE]\n";
        Files.write(tempFile, content.getBytes(StandardCharsets.UTF_8));

        boolean rejected = false;
        try {
            StoryLoader.load(tempFile.toString());
        } catch (IllegalArgumentException e) {
            rejected = e.getMessage().contains("Duplicate scene ID");
        } finally {
            Files.deleteIfExists(tempFile);
        }

        check(rejected, "Loader should reject duplicate internal scene IDs.");
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new RuntimeException("TEST FAILED: " + message);
        }
        System.out.println("PASS: " + message);
    }
}
