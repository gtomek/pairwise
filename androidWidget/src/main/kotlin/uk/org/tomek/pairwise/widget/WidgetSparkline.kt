package uk.org.tomek.pairwise.widget

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import androidx.compose.ui.graphics.toArgb
import uk.org.tomek.pairwise.domain.model.RatePoint
import kotlin.math.sqrt

/**
 * Draws the weekly history into a bitmap because Glance has no path or canvas primitive.
 *
 * The bitmap is generated once per snapshot, palette, and chart size, then reused for every
 * layout pass of that render. Resolution is capped so a large widget cannot exceed the
 * launcher's RemoteViews bitmap budget.
 */
internal object WidgetSparkline {

    private const val MAX_BITMAP_PIXELS = 120_000
    private const val HORIZONTAL_PAD_DP = 2f
    private const val VERTICAL_PAD_DP = 2f
    private const val STROKE_DP = 1.4f

    fun render(
        points: List<RatePoint>,
        widthDp: Float,
        heightDp: Float,
        density: Float,
        palette: WidgetPalette,
    ): Bitmap? {
        if (points.size < 2) return null
        val values = points.map { it.rate }.filter { it.isFinite() }
        if (values.size < 2) return null

        val targetWidth = (widthDp * density).toInt().coerceAtLeast(2)
        val targetHeight = (heightDp * density).toInt().coerceAtLeast(2)
        val targetPixels = targetWidth.toFloat() * targetHeight
        val scale = if (targetPixels > MAX_BITMAP_PIXELS) {
            sqrt(MAX_BITMAP_PIXELS / targetPixels)
        } else {
            1f
        }
        val width = (targetWidth * scale).toInt().coerceAtLeast(2)
        val height = (targetHeight * scale).toInt().coerceAtLeast(2)
        val pixelScale = density * scale

        val min = values.min()
        val max = values.max()
        val span = (max - min).takeIf { it > 0.0 } ?: 1.0
        val padX = HORIZONTAL_PAD_DP * pixelScale
        val padY = VERTICAL_PAD_DP * pixelScale
        val usableWidth = (width - padX * 2).coerceAtLeast(1f)
        val usableHeight = (height - padY * 2).coerceAtLeast(1f)

        val path = Path()
        values.forEachIndexed { index, value ->
            val x = padX + (index.toFloat() / (values.lastIndex.toFloat())) * usableWidth
            val y = height - padY - (((value - min) / span).toFloat() * usableHeight)
            if (index == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        val area = Path(path).apply {
            lineTo(padX + usableWidth, height.toFloat())
            lineTo(padX, height.toFloat())
            close()
        }

        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val areaPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            color = palette.sparkFill.toArgb()
        }
        canvas.drawPath(area, areaPaint)

        val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = palette.sparkLine.toArgb()
            strokeWidth = STROKE_DP * pixelScale
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
        }
        canvas.drawPath(path, linePaint)
        return bitmap
    }
}
