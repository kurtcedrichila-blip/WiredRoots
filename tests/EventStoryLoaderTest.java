package wiredroots.model;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** Focused regression tests for the event-based parser. */
public class EventStoryLoaderTest {

    public static void main(String[] args) throws Exception {
        EventStoryData story = EventStoryLoader.load(
                "assets/story/EntireStory.story");

        check(story.getSectionCount() == 110,
                "All 110 converted sections should load.");
        check(story.getTotalEventCount() > 0,
                "The parser should produce story events.");

        testChapterOneChoices(story);
        testRepeatedSourceIds(story);
        testGameStateEvents(story);
        testDestinationValidation();

        System.out.println("ALL EVENT STORY LOADER TESTS PASSED.");
    }

    private static void testChapterOneChoices(EventStoryData story) {
        StorySection arrival = story.getSection("S02__V01");
        check(arrival != null, "S02 should be addressable by its unique internal ID.");
        check(hasValueEvent(arrival, StoryEvent.Type.BACKGROUND, "Bus Terminal"),
                "S02 background instruction should be parsed.");
        check(hasValueEvent(arrival, StoryEvent.Type.SPRITE, "Protagonist"),
                "S02 sprite instruction should be parsed.");

        StoryEvent arrivalChoice = findResolvedThreeOptionChoice(arrival);
        check(arrivalChoice != null,
                "S02's flat three-option choice should be grouped.");
        check(arrivalChoice.getOptions().size() == 3,
                "S02 should contain three options.");

        StoryEvent.ChoiceOption firstOption = arrivalChoice.getOptions().get(0);
        check("A".equals(firstOption.getLabel()),
                "The first S02 option label should be A.");
        check(containsDialogue(
                        firstOption.getConsequences(),
                        "Everything looks almost exactly the same."),
                "The first S02 option should own its matching response dialogue.");
        check(firstOption.getDestinationSourceId() == null,
                "The parser must not invent a destination for a personality choice.");
        check(hasType(arrival, StoryEvent.Type.CONVERGENCE),
                "S02's explicit convergence marker should be retained.");

        StorySection reunion = story.getSection("S03__V01");
        check(reunion != null, "S03 should be addressable.");
        StoryEvent reunionChoice = findResolvedThreeOptionChoice(reunion);
        check(reunionChoice != null,
                "S03's flat three-option choice should be grouped.");
        check(containsDialogue(
                        reunionChoice.getOptions().get(1).getConsequences(),
                        "What? Were you waiting for me or something?"),
                "The second S03 option should own its matching response dialogue.");
    }

    private static void testRepeatedSourceIds(EventStoryData story) {
        ArrayList<StorySection> variants =
                story.getSectionsBySourceId("S41");
        check(variants.size() == 6,
                "All six S41 variants should remain separately addressable.");
        check(story.getSection("S41__V01") != null
                        && story.getSection("S41__V06") != null,
                "The first and sixth S41 internal IDs should both exist.");

        StorySection meeting = story.getSection("S10__V01");
        boolean resolvedS11Transition = false;
        for (StoryEvent event : meeting.getEvents()) {
            if (event.getType() == StoryEvent.Type.TRANSITION
                    && "S11".equals(event.getTargetSourceId())
                    && "S11__V01".equals(event.getResolvedTargetInternalId())) {
                resolvedS11Transition = true;
            }
        }
        check(resolvedS11Transition,
                "An explicit transition to a unique S11 section should resolve.");
    }

    private static void testGameStateEvents(EventStoryData story) {
        boolean foundCooperationTrue = false;

        for (StorySection section : story.getAllSections()) {
            for (StoryEvent event : section.getEvents()) {
                if (event.getType() == StoryEvent.Type.STATE_CHANGE
                        && "cooperation".equals(event.getKey())
                        && "true".equalsIgnoreCase(event.getValue())) {
                    foundCooperationTrue = true;
                }
            }
        }

        check(foundCooperationTrue,
                "A cooperation=true game-state assignment should be parsed.");

        boolean foundCondition = false;
        for (StorySection section : story.getAllSections()) {
            for (StoryEvent event : section.getEvents()) {
                if (event.getType() == StoryEvent.Type.CONDITION) {
                    foundCondition = true;
                    break;
                }
            }
            if (foundCondition) {
                break;
            }
        }
        check(foundCondition,
                "Game-state checks and route conditions should be parsed.");
    }

    private static void testDestinationValidation() throws Exception {
        String fixture =
                "[SECTION]\n"
                + "internalId=TEST__V01\n"
                + "sourceId=TEST\n"
                + "kind=SCENE\n"
                + "title=Invalid destination fixture\n"
                + "chapter=TEST\n"
                + "startLine=1\n"
                + "endLine=1\n"
                + "contentLines=1\n"
                + "[CONTENT]\n"
                + "|[CONTINUE TO S999]\n"
                + "[/CONTENT]\n"
                + "[/SECTION]\n";

        Path temporaryFile = Files.createTempFile(
                "wiredroots-event-invalid-target", ".story");

        try {
            Files.write(
                    temporaryFile,
                    fixture.getBytes(StandardCharsets.UTF_8));

            EventStoryData invalidStory =
                    EventStoryLoader.load(temporaryFile.toString());
            List<String> issues =
                    invalidStory.validateExplicitDestinations();

            check(containsText(issues, "Missing destination 'S999'"),
                    "An explicit destination that does not exist should be reported.");
        } finally {
            Files.deleteIfExists(temporaryFile);
        }
    }

    private static StoryEvent findResolvedThreeOptionChoice(
            StorySection section) {
        for (StoryEvent event : section.getEvents()) {
            if (event.getType() == StoryEvent.Type.CHOICE
                    && event.isBranchMappingResolved()
                    && event.getOptions().size() == 3) {
                return event;
            }
        }
        return null;
    }

    private static boolean hasValueEvent(
            StorySection section, StoryEvent.Type type, String value) {
        for (StoryEvent event : section.getEvents()) {
            if (event.getType() == type && value.equals(event.getValue())) {
                return true;
            }
        }
        return false;
    }

    private static boolean hasType(
            StorySection section, StoryEvent.Type type) {
        for (StoryEvent event : section.getEvents()) {
            if (event.getType() == type) {
                return true;
            }
        }
        return false;
    }

    private static boolean containsDialogue(
            List<StoryEvent> events, String expectedText) {
        for (StoryEvent event : events) {
            if ((event.getType() == StoryEvent.Type.DIALOGUE
                    || event.getType() == StoryEvent.Type.NARRATION)
                    && event.getText() != null
                    && event.getText().contains(expectedText)) {
                return true;
            }
        }
        return false;
    }

    private static boolean containsText(
            List<String> values, String expectedText) {
        for (String value : values) {
            if (value.contains(expectedText)) {
                return true;
            }
        }
        return false;
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new RuntimeException("TEST FAILED: " + message);
        }
        System.out.println("PASS: " + message);
    }
}
