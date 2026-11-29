# ADR-0007: Use Ktor with per-platform engines and typed repository errors

- **Status:** Accepted
- **Recorded:** 2026-11-29
- **Decided:** 2026-11-06
- **Deciders:** gtomek
- **Supersedes:** —
- **Superseded by:** —

## Context

The app reads currency data from the Frankfurter API over HTTP. The same requests run on Android,
iOS, JVM desktop, and the browser. Each platform needs a different HTTP engine:

- Android: OkHttp,
- iOS: Darwin/NSURLSession,
- JVM: CIO,
- browser: a fetch-based engine (the Ktor JS engine), because a socket engine cannot run in a
  browser.

The repository boundary also has to solve a UI problem: the screens must show localized error text
without knowing about Ktor exceptions, HTTP status codes, or platform socket types. The board, the
detail screen, and the widgets all need the same "latest rate plus previous change" calculation,
and they must agree on it.

Finally, the code has to preserve coroutine cancellation. A user switching the base currency
cancels the in-flight board request; that cancellation must not be reported as a failed request.

## Decision

We will use Ktor for HTTP and keep transport concerns in `shared:networking`.

**Client configuration**

- `createHttpClient` sets `expectSuccess = true`, installs `ContentNegotiation` with
  `Json { ignoreUnknownKeys = true }`, and sets request/connect/socket timeouts of 60/30/60
  seconds.
- `expect fun platformHttpClientEngine(): HttpClientEngine` is the networking-specific `expect`
  declaration. The actuals are OkHttp (Android), Darwin (iOS), CIO (JVM), and the fetch/Js engine
  for both `js` and `wasmJs`.
- The web source sets deliberately do not depend on CIO.

**Repository contract**

- `ExchangeRatesRepository` returns `Result<T>`; the implementation wraps each call in
  `runCatchingCancelable`.
- `runCatchingCancelable` rethrows `CancellationException`, preserves an existing `RatesException`,
  and maps every other exception to `RatesError` (`Network`, `Http(status)`, `NotFound`,
  `Unknown`).
- `RatesError` is a domain type with no display text. Screens localize it.
- `BoardBuilder` turns a window of `PairRate` rows into one `BoardRate` per quote, using the latest
  observation and the previous observation for the delta. The board and widget snapshot paths both
  use it, and the detail summary reuses the board's delta, so their percentages match.

**Window policy**

- The board asks for a seven-day window ending at the service's latest published date, not the
  device clock, so weekends and time zones do not shift the comparison.
- The detail chart uses `ChartPeriod.windowEndingAt`; long ranges are grouped by the service
  (`week` for one year, `month` for five years) to keep the response small.
- The widget snapshot uses the one-week window, so its delta matches the detail chart.

**Configuration**

The Frankfurter base URL is a constructor argument with a production default
(`https://api.frankfurter.dev/v2`). Tests and future environments can pass a different value.

## Considered alternatives

- **Use CIO on every platform.** CIO is a socket engine and cannot run in the browser. It is also
  not the best native choice on Android or iOS.
- **Use Retrofit.** JVM/Android only; it would need a separate implementation for iOS and the web,
  defeating the shared repository.
- **Write a custom `expect`/`actual` HTTP abstraction.** More control, but it reimplements
  timeouts, JSON negotiation, redirects, and engine differences that Ktor already handles.
- **Use a GraphQL client or a generated API client.** The API is small and read-only; a generated
  client would add tooling and a schema dependency without simplifying the mapping.
- **Install Ktor's HTTP cache plugin.** The product intentionally does not cache board/detail
  responses (see [ADR-0008](0008-no-application-level-cache.md)). A transport cache would hide
  staleness rather than make the offline behavior explicit.

## Consequences

**Positive**

- One repository implementation serves all four platforms.
- Engine selection is the only platform-specific networking code.
- Transport failures become a small domain type, so the UI can localize them and tests can assert
  on them without constructing Ktor exceptions.
- Cancellation propagates correctly.
- `ktor-client-mock` makes the API and repository tests deterministic and network-free.
- The board, detail, and widget share one delta calculation.

**Negative**

- The base URL is still hardcoded in common code as a default. There is no build-time environment
  switch; a second environment would need a config seam.
- The DTO-to-domain mapping is hand-written and adds boilerplate for every endpoint.
- The repository mixes `Result` with a `RatesException` carrier. Callers must remember to use
  `asRatesError()` rather than inspecting the exception directly.
- There is no retry, backoff, or rate limiting in the client. The UI relies on explicit retry and
  the widget worker relies on WorkManager backoff.
- The timeouts are generous for an interactive screen; a slow network can leave a request pending
  for up to a minute.

**Neutral / follow-ups**

- The widget uses the same repository through `WidgetRates`, with a 20-second timeout because
  WidgetKit gives a timeline roughly thirty seconds.
- A second API environment is the trigger to add a small config module or an `expect`/`actual`
  value instead of the default argument.

## Confirmation

- `HttpClientFactoryTest` covers the client configuration; `FrankfurterApiTest` and
  `ExchangeRatesRepositoryImplTest` use `MockEngine`.
- `RatesError` and `RatesException` live in `shared:domain` and contain no UI text.
- `BoardBuilderTest` covers the previous-observation delta, duplicate dates, and single-observation
  quotes.
- `WidgetRatesTest` covers the widget facade and retryability mapping.

## References

- [Ktor client engines](https://ktor.io/docs/client-engines.html)
- [ADR-0008](0008-no-application-level-cache.md),
  [ADR-0014](0014-widgets-as-separate-platform-surfaces.md)
- `HttpClientFactory.kt`, `ExchangeRatesRepositoryImpl.kt`, `BoardBuilder.kt`, `RatesError.kt`
- `shared/networking/src/*/kotlin/uk/org/tomek/pairwise/networking/PlatformHttpClientEngine.*.kt`
