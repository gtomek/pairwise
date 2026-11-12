package uk.org.tomek.pairwise.persistence

import kotlin.js.ExperimentalWasmJsInterop
import kotlin.JsFun

/**
 * [KeyValueStore] backed by the browser's `localStorage`, scoped to the app's origin.
 *
 * Storage can be unavailable (private browsing, disabled cookies, embedded webviews), so every
 * access is guarded and falls back to memory for the rest of the session.
 *
 * The wasm target has no browser bindings library, so the three calls it needs are declared
 * here rather than pulling in another dependency. Each one reports failure instead of throwing,
 * which keeps the fallback logic on the Kotlin side.
 */
class LocalStorageStore : KeyValueStore {

    private val fallback = InMemoryKeyValueStore()

    override fun getString(key: String): String? =
        localStorageItem(key) ?: fallback.getString(key)

    override fun putString(key: String, value: String) {
        if (!localStorageSetItem(key, value)) fallback.putString(key, value)
    }

    override fun remove(key: String) {
        if (!localStorageRemoveItem(key)) fallback.remove(key)
    }
}

@OptIn(ExperimentalWasmJsInterop::class)
@JsFun("(key) => { try { return globalThis.localStorage.getItem(key) } catch (e) { return null } }")
private external fun localStorageItem(key: String): String?

@OptIn(ExperimentalWasmJsInterop::class)
@JsFun("(key, value) => { try { globalThis.localStorage.setItem(key, value); return true } catch (e) { return false } }")
private external fun localStorageSetItem(key: String, value: String): Boolean

@OptIn(ExperimentalWasmJsInterop::class)
@JsFun("(key) => { try { globalThis.localStorage.removeItem(key); return true } catch (e) { return false } }")
private external fun localStorageRemoveItem(key: String): Boolean
