package wiredroots.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;

/**
 * Read-only route-analysis result built from EventStoryData.
 *
 * This class describes routes. It does not execute the story or change GameState.
 */
public class RouteManifest {
    /**
     * Identifies a source section without confusing its original ID with its
     * unique internal ID. Repeated source IDs can therefore have several variants.
     */
    public static class RouteSection {
        private final String internalId;
        private final String sourceId;
        private final String kind;
        private final String title;
        private final String chapter;
        private final int startLine;
        private final int endLine;

        RouteSection(StorySection section) {
            this.internalId = section.getInternalId();
            this.sourceId = section.getSourceId();
            this.kind = section.getKind();
            this.title = section.getTitle();
            this.chapter = section.getChapter();
            this.startLine = section.getStartLine();
            this.endLine = section.getEndLine();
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
    }

    public enum EdgeType {
        EXPLICIT_TRANSITION,
        CONDITIONAL_TRANSITION,
        CHOICE
    }

    public enum IssueType {
        MISSING_DESTINATION,
        AMBIGUOUS_DESTINATION,
        MISSING_DESTINATION_ID,
        UNRESOLVED_CHOICE_STRUCTURE,
        UNRESOLVED_CONDITION
    }

    public enum ConditionKind {
        STATE_CHECK,
        ROUTE_REQUIREMENT,
        DETAIL,
        RESULT
    }

    public static class RouteEdge {
        private final String fromInternalId;
        private final String targetSourceId;
        private final String targetInternalId;
        private final String targetReferenceText;
        private final EdgeType type;
        private final String choiceLabel;
        private final String choiceText;
        private final int sourceLine;
        private final List<String> conditionTexts;

        RouteEdge(
                String fromInternalId,
                String targetSourceId,
                String targetInternalId,
                String targetReferenceText,
                EdgeType type,
                String choiceLabel,
                String choiceText,
                int sourceLine,
                List<String> conditionTexts) {
            this.fromInternalId = fromInternalId;
            this.targetSourceId = targetSourceId;
            this.targetInternalId = targetInternalId;
            this.targetReferenceText = targetReferenceText;
            this.type = type;
            this.choiceLabel = choiceLabel;
            this.choiceText = choiceText;
            this.sourceLine = sourceLine;
            this.conditionTexts = new ArrayList<String>(conditionTexts);
        }

        public String getFromInternalId() {
            return fromInternalId;
        }

        public String getTargetSourceId() {
            return targetSourceId;
        }

        public String getTargetInternalId() {
            return targetInternalId;
        }

        public String getTargetReferenceText() {
            return targetReferenceText;
        }

        public EdgeType getType() {
            return type;
        }

        public String getChoiceLabel() {
            return choiceLabel;
        }

        public String getChoiceText() {
            return choiceText;
        }

        public int getSourceLine() {
            return sourceLine;
        }

        public List<String> getConditionTexts() {
            return Collections.unmodifiableList(conditionTexts);
        }

        public boolean isResolved() {
            return targetInternalId != null;
        }
    }

    public static class RouteOption {
        private final String label;
        private final String text;
        private final String destinationSourceId;
        private final String destinationInternalId;
        private final List<StoryEvent> consequences;

        RouteOption(
                String label,
                String text,
                String destinationSourceId,
                String destinationInternalId,
                List<StoryEvent> consequences) {
            this.label = label;
            this.text = text;
            this.destinationSourceId = destinationSourceId;
            this.destinationInternalId = destinationInternalId;
            this.consequences = new ArrayList<StoryEvent>(consequences);
        }

        public String getLabel() {
            return label;
        }

        public String getText() {
            return text;
        }

        public String getDestinationSourceId() {
            return destinationSourceId;
        }

        public String getDestinationInternalId() {
            return destinationInternalId;
        }

        public List<StoryEvent> getConsequences() {
            return Collections.unmodifiableList(consequences);
        }

        public boolean hasDestination() {
            return destinationSourceId != null && !destinationSourceId.trim().isEmpty();
        }

        public boolean isDestinationResolved() {
            return hasDestination() && destinationInternalId != null;
        }
    }

    public static class RouteChoice {
        private final String sectionInternalId;
        private final String prompt;
        private final int sourceLine;
        private final List<RouteOption> options;
        private final boolean sourceGroupingResolved;
        private final int convergenceLine;

        RouteChoice(
                String sectionInternalId,
                String prompt,
                int sourceLine,
                List<RouteOption> options,
                boolean sourceGroupingResolved,
                int convergenceLine) {
            this.sectionInternalId = sectionInternalId;
            this.prompt = prompt;
            this.sourceLine = sourceLine;
            this.options = new ArrayList<RouteOption>(options);
            this.sourceGroupingResolved = sourceGroupingResolved;
            this.convergenceLine = convergenceLine;
        }

        public String getSectionInternalId() {
            return sectionInternalId;
        }

        public String getPrompt() {
            return prompt;
        }

        public int getSourceLine() {
            return sourceLine;
        }

        public List<RouteOption> getOptions() {
            return Collections.unmodifiableList(options);
        }

        public boolean isSourceGroupingResolved() {
            return sourceGroupingResolved;
        }

        public int getConvergenceLine() {
            return convergenceLine;
        }

        public boolean hasExplicitConvergence() {
            return convergenceLine > 0;
        }
    }

    public static class RouteCondition {
        private final String sectionInternalId;
        private final String text;
        private final int sourceLine;
        private final ConditionKind kind;

        RouteCondition(
                String sectionInternalId,
                String text,
                int sourceLine,
                ConditionKind kind) {
            this.sectionInternalId = sectionInternalId;
            this.text = text;
            this.sourceLine = sourceLine;
            this.kind = kind;
        }

        public String getSectionInternalId() {
            return sectionInternalId;
        }

        public String getText() {
            return text;
        }

        public int getSourceLine() {
            return sourceLine;
        }

        public ConditionKind getKind() {
            return kind;
        }

        /**
         * Current source conditions are prose, not executable expressions.
         */
        public boolean isExecutable() {
            return false;
        }
    }

    public static class RouteStateChange {
        private final String sectionInternalId;
        private final String key;
        private final String value;
        private final int sourceLine;

        RouteStateChange(
                String sectionInternalId,
                String key,
                String value,
                int sourceLine) {
            this.sectionInternalId = sectionInternalId;
            this.key = key;
            this.value = value;
            this.sourceLine = sourceLine;
        }

        public String getSectionInternalId() {
            return sectionInternalId;
        }

        public String getKey() {
            return key;
        }

        public String getValue() {
            return value;
        }

        public int getSourceLine() {
            return sourceLine;
        }
    }

    public static class RouteIssue {
        private final IssueType type;
        private final String sectionInternalId;
        private final int sourceLine;
        private final String message;

        RouteIssue(
                IssueType type,
                String sectionInternalId,
                int sourceLine,
                String message) {
            this.type = type;
            this.sectionInternalId = sectionInternalId;
            this.sourceLine = sourceLine;
            this.message = message;
        }

        public IssueType getType() {
            return type;
        }

        public String getSectionInternalId() {
            return sectionInternalId;
        }

        public int getSourceLine() {
            return sourceLine;
        }

        public String getMessage() {
            return message;
        }
    }

    private final ArrayList<String> sectionOrder = new ArrayList<String>();
    private final HashMap<String, RouteSection> sectionsByInternalId =
            new HashMap<String, RouteSection>();
    private final ArrayList<RouteSection> sections = new ArrayList<RouteSection>();
    private final HashMap<String, ArrayList<String>> internalIdsBySourceId =
            new HashMap<String, ArrayList<String>>();
    private final HashMap<String, ArrayList<RouteEdge>> edgesBySection =
            new HashMap<String, ArrayList<RouteEdge>>();
    private final HashMap<String, ArrayList<RouteChoice>> choicesBySection =
            new HashMap<String, ArrayList<RouteChoice>>();
    private final HashMap<String, ArrayList<RouteCondition>> conditionsBySection =
            new HashMap<String, ArrayList<RouteCondition>>();
    private final HashMap<String, ArrayList<RouteStateChange>> stateChangesBySection =
            new HashMap<String, ArrayList<RouteStateChange>>();
    private final HashMap<String, ArrayList<StoryEvent>> unresolvedChoicesBySection =
            new HashMap<String, ArrayList<StoryEvent>>();
    private final HashMap<String, ArrayList<StoryEvent>> unresolvedBranchOptionsBySection =
            new HashMap<String, ArrayList<StoryEvent>>();
    private final HashMap<String, ArrayList<StoryEvent>> convergenceEventsBySection =
            new HashMap<String, ArrayList<StoryEvent>>();
    private final ArrayList<RouteIssue> issues = new ArrayList<RouteIssue>();

    void addSection(StorySection section) {
        if (section == null) {
            throw new IllegalArgumentException("Route section cannot be null.");
        }

        String internalId = section.getInternalId();
        if (internalId == null || internalId.trim().isEmpty()) {
            throw new IllegalArgumentException("Route section internal ID cannot be empty.");
        }
        if (sectionsByInternalId.containsKey(internalId)) {
            throw new IllegalArgumentException("Duplicate route section internal ID: " + internalId);
        }

        RouteSection routeSection = new RouteSection(section);
        sectionOrder.add(internalId);
        sections.add(routeSection);
        sectionsByInternalId.put(internalId, routeSection);
    }

    void addSourceVariant(String sourceId, String internalId) {
        if (sourceId == null || sourceId.trim().isEmpty()) {
            throw new IllegalArgumentException("Route section source ID cannot be empty.");
        }
        if (internalId == null || internalId.trim().isEmpty()) {
            throw new IllegalArgumentException("Route section internal ID cannot be empty.");
        }
        addToMap(internalIdsBySourceId, sourceId, internalId);
    }

    void addEdge(RouteEdge edge) {
        addToMap(edgesBySection, edge.getFromInternalId(), edge);
    }

    void addChoice(RouteChoice choice) {
        addToMap(choicesBySection, choice.getSectionInternalId(), choice);
    }

    void addCondition(RouteCondition condition) {
        addToMap(conditionsBySection, condition.getSectionInternalId(), condition);
    }

    void addStateChange(RouteStateChange change) {
        addToMap(stateChangesBySection, change.getSectionInternalId(), change);
    }

    void addUnresolvedChoice(String sectionInternalId, StoryEvent event) {
        addToMap(unresolvedChoicesBySection, sectionInternalId, event);
    }

    void addUnresolvedBranchOption(String sectionInternalId, StoryEvent event) {
        addToMap(unresolvedBranchOptionsBySection, sectionInternalId, event);
    }

    void addConvergence(String sectionInternalId, StoryEvent event) {
        addToMap(convergenceEventsBySection, sectionInternalId, event);
    }

    void addIssue(RouteIssue issue) {
        issues.add(issue);
    }

    public List<String> getSectionOrder() {
        return Collections.unmodifiableList(sectionOrder);
    }

    public List<RouteSection> getSections() {
        return Collections.unmodifiableList(sections);
    }

    public RouteSection getSection(String internalId) {
        return sectionsByInternalId.get(internalId);
    }

    /**
     * Returns every internal variant of an original source ID across the
     * complete parsed story, not only the chapter selected for this manifest.
     */
    public List<String> getInternalIdsBySourceId(String sourceId) {
        return readOnlyList(internalIdsBySourceId, sourceId);
    }

    public List<RouteEdge> getEdges(String sectionInternalId) {
        return readOnlyList(edgesBySection, sectionInternalId);
    }

    public List<RouteChoice> getChoices(String sectionInternalId) {
        return readOnlyList(choicesBySection, sectionInternalId);
    }

    public List<RouteCondition> getConditions(String sectionInternalId) {
        return readOnlyList(conditionsBySection, sectionInternalId);
    }

    public List<RouteStateChange> getStateChanges(String sectionInternalId) {
        return readOnlyList(stateChangesBySection, sectionInternalId);
    }

    public List<StoryEvent> getUnresolvedChoices(String sectionInternalId) {
        return readOnlyList(unresolvedChoicesBySection, sectionInternalId);
    }

    public List<StoryEvent> getUnresolvedBranchOptions(String sectionInternalId) {
        return readOnlyList(unresolvedBranchOptionsBySection, sectionInternalId);
    }

    public List<StoryEvent> getConvergenceEvents(String sectionInternalId) {
        return readOnlyList(convergenceEventsBySection, sectionInternalId);
    }

    public List<RouteIssue> getIssues() {
        return Collections.unmodifiableList(issues);
    }

    public boolean hasIssue(IssueType type) {
        for (RouteIssue issue : issues) {
            if (issue.getType() == type) {
                return true;
            }
        }
        return false;
    }

    private <T> void addToMap(
            HashMap<String, ArrayList<T>> map,
            String key,
            T value) {
        ArrayList<T> values = map.get(key);
        if (values == null) {
            values = new ArrayList<T>();
            map.put(key, values);
        }
        values.add(value);
    }

    private <T> List<T> readOnlyList(
            HashMap<String, ArrayList<T>> map,
            String key) {
        ArrayList<T> values = map.get(key);
        if (values == null) {
            return Collections.emptyList();
        }
        return Collections.unmodifiableList(values);
    }
}
