package uk.org.tomek.pairwise.networking

import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.engine.js.Js

/**
 * Browsers can only make HTTP requests through `fetch`, so both web targets share the Js engine.
 *
 * CIO is nominally published for wasmJs as well, but it is a raw-socket engine that only
 * registers itself under Node; in a browser its first request never leaves the page, which
 * leaves the app stuck on the loading state until the timeout reports a failure.
 */
actual fun platformHttpClientEngine(): HttpClientEngine = Js.create()
