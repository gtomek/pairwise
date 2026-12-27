package uk.org.tomek.pairwise.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp

/** The prototype's icon set, redrawn as vectors so no icon library is needed. */
object PairwiseIcons {

    val Swap: ImageVector = icon("Swap") {
        stroke("M4 8h13l-3.2-3.2M20 16H7l3.2 3.2", width = 1.7f)
    }

    val ChevronDown: ImageVector = icon("ChevronDown") {
        stroke("M6 9l6 6 6-6", width = 1.8f)
    }

    val ChevronRight: ImageVector = icon("ChevronRight") {
        stroke("M9 5l7 7-7 7", width = 1.8f)
    }

    val ChevronLeft: ImageVector = icon("ChevronLeft") {
        stroke("M15 5l-7 7 7 7", width = 1.8f)
    }

    val Search: ImageVector = icon("Search") {
        stroke(
            "M17.2 11a6.2 6.2 0 1 1-12.4 0 6.2 6.2 0 0 1 12.4 0M15.6 15.6L20 20",
            width = 1.7f,
        )
    }

    val Close: ImageVector = icon("Close") {
        stroke("M6 6l12 12M18 6L6 18", width = 1.8f)
    }

    val Check: ImageVector = icon("Check") {
        stroke("M5 12.5l4.5 4.5L19 7", width = 2f)
    }

    val Moon: ImageVector = icon("Moon") {
        stroke("M20 14.5A8 8 0 0 1 9.5 4a8 8 0 1 0 10.5 10.5z", width = 1.7f)
    }

    val Refresh: ImageVector = icon("Refresh") {
        stroke(
            "M20 11a8 8 0 0 0-13.7-5.7L4 7.5M4 4v4h4" +
                "M4 13a8 8 0 0 0 13.7 5.7L20 16.5M20 20v-4h-4",
            width = 1.7f,
        )
    }
}

private fun icon(name: String, block: ImageVector.Builder.() -> Unit): ImageVector = ImageVector.Builder(
    name = name,
    defaultWidth = 24.dp,
    defaultHeight = 24.dp,
    viewportWidth = 24f,
    viewportHeight = 24f,
).apply(block).build()

private fun ImageVector.Builder.stroke(pathData: String, width: Float) {
    // `addPathNodes(String)` returns the parsed nodes; it is not a PathBuilder extension,
    // so calling it inside `path { }` would build an empty path.
    addPath(
        pathData = addPathNodes(pathData),
        stroke = SolidColor(Color.Black),
        strokeLineWidth = width,
        strokeLineCap = StrokeCap.Round,
        strokeLineJoin = StrokeJoin.Round,
    )
}
