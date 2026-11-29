# Milestone 3 — Chapter 1 Route Manifest

## Scope and safety boundary

This manifest was built from the current `milestone-2-event-parser` branch and the committed source artifacts:

- `assets/story/EntireStory.txt`
- `assets/story/EntireStory.story`
- `assets/story/StoryConversionReport.txt`

The complete story and conversion outputs remain unchanged. The manifest is an analysis layer over `EventStoryData`; it does not change the launcher, Swing window, pilot loader, existing controller, or `GameState`.

**Important distinction:** the section order below is the order in which the author wrote the sections. It is not automatically treated as a sequence of executable transitions. An edge record is created only when the source contains an explicit navigation directive or a choice option contains a destination reference. The edge is considered resolved only when that reference matches exactly one internal section ID.

## Chapter 1 section index

The conversion report identifies these ten scene sections in Chapter 1:

| Source ID | Internal ID | Source lines | Title |
|---|---|---:|---|
| S01 | `S01__V01` | 14–34 | Select Protagonist |
| S02 | `S02__V01` | 35–65 | Arrival in San Isidro |
| S03 | `S03__V01` | 66–115 | Reunion with Mika |
| S04 | `S04__V01` | 116–177 | How Do You Respond to Mika? |
| S10 | `S10__V01` | 178–224 | The Town Meeting |
| S11 | `S11__V01` | 225–255 | Project Presentation |
| S12 | `S12__V01` | 256–322 | Whom Do You Approach After the Presentation? |
| S13 | `S13__V01` | 323–356 | Mika Notices Something |
| S14 | `S14__V01` | 357–386 | The Unusual Document |
| S15 | `S15__V01` | 387–411 | Chapter 1 End |

The source-order list is therefore:

`S01__V01, S02__V01, S03__V01, S04__V01, S10__V01, S11__V01, S12__V01, S13__V01, S14__V01, S15__V01`

Chapter 1 contains **14 player-choice prompts**. Only one inter-section route edge is explicitly named: `S10__V01 → S11__V01`. The source-order list is useful for inspection and reporting only; it does not create automatic edges.

## Choice inventory

| Section | Choice structure | Consequences | Convergence / destination |
|---|---|---|---|
| S01 | Male protagonist / Female protagonist | No separate response block or destination is specified for either option | No explicit convergence marker; unresolved |
| S02 | A: familiar town; B: missed the town; C: wonder what changed | Each option has its own protagonist response | Explicit `[All choices converge.]`; no section destination |
| S03 | A: college kept protagonist busy; B: teasing Mika; C: needed a break | Each option has its own protagonist response | Explicit convergence; no section destination |
| S04, prompt 1 | A: ask about local concerns; B: ask who supports the project; C: dismiss the topic | Each option has its own dialogue sequence | Explicit convergence |
| S04, prompt 2 | A: might attend; B: ask whether Mika is going; C: see what happens | Each option has its own dialogue sequence | Explicit convergence |
| S10 | A: meeting is a big deal; B: surprised by turnout; C: listen first | Each option has its own protagonist response | Explicit convergence |
| S11 | A: presentation sounds promising; B: not convinced; C: hear other perspectives | Each option has its own protagonist response | Explicit convergence |
| S12 | Outer choice: talk to Elias / Adrian / Mayor; each branch contains a second dialogue-choice prompt with three numbered questions | The three outer branches have distinct character dialogue. The inner prompts say each option has a different response, but the source does not provide clearly delimited response text for each numbered option | One final `[ALL ROUTES CONVERGE]`; all four prompts remain unresolved |
| S13 | A: ask why report was not mentioned; B: ask what it contained; C: check for it | Each option has its own response | Explicit convergence |
| S14 | A: maybe another document; B: why not included; C: take note | Each option has its own response | Explicit convergence |
| S15 | A: investigate; B: unsure what to believe; C: vacation became an investigation | Each option has its own response | Explicit convergence |

### S12 nested-choice warning

S12 contains four choice prompts in total: one outer prompt and three nested dialogue prompts. It contains twelve visible option lines: three outer options and nine numbered question options.

The event parser groups the final Mayor question prompt because the global `[ALL ROUTES CONVERGE]` marker follows it and no later prompt interrupts it. That grouping is structurally unsafe: the convergence belongs to the enclosing Elias/Adrian/Mayor route block, not necessarily to the Mayor's numbered question alone. The route-manifest builder therefore detects that it is still inside an unresolved outer choice and demotes that apparent flat group. It keeps the visible Mayor option labels/text but does not trust their consequences or create destinations.

The phrase `[Each option receives a different response.]` is not followed by nine distinct response blocks. Instead, each character branch has a shared response passage. The manifest therefore does not claim which numbered question owns which response and does not invent destinations for Elias, Adrian, or the Mayor branches.

## Explicit transitions and progression

| From | Source instruction | Manifest result |
|---|---|---|
| S10 | `[SCREEN TRANSITION TO S11]` | Resolved edge: `S10__V01 → S11__V01` |
| S01 | `[SCREEN TRANSITION]`, `[FADE TO BLACK]` | Presentation cues only; no destination |
| S02 | `[SCREEN TRANSITION]` | Presentation cue only; no destination |
| S04 | `[SCREEN FADES TO BLACK]` | Presentation cue only; no destination |
| S15 | `[SCREEN FADES TO BLACK]` and `END OF CHAPTER 1` | Chapter-ending presentation; no next-section destination |

No other Chapter 1 section contains an explicit destination ID. In particular, the manifest does not infer S01→S02, S02→S03, S03→S04, S04→S10, S11→S12, S12→S13, S13→S14, or S14→S15 merely from source order.

## Game state and conditions

Chapter 1 contains no parsed `STATE_CHANGE` or `CONDITION` events. The protagonist selection and personality choices do not name game-state keys or assignments in this chapter.

The complete source contains 29 assignment lines across 11 keys: `independentVerification`, `cooperation`, `publicSupport`, `credibility`, `credibleNegotiation`, `publicRecords`, `evidenceGathered`, `investigationConclusion`, `documentedEvidence`, `verifiedFindings`, and `unsupportedAccusations`. Values include `true`, `false`, `partial`, `increased`, `divided`, `limited`, `inconclusive`, `damaged`, and `weak`; one assignment also uses the compound value `false (support withdrawn)`. A future state model must therefore not assume every variable is a boolean.

Route requirements are written as bullet lists and prose under markers such as `[GAME STATE CHECK]` and `<NEUTRAL ROUTE CONDITION>`. The manifest preserves them as non-executable condition records. The existing `GameState` still stores evidence and decisions in lists; these new assignment values are not yet wired into it.

A condition block is associated with a following transition only when the condition marker/text block is immediately followed by that transition in the parsed event stream. Even then, the edge remains non-executable until its destination and condition grammar are defined.

## Repeated IDs and ambiguous references

Chapter 1 has no repeated scene source IDs. The complete story does contain repeated source IDs, including:

- `S41` — 6 variants
- `S43`, `S44`, and `S45` — 4 variants each
- `S50` — 5 variants
- `S51` — 5 variants
- `S52`, `S53`, and `S54` — 4 variants each
- `TRAP_ENDING` — 6 variants

A transition such as `[CONTINUE TO S43]` cannot safely select one of the four S43 variants. It is reported as ambiguous and remains unresolved. The builder never picks the first match.

The source also contains a reference such as `[CONTINUE TO TRAP ENDING: A VOICE WITHOUT PROOF]`. The current parser's target pattern recognizes numbered scene IDs, not this ending label. The manifest records the navigation instruction as lacking a parseable destination ID; no ending alias is guessed.

### Whole-story destination-reference audit

Across the complete structured source, 34 `CONTINUE TO`, `CONTINUE:`, or `TRANSITION TO` references were found:

- **4 references resolve uniquely:** S11, S42D, S51B, and S53A.
- **27 references are ambiguous:** S43 (9 references), S52 (8), S54 (7), S51A (2), and S44 (1).
- **3 references have no parseable numbered destination:** all point textually to the Trap Ending “A Voice Without Proof.”

There are also **7 `[SCENE TRANSITION]` markers with no destination ID**. The builder records these as missing destination identifiers. These counts describe source references, not successful playable routes; only a story-author mapping can safely disambiguate the repeated variants and ending aliases.

## Route-manifest architecture

The implementation adds two classes:

- `RouteManifest` — stores Chapter 1 section metadata (unique internal ID, original source ID, kind, title, chapter, and source line span), route edges, choices/options and their consequences, convergence markers, state changes, condition records, and unresolved issues.
- `RouteManifestBuilder` — reads `EventStoryData`, keeps a complete source-ID-to-internal-ID index for all 110 sections, resolves a source ID only when exactly one section matches, and records missing or ambiguous references.

The manifest uses `HashMap<String, ArrayList<...>>` indexes for per-section lookups and for repeated source-ID variants. An `ArrayList` separately preserves Chapter 1 source order because a `HashMap` does not guarantee iteration order. This means the Chapter 1 manifest can still report all four internal variants of a later `S43` reference without adding those later sections to Chapter 1's section sequence. Returned collections are read-only views or copies. The builder does not mutate the source story.

Edge types are:

- `EXPLICIT_TRANSITION` — a source transition with a resolvable or unresolved destination reference.
- `CONDITIONAL_TRANSITION` — a transition immediately following an explicit source condition block; its conditions remain descriptive text.
- `CHOICE` — a choice option with an explicit destination supplied by the model.

A choice with no safe grouping is retained as an unresolved prompt plus its original `BRANCH_OPTION` events. If the parser groups a prompt while it is still inside an unresolved outer choice, the builder demotes that group: it preserves visible labels/text but discards the untrusted consequence association from the executable manifest. A convergence marker is recorded separately. This preserves nested choices rather than flattening them.

## Files added

- `src/wiredroots/model/RouteManifest.java`
- `src/wiredroots/model/RouteManifestBuilder.java`
- `tests/RouteManifestTest.java`
- `docs/Milestone3_Chapter1_RouteManifest.md`

The CI workflow was also updated to execute `RouteManifestTest` after compilation and the event-parser regression test.

No existing parser, pilot, controller, GUI, or story-source file is replaced.

## Validation tests

`RouteManifestTest` covers:

1. Chapter 1 source-order inventory.
2. No automatic edge inferred from adjacent sections.
3. Choice options and option-specific consequences.
4. Explicit convergence markers.
5. S10→S11 explicit transition resolution.
6. S12 nested-choice preservation, including the parser's apparent final flat group.
7. Absence of Chapter 1 state changes/conditions.
8. Resolution of a choice-specific destination when supplied by the model.
9. State-change and prose-condition preservation.
10. Conditional transition classification without condition evaluation.
11. Missing destination source ID.
12. Missing destination identifier.
13. Ambiguous repeated source ID.

The existing `EventStoryLoaderTest` and `StoryLoaderTest` remain part of the CI regression suite. The launcher continues to use `Chapter1_Pilot.story`.
