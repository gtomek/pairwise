# ADR-0019: Ship the web build as Wasm with a JS fallback

- **Status:** Superseded by ADR-0021
- **Recorded:** 2026-11-29
- **Decided:** 2026-07-11
- **Deciders:** gtomek
- **Supersedes:** —
- **Superseded by:** [ADR-0021](0021-web-compatibility-distribution.md)

## Context

Compose Multiplatform can target the browser through two Kotlin backends:

- **Wasm** (`wasmJs`), which compiles to WebAssembly and is the faster, newer path;
- **JS** (`js`), which compiles to JavaScript and runs in browsers that do not support the Wasm
  features Compose needs.

Wasm requires garbage collection and exception-handling support. Browsers without those features
cannot run the Wasm bundle at all, and the oldest supported versions move over time. A JS bundle
still runs there.

The web demo is published to GitHub Pages and is one of the four platforms the project exists to
demonstrate. It has to work for a visitor on an ordinary browser without a build step or a
compatibility warning.

Supporting both targets is not free: the project compiles the shared code twice for the browser,
runs two web test suites, and duplicates every `actual` that cannot be expressed once. The
initial scaffold (`17be154`, 2026-07-11) declared both targets, and the Wasm build became the
deployed demo in `a1d14fa` (2026-11-15).

## Decision

We will keep both browser targets, treat Wasm as the primary build, and keep JS as a fallback.

- `shared` and `webApp` declare `js { browser() }` and `wasmJs { browser() }`, both with
  `binaries.executable()`.
- The published demo is the Wasm distribution: `deploy-web.yml` builds
  `:webApp:wasmJsBrowserDistribution` and uploads it to GitHub Pages.
- JS stays buildable and runnable as the fallback path, and the README documents both run
  commands.
- Browser-specific code lives in the narrowest source set that can hold it:
  - `shared:networking` uses the Ktor fetch engine for both targets through a shared `webMain`
    source set;
  - `PlatformBackHandler` has a no-op actual in `jsMain` and `wasmJsMain`;
  - `LocalStorageStore` has one implementation per target because the Wasm target declares its
    three `localStorage` calls with `@JsFun` instead of pulling in browser bindings.

## Considered alternatives

- **Wasm only.** Halves the web build and test matrix and removes the duplicated actuals. It also
  drops every browser without the required Wasm features, which is the wrong trade for a public
  demo.
- **JS only.** The broadest browser support and the simplest build. It gives up the faster runtime
  and puts the app on the older Compose Web backend, which is not where the ecosystem is heading.
- **Choose one target per build flavor.** Keeps a single source tree but moves the choice into
  Gradle variants and doubles the release matrix anyway; the two outputs would still need testing.
- **Drop the web target.** Removes the duplication entirely, but the browser is one of the four
  platforms the product is meant to show.

## Consequences

**Positive**

- Visitors with a modern browser get the faster Wasm build.
- Visitors on an older browser still get a working app through the JS bundle.
- All shared code is compiled and tested against both browser backends, which catches
  platform-specific assumptions early.

**Negative**

- The browser is compiled twice, which is the largest single multiplier in the build.
- Two web test suites (`:shared:jsTest`, `:shared:wasmJsTest`) must be kept green. They run in CI
  now, but they are still a second matrix to maintain.
- `PlatformBackHandler` and `LocalStorageStore` exist twice, and the Wasm `localStorage` bindings
  are hand-written rather than shared with the JS target.
- The Wasm build sets a de facto minimum browser version that the README does not state.

**Neutral / follow-ups**

- If the JS fallback stops earning its build cost, remove the `js` target in a superseding ADR.
  The trigger is either browser support for Wasm becoming universal or the fallback going unused.
- If the web app gains URL routing, both targets need the same routing behavior; see
  [ADR-0010](0010-hand-rolled-navigation.md).

## Confirmation

- `shared/build.gradle.kts` and `webApp/build.gradle.kts` declare both `js` and `wasmJs`.
- `.github/workflows/deploy-web.yml` builds `:webApp:wasmJsBrowserDistribution`.
- `shared/networking/src/webMain/kotlin/uk/org/tomek/pairwise/networking/PlatformHttpClientEngine.web.kt`
  is the shared browser engine actual.
- The README lists `:webApp:wasmJsBrowserDevelopmentRun` and `:webApp:jsBrowserDevelopmentRun`.

## References

- [Compose Multiplatform for web](https://www.jetbrains.com/help/kotlin-multiplatform-dev/compose-web-overview.html)
- [Kotlin/Wasm](https://kotlinlang.org/docs/wasm-overview.html)
- [ADR-0002](0002-kotlin-multiplatform-shared-compose-ui.md),
  [ADR-0007](0007-ktor-networking-and-typed-errors.md),
  [ADR-0016](0016-jvm-first-testing-strategy.md)
- `webApp/build.gradle.kts`, `shared/build.gradle.kts`, `.github/workflows/deploy-web.yml`
- Commit `a1d14fa` — publish the Wasm web build to GitHub Pages
