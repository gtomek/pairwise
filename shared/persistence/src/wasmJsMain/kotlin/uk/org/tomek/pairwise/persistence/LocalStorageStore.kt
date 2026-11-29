package uk.org.tomek.pairwise.persistence

import kotlin.JsFun
import kotlin.js.ExperimentalWasmJsInterop

/**
 * [KeyValueStore] backed by the browser's `localStorage`, scoped to the app's origin.
 *
 * Storage can be unavailable (private browsing, disabled cookies, embedded webviews), so the
 * shared [WebStorageKeyValueStore] mirrors writes in memory and uses that copy after any failure.
 *
 * The wasm target has no browser bindings library, so the three calls it needs are declared here.
 */
class LocalStorageStore : KeyValueStore by WebStorageKeyValueStore(WasmWebStorage)

private object WasmWebStorage : WebStorage {

    override fun getItem(key: String): String? = localStorageItem(key)

    override fun setItem(key: String, value: String) {
        localStorageSetItem(key, value)
    }

    override fun removeItem(key: String) {
        localStorageRemoveItem(key)
    }
}

@OptIn(ExperimentalWasmJsInterop::class)
@JsFun("(key) => globalThis.localStorage.getItem(key)")
private external fun localStorageItem(key: String): String?

@OptIn(ExperimentalWasmJsInterop::class)
@JsFun("(key, value) => globalThis.localStorage.setItem(key, value)")
private external fun localStorageSetItem(key: String, value: String)

@OptIn(ExperimentalWasmJsInterop::class)
@JsFun("(key) => globalThis.localStorage.removeItem(key)")
private external fun localStorageRemoveItem(key: String)
