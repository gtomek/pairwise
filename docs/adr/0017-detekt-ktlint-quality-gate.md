# ADR-0017: Gate quality with detekt and the ktlint ruleset

- **Status:** Accepted
- **Recorded:** 2026-11-29
- **Decided:** 2026-11-14
- **Deciders:** gtomek
- **Supersedes:** —
- **Superseded by:** —

## Context

The project is a multi-module Kotlin Multiplatform build with many source sets: common, Android,
iOS, JVM, JS, Wasm, tests, and generated Compose resource accessors. It needs formatting and static
analysis that understand all of those, run as ordinary Gradle tasks, and can be enforced in CI.

Android lint covers Android-specific issues but not formatting or common Kotlin style. A standalone
ktlint setup would format code but not run detekt's correctness and complexity rules. Spotless can
orchestrate formatting but adds another layer.

The codebase also has pre-existing findings. A new tool either fails immediately on all of them or
records them in baselines so only new issues block the build.

## Decision

We will use detekt 2.x with the ktlint ruleset as the single Kotlin formatting and static-analysis
gate.

- Every module applies `dev.detekt`; the root build configures it uniformly.
- `buildUponDefaultConfig = true` layers `config/detekt/detekt.yml` on detekt's defaults.
- The ktlint ruleset ships as a separate `detektPlugins` dependency
  (`detekt-rules-ktlint-wrapper`) and is configured with `code_style = intellij_idea` and the same
  120-character line limit as the rest of the project.
- Compose-specific exemptions are declared in the config (PascalCase composables, long composables,
  magic numbers in previews) rather than suppressed file by file.
- detekt 2 registers one task per Kotlin source set in KMP modules. Each task gets its own baseline
  file (`baseline-<module>-<sourceset>.xml`) so concurrent baseline generation cannot race. The
  aggregate `detekt`/`detektBaseline` tasks depend on the per-source-set tasks.
- Generated sources under `build/generated` are excluded after the project is evaluated, because
  the Compose plugin registers them late and source-root exclusion patterns cannot see the prefix.
- `./gradlew detekt -PdetektAutoCorrect=true` fixes ktlint formatting in place; the normal task only
  reports.
- CI runs `./gradlew detekt` and Android lint as separate steps and uploads both reports on failure.

## Considered alternatives

- **Standalone ktlint.** Good formatting, but no detekt rules and a second tool/configuration. detekt
  can host ktlint rules directly.
- **Spotless.** Excellent multi-language formatting orchestration, but it is another plugin and
  another configuration model; the project only needs Kotlin formatting.
- **Android lint only.** Catches Android issues but not common Kotlin style or complexity, and does
  not cover the iOS, JVM, JS, or Wasm source sets.
- **No baselines; fix everything first.** Cleaner in theory, but it would block the tooling
  adoption on a large unrelated cleanup. Baselines let new code be held to the standard immediately.
- **Per-file `@Suppress` instead of config-level exemptions.** More precise but noisy; composables
  legitimately need different naming and complexity limits from ordinary functions.

## Consequences

**Positive**

- One tool covers formatting and static analysis for every Kotlin source set.
- Auto-correct makes formatting fixes cheap and keeps diffs mechanical.
- Baselines let the team adopt the gate without a flag day while still failing new violations.
- CI and local runs use the same tasks, so a failure is reproducible.
- Generated Compose resources do not pollute the report.

**Negative**

- detekt 2 is still an alpha line. Rule behavior, task names, and the ktlint wrapper can change
  between releases.
- Per-source-set baselines are numerous and can drift. Regenerating them is a deliberate act that
  can hide new findings if reviewed carelessly.
- The KMP task/baseline wiring is non-obvious and lives in the root build script; changing it
  requires understanding detekt 2's source-set model.
- Excluding generated sources after evaluation is a workaround for a late-registering plugin, not a
  stable public API.
- Formatting and analysis are coupled to detekt's release cadence.

**Neutral / follow-ups**

- Review baseline changes in code review; a baseline diff is a signal, not noise.
- When detekt 2 stabilizes, re-check the task/baseline wiring and remove workarounds that are no
  longer needed.

## Confirmation

- `./gradlew detekt` passes locally and in CI.
- `config/detekt/detekt.yml` contains only deviations from detekt's defaults, with comments.
- `config/detekt/baseline-*.xml` files exist per module and source set.
- `.github/workflows/ci.yml` runs detekt and Android lint and uploads reports on failure.
- `./gradlew detekt -PdetektAutoCorrect=true` applies ktlint fixes.

## References

- [detekt](https://detekt.dev/)
- [ktlint rules in detekt](https://detekt.dev/docs/rules/formatting/)
- [ADR-0016](0016-jvm-first-testing-strategy.md)
- `build.gradle.kts` (root detekt block), `config/detekt/`
- `.github/workflows/ci.yml`
