package wiredroots.tools;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class StoryConverter {
    private static final String DEFAULT_INPUT = "assets/story/EntireStory.txt";
    private static final String DEFAULT_OUTPUT = "assets/story/EntireStory.story";
    private static final String DEFAULT_REPORT = "assets/story/StoryConversionReport.txt";
    private static final String SCENE_PATTERN = "^(S[0-9]+[A-Z]?)\\s*[—–-]\\s*(.+?)\\s*$";
    private static final String CHAPTER_PATTERN = "^(CHAPTER\\s+[0-9]+\\s*:\\s*.+?)\\s*$";
    private static final String ENDING_PATTERN = "^((?:GOOD|BAD|NEUTRAL|TRAP) ENDING)\\s*[—–:]\\s*(.+?)\\s*$";
    private static final String FINAL_SCENE_PATTERN = "^FINAL SCENE\\s*[—–:-]\\s*(.+?)\\s*$";
    private static final String SUMMARY_PATTERN = "^((?:GOOD|BAD|NEUTRAL|TRAP) ROUTE GAME STATE SUMMARY)\\s*$";

    private static class Section {
        String internalId;
        String sourceId;
        String kind;
        String title;
        String chapter;
        int startLine;
        int endLine;
        List<String> content = new ArrayList<String>();
    }

    private static class Heading {
        String sourceId;
        String kind;
        String title;
    }

    public static void main(String[] args) {
        String input = args.length > 0 ? args[0] : DEFAULT_INPUT;
        String output = args.length > 1 ? args[1] : DEFAULT_OUTPUT;
        String report = args.length > 2 ? args[2] : DEFAULT_REPORT;

        try {
            convert(Paths.get(input), Paths.get(output), Paths.get(report));
        } catch (IOException | IllegalArgumentException e) {
            System.err.println("Story conversion failed: " + e.getMessage());
            System.exit(1);
        }
    }

    public static void convert(Path input, Path output, Path report) throws IOException {
        if (!Files.exists(input)) {
            throw new IOException("Input story file was not found: " + input);
        }

        List<String> lines = Files.readAllLines(input, StandardCharsets.UTF_8);
        List<Section> sections = new ArrayList<Section>();
        Map<String, Integer> occurrenceCounts = new HashMap<String, Integer>();
        Section current = null;
        String currentChapter = "UNASSIGNED";

        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i);
            String trimmed = line.trim();
            Heading heading = identifyHeading(trimmed);
            if (heading != null) {
                if (current != null) {
                    current.endLine = i;
                    sections.add(current);
                }
                if ("CHAPTER".equals(heading.kind)) {
                    currentChapter = heading.title;
                }

                int occurrence = 1;
                Integer previous = occurrenceCounts.get(heading.sourceId);

                if (previous != null) {
                    occurrence = previous.intValue() + 1;
                }

                occurrenceCounts.put(heading.sourceId, Integer.valueOf(occurrence));
                current = new Section();
                current.sourceId = heading.sourceId;
                current.kind = heading.kind;
                current.title = heading.title;
                current.chapter = currentChapter;
                current.startLine = i + 1;
                current.endLine = i + 1;
                current.internalId = makeInternalId(heading.sourceId, occurrence);
            }

            if (current == null) {
                current = new Section();
                current.sourceId = "PREFACE";
                current.kind = "PREFACE";
                current.title = "Material before the first recognized heading";
                current.chapter = currentChapter;
                current.startLine = i + 1;
                current.internalId = "PREFACE__V01";
            }

            current.content.add(line);
            current.endLine = i + 1;
        }

        if (current != null) {
            sections.add(current);
        }

        if (sections.isEmpty()) {
                throw new IllegalArgumentException("The input file did not produce any sections.");
        }

        writeStoryFile(output, sections);
        writeReport(report, input, lines, sections, occurrenceCounts);

        System.out.println("Story conversion completed.");
        System.out.println("Source lines: " + lines.size());
        System.out.println("Sections created: " + sections.size());
        System.out.println("Structured story: " + output);
        System.out.println("Conversion report: " + report);
    }

    private static Heading identifyHeading(String line) {
        java.util.regex.Matcher matcher;
        matcher = java.util.regex.Pattern.compile(SCENE_PATTERN).matcher(line);
        if (matcher.matches()) {
            return heading(matcher.group(1), "SCENE", matcher.group(2));
        }

        matcher = java.util.regex.Pattern.compile(CHAPTER_PATTERN).matcher(line);
        if (matcher.matches()) {
            String title = matcher.group(1);
            String id = title.toUpperCase().replaceAll("[^A-Z0-9]+", "_").replaceAll("_+$", "");
            return heading(id, "CHAPTER", title);
        }

        matcher = java.util.regex.Pattern.compile(ENDING_PATTERN).matcher(line);
        if (matcher.matches()) {
            String sourceId = matcher.group(1).toUpperCase().replaceAll("[^A-Z0-9]+", "_").replaceAll("_+$", "");
            return heading(sourceId, "ENDING", matcher.group(1) + " — " + matcher.group(2));
        }

        matcher = java.util.regex.Pattern.compile(FINAL_SCENE_PATTERN).matcher(line);
        if (matcher.matches()) {
            return heading("FINAL_SCENE", "FINAL_SCENE", matcher.group(1));
        }

        matcher = java.util.regex.Pattern.compile(SUMMARY_PATTERN).matcher(line);
        if (matcher.matches()) {
            String title = matcher.group(1);
            String id = title.toUpperCase().replaceAll("[^A-Z0-9]+", "_").replaceAll("_+$", "");
            return heading(id, "ROUTE_SUMMARY", title);
        }
        return null;
    }

    private static Heading heading(String sourceId, String kind, String title) {
        Heading heading = new Heading();
        heading.sourceId = sourceId;
        heading.kind = kind;
        heading.title = title;
        return heading;
    }

    private static String makeInternalId(String sourceId, int occurrence) {
        String safeId = sourceId.toUpperCase().replaceAll("[^A-Z0-9_]+", "_").replaceAll("_+$", "");
        return safeId + "__V" + String.format("%02d", occurrence);
    }

    private static void writeStoryFile(Path output, List<Section> sections) throws IOException {
        createParentDirectories(output);
        try (BufferedWriter writer = Files.newBufferedWriter(output, StandardCharsets.UTF_8)) {
            writer.write("# WIRED ROOTS STRUCTURED STORY SOURCE");
            writer.newLine();
            writer.write("# Format version: 1");
            writer.newLine();
            writer.write("# Generated automatically from EntireStory.txt");
            writer.newLine();
            writer.write("# Source text is preserved line-for-line below.");
            writer.newLine();
            writer.newLine();
            for (Section section : sections) {
                writer.write("[SECTION]");
                writer.newLine();
                writeProperty(writer, "internalId", section.internalId);
                writeProperty(writer, "sourceId", section.sourceId);
                writeProperty(writer, "kind", section.kind);
                writeProperty(writer, "title", section.title);
                writeProperty(writer, "chapter", section.chapter);
                writeProperty(writer, "startLine", String.valueOf(section.startLine));
                writeProperty(writer, "endLine", String.valueOf(section.endLine));
                writeProperty(writer, "contentLines", String.valueOf(section.content.size()));
                writer.write("[CONTENT]");
                writer.newLine();

                for (String contentLine : section.content) {
                    writer.write("|");
                    writer.write(contentLine);
                    writer.newLine();
                }

                writer.write("[/CONTENT]");
                writer.newLine();
                writer.write("[/SECTION]");
                writer.newLine();
                writer.newLine();
            }
        }
    }

    private static void writeProperty(BufferedWriter writer, String key, String value)throws IOException {
        writer.write(key);
        writer.write("=");
        writer.write(value == null ? "" : value.replace("\n", " "));
        writer.newLine();
    }

    private static void writeReport(
            Path report,
            Path input,
            List<String> lines,
            List<Section> sections,
            Map<String, Integer> occurrenceCounts) throws IOException {

        createParentDirectories(report);

        int choicePrompts = 0;
        int letterOptions = 0;
        int numberedOptions = 0;
        int backgroundTags = 0;
        int spriteTags = 0;
        int gameStateTags = 0;

        for (String line : lines) {
            String trimmed = line.trim();

            if (trimmed.matches("^PLAYER (DIALOGUE )?CHOICE:$")) {
                choicePrompts++;
            }
            if (trimmed.matches("^[A-C]\\.\\s+.*$")) {
                letterOptions++;
            }
            if (trimmed.matches("^[1-3]\\.\\s+.*$")) {
                numberedOptions++;
            }
            if (trimmed.startsWith("[BACKGROUND:")) {
                backgroundTags++;
            }
            if (trimmed.startsWith("[SPRITE:")) {
                spriteTags++;
            }
            if (trimmed.startsWith("GAME STATE:")) {
                gameStateTags++;
            }
        }

        try (BufferedWriter writer = Files.newBufferedWriter(report, StandardCharsets.UTF_8)) {
            writer.write("WIRED ROOTS — STORY CONVERSION REPORT");
            writer.newLine();
            writer.write("====================================");
            writer.newLine();
            writer.newLine();
            writer.write("Input: " + input);
            writer.newLine();
            writer.write("Source lines: " + lines.size());
            writer.newLine();
            writer.write("Sections created: " + sections.size());
            writer.newLine();
            writer.write("Choice prompts detected: " + choicePrompts);
            writer.newLine();
            writer.write("Lettered option lines detected: " + letterOptions);
            writer.newLine();
            writer.write("Numbered option lines detected: " + numberedOptions);
            writer.newLine();
            writer.write("Background tags detected: " + backgroundTags);
            writer.newLine();
            writer.write("Sprite tags detected: " + spriteTags);
            writer.newLine();
            writer.write("Game-state tags detected: " + gameStateTags);
            writer.newLine();
            writer.newLine();
            writer.write("SECTION INDEX");
            writer.newLine();
            writer.write("-------------");
            writer.newLine();

            for (Section section : sections) {
                writer.write(
                        section.internalId + " | " +
                        section.kind + " | " +
                        section.title + " | lines " +
                        section.startLine + "-" + section.endLine);
                writer.newLine();
            }

            writer.newLine();
            writer.write("REPEATED SOURCE IDS");
            writer.newLine();
            writer.write("-------------------");
            writer.newLine();

            boolean foundDuplicate = false;
            for (Map.Entry<String, Integer> entry : occurrenceCounts.entrySet()) {
                if (entry.getValue().intValue() > 1) {
                    foundDuplicate = true;
                    writer.write(entry.getKey() + " appears " + entry.getValue() + " times.");
                    writer.newLine();
                }
            }

            if (!foundDuplicate) {
                writer.write("No repeated source IDs detected.");
                writer.newLine();
            }

            writer.newLine();
            writer.write("IMPORTANT");
            writer.newLine();
            writer.write("---------");
            writer.newLine();
            writer.write("This is a loss-preserving structural conversion.");
            writer.newLine();
            writer.write("It does not yet resolve route destinations, nested choices,");
            writer.newLine();
            writer.write("or game-state conditions. Those are handled in the next");
            writer.newLine();
            writer.write("implementation stage after this output is reviewed.");
            writer.newLine();
        }
    }

    private static void createParentDirectories(Path file) throws IOException {
        Path parent = file.getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
    }
}
