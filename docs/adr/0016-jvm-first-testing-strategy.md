# ADR-0016: Use a JVM-first test strategy with thin device suites

- **Status:** Accepted
- **Recorded:** 2026-11-29
- **Decided:** 2026-11-14
- **Deciders:** gtomek
- **Supersedes:** —
- **Superseded by:** —

## Context

The app has shared Kotlin/Compose code, an Android-only widget module, a web build, and an iOS
extension. A test strategy has to balance speed, determinism, and platform fidelity.

Running every Compose UI test on an Android emulator is slow and flaky, especially in CI. Running
none gives up interaction coverage for the screens. The shared module already has a JVM target for
desktop, and Compose for Desktop can host the same composables in a test scene. Android host tests
with Robolectric can cover resource-backed and `SharedPreferences` behavior without a device; in
practice the current Robolectric suite lives in `androidWidget`.

The project also has platform-specific code that only a real device or simulator can exercise:
the Android widget receiver/configuration flow and the iOS WidgetKit extension.

## Decision

We will test from the fastest host outward, and keep device/instrumentation suites thin.

| Suite | Where it runs | What it covers |
|---|---|---|
| Domain and repository unit tests | `commonTest` + `MockEngine` | Board building, chart windows, stats, error mapping, API mapping |
| Shared Compose UI tests | `:shared:jvmTest` on the desktop runner | Screen semantics, navigation, sheet commit wiring, previews |
| Shared Android host task | `:shared:testAndroidHostTest` | Runs in CI but currently has no dedicated test sources; widget-specific tests live in `androidWidget` |
| Android widget unit tests | `:androidWidget:testDebugUnitTest` (Robolectric for Glance content) | Widget content, preference parsing, snapshot cache |
| Web tests | `:shared:wasmJsTest` / `:shared:jsTest` | Shared behavior on both web targets |
| iOS tests | `:shared:iosSimulatorArm64Test` | Shared behavior on the simulator |
| Android instrumentation | `:androidApp:connectedDebugAndroidTest`, `:androidWidget:connectedDebugAndroidTest` | Launch paths, deep links, widget configuration |
| iOS widget tests | `PairwiseWidgetTests` scheme in Xcode | Swift widget formatter |

JVM-backed test tasks pin the locale to `en-US` so number and date assertions are deterministic
regardless of the developer machine. `TranslationParityTest` runs on the JVM and reads the Compose
resource XML directly.

CI runs the host suites, detekt/lint, the Android build, the instrumentation suite on an API 35
emulator, and the iOS simulator build plus widget tests. The instrumentation job is currently
non-blocking because one launch test uses the real network.

## Considered alternatives

- **Run all UI tests on an Android emulator.** Highest Android fidelity, but slow, resource-heavy,
  and prone to emulator flakes in CI. It also would not cover the shared screen logic on desktop,
  iOS, or web.
- **Use screenshot tests as the primary UI check.** Valuable for visual regressions, but they need
  baselines per platform and are brittle while the design is moving. The project has no screenshot
  test harness yet.
- **Skip shared UI tests and rely on manual checks.** Cheap initially, but the navigation, sheet
  commit wiring, and screen states would have no automated coverage.
- **Use Robolectric for everything Android, including instrumentation paths.** Robolectric cannot
  exercise the real launcher, widget host, or process boundaries; the thin instrumentation suite
  exists for those.
- **Add a KMP UI-test framework.** Compose Multiplatform's test APIs plus the JVM test target
  already cover the shared screens; a second framework would duplicate the setup.

## Consequences

**Positive**

- The bulk of the suite runs quickly on the JVM and gives fast feedback locally and in CI.
- UI tests exercise the real Compose runtime and the shared screen functions, not a mock.
- The Glance content test uses Robolectric; widget preference parsing and snapshot encoding are
  plain JVM tests.
- The instrumentation suite stays small enough to debug when it fails.
- Locale pinning removes a class of machine-dependent failures.

**Negative**

- Desktop Compose rendering differs from Android and iOS. The tests verify semantics and
  interaction, not pixel fidelity.
- Android and iOS UI are not exercised by the shared JVM tests; platform-specific layout bugs can
  escape until a device run.
- `MainActivityWidgetLaunchTest` depends on the real network, which is why the CI instrumentation
  job is `continue-on-error`. That weakens the signal from the job.
- There is no screenshot or visual-regression suite, so chart geometry and spacing are unprotected.
- The test matrix is broad; a change to a shared API can require running several target-specific
  test tasks.

**Neutral / follow-ups**

- Replace the real-network instrumentation test with a `MockEngine` or a local fixture, then make
  the CI job blocking.
- If visual regressions become a problem, add screenshot tests for the rates board, detail chart,
  and widget content.
- Keep the instrumentation suite focused on platform integration; do not move shared screen
  assertions into it.

## Confirmation

- The README testing table lists the commands and the target for each suite.
- `shared/build.gradle.kts` configures `jvmTest`, `commonTest`, and the JVM locale properties.
- `androidWidget/build.gradle.kts` includes Glance testing, Robolectric, and the host-test resource
  flag.
- `.github/workflows/ci.yml` runs the host suites, static analysis, builds, instrumentation, and
  iOS tests.
- `TranslationParityTest` and the view-model/screen tests live in the shared test source sets.

## References

- [ADR-0007](0007-ktor-networking-and-typed-errors.md),
  [ADR-0013](0013-compose-resources-localization.md),
  [ADR-0014](0014-widgets-as-separate-platform-surfaces.md)
- `shared/build.gradle.kts`, `androidWidget/build.gradle.kts`
- `.github/workflows/ci.yml`
- `README.md` — Testing
