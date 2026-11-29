package wiredroots.model;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** Independent route-manifest tests; these do not launch or modify the Swing controller. */
public class RouteManifestTest {

    public static void main(String[] args) throws Exception {
        EventStoryData story = EventStoryLoader.load(
                "assets/story/EntireStory.story");
        RouteManifest chapterOne = RouteManifestBuilder.buildChapter(
                story,
                "CHAPTER 1: A RETURN TO SAN ISIDRO");

        testChapterOneSectionOrder(chapterOne);
        testChapterOneChoiceAndEdgeTotals(chapterOne);
        testActualRepeatedSourceIds(story, chapterOne);
        testNoImplicitAutomaticProgression(chapterOne);
        testChoiceOptionsAndConsequences(chapterOne);
        testBranchConvergence(chapterOne);
        testExplicitTransition(chapterOne);
        testNestedChoiceRemainsUnresolved(chapterOne);
        testChapterOneHasNoGameStateConditions(chapterOne);
        testChoiceSpecificDestinationResolution();
        testGameStateConditionAndConditionalTransition();
        testMissingDestinationReference();
        testMissingDestinationId();
        testAmbiguousRepeatedDestination();

        System.out.println("ALL ROUTE MANIFEST TESTS PASSED.");
    }

    private static void testChapterOneSectionOrder(RouteManifest manifest) {
        List<String> expected = Arrays.asList(
                "S01__V01",
                "S02__V01",
                "S03__V01",
                "S04__V01",
                "S10__V01",
                "S11__V01",
                "S12__V01",
                "S13__V01",
                "S14__V01",
                "S15__V01");

        check(expected.equals(manifest.getSectionOrder()),
                "Chapter 1 contains the ten expected unique scene sections in source order.");
        check(manifest.getSections().size() == 10,
                "The manifest should retain metadata for all ten Chapter 1 scene sections.");

        RouteManifest.RouteSection first = manifest.getSection("S01__V01");
        check(first != null
                        && "S01".equals(first.getSourceId())
                        && "SELECT PROTAGONIST".equals(first.getTitle()),
                "A route section should retain both its unique internal ID and original source ID.");
    }

    private static void testChapterOneChoiceAndEdgeTotals(RouteManifest manifest) {
        int choiceCount = 0;
        int edgeCount = 0;

        for (String sectionId : manifest.getSectionOrder()) {
            choiceCount += manifest.getChoices(sectionId).size();
            edgeCount += manifest.getEdges(sectionId).size();
        }

        check(choiceCount == 14,
                "Chapter 1 should preserve all fourteen player-choice prompts.");
        check(edgeCount == 1,
                "S10 to S11 should be the only explicit section edge in Chapter 1.");
    }

    private static void testActualRepeatedSourceIds(
            EventStoryData story,
            RouteManifest manifest) {
        check(story.getSectionsBySourceId("S43").size() == 4,
                "The complete source should retain all four S43 variants.");

        List<String> manifestVariants = manifest.getInternalIdsBySourceId("S43");
        check(manifestVariants.size() == 4
                        && manifestVariants.contains("S43__V01")
                        && manifestVariants.contains("S43__V04"),
                "The Chapter 1 manifest should expose all repeated S43 internal variants from the complete story.");

        List<String> issues = story.validateExplicitDestinations();
        check(containsText(
                        issues,
                        "Ambiguous destination 'S43'"),
                "The complete source's S43 references should remain ambiguous until route variants are mapped.");
    }

    private static void testNoImplicitAutomaticProgression(RouteManifest manifest) {
        check(manifest.getEdges("S02__V01").isEmpty(),
                "S02 must not receive an automatic edge to S03 merely because S03 follows it in the file.");
    }

    private static void testChoiceOptionsAndConsequences(RouteManifest manifest) {
        List<RouteManifest.RouteChoice> arrivalChoices =
                manifest.getChoices("S02__V01");

        check(arrivalChoices.size() == 1,
                "S02 should contain one grouped player dialogue choice.");

        RouteManifest.RouteChoice arrival = arrivalChoices.get(0);
        check(arrival.getOptions().size() == 3,
                "S02 should preserve all three player options.");

        RouteManifest.RouteOption first = arrival.getOptions().get(0);
        check("A".equals(first.getLabel()),
                "The first S02 option should retain label A.");
        check(containsDialogue(
                        first.getConsequences(),
                        "Everything looks almost exactly the same."),
                "S02 option A should retain its choice-specific response.");

        check(containsDialogue(
                        arrival.getOptions().get(1).getConsequences(),
                        "kind of missed being here"),
                "S02 option B should retain its own response.");
        check(containsDialogue(
                        arrival.getOptions().get(2).getConsequences(),
                        "anything interesting happened"),
                "S02 option C should retain its own response.");

        check(manifest.getChoices("S04__V01").size() == 2,
                "S04 should preserve its two separate choice prompts.");

        RouteManifest.RouteChoice protagonistSelection =
                manifest.getChoices("S01__V01").get(0);
        check(protagonistSelection.getOptions().size() == 2
                        && !protagonistSelection.isSourceGroupingResolved(),
                "S01 should preserve both protagonist options but flag their missing explicit branch mapping.");
    }

    private static void testBranchConvergence(RouteManifest manifest) {
        RouteManifest.RouteChoice arrival =
                manifest.getChoices("S02__V01").get(0);

        check(arrival.hasExplicitConvergence(),
                "S02's options should retain their explicit convergence marker.");

        List<RouteManifest.RouteChoice> s04Choices =
                manifest.getChoices("S04__V01");
        check(s04Choices.get(0).hasExplicitConvergence()
                        && s04Choices.get(1).hasExplicitConvergence(),
                "Both S04 choice groups should retain their own convergence markers.");

        check(!manifest.getConvergenceEvents("S12__V01").isEmpty(),
                "S12's final all-routes convergence marker should remain visible even though its nested choices are unresolved.");
    }

    private static void testExplicitTransition(RouteManifest manifest) {
        List<RouteManifest.RouteEdge> edges =
                manifest.getEdges("S10__V01");

        check(edges.size() == 1,
                "S10 should have exactly one explicit route edge.");
        check(edges.get(0).getType() == RouteManifest.EdgeType.EXPLICIT_TRANSITION,
                "S10's transition should be classified as explicit.");
        check("S11".equals(edges.get(0).getTargetSourceId())
                        && "S11__V01".equals(edges.get(0).getTargetInternalId()),
                "S10's explicit S11 destination should resolve to the unique internal section.");
    }

    private static void testNestedChoiceRemainsUnresolved(RouteManifest manifest) {
        List<RouteManifest.RouteChoice> choices =
                manifest.getChoices("S12__V01");

        check(choices.size() == 4,
                "S12 should preserve its outer choice prompt and three nested prompts separately.");

        for (RouteManifest.RouteChoice choice : choices) {
            check(!choice.isSourceGroupingResolved()
                            && !choice.hasExplicitConvergence(),
                    "Every S12 prompt should remain unresolved inside the nested outer choice.");
        }

        check(choices.get(3).getOptions().size() == 3,
                "The final Mayor prompt's visible options should remain inspectable.");
        for (RouteManifest.RouteOption option : choices.get(3).getOptions()) {
            check(option.getConsequences().isEmpty() && !option.hasDestination(),
                    "The apparent Mayor option responses must not be trusted as independent consequences or destinations.");
        }

        check(manifest.getUnresolvedChoices("S12__V01").size() == 4,
                "All four S12 prompts, including the parser's apparent final flat group, should be marked unresolved.");
        check(manifest.getUnresolvedBranchOptions("S12__V01").size() == 9,
                "The nine ungrouped S12 option lines should remain available for author review.");
        check(manifest.getEdges("S12__V01").isEmpty(),
                "S12 must not receive invented destinations for its nested options.");
        check(manifest.hasIssue(RouteManifest.IssueType.UNRESOLVED_CHOICE_STRUCTURE),
                "Unresolved nested choice structure should be reported.");
    }

    private static void testChapterOneHasNoGameStateConditions(RouteManifest manifest) {
        for (String sectionId : manifest.getSectionOrder()) {
            check(manifest.getConditions(sectionId).isEmpty()
                            && manifest.getStateChanges(sectionId).isEmpty(),
                    sectionId + " should not invent game-state requirements or assignments in Chapter 1.");
        }
    }

    private static void testChoiceSpecificDestinationResolution() {
        EventStoryData data = new EventStoryData();
        StorySection start = new StorySection(
                "START__V01", "START", "SCENE", "Start", "TEST", 1, 1, 0);
        StorySection target = new StorySection(
                "S02__V01", "S02", "SCENE", "Target", "TEST", 1, 1, 0);

        ArrayList<StoryEvent.ChoiceOption> options =
                new ArrayList<StoryEvent.ChoiceOption>();
        options.add(new StoryEvent.ChoiceOption(
                "A",
                "Go to the target section",
                "S02",
                new ArrayList<StoryEvent>()));
        start.addEvent(StoryEvent.choice(
                "PLAYER CHOICE:",
                options,
                true,
                1));

        data.addSection(start);
        data.addSection(target);

        RouteManifest manifest = RouteManifestBuilder.buildChapter(data, "TEST");
        RouteManifest.RouteOption option =
                manifest.getChoices("START__V01").get(0).getOptions().get(0);

        check("S02__V01".equals(option.getDestinationInternalId()),
                "A choice-specific source destination should resolve when its source ID is unique.");
        check(manifest.getEdges("START__V01").size() == 1
                        && manifest.getEdges("START__V01").get(0).getType()
                        == RouteManifest.EdgeType.CHOICE,
                "A resolved choice destination should create a CHOICE route edge.");
    }

    private static void testGameStateConditionAndConditionalTransition()
            throws Exception {
        EventStoryData data = loadFixture(
                section(
                        "START__V01",
                        "START",
                        "TEST",
                        "cooperation = true",
                        "[GAME STATE CHECK]",
                        "• cooperation must be true",
                        "<GOOD ROUTE CONDITION>",
                        "cooperation is true",
                        "[SCENE TRANSITION]"));

        RouteManifest manifest = RouteManifestBuilder.buildChapter(data, "TEST");

        check(manifest.getStateChanges("START__V01").size() == 1,
                "A game-state assignment should be retained as a state change.");
        check("cooperation".equals(
                        manifest.getStateChanges("START__V01").get(0).getKey())
                        && "true".equals(
                        manifest.getStateChanges("START__V01").get(0).getValue()),
                "The cooperation=true assignment should retain its key and value.");

        List<RouteManifest.RouteCondition> conditions =
                manifest.getConditions("START__V01");
        check(conditions.size() == 4,
                "The state-check marker, bullet, route condition, and condition detail should all be preserved.");

        for (RouteManifest.RouteCondition condition : conditions) {
            check(!condition.isExecutable(),
                    "Prose conditions must remain non-executable until an expression grammar is defined.");
        }

        List<RouteManifest.RouteEdge> edges =
                manifest.getEdges("START__V01");
        check(edges.size() == 1
                        && edges.get(0).getType()
                        == RouteManifest.EdgeType.CONDITIONAL_TRANSITION,
                "A transition immediately following an explicit condition block should be marked conditional.");
        check(edges.get(0).getConditionTexts().size() == 4
                        && !edges.get(0).isResolved(),
                "The conditional transition should preserve its requirements and unresolved destination.");
        check(manifest.hasIssue(RouteManifest.IssueType.MISSING_DESTINATION_ID)
                        && manifest.hasIssue(RouteManifest.IssueType.UNRESOLVED_CONDITION),
                "A conditional transition without a destination and executable condition must be reported.");
    }

    private static void testMissingDestinationReference() throws Exception {
        EventStoryData data = loadFixture(
                section("START__V01", "START", "TEST", "[CONTINUE TO S999]"));

        RouteManifest manifest = RouteManifestBuilder.buildChapter(data, "TEST");
        check(manifest.hasIssue(RouteManifest.IssueType.MISSING_DESTINATION),
                "A transition to an unknown source ID should be reported as a missing destination.");
        check(!manifest.getEdges("START__V01").get(0).isResolved(),
                "A missing destination must not produce a resolved route edge.");
    }

    private static void testMissingDestinationId() throws Exception {
        EventStoryData data = loadFixture(
                section("START__V01", "START", "TEST", "[SCENE TRANSITION]"));

        RouteManifest manifest = RouteManifestBuilder.buildChapter(data, "TEST");
        check(manifest.hasIssue(RouteManifest.IssueType.MISSING_DESTINATION_ID),
                "A navigation transition with no destination ID should be reported.");
    }

    private static void testAmbiguousRepeatedDestination() throws Exception {
        EventStoryData data = loadFixture(
                section("START__V01", "START", "TEST", "[CONTINUE TO S43]"),
                section("S43__V01", "S43", "TEST"),
                section("S43__V02", "S43", "TEST"));

        RouteManifest manifest = RouteManifestBuilder.buildChapter(data, "TEST");
        check(manifest.hasIssue(RouteManifest.IssueType.AMBIGUOUS_DESTINATION),
                "A destination source ID with multiple internal variants should be reported as ambiguous.");

        RouteManifest.RouteEdge edge =
                manifest.getEdges("START__V01").get(0);
        check(edge.getTargetInternalId() == null,
                "The builder must not choose one repeated source-ID variant by file order.");
    }

    private static EventStoryData loadFixture(String... sectionBlocks)
            throws Exception {
        StringBuilder fixture = new StringBuilder();
        for (String block : sectionBlocks) {
            fixture.append(block);
        }

        Path temporaryFile = Files.createTempFile(
                "wiredroots-route-manifest", ".story");
        try {
            Files.write(
                    temporaryFile,
                    fixture.toString().getBytes(StandardCharsets.UTF_8));
            return EventStoryLoader.load(temporaryFile.toString());
        } finally {
            Files.deleteIfExists(temporaryFile);
        }
    }

    private static String section(
            String internalId,
            String sourceId,
            String chapter,
            String... contentLines) {
        StringBuilder section = new StringBuilder();
        section.append("[SECTION]\n")
                .append("internalId=").append(internalId).append("\n")
                .append("sourceId=").append(sourceId).append("\n")
                .append("kind=SCENE\n")
                .append("title=").append(internalId).append("\n")
                .append("chapter=").append(chapter).append("\n")
                .append("startLine=1\n")
                .append("endLine=").append(Math.max(1, contentLines.length)).append("\n")
                .append("contentLines=").append(contentLines.length).append("\n")
                .append("[CONTENT]\n");

        for (String line : contentLines) {
            section.append("|").append(line).append("\n");
        }

        section.append("[/CONTENT]\n[/SECTION]\n");
        return section.toString();
    }

    private static boolean containsText(
            List<String> values,
            String expectedText) {
        for (String value : values) {
            if (value.contains(expectedText)) {
                return true;
            }
        }
        return false;
    }

    private static boolean containsDialogue(
            List<StoryEvent> events,
            String expectedText) {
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

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new RuntimeException("TEST FAILED: " + message);
        }
        System.out.println("PASS: " + message);
    }
}
