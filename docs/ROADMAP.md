# ROADMAP

## Completed
- **v2.10.20 Release**: Configured Maven Central (`pom.xml` release profile, GPG signing, javadoc generation, fat jar artifacts).
- **Headless Rendering**: Implemented CLI batch processing (`--headless`, `--in`, `--out`).
- **UI Modernization**: Flattened tabbed panes into scrolling panels; added tooltips.
- **Build Migration**: Migrated from Ant to Maven (`pom.xml`).
- **Scripting Engine**: Audited Rhino dependency (`JSTransform.java`, `Context.enter()`); retained for legacy script compatibility.

## In Progress
- **Plugin Architecture Modernization**

## Major Long-Term Plans

### Phase 1: Advanced Plugin UI Integration
- Dynamically expose variation formulas loaded from `.jar` plugins in the `Thinlet` GUI (`mutate.xml`, `adjust.xml`).
- Implement UI forms to configure advanced parameters for custom plugins loaded via `URLClassLoader` in `XForm.java`.
- **UI Representation Rule Compliance**: Ensure every new backend plugin feature is strictly wired to the frontend with clear labels, detailed tooltips, and interactive forms.
- Status (v2.10.31, VERIFIED 2026-12-20: `mvn -B verify` 27/27 green, plus headless CLI E2E exit 0 with 429-byte PNG round-trip, temp file cleaned; static re-check 2026-12-21 via search/read confirms 27 `@Test` across 13 files, 21 thinletxml panels, `mutParamlist` in `mutate.xml:138`/`Mutate.java:172-284` and `adjustParamlist` in `adjust.xml:473`/`Adjust.java:185-289`, both live-triangle clamped with labels+tooltips+grey-out; live re-verified 2026-12-21: `mvn -B verify` 27/27 green + CLI E2E exit 0): `mutate.xml`/`Mutate.java` (`mutParamlist`) and `adjust.xml`/`Adjust.java` (`adjustParamlist`) mirror `Editor.java:1883-1957`; see `docs/PHASE1_PLUGIN_PARAM_UI_DESIGN.md`. Open: Robert live-vs-preview call.

### Phase 2: Integration Testing & Headless Coverage
- Expand the headless batch processing coverage.
- Write robust integration tests that load standard `test.flame` XML files, run the mathematical variations headlessly, and verify the numeric integrity of the resulting coordinate permutations.
  - Status (v2.10.30, VERIFIED 2026-12-20: `mvn -B verify` 27/27 green; live `java -jar --headless --in/--out` E2E exit 0, 429-byte PNG, cleaned): `HeadlessRenderIntegrationTest` (2 tests) covers the `--headless --in/--out` path via static `Main.openXMLFile` + small-frame render + `saveImage` round-trip plus the missing-file edge.
- Increase unit test coverage for the Rhino javascript translation layer in `JSTransform`.
  - Status (v2.10.30, VERIFIED 2026-12-20: `mvn -B verify` 27/27 green): `JSTransformTest` (7 tests) covers `getValue` numeric/non-numeric coercion, `init()`-outside-`Context` fail-fast, `java2js` coefficient exposure, script round-trip, string-assignment silent-zero edge, and `Clone()` preservation.

### Phase 3: Headless Image Rendering Implementation
- Abstract the `Imager` and `Renderer` classes entirely from the `java.awt.Toolkit` dependencies where possible.
- Currently, `HeadlessRendererTarget` enables processing, but the actual image generation (PNG/JPG exports) still heavily hooks into `BufferedImage` and AWT threads. Decouple these processes to allow scalable native rendering on cloud infrastructure without requiring `xvfb-run`.
- Gap audit 2026-12-21 (static, live build blocked by shell sandbox): `Imager.java:440`/`616` Toolkit-free `getBufferedImage()` present, `XForm.java:366` `URLClassLoader` plugin path present, `Mutate.java:172`/`Adjust.java:185` param lists present; full `Renderer`/`Imager` AWT decoupling still open (needs Robert design call).
