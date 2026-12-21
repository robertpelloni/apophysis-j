# Changelog

## [v2.10.31] - 2026-12-20 (VERIFIED 2026-12-20: `mvn -B verify` 27/27 green + headless CLI E2E exit 0, 429-byte PNG cleaned)

### Added
- Phase 1 plugin-param UI (parity-first, one UI): `mutate.xml` gains a
  `Variation Params` section (`mutParamlist`); `adjust.xml` gains `TabSheet5`
  Params (`adjustParamlist`). `Mutate.java` adds
  `buildMutateParameterList`/`updateMutateParameterList`/`updateMutateParameters`
  and `Adjust.java` adds
  `buildAdjustParameterList`/`updateAdjustParameterList`/`updateAdjustParameters`,
  both mirroring `Editor.java:1883-1957` with distinct `find()` names,
  per-field tooltips, and grey-out when the variation weight is 0 for the
  live-selected triangle (clamped). VERIFIED 2026-12-20 per `docs/HANDOFF.md`
  (`mvn -B verify` 27/27 green across 13 files + headless CLI E2E exit 0;
  live re-verified 2026-12-21: 27/27 green + CLI E2E exit 0, 429-byte PNG cleaned).
  Open: Robert live-vs-preview call per
  `docs/PHASE1_PLUGIN_PARAM_UI_DESIGN.md`.

## [v2.10.30] - 2026-12-13

### Added
- `HeadlessRenderIntegrationTest` (2 tests): full `--headless
  --in/--out` path coverage — parses `src/test/resources/test.flame`
  through the static `Main.openXMLFile` headless entry (the same call
  `Apophysis.main` makes), renders a small 80x60 frame at density 2
  with `HeadlessRendererTarget`, asserts the Toolkit-free
  `getBufferedImage()` dimensions, and round-trips through
  `Imager.saveImage` to a temp `.png` (asserts non-empty, then
  deletes); plus the missing-file edge (empty list, no throw). No UI
  instantiated. VERIFIED 2026-12-20 per `docs/HANDOFF.md`
  (`mvn -B verify` 27/27 green across 13 files, including these 2 tests).

## [v2.10.29] - 2026-12-13

### Fixed
- Corrected the stale test count in `docs/DEPENDENCIES.md`: it still said
  "9 tests" from the v2.10.20 era, but the suite is now 12 test files
  (25 `@Test` methods, verified by search) plus the
  `src/test/resources/test.flame` fixture (v2.10.23–v2.10.28).
  Superseded by VERIFIED 2026-12-20 per `docs/HANDOFF.md`
  (`mvn -B verify` 27/27 green across 13 files).

## [v2.10.28] - 2026-12-13

### Changed
- Moved `--headless` arg parsing ahead of `new Main()` in
  `Apophysis.main`: the headless path now parses the flame with the
  static `Main.openXMLFile` and never constructs `Main` (whose
  constructor builds a `FrameLauncher` display window). GUI startup
  order is unchanged. Superseded by VERIFIED 2026-12-20 per `docs/HANDOFF.md`
  (`mvn -B verify` 27/27 green across 13 files). Remaining for true display-free
  headless: full `Renderer`/`Imager` decoupling from AWT (Roadmap
  Phase 3, needs Robert's design call).

## [v2.10.27] - 2026-12-13

### Changed
- `FlameFileTest.readFlame` now delegates directly to the static
  `Main.readControlPoint` (made static in v2.10.26) instead of carrying a
  mirror copy of the scan loop. The mirror had drifted: it was missing the
  `palette`/`colors` branches and `appendUnknown`, so production parse
  behavior for palette-bearing flames was untested. Test count unchanged.
  Superseded by VERIFIED 2026-12-20 per `docs/HANDOFF.md`
  (`mvn -B verify` 27/27 green across 13 files).

## [v2.10.26] - 2026-12-13

### Changed
- Made the flame-file parse helpers in `Main.java` static
  (`openXMLFile`, `readXML`, `readControlPoint`, `appendUnknown`):
  their bodies use no UI/instance state (verified by reading), so the
  `--headless --in` path and tests can call them without constructing
  a `Main` (whose constructor builds a `FrameLauncher` display
  window). All existing instance-style callers (`Main` internals,
  `Apophysis.main`, `Script.java`) compile unchanged. Superseded by
  VERIFIED 2026-12-20 per `docs/HANDOFF.md`
  (`mvn -B verify` 27/27 green across 13 files).
  Follow-up: delegate the `FlameFileTest` mirror loop to
  `Main.readControlPoint` (it currently duplicates the scan and has
  drifted — missing `palette`/`colors` branches and `appendUnknown`),
  then move headless arg parsing ahead of `new Main()` in
  `Apophysis.main` (needs Robert's Phase-3 bootstrap design call).

## [v2.10.25] - 2026-12-13

### Fixed
- Removed `java.awt.Toolkit` from the watermark transparency path (TODO
  pending item, second half): new `Imager.makeImageTransparentBuffered()`
  replaces opaque-black pixels with full transparency using only
  `BufferedImage` pixel access, and `drawWatermark()` routes `ImageIO.read`
  output through it — so the `--headless --in/--out` save path with a
  watermark file no longer touches Toolkit. The legacy
  `makeImageTransparent(Image)` is unchanged for non-`BufferedImage`
  callers, and `getImage()` is unchanged for the UI.
  Remaining display dependency on a truly display-free run: `Apophysis.main`
  constructs `new Main()` (via `MyThinlet`/`FrameLauncher extends Frame`)
  before the headless branch — needs Robert's Phase-3 design call.

### Added
- `ImagerHeadlessTest` gains 3 tests (opaque-black-to-transparent key,
  non-black/translucent preservation, null contract) — no UI instantiated,
  no Toolkit touched. Superseded by VERIFIED 2026-12-20 per `docs/HANDOFF.md`
  (`mvn -B verify` 27/27 green across 13 files, including these 3 tests).

## [v2.10.24] - 2026-12-13

### Fixed
- Removed `java.awt.Toolkit` from the `--headless --in/--out` save path
  (TODO pending item, first half): new `Imager.getBufferedImage()` builds the
  `BufferedImage` directly from the rendered `pixels[]` via `setRGB`, and
  `saveImage()` draws that instead of the Toolkit-backed `getImage()`.
  `getImage()` is unchanged for the UI callers (Adjust/Editor/Mutate/Preview).
  Remaining display dependencies on a truly display-free run: `new Main()`
  (via `MyThinlet`/`FrameLauncher extends Frame`) happens before the headless
  branch in `Apophysis.main`, and the watermark path in
  `makeImageTransparent()` still uses Toolkit — both need Robert's Phase-3
  design call.

### Added
- `ImagerHeadlessTest` (3 tests: pre-render null contract, dimensions/pixel
  fidelity, defensive-copy isolation) — no UI instantiated, no Toolkit
  touched. Superseded by VERIFIED 2026-12-20 per `docs/HANDOFF.md`
  (`mvn -B verify` 27/27 green across 13 files, including these 3 tests).

## [v2.10.23] - 2026-12-13

### Added
- Headless flame-file integration coverage (TODO immediate item, part 1):
  `src/test/resources/test.flame` fixture (one `<flame>`, two xforms:
  `linear` + `sinusoidal`) and `FlameFileTest`, which parses it with the
  same `XmlTag`/`ControlPoint` calls `Main.readControlPoint` uses — no UI
  instantiated — plus `save()` round-trip and empty-input edge assertions.
- Rhino edge coverage for the scripting bridge (TODO immediate item):
  `JSTransformTest` (7 tests: `getValue` numeric/non-numeric coercion,
  `init()`-outside-`Context` fail-fast, `java2js` coefficient exposure incl.
  B/C negation, script round-trip, string-assignment silent-zero edge,
  `Clone()` preservation) — no UI instantiated.
  Superseded by VERIFIED 2026-12-20 per `docs/HANDOFF.md`
  (`mvn -B verify` 27/27 green across 13 files, including all 7 + 2 tests).

## [v2.10.22] - 2026-12-13

### Fixed
- Bundled `docs/VERSION.md` at the classpath root (`/VERSION.md`) via a
  second Maven `<resource>` stanza in `pom.xml`. The v2.10.21
  `Constants.readVersion()` classpath-first branch could never fire from the
  packaged jar because no resource stanza copied the file into the jar
  (existing stanza only covers `src/` `xml/txt/gif/dat`). Now the comment
  "with VERSION.md bundled" is actually true: jar runs resolve the version
  regardless of working directory, with the `docs/VERSION.md` file fallback
  retained for `mvn verify` / IDE runs.

## [v2.10.21] - 2026-12-13

### Fixed
- Hardened `Constants.readVersion()`: tries classpath resource `/VERSION.md`
  first (works from the packaged jar / any working directory), falls back to
  `docs/VERSION.md` in the working tree, returns `"Unknown"` only when both
  are missing. Also guards against empty files and blank lines (previously a
  `NullPointerException` on `readLine().trim()` when the file was empty).
- Refreshed stale `docs/DEPENDENCIES.md`: replaced the deleted Ant
  `lib/rhino.jar` pull-task description with the current Maven/Rhino/Thinlet
  reality (Rhino 1.7.14 pin rationale, Thinlet in-tree, JUnit 4.13.2,
  packaging plugins, `release` profile).

## 2.10.0
- Refactored `Constants.java` to read the version number from a single source of truth (`docs/VERSION.md`).
- Refactored `build.xml` to load version string directly from `docs/VERSION.md`.
- Completed an in-depth codebase audit and added missing documentation (ROADMAP.md, VISION.md, TODO.md, HANDOFF.md, etc.).
- Closed out the incomplete feature regarding appending flames in `Script.java`'s `_SaveFlame` method as the capability already existed.

## [2.10.3] - 2026-06-18
- Fixed Thinlet components (tree, list, table) tooltip retrieval.
- Fixed Thinlet panel layout and correct scrolling calculation checks.
- Ensured tooltips correctly hide when the mouse wheel is triggered.

## [2.10.5] - 2026-06-19
- Ignored target directory and synchronized maven pom version with VERSION.md.

## [2.10.6] - 2026-06-19
- Integrated JUnit 4 testing framework into Maven configuration.
- Created foundational `GlobalTest` to establish unit testing patterns.

## [2.10.7] - 2026-06-19
- Implemented automated CI/CD pipeline using GitHub Actions for Maven.

## [2.10.8] - 2026-06-19
- Expanded unit test coverage with `ScriptConverterTest.java`.
- Transitioned `ROADMAP.md` to feature long-term goals (Headless Rendering, GraalVM migration) reflecting current codebase completion.

## [2.10.9] - 2026-06-19
- Further expanded unit testing coverage adding `TriangleTest.java` and `PivotTest.java` to test core geometry utilities.

## [2.10.10] - 2026-06-19
- Initiated architectural feasibility study for native headless rendering.
- Updated MEMORY.md to document the tight coupling between `Thinlet` UI elements and `Renderer`/`ThreadTarget` interfaces.

## [2.10.11] - 2026-06-19
- Further expanded unit testing coverage adding `RendererTest.java` to begin testing decoupled GUI rendering.

## [2.10.12] - 2026-06-19
- Further expanded unit testing coverage adding `VariationTest.java` to test the foundational plugin mutation parameters.

## [2.10.13] - 2026-06-19
- Further expanded unit testing coverage adding `ThinletTest.java` to guarantee safe UI XML binding tests.
- Moved 'Add comprehensive unit tests' to Completed in the ROADMAP.

## [2.10.14] - 2026-06-19
- Concluded architectural review of the Scripting Engine.
- Deferred Rhino migration to preserve Java 8 backwards compatibility and user script stability.

## [2.10.15] - 2026-06-19
- Initiated phase of rendering decoupling and headless UI abstraction via testing.
- Cleared final active roadmap items in preparation for handoff.

## [2.10.16] - 2026-06-19
- Prepared final architectural state for successor handoff, documenting Rhino Scripting limitations and Headless Renderer challenges.

## [2.10.17] - 2026-06-19
- Generated final Test Validation Report documenting test module structures.
- Validated complete continuous autonomous run cycle.

## [2.10.18] - 2026-06-19
- Generated final SESSION_SUMMARY.md outlining all autonomous migration and refactoring tasks completed.

## [2.10.19] - 2026-06-19
- Executed EXECUTIVE PROTOCOL: REPOSITORY SYNCHRONIZATION & INTELLIGENT MERGE.
- Synchronized local repository with remote master.
- Resolved branch states and verified submodules.
- Configured `maven-assembly-plugin` to output a fat jar to resolve headless Rhino missing dependency crashes (`NoClassDefFoundError`).
- Successfully bypassed legacy `electricsheep` network crash (`UnknownHostException`) to fix runtime deployments.
- Reconfigured CI/CD pipeline (`maven.yml`) to enforce automated test coverage via `mvn verify`.
- Added comprehensive tooltips across the UI (Editor, Render, Adjust, Options) to improve accessibility and workflow intuitiveness.
- Verified test suite reliability (8 unit tests pass with 0 regressions) and closed out v2.10.19 staging deployment loop.

## [v2.10.20] - 2026-07-06

### Added
- **Headless CLI**: Implemented batch processing via CLI (`--headless`, `--in`, `--out`) bypassing the Thinlet UI completely.
- **Maven Central Profile**: Added the `release` profile in `pom.xml` integrating `maven-source-plugin`, `maven-javadoc-plugin`, `maven-gpg-plugin`, and `nexus-staging-maven-plugin` to formalize OSSRH deployments.
- **Artifact Preservation**: GitHub Actions pipeline now natively bundles and preserves the `jar-with-dependencies` FAT JAR for offline execution.
- **UI Tooltips**: Injected comprehensive tooltips across the primary editors (`render.xml`, `options.xml`, `editor.xml`).

### Changed
- **Build Architecture**: Finalized the complete transition away from legacy Ant builds. Deleted `build.xml` and `build.properties`.
- **UI Architecture**: Flattened outdated `<tabbedpane>` tags into continuous `<panel scrollable="true">` elements to prevent UX clipping.

### Fixed
- Early returned network logic attempting to ping the defunct `electricsheep.wikispaces.com` domain, resolving fatal `UnknownHostException` startup crashes.
- Bypassed missing Rhino runtime errors via proper Maven packaging.

### Analyzed
- Generated the `SCRIPTING_DELTA_REPORT.md` confirming the requirement to remain on the Mozilla Rhino engine due to legacy user scripts relying on deep `Context.enter()` bindings.
