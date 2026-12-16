package uk.org.tomek.pairwise.widget

import androidx.compose.ui.graphics.Color
import kotlinx.datetime.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNotSame
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import uk.org.tomek.pairwise.domain.model.RatePoint

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class WidgetSparklineTest {

    private val points = listOf(
        RatePoint(LocalDate(2026, 11, 6), 1.2250),
        RatePoint(LocalDate(2026, 11, 10), 1.2300),
        RatePoint(LocalDate(2026, 11, 13), 1.2345),
    )
    private val palette = WidgetPalette(
        surface = Color.Black,
        line = Color.Gray,
        ink = Color.White,
        soft = Color.LightGray,
        up = Color.Green,
        down = Color.Red,
        sparkLine = Color.White,
        sparkFill = Color.Transparent,
    )

    @Test
    fun renderUsesRequestedChartDimensions() {
        val short = WidgetSparkline.render(
            points = points,
            widthDp = 100f,
            heightDp = 24f,
            density = 2f,
            palette = palette,
        )
        val tall = WidgetSparkline.render(
            points = points,
            widthDp = 100f,
            heightDp = 60f,
            density = 2f,
            palette = palette,
        )

        assertNotNull(short)
        assertNotNull(tall)
        assertEquals(200, short!!.width)
        assertEquals(48, short.height)
        assertEquals(200, tall!!.width)
        assertEquals(120, tall.height)
    }

    @Test
    fun renderReturnsNullWithoutTwoValidPoints() {
        assertNull(WidgetSparkline.render(emptyList(), 100f, 60f, 2f, palette))
        assertNull(WidgetSparkline.render(points.take(1), 100f, 60f, 2f, palette))
    }

    @Test
    fun largeChartsStayWithinTheBitmapPixelBudget() {
        val bitmap = WidgetSparkline.render(
            points = points,
            widthDp = 378f,
            heightDp = 158f,
            density = 3f,
            palette = palette,
        )

        assertNotNull(bitmap)
        assertTrue(bitmap!!.width * bitmap.height <= 120_000)
    }

    @Test
    fun cacheReusesBitmapForSameSizeAndRerendersOnResize() {
        val cache = WidgetSparklineCache()

        val first = cache.bitmap(points, widthDp = 100f, heightDp = 24f, density = 2f, palette = palette)
        val same = cache.bitmap(points, widthDp = 100f, heightDp = 24f, density = 2f, palette = palette)
        val resized = cache.bitmap(points, widthDp = 100f, heightDp = 60f, density = 2f, palette = palette)

        assertSame(first, same)
        assertNotSame(first, resized)
        assertEquals(48, first?.height)
        assertEquals(120, resized?.height)
    }
}
