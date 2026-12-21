# Phase 1 design note — dynamic plugin variation params in Mutate/Adjust panels

Status (2026-12-15, NOT verified — plain-shell sandbox down, no `mvn -B verify`
possible): design note only, no code changed. Implementer must build and run
`mvn -B verify` (expecting 27/27 green across 13 files) in a session with a
working shell before any of this counts as done.

## Gap (verified by reading this cycle)

- `paramlist` exists in exactly two places: `src/org/apophysis/thinletxml/editor.xml:726`
  (`panel name="paramlist"`) and `src/org/apophysis/Editor.java:1884`
  (`find("paramlist")`). Mutate/Adjust have no param section.
- Backend is ready: `src/org/apophysis/Variation.java:68-95`
  (`getNrParameters()` / `getParameterName(i)` via `pnames`; null means 0 params),
  and jar-loaded plugins register into the same `XForm` variation list, so plugin
  params flow through the same metadata calls as built-ins.
- Working pattern is Editor-only:
  - `Editor.java:1883-1912` `buildParameterList()` dynamically adds
    label+textfield pairs (`lblParameterN` / `txtParameterN`) for every
    variation x param, with `updateParameters()` as the `perform` handler.
  - `Editor.java:1916-1931` `updateParameterList()` greys out params whose
    variation weight is 0 for the selected triangle.
  - `Editor.java:1935-1957` `updateParameters()` parses fields back into
    `pvalues`, guarded on `selectedTriangle`.
- Mutate gap: `Mutate.java:124-141` `buildVariationMenu()` builds only the
  `cmbTrend` combobox of variation names; `mutate.xml` has canvases plus
  Speed/Trend/checkboxes and no param fields.
- Adjust gap: `adjust.xml` has Camera/Rendering/Gradient/Image-size tabs and no
  variation-param section at all.

## Proposed changes (implementer scope)

1. `mutate.xml`: add a param section (panel with a `name`, e.g. `mutParamlist`,
   columns=2) below the Speed/Trend controls, mirroring `editor.xml:726`.
2. `Mutate.java`: add `buildMutateParameterList()` + `updateMutateParameterList()`
   mirroring `Editor.java:1883-1931` (label `variation.getParameterName(j)`,
   names `lblMutParameterN` / `txtMutParameterN` to avoid colliding with the
   Editor `find()` namespace; `perform` handler parses back like
   `Editor.java:1935-1957`). Call build once at panel init and refresh on
   triangle/trend change.
3. `adjust.xml`: add a variation-params tab panel (same 2-column label+textfield
   pattern) so Adjust can configure params for the selected triangle.
4. Wiring: refresh equivalents of `updateParameterList()` on selected-triangle
   change in both panels; keep the UI Representation Rule (every new param gets
   a clear label + tooltip, per `ROADMAP.md` Phase 1).
5. No backend changes needed: reuse `XForm.getNrVariations()` /
   `XForm.getVariation(i)` / `variation.getNrParameters()` /
   `variation.getParameterName(j)` exactly as Editor does, so future `.jar`
   plugins appear automatically.

## Open design call (Robert)

- Whether Mutate params edit the live selected triangle (like Editor) or a
  per-preview mutant copy. This note assumes live-selected-triangle to match
  Editor; if Robert wants per-preview editing, the `perform` handler target
  changes and this note needs a revision before implementation.

## Test plan

- `mvn -B verify` expecting 27/27 green across 13 files (suite count verified
  by search 2026-12-15: 27 `@Test` hits, 13 files).
- Manual Thinlet check: open Mutate and Adjust panels, confirm param fields
  appear for a parameterized variation (e.g. PDJ, 4 params) and are greyed out
  when the variation weight is 0, matching Editor behavior.
