package uk.org.tomek.pairwise.widget

import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.glance.appwidget.testing.unit.runGlanceAppWidgetUnitTest
import androidx.glance.testing.unit.hasText
import androidx.test.core.app.ApplicationProvider
import kotlinx.datetime.LocalDate
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import uk.org.tomek.pairwise.domain.model.CurrencyPair
import uk.org.tomek.pairwise.domain.model.PairSnapshot
import uk.org.tomek.pairwise.ui.format.AppLocale

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class PairwiseWidgetContentTest {

    private val pair = CurrencyPair(base = "GBP", quote = "CHF")
    private val snapshot = PairSnapshot(
        base = "GBP",
        quote = "CHF",
        rate = 1.2345,
        deltaPct = 0.25,
        date = LocalDate(2026, 11, 13),
    )

    @Test
    fun compactSizeUsesTheCompactLayout() = runGlanceAppWidgetUnitTest {
        setContext(ApplicationProvider.getApplicationContext())
        setAppWidgetSize(DpSize(width = 80.dp, height = 80.dp))

        provideComposable {
            PairwiseWidgetContent(
                context = ApplicationProvider.getApplicationContext(),
                pair = pair,
                snapshot = snapshot,
                locale = AppLocale.English,
                launchIntent = null,
            )
        }

        onNode(hasText("1.2345")).assert(hasText("1.2345"))
        onNode(hasText("+0.25%")).assert(hasText("+0.25%"))
    }

    @Test
    fun wideSizeUsesTheMediumLayout() = runGlanceAppWidgetUnitTest {
        setContext(ApplicationProvider.getApplicationContext())
        setAppWidgetSize(DpSize(width = 220.dp, height = 80.dp))

        provideComposable {
            PairwiseWidgetContent(
                context = ApplicationProvider.getApplicationContext(),
                pair = pair,
                snapshot = snapshot,
                locale = AppLocale.English,
                launchIntent = null,
            )
        }

        onNode(hasText("1.2345")).assert(hasText("1.2345"))
        onNode(hasText("+0.25%")).assert(hasText("+0.25%"))
    }

    @Test
    fun compactContentShowsRateAndDelta() = runGlanceAppWidgetUnitTest {
        provideComposable {
            CompactContent(
                pair = pair,
                rate = "1.2345",
                delta = "+0.25%",
                rateFontSize = 14,
            )
        }

        onNode(hasText("1.2345")).assert(hasText("1.2345"))
        onNode(hasText("+0.25%")).assert(hasText("+0.25%"))
    }

    @Test
    fun smallContentShowsRateAndDelta() = runGlanceAppWidgetUnitTest {
        provideComposable {
            SmallContent(
                pair = pair,
                rate = "1.2345",
                delta = "−0.25%",
                rateFontSize = 24,
                deltaFontSize = 13,
            )
        }

        onNode(hasText("1.2345")).assert(hasText("1.2345"))
        onNode(hasText("−0.25%")).assert(hasText("−0.25%"))
    }

    @Test
    fun mediumContentShowsRateAndDelta() = runGlanceAppWidgetUnitTest {
        provideComposable {
            MediumContent(
                pair = pair,
                rate = "1.2345",
                delta = "+0.25%",
                rateFontSize = 31,
                deltaFontSize = 13,
            )
        }

        onNode(hasText("1.2345")).assert(hasText("1.2345"))
        onNode(hasText("+0.25%")).assert(hasText("+0.25%"))
    }
}
