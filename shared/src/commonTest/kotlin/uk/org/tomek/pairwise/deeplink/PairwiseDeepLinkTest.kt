package uk.org.tomek.pairwise.deeplink

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class PairwiseDeepLinkTest {

    @Test
    fun parsesADetailLink() {
        assertEquals(
            PairwiseDeepLinkTarget(base = "GBP", quote = "CHF", openDetail = true),
            PairwiseDeepLink.parse("pairwise://pair/GBP/CHF?screen=detail"),
        )
    }

    @Test
    fun parsesAPairLinkWithoutDetail() {
        assertEquals(
            PairwiseDeepLinkTarget(base = "GBP", quote = "CHF", openDetail = false),
            PairwiseDeepLink.parse("pairwise://pair/GBP/CHF"),
        )
    }

    @Test
    fun treatsOtherScreenValuesAsNoDetail() {
        val target = assertNotNull(PairwiseDeepLink.parse("pairwise://pair/GBP/CHF?screen=rates"))

        assertFalse(target.openDetail)
    }

    @Test
    fun normalizesTheSchemeHostAndCodes() {
        assertEquals(
            PairwiseDeepLinkTarget(base = "GBP", quote = "CHF", openDetail = true),
            PairwiseDeepLink.parse("PAIRWISE://PAIR/gbp/chf?screen=detail"),
        )
    }

    @Test
    fun acceptsAdditionalQueryParameters() {
        val target = assertNotNull(
            PairwiseDeepLink.parse("pairwise://pair/GBP/CHF?source=widget&screen=detail"),
        )

        assertTrue(target.openDetail)
    }

    @Test
    fun rejectsLinksThatDoNotMatchTheContract() {
        assertNull(PairwiseDeepLink.parse("https://pair/GBP/CHF?screen=detail"))
        assertNull(PairwiseDeepLink.parse("pairwise://other/GBP/CHF?screen=detail"))
        assertNull(PairwiseDeepLink.parse("pairwise://pair/GBP"))
        assertNull(PairwiseDeepLink.parse("pairwise://pair/GBP/CHF/extra"))
        assertNull(PairwiseDeepLink.parse("pairwise://pair/GB/CHF"))
        assertNull(PairwiseDeepLink.parse("pairwise://pair/GBPX/CHF"))
        assertNull(PairwiseDeepLink.parse("not a url"))
    }

    @Test
    fun buildsTheCanonicalLink() {
        assertEquals(
            "pairwise://pair/GBP/CHF?screen=detail",
            PairwiseDeepLink.url(base = "gbp", quote = "chf", openDetail = true),
        )
        assertEquals(
            "pairwise://pair/GBP/CHF",
            PairwiseDeepLink.url(base = "GBP", quote = "CHF", openDetail = false),
        )
    }
}
