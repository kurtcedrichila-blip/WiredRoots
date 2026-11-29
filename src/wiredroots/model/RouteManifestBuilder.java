package wiredroots.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Builds a route-analysis manifest without changing the parsed story or controller.
 */
public final class RouteManifestBuilder {

    private RouteManifestBuilder() {
    }

    /**
     * Builds a manifest for all non-chapter-heading sections assigned to chapterName.
     * The returned source order is informational; it is not converted into route edges.
     */
    public static RouteManifest buildChapter(
            EventStoryData data,
            String chapterName) {
        if (data == null) {
            throw new IllegalArgumentException("Event story data cannot be null.");
        }
        if (chapterName == null || chapterName.trim().isEmpty()) {
            throw new IllegalArgumentException("Chapter name cannot be empty.");
        }

        RouteManifest manifest = new RouteManifest();

        for (StorySection section : data.getAllSections()) {
            // Keep the complete source-ID index so repeated variants outside
            // this chapter are still visible when a destination is resolved.
            manifest.addSourceVariant(
                    section.getSourceId(),
                    section.getInternalId());

            if (!chapterName.equals(section.getChapter())) {
                continue;
            }
            if ("CHAPTER".equalsIgnoreCase(section.getKind())) {
                continue;
            }

            manifest.addSection(section);
            buildSection(data, section, manifest);
        }

        return manifest;
    }

    private static void buildSection(
            EventStoryData data,
            StorySection section,
            RouteManifest manifest) {
        List<StoryEvent> events = section.getEvents();
        ArrayList<String> pendingConditionTexts = new ArrayList<String>();
        boolean pendingConditionBlock = false;
        boolean insideUnresolvedChoiceBlock = false;

        for (int i = 0; i < events.size(); i++) {
            StoryEvent event = events.get(i);
            StoryEvent.Type type = event.getType();

            if (type == StoryEvent.Type.CHOICE) {
                pendingConditionTexts.clear();
                pendingConditionBlock = false;

                /*
                 * The parser can recognize the final prompt inside a nested block as
                 * a flat choice because it sees the outer convergence marker next.
                 * Once an outer choice is unresolved, do not trust later grouped
                 * prompts until that outer block reaches its convergence marker.
                 */
                boolean nestedOrAmbiguous =
                        insideUnresolvedChoiceBlock
                        || !event.isBranchMappingResolved();

                if (event.getOptions().isEmpty()) {
                    manifest.addChoice(new RouteManifest.RouteChoice(
                            section.getInternalId(),
                            event.getText(),
                            event.getSourceLine(),
                            new ArrayList<RouteManifest.RouteOption>(),
                            false,
                            -1));
                    manifest.addUnresolvedChoice(section.getInternalId(), event);
                    manifest.addIssue(new RouteManifest.RouteIssue(
                            RouteManifest.IssueType.UNRESOLVED_CHOICE_STRUCTURE,
                            section.getInternalId(),
                            event.getSourceLine(),
                            "Choice prompt has no safely grouped options. Preserve its raw branch-option events for author review."));
                    insideUnresolvedChoiceBlock = true;
                    continue;
                }

                if (nestedOrAmbiguous) {
                    ArrayList<RouteManifest.RouteOption> visibleOptions =
                            new ArrayList<RouteManifest.RouteOption>();

                    for (StoryEvent.ChoiceOption option : event.getOptions()) {
                        // Keep option labels/text, but do not trust consequence grouping
                        // or create route edges while an outer choice remains unresolved.
                        visibleOptions.add(new RouteManifest.RouteOption(
                                option.getLabel(),
                                option.getText(),
                                null,
                                null,
                                new ArrayList<StoryEvent>()));
                    }

                    manifest.addChoice(new RouteManifest.RouteChoice(
                            section.getInternalId(),
                            event.getText(),
                            event.getSourceLine(),
                            visibleOptions,
                            false,
                            -1));
                    manifest.addUnresolvedChoice(section.getInternalId(), event);
                    manifest.addIssue(new RouteManifest.RouteIssue(
                            RouteManifest.IssueType.UNRESOLVED_CHOICE_STRUCTURE,
                            section.getInternalId(),
                            event.getSourceLine(),
                            "Choice appears inside an unresolved outer choice block. Its apparent option/consequence grouping is not accepted as an independent route."));
                    insideUnresolvedChoiceBlock = true;
                    continue;
                }

                int convergenceLine = -1;
                if (i + 1 < events.size()
                        && events.get(i + 1).getType() == StoryEvent.Type.CONVERGENCE) {
                    convergenceLine = events.get(i + 1).getSourceLine();
                }

                ArrayList<RouteManifest.RouteOption> routeOptions =
                        new ArrayList<RouteManifest.RouteOption>();

                for (StoryEvent.ChoiceOption option : event.getOptions()) {
                    String targetSourceId = nonEmpty(option.getDestinationSourceId());
                    String targetInternalId = null;

                    if (targetSourceId != null) {
                        targetInternalId = resolveDestination(
                                data,
                                section,
                                targetSourceId,
                                event.getSourceLine(),
                                "choice option " + option.getLabel(),
                                manifest);
                        manifest.addEdge(new RouteManifest.RouteEdge(
                                section.getInternalId(),
                                targetSourceId,
                                targetInternalId,
                                option.getText(),
                                RouteManifest.EdgeType.CHOICE,
                                option.getLabel(),
                                option.getText(),
                                event.getSourceLine(),
                                new ArrayList<String>()));
                    }

                    routeOptions.add(new RouteManifest.RouteOption(
                            option.getLabel(),
                            option.getText(),
                            targetSourceId,
                            targetInternalId,
                            option.getConsequences()));
                }

                manifest.addChoice(new RouteManifest.RouteChoice(
                        section.getInternalId(),
                        event.getText(),
                        event.getSourceLine(),
                        routeOptions,
                        true,
                        convergenceLine));
                continue;
            }

            if (type == StoryEvent.Type.BRANCH_OPTION) {
                manifest.addUnresolvedBranchOption(section.getInternalId(), event);
                continue;
            }

            if (type == StoryEvent.Type.CONVERGENCE) {
                manifest.addConvergence(section.getInternalId(), event);
                insideUnresolvedChoiceBlock = false;
                continue;
            }

            if (type == StoryEvent.Type.CONDITION) {
                RouteManifest.ConditionKind kind = classifyCondition(event.getText());
                manifest.addCondition(new RouteManifest.RouteCondition(
                        section.getInternalId(),
                        event.getText(),
                        event.getSourceLine(),
                        kind));

                if (kind == RouteManifest.ConditionKind.STATE_CHECK
                        || kind == RouteManifest.ConditionKind.ROUTE_REQUIREMENT) {
                    if (!pendingConditionBlock) {
                        pendingConditionTexts.clear();
                    }
                    pendingConditionBlock = true;
                    pendingConditionTexts.add(event.getText());
                    manifest.addIssue(new RouteManifest.RouteIssue(
                            RouteManifest.IssueType.UNRESOLVED_CONDITION,
                            section.getInternalId(),
                            event.getSourceLine(),
                            "Condition is preserved as source text; no executable boolean expression or comparison rules are defined."));
                } else if (pendingConditionBlock) {
                    pendingConditionTexts.add(event.getText());
                }
                continue;
            }

            if (type == StoryEvent.Type.TRANSITION) {
                String targetSourceId = nonEmpty(event.getTargetSourceId());
                boolean navigationTransition =
                        targetSourceId != null || isNavigationDirective(event.getText());

                if (navigationTransition) {
                    RouteManifest.EdgeType edgeType = pendingConditionBlock
                            ? RouteManifest.EdgeType.CONDITIONAL_TRANSITION
                            : RouteManifest.EdgeType.EXPLICIT_TRANSITION;

                    String targetInternalId = null;
                    if (targetSourceId != null) {
                        targetInternalId = resolveDestination(
                                data,
                                section,
                                targetSourceId,
                                event.getSourceLine(),
                                "transition",
                                manifest);
                    } else {
                        manifest.addIssue(new RouteManifest.RouteIssue(
                                RouteManifest.IssueType.MISSING_DESTINATION_ID,
                                section.getInternalId(),
                                event.getSourceLine(),
                                "Navigation transition has no parseable destination: " + event.getText()));
                    }

                    manifest.addEdge(new RouteManifest.RouteEdge(
                            section.getInternalId(),
                            targetSourceId,
                            targetInternalId,
                            event.getText(),
                            edgeType,
                            null,
                            null,
                            event.getSourceLine(),
                            pendingConditionBlock
                                    ? pendingConditionTexts
                                    : new ArrayList<String>()));
                }

                pendingConditionTexts.clear();
                pendingConditionBlock = false;
                continue;
            }

            if (type == StoryEvent.Type.STATE_CHANGE) {
                manifest.addStateChange(new RouteManifest.RouteStateChange(
                        section.getInternalId(),
                        event.getKey(),
                        event.getValue(),
                        event.getSourceLine()));
            }

            // A condition block is associated with a transition only when the
            // source places the transition directly after that block.
            pendingConditionTexts.clear();
            pendingConditionBlock = false;
        }
    }

    private static String resolveDestination(
            EventStoryData data,
            StorySection owner,
            String targetSourceId,
            int sourceLine,
            String referenceType,
            RouteManifest manifest) {
        ArrayList<StorySection> matches = data.getSectionsBySourceId(targetSourceId);

        if (matches.isEmpty()) {
            manifest.addIssue(new RouteManifest.RouteIssue(
                    RouteManifest.IssueType.MISSING_DESTINATION,
                    owner.getInternalId(),
                    sourceLine,
                    "Missing " + referenceType + " destination '" + targetSourceId
                    + "' from section '" + owner.getInternalId() + "'."));
            return null;
        }

        if (matches.size() > 1) {
            StringBuilder variants = new StringBuilder();
            for (int i = 0; i < matches.size(); i++) {
                if (i > 0) {
                    variants.append(", ");
                }
                variants.append(matches.get(i).getInternalId());
            }

            manifest.addIssue(new RouteManifest.RouteIssue(
                    RouteManifest.IssueType.AMBIGUOUS_DESTINATION,
                    owner.getInternalId(),
                    sourceLine,
                    "Ambiguous " + referenceType + " destination '" + targetSourceId
                    + "' from section '" + owner.getInternalId()
                    + "'. Matches: " + variants + "."));
            return null;
        }

        return matches.get(0).getInternalId();
    }

    private static RouteManifest.ConditionKind classifyCondition(String text) {
        String trimmed = text == null ? "" : text.trim();
        String upper = trimmed.toUpperCase(Locale.ROOT);

        if ("[GAME STATE CHECK]".equals(upper)) {
            return RouteManifest.ConditionKind.STATE_CHECK;
        }
        if (trimmed.startsWith("<") && upper.contains("CONDITION")) {
            return RouteManifest.ConditionKind.ROUTE_REQUIREMENT;
        }
        if (upper.startsWith("RESULT:")
                || (trimmed.startsWith("<") && upper.contains("RESULT"))) {
            return RouteManifest.ConditionKind.RESULT;
        }
        return RouteManifest.ConditionKind.DETAIL;
    }

    private static boolean isNavigationDirective(String text) {
        if (text == null) {
            return false;
        }

        String upper = text.toUpperCase(Locale.ROOT);
        return upper.contains("CONTINUE TO")
                || upper.contains("TRANSITION TO")
                || upper.contains("SCENE TRANSITION")
                || upper.startsWith("[CONTINUE:");
    }

    private static String nonEmpty(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        return value.trim();
    }
}
