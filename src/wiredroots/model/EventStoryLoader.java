package wiredroots.model;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class EventStoryLoader {
    private static final Pattern SCENE_HEADING = Pattern.compile("^S[0-9]+[A-Z]?\\s*[—–-]\\s*.+$");
    private static final Pattern OPTION = Pattern.compile("^([A-D]|[1-9])\\.\\s*(.+)$");
    private static final Pattern BULLET_OPTION = Pattern.compile("^[•*]\\s+(.+)$");
    private static final Pattern STATE_ASSIGNMENT = Pattern.compile("^([A-Za-z][A-Za-z0-9_]*)\\s*=\\s*(.+)$");
    private static final Pattern TARGET = Pattern.compile("(?i)(?:CONTINUE\\s+TO|TRANSITION\\s+TO|CONTINUE\\s*:)\\s*(S[0-9]+[A-Z]?)\\b");
    private static final Pattern SPEAKER = Pattern.compile("^([A-Z][A-Z0-9'’]*(?:\\s+[A-Z][A-Z0-9'’]*)*(?:\\s+\\((?:THOUGHT|MESSAGE)\\))?):$");

    public static EventStoryData load(String filePath) throws IOException {
        if (filePath == null || filePath.trim().isEmpty()) {
            throw new IllegalArgumentException("Story file path cannot be empty.");
        }

        EventStoryData data = new EventStoryData();
        SectionBuilder current = null;
        boolean readingContent = false;
        int fileLine = 0;

        try (BufferedReader reader = Files.newBufferedReader(Paths.get(filePath), StandardCharsets.UTF_8)) {
            String line;

            while ((line = reader.readLine()) != null) {
                fileLine++;
                String trimmed = line.trim();

                if (current == null) {
                    if (trimmed.isEmpty() || trimmed.startsWith("#")) {
                        continue;
                    }
                    if (!"[SECTION]".equals(trimmed)) {
                        throw formatError(fileLine, "Expected [SECTION] to begin a section.");
                    }
                    current = new SectionBuilder();
                    readingContent = false;
                    continue;
                }

                if (readingContent) {
                    if ("[/CONTENT]".equals(trimmed)) {
                        readingContent = false;
                        current.contentClosed = true;
                    } else {
                        if (!line.startsWith("|")) {
                            throw formatError(fileLine, "Every preserved content line must begin with '|'.");
                        }
                        current.contentLines.add(line.substring(1));
                    }
                    continue;
                }

                if ("[CONTENT]".equals(trimmed)) {
                    if (current.contentStarted) {
                        throw formatError(fileLine, "A section can contain only one [CONTENT] block.");
                    }
                    current.contentStarted = true;
                    readingContent = true;
                    continue;
                }

                if ("[/SECTION]".equals(trimmed)) {
                    if (!current.contentStarted || !current.contentClosed) {
                        throw formatError(fileLine, "Section must contain a closed [CONTENT] block.");
                    }
                    finishSection(data, current, fileLine);
                    current = null;
                    continue;
                }

                if (trimmed.isEmpty() || trimmed.startsWith("#")) {
                    continue;
                }

                int equalsIndex = trimmed.indexOf('=');
                if (equalsIndex < 1) {
                    throw formatError(fileLine, "Expected section metadata in key=value format.");
                }

                String key = trimmed.substring(0, equalsIndex).trim();
                String value = trimmed.substring(equalsIndex + 1).trim();
                if (current.metadata.containsKey(key)) {
                    throw formatError(fileLine, "Duplicate section metadata property: " + key);
                }
                current.metadata.put(key, value);
            }
        }

        if (readingContent) {
            throw formatError(fileLine, "Content block was not closed.");
        }
        if (current != null) {
            throw formatError(fileLine, "Section block was not closed.");
        }
        if (data.getSectionCount() == 0) {
            throw new IllegalArgumentException("Story file does not contain any [SECTION] blocks.");
        }

        data.validateExplicitDestinations();
        return data;
    }

    private static void finishSection(EventStoryData data, SectionBuilder builder, int fileLine) {
        String internalId = required(builder, "internalId", fileLine);
        String sourceId = required(builder, "sourceId", fileLine);
        String kind = required(builder, "kind", fileLine);
        String title = required(builder, "title", fileLine);
        String chapter = required(builder, "chapter", fileLine);
        int startLine = positiveInteger(builder, "startLine", fileLine);
        int endLine = positiveInteger(builder, "endLine", fileLine);
        int contentLines = nonNegativeInteger(builder, "contentLines", fileLine);

        if (builder.contentLines.size() != contentLines) {
            throw formatError(fileLine,
                    "Section " + internalId + " declares " + contentLines
                    + " content lines but contains " + builder.contentLines.size() + ".");
        }

        if (endLine < startLine) {
            throw formatError(fileLine, "Section " + internalId + " has an endLine before startLine.");
        }

        StorySection section = new StorySection(
                internalId, sourceId, kind, title, chapter,
                startLine, endLine, contentLines);

        for (String contentLine : builder.contentLines) {
            section.addRawContentLine(contentLine);
        }

        parseEvents(section);

        try {
            data.addSection(section);
        } catch (IllegalArgumentException e) {
            throw formatError(fileLine, e.getMessage());
        }
    }

    private static String required(SectionBuilder builder, String key, int lineNumber) {
        String value = builder.metadata.get(key);
        if (value == null || value.trim().isEmpty()) {
            throw formatError(lineNumber, "Missing required section property: " + key);
        }
        return value;
    }

    private static int positiveInteger(SectionBuilder builder, String key, int lineNumber) {
        int value = integer(builder, key, lineNumber);
        if (value <= 0) {
            throw formatError(lineNumber, key + " must be greater than zero.");
        }
        return value;
    }

    private static int nonNegativeInteger(SectionBuilder builder, String key, int lineNumber) {
        int value = integer(builder, key, lineNumber);
        if (value < 0) {
            throw formatError(lineNumber, key + " cannot be negative.");
        }
        return value;
    }

    private static int integer(SectionBuilder builder, String key, int lineNumber) {
        String value = required(builder, key, lineNumber);
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            throw formatError(lineNumber, "Property " + key + " must be a whole number.");
        }
    }

    private static void parseEvents(StorySection section) {
        List<String> lines = section.getRawContentLines();
        int i = 0;
        boolean insideChoiceBlock = false;
        boolean insideConditionBlock = false;

        while (i < lines.size()) {
            String trimmed = lines.get(i).trim();
            int sourceLine = section.getStartLine() + i;

            if (trimmed.isEmpty()) {
                i++;
                continue;
            }

            if (isChoicePrompt(trimmed)) {
                ChoiceParse choice = tryParseSimpleChoice(lines, i, section.getStartLine());

                if (choice != null) {
                    section.addEvent(choice.choiceEvent);
                    section.addEvent(choice.convergenceEvent);
                    i = choice.nextIndex;
                    insideChoiceBlock = false;
                    insideConditionBlock = false;
                    continue;
                }

                ChoiceParse bulletChoice = tryParseBulletChoice(lines, i, section.getStartLine());
                if (bulletChoice != null) {
                    section.addEvent(bulletChoice.choiceEvent);
                    i = bulletChoice.nextIndex;
                    insideChoiceBlock = true;
                    insideConditionBlock = false;
                    section.addWarning(
                            "Choice at source line " + sourceLine
                            + " has visible options but no explicit branch destinations.");
                    continue;
                }

                section.addEvent(StoryEvent.choice(trimmed, new ArrayList<StoryEvent.ChoiceOption>(),false, sourceLine));
                section.addWarning(
                        "Choice at source line " + sourceLine
                        + " was not grouped automatically. Its block contains nested "
                        + "prompts or lacks an explicit convergence marker; option "
                        + "lines remain separate events.");

                insideChoiceBlock = true;
                insideConditionBlock = false;
                i++;
                continue;
            }

            if (isConvergence(trimmed)) {
                section.addEvent(StoryEvent.simple(StoryEvent.Type.CONVERGENCE, trimmed, sourceLine));
                insideChoiceBlock = false;
                insideConditionBlock = false;
                i++;
                continue;
            }

            OptionParts option = parseOption(trimmed);
            if (option != null && insideChoiceBlock) {
                section.addEvent(StoryEvent.branchOption(option.label, option.text, sourceLine));
                i++;
                continue;
            }

            if (insideConditionBlock && isConditionBullet(trimmed)) {
                section.addEvent(StoryEvent.simple(StoryEvent.Type.CONDITION, trimmed, sourceLine));
                i++;
                continue;
            }

            if (insideConditionBlock && !isStructuralLine(trimmed) && !isStateAssignment(trimmed)) {
                section.addEvent(StoryEvent.simple(StoryEvent.Type.CONDITION, trimmed, sourceLine));
                i++;
                continue;
            }

            ParseResult parsed = parseSingleEvent(lines, i, lines.size(), section.getStartLine());
            if (parsed.event != null) {
                section.addEvent(parsed.event);
                if (parsed.event.getType() == StoryEvent.Type.CONDITION) {
                    insideConditionBlock = true;
                } else if (parsed.event.getType() == StoryEvent.Type.TRANSITION
                        || parsed.event.getType() == StoryEvent.Type.HEADING
                        || parsed.event.getType() == StoryEvent.Type.STATE_BLOCK
                        || parsed.event.getType() == StoryEvent.Type.STATE_CHANGE
                        || parsed.event.getType() == StoryEvent.Type.DIALOGUE
                        || parsed.event.getType() == StoryEvent.Type.NARRATION) {
                    insideConditionBlock = false;
                }

                if (parsed.event.getType() == StoryEvent.Type.TRANSITION || parsed.event.getType() == StoryEvent.Type.HEADING) {
                    insideChoiceBlock = false;
                }
            }
            i = parsed.nextIndex;
        }
    }

    private static ChoiceParse tryParseSimpleChoice(List<String> lines, int promptIndex, int sourceLineBase) {
        int convergenceIndex = findConvergence(lines, promptIndex + 1);
        if (convergenceIndex < 0) {
            return null;
        }

        ArrayList<Integer> optionIndexes = new ArrayList<Integer>();
        String optionFamily = null;
        boolean nestedPrompt = false;

        for (int i = promptIndex + 1; i < convergenceIndex; i++) {
            String trimmed = lines.get(i).trim();

            if (isChoicePrompt(trimmed)) {
                nestedPrompt = true;
                break;
            }

            OptionParts option = parseOption(trimmed);
            if (option != null) {
                if (optionFamily == null) {
                    optionFamily = option.family;
                } else if (!optionFamily.equals(option.family)) {
                    nestedPrompt = true;
                    break;
                }
                optionIndexes.add(Integer.valueOf(i));
            }
        }

        if (nestedPrompt || optionIndexes.size() < 2) {
            return null;
        }

        ArrayList<StoryEvent.ChoiceOption> options = new ArrayList<StoryEvent.ChoiceOption>();
        for (int i = 0; i < optionIndexes.size(); i++) {
            int optionIndex = optionIndexes.get(i).intValue();
            int consequenceEnd = convergenceIndex;
            if (i + 1 < optionIndexes.size()) {
                consequenceEnd = optionIndexes.get(i + 1).intValue();
            }

            OptionParts option = parseOption(lines.get(optionIndex).trim());
            List<StoryEvent> consequences = parseFlatEvents(lines, optionIndex + 1, consequenceEnd, sourceLineBase);

            options.add(new StoryEvent.ChoiceOption(option.label, option.text, null, consequences));
        }

        int promptLine = sourceLineBase + promptIndex;
        StoryEvent choiceEvent = StoryEvent.choice(lines.get(promptIndex).trim(), options, true, promptLine);
        ParseResult convergence = parseSingleEvent(lines, convergenceIndex, convergenceIndex + 1, sourceLineBase);

        return new ChoiceParse(choiceEvent, convergence.event, convergenceIndex + 1);
    }

    private static ChoiceParse tryParseBulletChoice(List<String> lines, int promptIndex, int sourceLineBase) {
        ArrayList<StoryEvent.ChoiceOption> options = new ArrayList<StoryEvent.ChoiceOption>();
        int i = promptIndex + 1;

        while (i < lines.size() && lines.get(i).trim().isEmpty()) {
            i++;
        }

        while (i < lines.size()) {
            Matcher matcher = BULLET_OPTION.matcher(lines.get(i).trim());
            if (!matcher.matches()) {
                break;
            }
            options.add(new StoryEvent.ChoiceOption(
                    String.valueOf(options.size() + 1),
                    matcher.group(1).trim(),
                    null,
                    new ArrayList<StoryEvent>())
                );
            i++;
        }

        if (options.size() < 2) {
            return null;
        }

        StoryEvent event = StoryEvent.choice(
                lines.get(promptIndex).trim(),
                options,
                false,
                sourceLineBase + promptIndex);
        return new ChoiceParse(event, null, i);
    }

    private static int findConvergence(List<String> lines, int start) {
        for (int i = start; i < lines.size(); i++) {
            String trimmed = lines.get(i).trim();
            if (isConvergence(trimmed)) {
                return i;
            }
            if (isSceneHeading(trimmed)) {
                return -1;
            }
        }
        return -1;
    }

    private static List<StoryEvent> parseFlatEvents(List<String> lines, int start, int end, int sourceLineBase) {
        ArrayList<StoryEvent> events = new ArrayList<StoryEvent>();
        int i = start;
        boolean conditionBlock = false;

        while (i < end) {
            String trimmed = lines.get(i).trim();
            if (trimmed.isEmpty()) {
                i++;
                continue;
            }

            if (conditionBlock && isConditionBullet(trimmed)) {
                events.add(StoryEvent.simple(StoryEvent.Type.CONDITION, trimmed, sourceLineBase + i));
                i++;
                continue;
            }

            ParseResult parsed = parseSingleEvent(lines, i, end, sourceLineBase);
            if (parsed.event != null) {
                events.add(parsed.event);
                conditionBlock = parsed.event.getType() == StoryEvent.Type.CONDITION;
            }
            i = parsed.nextIndex;
        }
        return events;
    }

    private static ParseResult parseSingleEvent(List<String> lines, int index, int end, int sourceLineBase) {
        String trimmed = lines.get(index).trim();
        int sourceLine = sourceLineBase + index;

        if (trimmed.isEmpty()) {
            return new ParseResult(null, index + 1);
        }

        if (isSceneHeading(trimmed)) {
            return result(StoryEvent.simple(StoryEvent.Type.HEADING, trimmed, sourceLine), index);
        }

        if (trimmed.startsWith("[BACKGROUND:") && trimmed.endsWith("]")) {
            String value = insideTagAfterColon(trimmed);
            return result(StoryEvent.value(StoryEvent.Type.BACKGROUND, value, sourceLine), index);
        }

        if (trimmed.startsWith("[SPRITE:") && trimmed.endsWith("]")) {
            String value = insideTagAfterColon(trimmed);
            return result(StoryEvent.value(StoryEvent.Type.SPRITE, value, sourceLine), index);
        }

        if (isConvergence(trimmed)) {
            return result(StoryEvent.simple(StoryEvent.Type.CONVERGENCE, trimmed, sourceLine), index);
        }

        if (isTransition(trimmed)) {
            Matcher matcher = TARGET.matcher(trimmed);
            String target = matcher.find() ? matcher.group(1) : null;
            return result(StoryEvent.transition(trimmed, target, sourceLine), index);
        }

        if ("[GAME STATE CHECK]".equalsIgnoreCase(trimmed)) {
            return result(StoryEvent.simple(StoryEvent.Type.CONDITION, trimmed, sourceLine), index);
        }

        if ("GAME STATE:".equalsIgnoreCase(trimmed)) {
            return result(StoryEvent.simple(StoryEvent.Type.STATE_BLOCK, trimmed, sourceLine), index);
        }

        Matcher stateMatcher = STATE_ASSIGNMENT.matcher(trimmed);
        if (stateMatcher.matches()) {
            return result(StoryEvent.stateChange(stateMatcher.group(1), stateMatcher.group(2).trim(), sourceLine), index);
        }

        if (trimmed.regionMatches(true, 0, "RESULT:", 0, 7)) {
            return result(StoryEvent.simple(StoryEvent.Type.CONDITION, trimmed, sourceLine), index);
        }

        if (startsWithIgnoreCase(trimmed, "Location:")) {
            return result(StoryEvent.metadata("Location", trimmed.substring(trimmed.indexOf(':') + 1).trim(), sourceLine), index);
        }

        if (startsWithIgnoreCase(trimmed, "Time:")) {
            return result(StoryEvent.metadata("Time", trimmed.substring(trimmed.indexOf(':') + 1).trim(), sourceLine), index);
        }

        if (startsWithIgnoreCase(trimmed, "ROUTE:")) {
            return result(StoryEvent.simple(StoryEvent.Type.ROUTE_MARKER, trimmed, sourceLine), index);
        }

        if (isAngleTag(trimmed)) {
            String upper = trimmed.toUpperCase(Locale.ROOT);
            StoryEvent.Type type =
                    upper.contains("CONDITION") || upper.contains("RESULT")
                    ? StoryEvent.Type.CONDITION
                    : StoryEvent.Type.ROUTE_MARKER;
            return result(StoryEvent.simple(type, trimmed, sourceLine), index);
        }

        if ("[NARRATION]".equalsIgnoreCase(trimmed) || "NARRATION".equalsIgnoreCase(trimmed)) {
            return parseTextBlock(lines, index, end, sourceLineBase, StoryEvent.Type.NARRATION, "Narration");
        }

        Matcher speakerMatcher = SPEAKER.matcher(trimmed);
        if (speakerMatcher.matches()) {
            String speaker = speakerMatcher.group(1);
            StoryEvent.Type type = "NARRATION".equals(speaker)
                    ? StoryEvent.Type.NARRATION
                    : StoryEvent.Type.DIALOGUE;
            return parseTextBlock(lines, index, end, sourceLineBase, type, speaker);
        }

        if (isRouteMarkerTag(trimmed)) {
            return result(StoryEvent.simple(StoryEvent.Type.ROUTE_MARKER, trimmed, sourceLine), index);
        }

        if (trimmed.startsWith("[") && trimmed.endsWith("]")) {
            return result(StoryEvent.simple(StoryEvent.Type.ACTION, trimmed, sourceLine), index);
        }

        return result(StoryEvent.simple(StoryEvent.Type.RAW, trimmed, sourceLine), index);
    }

    private static ParseResult parseTextBlock(
            List<String> lines,
            int headerIndex,
            int end,
            int sourceLineBase,
            StoryEvent.Type type,
            String speaker) {
        StringBuilder text = new StringBuilder();
        int i = headerIndex + 1;

        while (i < end) {
            String line = lines.get(i);
            String trimmed = line.trim();

            if (isStructuralLine(trimmed)) {
                break;
            }

            if (!trimmed.isEmpty()) {
                if (text.length() > 0) {
                    text.append('\n');
                }
                text.append(line);
            } else if (text.length() > 0) {
                text.append('\n');
            }
            i++;
        }

        while (text.length() > 0 && text.charAt(text.length() - 1) == '\n') {
            text.setLength(text.length() - 1);
        }

        StoryEvent event = StoryEvent.dialogue(type, speaker, text.toString(), sourceLineBase + headerIndex);
        return new ParseResult(event, i);
    }

    private static boolean isStructuralLine(String trimmed) {
        return isChoicePrompt(trimmed)
                || parseOption(trimmed) != null
                || isSpeakerHeader(trimmed)
                || (trimmed.startsWith("[") && trimmed.endsWith("]"))
                || isAngleTag(trimmed)
                || isSceneHeading(trimmed)
                || startsWithIgnoreCase(trimmed, "Location:")
                || startsWithIgnoreCase(trimmed, "Time:")
                || startsWithIgnoreCase(trimmed, "ROUTE:")
                || "GAME STATE:".equalsIgnoreCase(trimmed)
                || startsWithIgnoreCase(trimmed, "RESULT:")
                || isConvergence(trimmed);
    }

    private static boolean isSpeakerHeader(String line) {
        return SPEAKER.matcher(line).matches();
    }

    private static boolean isChoicePrompt(String line) {
        return "PLAYER CHOICE:".equalsIgnoreCase(line) || "PLAYER DIALOGUE CHOICE:".equalsIgnoreCase(line);
    }

    private static boolean isSceneHeading(String line) {
        return SCENE_HEADING.matcher(line).matches()
                || line.startsWith("CHAPTER ")
                || line.startsWith("GOOD ENDING")
                || line.startsWith("BAD ENDING")
                || line.startsWith("NEUTRAL ENDING")
                || line.startsWith("TRAP ENDING")
                || line.startsWith("END OF CHAPTER");
    }

    private static boolean isRouteMarkerTag(String line) {
        String upper = line.toUpperCase(Locale.ROOT);
        return upper.startsWith("[MAIN ROUTE")
                || upper.startsWith("[TRAP ROUTE")
                || upper.startsWith("[BAD ROUTE")
                || upper.startsWith("[NEUTRAL ROUTE")
                || upper.startsWith("[ALTERNATIVE ROUTE")
                || upper.startsWith("[BRANCH POINT")
                || upper.startsWith("[SCENE:")
                || upper.startsWith("[ALTERNATE ENTRY")
                || upper.startsWith("[NOT SELECTED")
                || upper.startsWith("[ROUTE ");
    }

    private static boolean isConvergence(String line) {
        String lower = line.toLowerCase(Locale.ROOT);
        return lower.contains("choices converge")
                || lower.contains("routes converge")
                || lower.contains("dialogue converges")
                || lower.contains("main route converges");
    }

    private static boolean isTransition(String line) {
        String lower = line.toLowerCase(Locale.ROOT);
        return lower.contains("transition")
                || lower.contains("fade to black")
                || lower.contains("fades to black")
                || lower.startsWith("[continue to")
                || lower.startsWith("[continue:");
    }

    private static boolean isAngleTag(String line) {
        return line.startsWith("<") && line.endsWith(">");
    }

    private static boolean isConditionBullet(String line) {
        return line.startsWith("•") || line.startsWith("*");
    }

    private static boolean isStateAssignment(String line) {
        return STATE_ASSIGNMENT.matcher(line).matches();
    }

    private static boolean startsWithIgnoreCase(String text, String prefix) {
        return text.regionMatches(true, 0, prefix, 0, prefix.length());
    }

    private static String insideTagAfterColon(String tag) {
        int colon = tag.indexOf(':');
        int closing = tag.lastIndexOf(']');
        if (colon < 0 || closing <= colon) {
            return tag;
        }
        return tag.substring(colon + 1, closing).trim();
    }

    private static OptionParts parseOption(String line) {
        Matcher matcher = OPTION.matcher(line);
        if (!matcher.matches()) {
            return null;
        }

        String label = matcher.group(1);
        String family = label.matches("[A-D]") ? "LETTER" : "NUMBER";
        return new OptionParts(label, matcher.group(2).trim(), family);
    }

    private static IllegalArgumentException formatError(int lineNumber, String message) {
        return new IllegalArgumentException("Structured story line " + lineNumber + ": " + message);
    }

    private static ParseResult result(StoryEvent event, int index) {
        return new ParseResult(event, index + 1);
    }

    private static class SectionBuilder {
        private final Map<String, String> metadata = new HashMap<String, String>();
        private final List<String> contentLines = new ArrayList<String>();
        private boolean contentStarted;
        private boolean contentClosed;
    }

    private static class OptionParts {
        private final String label;
        private final String text;
        private final String family;

        private OptionParts(String label, String text, String family) {
            this.label = label;
            this.text = text;
            this.family = family;
        }
    }

    private static class ChoiceParse {
        private final StoryEvent choiceEvent;
        private final StoryEvent convergenceEvent;
        private final int nextIndex;

        private ChoiceParse(StoryEvent choiceEvent, StoryEvent convergenceEvent, int nextIndex) {
            this.choiceEvent = choiceEvent;
            this.convergenceEvent = convergenceEvent;
            this.nextIndex = nextIndex;
        }
    }

    private static class ParseResult {
        private final StoryEvent event;
        private final int nextIndex;

        private ParseResult(StoryEvent event, int nextIndex) {
            this.event = event;
            this.nextIndex = nextIndex;
        }
    }
}
