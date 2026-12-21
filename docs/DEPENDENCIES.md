# Dependencies

Managed via Maven (`pom.xml`, Java 8 target). No manual jar downloads needed.

- Rhino `org.mozilla:rhino:1.7.14` (compile scope): JavaScript engine for
  user scripting (`JSTransform.java`, `JSFlame.java`, `Script.java`,
  `ScriptConverter.java`, `ScriptRenderer.java`). Pinned deliberately:
  migrating to GraalVM/Nashorn would break legacy user scripts that rely on
  deep `Context.enter()` bindings, and would drop Java 8 compatibility.
  See `docs/SCRIPTING_DELTA_REPORT.md`. Do not upgrade without Robert's call.
- Thinlet (bundled, in-tree): GUI library under `src/com/thinlet/Thinlet.java`
  with layouts in `src/org/apophysis/thinletxml/`. Not a Maven artifact;
  maintained as repo source.
- JUnit `junit:junit:4.13.2` (test scope): 13 test files (27 `@Test`
  methods) in `src/test/java/org/apophysis/` plus the
  `src/test/resources/test.flame` fixture. Run with `mvn -B verify`.
  VERIFIED 2026-12-20, live re-verified 2026-12-21 (27/27 green).

Build/packaging plugins (Maven Central, versions in `pom.xml`):
`maven-compiler-plugin`, `maven-assembly-plugin` (fat `jar-with-dependencies`,
main class `org.apophysis.Apophysis`), `maven-jar-plugin` (also stamps
`apophysis-j-version` into the jar manifest). The `release` profile adds
`maven-source-plugin`, `maven-javadoc-plugin`, `maven-gpg-plugin`, and
`nexus-staging-maven-plugin` for OSSRH deployment (see
`.github/workflows/deploy.yml`, `docs/DEPLOY.md`).

Legacy note: the old Ant `lib/rhino.jar` pull task is gone. The Ant build
(`build.xml`, `build.properties`) was deleted in v2.10.20; use
`mvn clean install` / `mvn clean package` per `README`.
