package uk.org.tomek.pairwise.ui.detail

import kotlinx.datetime.LocalDate
import uk.org.tomek.pairwise.domain.model.RatePoint
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ChartGeometryTest {

    private fun point(rate: Double, day: Int = 1) = RatePoint(LocalDate(2026, 11, day), rate)

    @Test
    fun requiresTwoPointsAndPositiveSize() {
        assertNull(buildChartGeometry(emptyList(), width = 400f, height = 300f, density = 1f))
        assertNull(buildChartGeometry(listOf(point(1.0)), width = 400f, height = 300f, density = 1f))
        assertNull(buildChartGeometry(listOf(point(1.0), point(2.0)), width = 0f, height = 300f, density = 1f))
        assertNull(buildChartGeometry(listOf(point(1.0), point(2.0)), width = 400f, height = -1f, density = 1f))
    }

    @Test
    fun flatSeriesGetsNonZeroPaddedRange() {
        val geometry = assertNotNull(
            buildChartGeometry(
                points = listOf(point(1.0), point(1.0), point(1.0)),
                width = 400f,
                height = 300f,
                density = 1f,
            ),
        )

        assertTrue(geometry.min < 1.0)
        assertTrue(geometry.max > 1.0)
        assertTrue(geometry.tickStep > 0.0)
        assertTrue(geometry.ys.all { it.isFinite() && it in geometry.padTop..(geometry.height - geometry.padBottom) })
    }

    @Test
    fun zeroFlatSeriesGetsSymmetricRange() {
        val geometry = assertNotNull(
            buildChartGeometry(
                points = listOf(point(0.0), point(0.0)),
                width = 400f,
                height = 300f,
                density = 1f,
            ),
        )

        assertEquals(-0.01, geometry.min, 0.0001)
        assertEquals(0.01, geometry.max, 0.0001)
        assertTrue(geometry.tickStep > 0.0)
        val expectedMiddle = geometry.padTop + (geometry.height - geometry.padTop - geometry.padBottom) / 2f
        assertEquals(expectedMiddle, geometry.yAt(0.0), 0.01f)
    }

    @Test
    fun normalSeriesMapsPointsInsideThePlotArea() {
        val geometry = assertNotNull(
            buildChartGeometry(
                points = listOf(point(1.0), point(2.0), point(4.0)),
                width = 400f,
                height = 300f,
                density = 1f,
            ),
        )

        assertEquals(44f, geometry.padLeft, 0.001f)
        assertEquals(10f, geometry.padRight, 0.001f)
        assertEquals(12f, geometry.padTop, 0.001f)
        assertEquals(22f, geometry.padBottom, 0.001f)
        assertEquals(0.76, geometry.min, 0.0001)
        assertEquals(4.24, geometry.max, 0.0001)
        assertEquals((4.24 - 0.76) / 3.0, geometry.tickStep, 0.0001)

        assertEquals(listOf(44f, 217f, 390f), geometry.xs)
        assertEquals(geometry.height - geometry.padBottom, geometry.yAt(geometry.min), 0.01f)
        assertEquals(geometry.padTop, geometry.yAt(geometry.max), 0.01f)
        assertTrue(geometry.xs.zipWithNext().all { (left, right) -> right > left })
        assertTrue(geometry.ys.all { it in geometry.padTop..(geometry.height - geometry.padBottom) })
    }

    @Test
    fun yAtMapsRangeLinearly() {
        val geometry = assertNotNull(
            buildChartGeometry(
                points = listOf(point(1.0), point(4.0)),
                width = 400f,
                height = 300f,
                density = 1f,
            ),
        )
        val middle = (geometry.min + geometry.max) / 2.0
        val expectedMiddle = geometry.padTop + (geometry.height - geometry.padTop - geometry.padBottom) / 2f

        assertEquals(expectedMiddle, geometry.yAt(middle), 0.01f)
        assertEquals(geometry.padTop, geometry.yAt(geometry.max), 0.01f)
        assertEquals(geometry.height - geometry.padBottom, geometry.yAt(geometry.min), 0.01f)
    }

    @Test
    fun indexAtClampsOutsideThePlotAndRoundsInside() {
        val geometry = assertNotNull(
            buildChartGeometry(
                points = listOf(point(1.0), point(2.0), point(3.0), point(4.0), point(5.0)),
                width = 400f,
                height = 300f,
                density = 1f,
            ),
        )

        assertEquals(0, geometry.indexAt(-100f))
        assertEquals(0, geometry.indexAt(geometry.padLeft - 10f))
        assertEquals(geometry.xs.lastIndex, geometry.indexAt(geometry.width + 100f))
        assertEquals(geometry.xs.lastIndex, geometry.indexAt(geometry.width - geometry.padRight + 10f))
        assertEquals(2, geometry.indexAt(geometry.xs[2]))
        assertEquals(3, geometry.indexAt((geometry.xs[2] + geometry.xs[3]) / 2f))
    }

    @Test
    fun densityScalesPaddingAndPlotBounds() {
        val geometry = assertNotNull(
            buildChartGeometry(
                points = listOf(point(1.0), point(2.0)),
                width = 800f,
                height = 600f,
                density = 2f,
            ),
        )

        assertEquals(88f, geometry.padLeft, 0.001f)
        assertEquals(20f, geometry.padRight, 0.001f)
        assertEquals(24f, geometry.padTop, 0.001f)
        assertEquals(44f, geometry.padBottom, 0.001f)
        assertEquals(88f, geometry.xs.first(), 0.001f)
        assertEquals(780f, geometry.xs.last(), 0.001f)
    }
}
