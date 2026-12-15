package uk.org.tomek.pairwise.deeplink

/** The pair and destination a `pairwise://` link points at. */
data class PairwiseDeepLinkTarget(val base: String, val quote: String, val openDetail: Boolean)

/**
 * The URL contract shared by the Android and iOS hosts.
 *
 * `pairwise://pair/<BASE>/<QUOTE>?screen=detail` opens the pair's detail screen. Without the
 * `screen=detail` query the pair is selected and the detail screen is not opened.
 */
object PairwiseDeepLink {

    const val SCHEME: String = "pairwise"
    const val HOST: String = "pair"
    const val DETAIL_SCREEN: String = "detail"

    private val currencyCode = Regex("[A-Za-z]{3}")

    /** Parses a link, or returns null when it does not match the contract. */
    fun parse(url: String): PairwiseDeepLinkTarget? {
        val withoutFragment = url.substringBefore('#')
        val schemeEnd = withoutFragment.indexOf("://")
        if (schemeEnd <= 0) return null

        val scheme = withoutFragment.substring(0, schemeEnd)
        if (!scheme.equals(SCHEME, ignoreCase = true)) return null

        val remainder = withoutFragment.substring(schemeEnd + 3)
        val authority = remainder.substringBefore('/').substringBefore('?')
        if (!authority.equals(HOST, ignoreCase = true)) return null

        val pathAndQuery = remainder.substringAfter('/', missingDelimiterValue = "")
        val path = pathAndQuery.substringBefore('?')
        val segments = path.split('/').filter { it.isNotEmpty() }
        if (segments.size != 2) return null

        val base = segments[0]
        val quote = segments[1]
        if (!currencyCode.matches(base) || !currencyCode.matches(quote)) return null

        val query = pathAndQuery.substringAfter('?', missingDelimiterValue = "")
        val openDetail = query.split('&').any { parameter ->
            val parts = parameter.split('=', limit = 2)
            parts.size == 2 && parts[0] == "screen" && parts[1] == DETAIL_SCREEN
        }

        return PairwiseDeepLinkTarget(
            base = base.uppercase(),
            quote = quote.uppercase(),
            openDetail = openDetail,
        )
    }

    /** Builds the canonical link for a pair. */
    fun url(base: String, quote: String, openDetail: Boolean = true): String = buildString {
        append(SCHEME).append("://").append(HOST).append('/')
        append(base.uppercase()).append('/').append(quote.uppercase())
        if (openDetail) append("?screen=").append(DETAIL_SCREEN)
    }
}
