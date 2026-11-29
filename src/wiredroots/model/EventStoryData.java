package wiredroots.model;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

/**
 * Parsed story sections, indexed by unique internal ID.
 * A second index preserves repeated source IDs without overwriting variants.
 */
public class EventStoryData {
    private final HashMap<String, StorySection> sectionsByInternalId =
            new HashMap<String, StorySection>();
    private final HashMap<String, ArrayList<StorySection>> sectionsBySourceId =
            new HashMap<String, ArrayList<StorySection>>();
    private final ArrayList<StorySection> orderedSections =
            new ArrayList<StorySection>();

    void addSection(StorySection section) {
        if (section == null) {
            throw new IllegalArgumentException("Story section cannot be null.");
        }

        String internalId = section.getInternalId();
        if (internalId == null || internalId.trim().isEmpty()) {
            throw new IllegalArgumentException("Section internal ID cannot be empty.");
        }
        if (sectionsByInternalId.containsKey(internalId)) {
            throw new IllegalArgumentException(
                    "Duplicate section internal ID: " + internalId);
        }

        sectionsByInternalId.put(internalId, section);
        orderedSections.add(section);

        String sourceId = section.getSourceId();
        ArrayList<StorySection> matches = sectionsBySourceId.get(sourceId);
        if (matches == null) {
            matches = new ArrayList<StorySection>();
            sectionsBySourceId.put(sourceId, matches);
        }
        matches.add(section);
    }

    public StorySection getSection(String internalId) {
        return sectionsByInternalId.get(internalId);
    }

    public boolean hasSection(String internalId) {
        return sectionsByInternalId.containsKey(internalId);
    }

    public int getSectionCount() {
        return sectionsByInternalId.size();
    }

    public ArrayList<StorySection> getAllSections() {
        return new ArrayList<StorySection>(orderedSections);
    }

    /**
     * Returns every variant with this source ID. Never silently chooses one.
     */
    public ArrayList<StorySection> getSectionsBySourceId(String sourceId) {
        ArrayList<StorySection> matches = sectionsBySourceId.get(sourceId);
        if (matches == null) {
            return new ArrayList<StorySection>();
        }
        return new ArrayList<StorySection>(matches);
    }

    public int getTotalEventCount() {
        int count = 0;
        for (StorySection section : orderedSections) {
            count += countEvents(section.getEvents());
        }
        return count;
    }

    private int countEvents(List<StoryEvent> events) {
        int count = 0;
        for (StoryEvent event : events) {
            count++;
            for (StoryEvent.ChoiceOption option : event.getOptions()) {
                count += countEvents(option.getConsequences());
            }
        }
        return count;
    }

    /**
     * Checks only explicit transition references found in the source.
     * Missing targets are reported. Repeated source IDs are reported as
     * ambiguous and are not automatically connected to a variant.
     */
    public ArrayList<String> validateExplicitDestinations() {
        ArrayList<String> issues = new ArrayList<String>();

        for (StorySection section : orderedSections) {
            validateEvents(section, section.getEvents(), issues);
        }

        return issues;
    }

    private void validateEvents(
            StorySection owner,
            List<StoryEvent> events,
            ArrayList<String> issues) {
        for (StoryEvent event : events) {
            String target = event.getTargetSourceId();
            if (target != null && !target.isEmpty()) {
                ArrayList<StorySection> matches = getSectionsBySourceId(target);

                if (matches.isEmpty()) {
                    issues.add("Missing destination '" + target + "' from section '"
                            + owner.getInternalId() + "' at source line "
                            + event.getSourceLine() + ".");
                } else if (matches.size() > 1) {
                    StringBuilder variants = new StringBuilder();
                    for (int i = 0; i < matches.size(); i++) {
                        if (i > 0) {
                            variants.append(", ");
                        }
                        variants.append(matches.get(i).getInternalId());
                    }
                    issues.add("Ambiguous destination '" + target + "' from section '"
                            + owner.getInternalId() + "' at source line "
                            + event.getSourceLine() + ". Matches: " + variants + ".");
                } else {
                    event.setResolvedTargetInternalId(
                            matches.get(0).getInternalId());
                }
            }

            for (StoryEvent.ChoiceOption option : event.getOptions()) {
                String optionTarget = option.getDestinationSourceId();
                if (optionTarget != null && !optionTarget.isEmpty()) {
                    ArrayList<StorySection> matches =
                            getSectionsBySourceId(optionTarget);
                    if (matches.isEmpty()) {
                        issues.add("Missing choice destination '" + optionTarget
                                + "' in section '" + owner.getInternalId() + "'.");
                    } else if (matches.size() > 1) {
                        issues.add("Ambiguous choice destination '" + optionTarget
                                + "' in section '" + owner.getInternalId() + "'.");
                    }
                }
                validateEvents(owner, option.getConsequences(), issues);
            }
        }
    }
}
