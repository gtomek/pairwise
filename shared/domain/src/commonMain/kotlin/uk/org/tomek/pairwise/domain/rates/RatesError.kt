package uk.org.tomek.pairwise.domain.rates

/**
 * Why a rates request failed, expressed in terms the UI can localize.
 *
 * The repository maps transport exceptions to this type so no display text is produced
 * below the UI layer.
 */
sealed interface RatesError {
    /** The service could not be reached at all. */
    data object Network : RatesError

    /** The service answered with an unexpected HTTP status. */
    data class Http(val status: Int) : RatesError

    /** The requested pair is not published by the service. */
    data object NotFound : RatesError

    data object Unknown : RatesError
}

/** Carries a [RatesError] through [Result.failure] without exposing transport types. */
class RatesException(
    val error: RatesError,
    cause: Throwable? = null,
) : Exception(cause)

fun Throwable.asRatesError(): RatesError =
    (this as? RatesException)?.error ?: RatesError.Unknown
