# ADR-0021: Publish the Compose compatibility browser distribution

- **Status:** Accepted
- **Recorded:** 2026-11-29
- **Decided:** 2026-11-29
- **Deciders:** gtomek
- **Supersedes:** [ADR-0019](0019-web-wasm-primary-js-fallback.md)
- **Superseded by:** —

## Context

[ADR-0019](0019-web-wasm-primary-js-fallback.md) kept both browser targets and made Wasm the
primary build with JS as a fallback for browsers without the Wasm features Compose needs.

The deployment did not implement that decision. `deploy-web.yml` built only
`:webApp:wasmJsBrowserDistribution` and uploaded that directory to GitHub Pages. The shared JS
tests passed, but no JS application was built or deployed, and the generated HTML loaded a single
Wasm bundle. A visitor on an unsupported browser therefore received no working fallback.

Compose Multiplatform provides a built-in solution: the
`composeCompatibilityBrowserDistribution` Gradle task combines the Kotlin/JS and Kotlin/Wasm
distributions into one package and selects the appropriate bundle when the page loads. The
project uses Compose Multiplatform 1.12.2, which includes this task.

## Decision

We will publish the browser app through Compose's compatibility distribution instead of a
Wasm-only artifact.

- The Pages workflow builds
  `:webApp:composeCompatibilityBrowserDistribution`.
- It uploads `webApp/build/dist/composeWebCompatibility/productionExecutable`.
- Pull-request CI runs the same distribution task so the combined package cannot rot unnoticed.
- Both `js` and `wasmJs` targets and both test suites stay in place.
- The deployment job runs the JS and Wasm tests before building or publishing.

## Considered alternatives

- **Keep deploying Wasm only.** The smallest workflow. It makes the JS target development-only
  and contradicts ADR-0019's promise of support for older browsers.
- **Hand-write a browser capability check and bundle selector.** Possible, but duplicates logic
  that Compose now ships and would need its own tests and maintenance.
- **Publish two separate applications with a link between them.** Requires additional hosting
  paths and leaves the choice to the visitor instead of selecting the best supported runtime.
- **Drop the JS target and amend the decision to Wasm-only.** Simpler and cheaper to build, but
  it is a product decision to stop supporting older browsers, not an implementation fix.

## Consequences

**Positive**

- The published demo now matches ADR-0019: modern browsers get Wasm and older browsers get JS.
- The fallback package is built and tested on pull requests, not only during deployment.
- Deployment is gated on the web test suites and the artifact build.

**Negative**

- The compatibility package contains both applications and is larger than the Wasm-only output.
- CI and deployment spend more time compiling and bundling both targets.
- The project now depends on the compatibility task's output layout and behavior.

**Neutral / follow-ups**

- If the JS fallback stops earning its cost, remove the `js` target and supersede both this record
  and ADR-0019.
- Re-check the task and output path on each Compose Multiplatform upgrade.

## Confirmation

- `.github/workflows/deploy-web.yml` runs `:webApp:composeCompatibilityBrowserDistribution` and
  uploads `webApp/build/dist/composeWebCompatibility/productionExecutable`.
- `.github/workflows/ci.yml` builds the same distribution in the web job.
- The generated package contains both `originJsWebApp.js` and `originWasmWebApp.js`.
- `webApp/build.gradle.kts` declares `js` and `wasmJs` browser targets.

## References

- [Build and run a Kotlin Multiplatform application](https://kotlinlang.org/docs/multiplatform/build-and-run-kmp.html#compatibility-mode-for-web-targets)
- [What's new in Compose Multiplatform 1.9.3](https://kotlinlang.org/docs/multiplatform/whats-new-compose-190.html)
- [ADR-0002](0002-kotlin-multiplatform-shared-compose-ui.md),
  [ADR-0016](0016-jvm-first-testing-strategy.md),
  [ADR-0019](0019-web-wasm-primary-js-fallback.md)
- `webApp/build.gradle.kts`, `.github/workflows/ci.yml`, `.github/workflows/deploy-web.yml`
