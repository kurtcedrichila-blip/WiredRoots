package wiredroots.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class StorySection {
    private final String internalId;
    private final String sourceId;
    private final String kind;
    private final String title;
    private final String chapter;
    private final int startLine;
    private final int endLine;
    private final int declaredContentLines;
    private final List<String> rawContentLines = new ArrayList<String>();
    private final List<StoryEvent> events = new ArrayList<StoryEvent>();
    private final List<String> warnings = new ArrayList<String>();

    StorySection(
            String internalId,
            String sourceId,
            String kind,
            String title,
            String chapter,
            int startLine,
            int endLine,
            int declaredContentLines) {
        this.internalId = internalId;
        this.sourceId = sourceId;
        this.kind = kind;
        this.title = title;
        this.chapter = chapter;
        this.startLine = startLine;
        this.endLine = endLine;
        this.declaredContentLines = declaredContentLines;
    }

    void addRawContentLine(String line) {
        rawContentLines.add(line);
    }

    void addEvent(StoryEvent event) {
        if (event != null) {
            events.add(event);
        }
    }

    void addWarning(String warning) {
        warnings.add(warning);
    }

    public String getInternalId() {
        return internalId;
    }
    public String getSourceId() {
        return sourceId;
    }
    public String getKind() {
        return kind;
    }
    public String getTitle() {
        return title;
    }
    public String getChapter() {
        return chapter;
    }
    public int getStartLine() {
        return startLine;
    }
    public int getEndLine() {
        return endLine;
    }
    public int getDeclaredContentLines() {
        return declaredContentLines;
    }
    public List<String> getRawContentLines() {
        return Collections.unmodifiableList(rawContentLines);
    }
    public List<StoryEvent> getEvents() {
        return Collections.unmodifiableList(events);
    }
    public List<String> getWarnings() {
        return Collections.unmodifiableList(warnings);
    }
}