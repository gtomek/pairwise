package uk.org.tomek.pairwise.persistence

import co.touchlab.kermit.Logger
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import uk.org.tomek.pairwise.domain.model.CurrencyPair

/** The exchange-rate pair the user picked last, as it survives process death. */
interface PairPreferences {

    /**
     * The pair the user picked last, or `null` when they never picked one.
     *
     * Reads are served from a snapshot taken when this object was created, so calling this
     * while composing the first frame cannot hit the disk.
     */
    fun load(): CurrencyPair?

    /** Remembers [pair] as the pair to restore on the next launch. */
    suspend fun save(pair: CurrencyPair)
}

private const val KEY_SCHEMA = "schema"
private const val KEY_PAIR = "pair"
private const val SCHEMA_VERSION = "1"
private const val SEPARATOR = "/"
private const val CURRENCY_CODE_LENGTH = 3

/**
 * Stores the pair as a single `"EUR/CHF"` value, so a write can never leave the base and the
 * quote out of step with each other.
 *
 * Storage failures are logged and swallowed: a preference is not worth interrupting the user,
 * and the app stays usable with in-memory state when the backing store misbehaves.
 */
@Inject
@SingleIn(AppScope::class)
@ContributesBinding(AppScope::class)
class StoredPairPreferences(
    private val store: KeyValueStore,
) : PairPreferences {

    private val restored: CurrencyPair? = readStoredPair()

    override fun load(): CurrencyPair? = restored

    override suspend fun save(pair: CurrencyPair) {
        // Every backend but the browser touches the disk, and a dropped frame is a high price
        // for persisting seven characters.
        withContext(Dispatchers.Default) {
            runCatching {
                store.putString(KEY_SCHEMA, SCHEMA_VERSION)
                store.putString(KEY_PAIR, "${pair.base}$SEPARATOR${pair.quote}")
            }.onFailure { error ->
                Logger.w(error) { "Could not persist the selected pair" }
            }
        }
    }

    private fun readStoredPair(): CurrencyPair? = runCatching {
        // An unknown schema means the stored value predates a format change; there is nothing
        // to migrate yet, so treat it as absent and start from the defaults.
        if (store.getString(KEY_SCHEMA) != SCHEMA_VERSION) return@runCatching null
        store.getString(KEY_PAIR)?.let(::parsePair)
    }.onFailure { error ->
        Logger.w(error) { "Could not read the stored pair" }
    }.getOrNull()
}

/** Parses `"EUR/CHF"`, rejecting anything that is not two three-letter codes. */
private fun parsePair(stored: String): CurrencyPair? {
    val parts = stored.split(SEPARATOR)
    if (parts.size != 2) return null

    val base = parts[0].normalisedCurrencyCode() ?: return null
    val quote = parts[1].normalisedCurrencyCode() ?: return null
    return CurrencyPair(base = base, quote = quote)
}

private fun String.normalisedCurrencyCode(): String? {
    val code = trim().uppercase()
    val isCode = code.length == CURRENCY_CODE_LENGTH && code.all { it in 'A'..'Z' }
    return code.takeIf { isCode }
}
