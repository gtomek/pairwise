# ADR-0006: Abstract platform storage behind `KeyValueStore`

- **Status:** Accepted
- **Recorded:** 2026-11-29
- **Decided:** 2026-11-12
- **Deciders:** gtomek
- **Supersedes:** —
- **Superseded by:** —

## Context

The app needs to remember one thing across launches: the currency pair the user selected. That
value seeds the first request and the first render, so it has to be readable before the UI starts.
The app also needs storage for Android widget preferences and widget snapshots.

Each platform has a different natural store:

- Android: `SharedPreferences`, which needs a `Context`,
- iOS: `UserDefaults`,
- JVM/desktop: `java.util.prefs.Preferences`,
- browser: `localStorage`.

The common code cannot construct any of those. The options are an `expect`/`actual` class, a
third-party settings library, or an interface with platform implementations injected at the entry
point. The Kotlin documentation recommends the interface-and-DI approach over `expect`/`actual`
classes for anything larger than a small function, because interfaces are easier to fake, easier
to have multiple implementations of, and do not duplicate the declaration in every source set.

The graph factory already had to receive something platform-owned. Making that thing a small
storage interface keeps the graph itself in common code.

## Decision

We will define a minimal storage contract in `shared:persistence/commonMain`:

```kotlin
interface KeyValueStore {
    fun getString(key: String): String?
    fun putString(key: String, value: String)
    fun remove(key: String)
}
```

Each platform supplies an implementation at its entry point:

| Platform | Implementation | Backing store |
|---|---|---|
| Android | `SharedPreferencesStore` | `SharedPreferences` |
| iOS | `UserDefaultsStore` | `NSUserDefaults` |
| JVM/desktop | `JavaPreferencesStore` | `java.util.prefs.Preferences` |
| JS/Wasm | `LocalStorageStore` | `window.localStorage` |

Typed access lives above the interface. `PairPreferences` is the contract the UI uses;
`StoredPairPreferences` encodes the pair as `"EUR/CHF"` under a key, stores a schema version
alongside it, validates the shape on read, and logs-and-swallows storage failures. The pair is
written as one value so the base and quote can never be out of step.

`AppGraph.Factory` takes the store as a parameter. Android builds the graph in
`PairwiseApplication.onCreate` so the preference file is open before the first frame; desktop and
web build it in `main`; iOS builds it lazily in `MainViewController`.

## Considered alternatives

- **An `expect class`/`actual class` store.** It would keep construction in common code, but it
  duplicates the declaration across five source sets, makes a fake harder, and limits the design
  to one implementation per platform. The Kotlin docs explicitly prefer interfaces here.
- **Use `multiplatform-settings`.** A well-maintained library that wraps the same platform stores.
  It would remove about a hundred lines of implementation, but it also brings its own API,
  coroutines/flow variants, and dependency surface for a three-method contract. The app does not
  need the extra features.
- **Use AndroidX DataStore.** A better fit for asynchronous, transactional preferences, but it is
  Android-first and would need a separate implementation for every other platform. The app's
  preference is a single synchronous string.
- **Use SQLDelight.** Overkill for one preference; it would add a database, a schema, and a
  migration story that the product does not need.
- **Do not persist the pair.** The app would always start on the default pair. This is a worse
  experience and does not solve the widget's storage needs.

## Consequences

**Positive**

- The common graph has no platform types; it receives a `KeyValueStore`.
- Each platform implementation is small enough to read in one sitting.
- Tests use `InMemoryKeyValueStore`, so preference logic is covered on the JVM without Android.
- Storage failures do not crash the app; they are logged and the app continues with in-memory
  state.

**Negative**

- The contract is stringly typed. Every typed preference has to encode and validate its own value,
  and a malformed value is only detected on read.
- Writes are synchronous from the caller's perspective. That is fine for a few characters, but it
  would not scale to large payloads or frequent writes; Android's `apply()` flushes to disk in the
  background.
- There is no encryption, no transactional write across keys, and no built-in migration framework.
  The schema key is the only versioning mechanism.
- `shared` exposes `shared:persistence` as `api` because `AppGraph.Factory` mentions
  `KeyValueStore` in its signature.

**Neutral / follow-ups**

- If a second preference or a larger cached payload appears, consider a typed store or DataStore
  rather than adding more string keys to this interface.
- The Android manifest sets `allowBackup="false"`, so the preference is not restored from a cloud
  backup.

## Confirmation

- `KeyValueStore.kt` and `PairPreferences.kt` define the contracts.
- The four platform stores are in `androidMain`, `iosMain`, `jvmMain`, and `jsMain`/`wasmJsMain`.
- `StoredPairPreferencesTest` covers round-tripping, malformed values, and schema mismatch.
- `AppGraphTest` constructs the graph with `InMemoryKeyValueStore`.
- Each entry point passes its store to `createGraphFactory<AppGraph.Factory>().create(...)`.

## References

- [Expected and actual declarations — recommendations on dependency injection](https://kotlinlang.org/docs/multiplatform-expect-actual.html)
- [ADR-0005](0005-metro-compile-time-di.md), [ADR-0008](0008-no-application-level-cache.md)
- `shared/persistence/src/commonMain/kotlin/uk/org/tomek/pairwise/persistence/`
- `PairwiseApplication.kt`, `desktopApp/.../Main.kt`, `webApp/.../Main.kt`,
  `shared/src/iosMain/.../MainViewController.kt`
