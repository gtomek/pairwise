package uk.org.tomek.pairwise

import android.content.Context
import android.content.Intent
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import uk.org.tomek.pairwise.domain.model.CurrencyPair
import uk.org.tomek.pairwise.widget.WidgetDeepLink

@RunWith(AndroidJUnit4::class)
class WidgetDeepLinkTest {

    private val context: Context
        get() = ApplicationProvider.getApplicationContext()

    @Test
    fun launchIntentCarriesThePairAndDetailFlag() {
        val pair = CurrencyPair("GBP", "CHF")
        val intent = WidgetDeepLink.launchIntent(context, pair)

        assertNotNull(intent)
        assertEquals("GBP", intent?.getStringExtra(WidgetDeepLink.EXTRA_BASE))
        assertEquals("CHF", intent?.getStringExtra(WidgetDeepLink.EXTRA_QUOTE))
        assertTrue(intent?.getBooleanExtra(WidgetDeepLink.EXTRA_OPEN_DETAIL, false) == true)
        assertTrue(intent?.flags?.and(Intent.FLAG_ACTIVITY_NEW_TASK) != 0)

        assertEquals(pair, WidgetDeepLink.readPair(intent))
        assertTrue(WidgetDeepLink.readOpenDetail(intent))
    }

    @Test
    fun missingDetailFlagReadsAsFalse() {
        val intent = Intent()
            .putExtra(WidgetDeepLink.EXTRA_BASE, "USD")
            .putExtra(WidgetDeepLink.EXTRA_QUOTE, "JPY")

        assertEquals(CurrencyPair("USD", "JPY"), WidgetDeepLink.readPair(intent))
        assertTrue(!WidgetDeepLink.readOpenDetail(intent))
    }
}
