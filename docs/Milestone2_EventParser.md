# Milestone 2 — Event-based story parser

## What was added

The new parser reads `assets/story/EntireStory.story`, the loss-preserving
section format produced by `StoryConverter`. It does not modify
`EntireStory.txt`, `EntireStory.story`, the conversion report, or the existing
pilot loader.

New Java files:

- `src/wiredroots/model/StoryEvent.java` — typed event and choice-option model.
- `src/wiredroots/model/StorySection.java` — section metadata, original content
  lines, parsed events, and parser warnings.
- `src/wiredroots/model/EventStoryData.java` — HashMap indexes by unique
  internal ID and by possibly repeated source ID.
- `src/wiredroots/model/EventStoryLoader.java` — parser for the converted
  `[SECTION]` format.
- `tests/EventStoryLoaderTest.java` — parser regression tests.

## Event types

The event model currently recognizes:

- `BACKGROUND` and `SPRITE`
- `NARRATION` and `DIALOGUE`
- `CHOICE` and `BRANCH_OPTION`
- `ACTION`, `HEADING`, and `METADATA`
- `TRANSITION` and `CONVERGENCE`
- `STATE_BLOCK`, `STATE_CHANGE`, and `CONDITION`
- `ROUTE_MARKER` and `RAW`

Unrecognized lines remain available in each section's original content and are
also represented as `RAW` events. This keeps the parser inspectable without
discarding script material.

## Choice and route handling

A flat choice block is grouped into one `CHOICE` event only when the source
contains multiple same-level options and an explicit convergence marker. The
dialogue/actions between each option and the next option are stored as that
option's consequences.

Nested or otherwise unclear choice blocks are not guessed. The parser records
the prompt and branch-option lines separately and adds a warning to the owning
section. Choice destinations remain null unless a later source format provides
an explicit destination.

Transitions such as `[CONTINUE TO S43]` are recognized as explicit source-ID
references. A target is resolved to an internal ID only when exactly one
section has that source ID. Repeated targets such as `S43` are reported as
ambiguous; the parser does not select a variant based on file order.

Game-state assignments such as `cooperation = true` become `STATE_CHANGE`
events. Route/game-state checks become `CONDITION` events. The parser does not
yet evaluate those conditions or mutate the existing `GameState`.

## Compatibility boundary

The existing `StoryNode`, `StoryData`, `StoryLoader`, `GameController`,
`GameState`, `GameWindow`, and `WiredRoots` launcher are intentionally
unchanged. The launcher continues to load `Chapter1_Pilot.story`.

This separation is deliberate: the current Swing window displays one dialogue
block per `StoryNode`, while the new parser produces an ordered event stream.
The next integration milestone must teach the controller/view how to consume
that stream before switching the launcher to the complete story.

## Test commands (PowerShell)

Run from the repository root:

```powershell
$files = Get-ChildItem -Path src,tests -Recurse -Filter *.java | ForEach-Object { $_.FullName }
javac -encoding UTF-8 -d out $files
java -cp out wiredroots.model.EventStoryLoaderTest
java -cp out wiredroots.model.StoryLoaderTest
```

The new parser test checks all 110 sections, S02/S03 event parsing and
choice-specific responses, repeated S41 variants, a game-state assignment, and
an invalid explicit destination. The existing pilot test continues to cover
automatic progression, player choice, branch convergence, duplicate IDs, and
invalid destinations in the working scene-based controller.

## Known source ambiguities

The source still does not provide a complete executable route graph:

1. Many choice blocks do not name a destination scene.
2. Some nested choices say that each option has a different response but do
   not consistently delimit or label each response.
3. Repeated source IDs (including S41, S43, S44, S45, S50–S54, and endings)
   represent route-specific variants. A reference to a source ID alone may
   match multiple internal IDs.
4. Game-state checks are written as descriptive bullet lists or prose
   conditions, not as a consistent boolean expression grammar.
5. Text such as `CONTINUE TO S43` may still be ambiguous when several S43
   variants exist.

These require story-author decisions or an explicit route manifest before the
full story can safely become playable.
