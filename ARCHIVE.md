# ARCHIVE — apophysis-j as a Reference Module

**Status: ARCHIVED REFERENCE MODULE** (converted 2026-12-08, workspace v1.0.97).

This repository is no longer under active development. It is kept as the
**canonical reference** for the Apophysis-J formula and rendering sources that
have been ingested into JWildfire. Do not add features here; fix or extend the
live implementations in JWildfire instead.

## Why this repo was converted

The workspace plan (bobsaver `IDEAS.md`) called for deprecating the standalone
repo once **100% of the formulas were ingested into JWildfire** and converting
it into an archive/reference module to reduce maintenance overhead. That
ingest completed on 2026-12-08 (v1.0.75): all **41 of 41** formula plugins
were accounted for — 38 shared exact names, and the 3 near-covered names
resolved by direct source comparison (table below).

## Where the live code lives now

- **Formula implementations:** JWildfire `src/org/jwildfire/create/tina/variation/*Func.java`,
  registered in `VariationFuncList.java` (the single registration point).
- **Ingest evidence and the full 41-formula mapping:** JWildfire root
  `APOPHYSIS_MAPPING.md` (evidence-graded, verified from source).
- **Rendering/fractal pipeline:** JWildfire's own flame renderer (this repo's
  renderer was a reference port, not a dependency).

## Formula dispositions for the 3 near-covered names (settled v1.0.75)

| Apophysis | JWildfire near-coverage | Disposition |
| --- | --- | --- |
| **Moebius** | `mobius`, `mobiusn`, `mobius3dwithinverse`, `mobiusdragon3d`, `mobiq`, `mobiqn`, `dc_moebiuslog`, `prepostmobius` | **Covered (superset), not ingested.** `MobiusFunc` implements the standard complex map z→(az+b)/(cz+d) with full complex coefficients (8 real params; the real-coefficient case is the strict subset). The apophysis-j 4-param transcription deviates from the standard map (`fpx` uses `−a·y·d2` where the standard has `+`; `fpy` uses `a·x·b·d2` where the standard has `(a·x+b)·d2`) — port bugs, not a variant worth reproducing. |
| **Secant** | `secant2` | **Gap → INGESTED as `SecantFunc`.** `Secant2Func`'s own comment calls it a "fixed version of secant"; the original formula (x' += w·x; y' += 1/cos(w·\|z\|)) was missing and was ported faithfully with a contract test. |
| **Move** | `shift`, `hypershift`, affine pre/post translation | **Covered by the affine transform, not ingested.** `Move(x,y)` is exactly the additive translation weight·(x,y) = the xform's post-affine translation (postX = w·x, postY = w·y). Documented for preset conversion tooling. |

## What is preserved here (the reference value)

- `plugins/org/apophysis/plugins/*Variation.java` — the original Java formula
  ports (41), the source of record for the ingest evidence.
- `src/org/apophysis/variations/` — the core variation/transform sources.
- `src/help/` — the original help documentation (parameter semantics).
- `docs/` — this repo's own development record.

## If this project is ever revived

1. Check `APOPHYSIS_MAPPING.md` first: anything "ingested" must be fixed in
   JWildfire, not here.
2. The build is Maven (`pom.xml`); the last milestone was v2.10.20 (headless
   mode, UI integration, Maven deployment).
3. The GitHub "Archive repository" flag is an owner action; this document is
   the in-repo half of the conversion.
