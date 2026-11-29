package wiredroots.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * One ordered instruction or piece of content inside a story section.
 *
 * The event model is deliberately separate from StoryNode. StoryNode remains
 * the model used by the currently working pilot and GameController.
 */
public class StoryEvent {

    public enum Type {
        HEADING,
        METADATA,
        BACKGROUND,
        SPRITE,
        NARRATION,
        DIALOGUE,
        CHOICE,
        BRANCH_OPTION,
        ACTION,
        TRANSITION,
        CONVERGENCE,
        STATE_BLOCK,
        STATE_CHANGE,
        CONDITION,
        ROUTE_MARKER,
        RAW
    }

    /**
     * A selectable option. A destination is null unless the source explicitly
     * provides one; the parser never invents a route target.
     */
    public static class ChoiceOption {
        private final String label;
        private final String text;
        private final String destinationSourceId;
        private final List<StoryEvent> consequences;

        public ChoiceOption(
                String label,
                String text,
                String destinationSourceId,
                List<StoryEvent> consequences) {
            this.label = label;
            this.text = text;
            this.destinationSourceId = destinationSourceId;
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

        public List<StoryEvent> getConsequences() {
            return Collections.unmodifiableList(consequences);
        }
    }

    private final Type type;
    private final String text;
    private final String speaker;
    private final String key;
    private final String value;
    private final String targetSourceId;
    private final int sourceLine;
    private final List<ChoiceOption> options;
    private final boolean branchMappingResolved;
    private String resolvedTargetInternalId;

    StoryEvent(
            Type type,
            String text,
            String speaker,
            String key,
            String value,
            String targetSourceId,
            int sourceLine,
            List<ChoiceOption> options,
            boolean branchMappingResolved) {
        this.type = type;
        this.text = text;
        this.speaker = speaker;
        this.key = key;
        this.value = value;
        this.targetSourceId = targetSourceId;
        this.sourceLine = sourceLine;
        this.options = new ArrayList<ChoiceOption>(options);
        this.branchMappingResolved = branchMappingResolved;
    }

    static StoryEvent simple(Type type, String text, int sourceLine) {
        return new StoryEvent(
                type, text, null, null, null, null,
                sourceLine, new ArrayList<ChoiceOption>(), false);
    }

    static StoryEvent value(Type type, String value, int sourceLine) {
        return new StoryEvent(
                type, value, null, null, value, null,
                sourceLine, new ArrayList<ChoiceOption>(), false);
    }

    static StoryEvent dialogue(
            Type type, String speaker, String text, int sourceLine) {
        return new StoryEvent(
                type, text, speaker, null, null, null,
                sourceLine, new ArrayList<ChoiceOption>(), false);
    }

    static StoryEvent metadata(String key, String value, int sourceLine) {
        return new StoryEvent(
                Type.METADATA, value, null, key, value, null,
                sourceLine, new ArrayList<ChoiceOption>(), false);
    }

    static StoryEvent stateChange(String key, String value, int sourceLine) {
        return new StoryEvent(
                Type.STATE_CHANGE, key + " = " + value, null, key, value, null,
                sourceLine, new ArrayList<ChoiceOption>(), false);
    }

    static StoryEvent transition(
            String text, String targetSourceId, int sourceLine) {
        return new StoryEvent(
                Type.TRANSITION, text, null, null, null, targetSourceId,
                sourceLine, new ArrayList<ChoiceOption>(), false);
    }

    static StoryEvent choice(
            String prompt,
            List<ChoiceOption> options,
            boolean branchMappingResolved,
            int sourceLine) {
        return new StoryEvent(
                Type.CHOICE, prompt, null, null, null, null,
                sourceLine, options, branchMappingResolved);
    }

    static StoryEvent branchOption(
            String label, String text, int sourceLine) {
        return new StoryEvent(
                Type.BRANCH_OPTION, text, null, label, null, null,
                sourceLine, new ArrayList<ChoiceOption>(), false);
    }

    public Type getType() {
        return type;
    }

    public String getText() {
        return text;
    }

    public String getSpeaker() {
        return speaker;
    }

    /** Used for metadata keys, game-state variable names, and option labels. */
    public String getKey() {
        return key;
    }

    /** Used for background/sprite descriptors and metadata/state values. */
    public String getValue() {
        return value;
    }

    public String getTargetSourceId() {
        return targetSourceId;
    }

    /**
     * Populated only when a source-ID target matches exactly one section.
     * Duplicate source IDs intentionally remain unresolved.
     */
    public String getResolvedTargetInternalId() {
        return resolvedTargetInternalId;
    }

    void setResolvedTargetInternalId(String id) {
        resolvedTargetInternalId = id;
    }

    public int getSourceLine() {
        return sourceLine;
    }

    public List<ChoiceOption> getOptions() {
        return Collections.unmodifiableList(options);
    }

    /**
     * True means the source supplied a simple option/consequence/convergence
     * structure. It does not mean the option's destination is known.
     */
    public boolean isBranchMappingResolved() {
        return branchMappingResolved;
    }
}
