package uk.org.tomek.pairwise.ui.theme

import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp

/**
 * Type styles from the prototype, mapped onto the platform's own sans and mono families.
 *
 * Numeric styles enable tabular figures so rates and deltas line up between rows.
 */
object PairwiseType {

    private val Sans = FontFamily.SansSerif
    private val Mono = FontFamily.Monospace

    val BrandName = TextStyle(
        fontFamily = Sans,
        fontSize = 16.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = (-0.01).em,
    )

    val BrandSubtitle = TextStyle(
        fontFamily = Mono,
        fontSize = 9.5.sp,
        fontWeight = FontWeight.Normal,
        letterSpacing = 0.1.em,
    )

    val Eyebrow = TextStyle(
        fontFamily = Mono,
        fontSize = 10.5.sp,
        letterSpacing = 0.11.em,
    )

    val HeroValue = TextStyle(
        fontFamily = Mono,
        fontSize = 44.sp,
        fontWeight = FontWeight.Medium,
        letterSpacing = (-0.045).em,
        fontFeatureSettings = "tnum",
    )

    val HeroValueCompact = TextStyle(
        fontFamily = Mono,
        fontSize = 32.sp,
        fontWeight = FontWeight.Medium,
        letterSpacing = (-0.04).em,
        fontFeatureSettings = "tnum",
    )

    val HeroUnit = TextStyle(
        fontFamily = Mono,
        fontSize = 12.sp,
        letterSpacing = 0.12.em,
    )

    val Meta = TextStyle(
        fontFamily = Mono,
        fontSize = 11.5.sp,
        fontFeatureSettings = "tnum",
    )

    val FieldLabel = TextStyle(
        fontFamily = Mono,
        fontSize = 10.sp,
        letterSpacing = 0.11.em,
    )

    val SearchInput = TextStyle(
        fontFamily = Sans,
        fontSize = 15.sp,
    )

    val ListMeta = TextStyle(
        fontFamily = Mono,
        fontSize = 10.sp,
        letterSpacing = 0.08.em,
        fontFeatureSettings = "tnum",
    )

    val Code = TextStyle(
        fontFamily = Mono,
        fontSize = 14.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 0.04.em,
    )

    val CurrencyName = TextStyle(
        fontFamily = Sans,
        fontSize = 12.5.sp,
    )

    val Rate = TextStyle(
        fontFamily = Mono,
        fontSize = 14.sp,
        fontWeight = FontWeight.Medium,
        fontFeatureSettings = "tnum",
    )

    val Delta = TextStyle(
        fontFamily = Mono,
        fontSize = 11.sp,
        fontWeight = FontWeight.Medium,
        fontFeatureSettings = "tnum",
    )

    val HeroPair = TextStyle(
        fontFamily = Mono,
        fontSize = 12.sp,
        letterSpacing = 0.08.em,
    )

    val HeroNames = TextStyle(
        fontFamily = Sans,
        fontSize = 12.5.sp,
    )

    val ChartTitle = TextStyle(
        fontFamily = Sans,
        fontSize = 13.sp,
        fontWeight = FontWeight.SemiBold,
    )

    val ChartNote = TextStyle(
        fontFamily = Mono,
        fontSize = 10.5.sp,
        fontFeatureSettings = "tnum",
    )

    val StatLabel = TextStyle(
        fontFamily = Mono,
        fontSize = 10.sp,
        letterSpacing = 0.08.em,
    )

    val StatValue = TextStyle(
        fontFamily = Mono,
        fontSize = 14.sp,
        fontWeight = FontWeight.Medium,
        fontFeatureSettings = "tnum",
    )

    val StatNote = TextStyle(
        fontFamily = Sans,
        fontSize = 10.5.sp,
    )

    val Amount = TextStyle(
        fontFamily = Mono,
        fontSize = 28.sp,
        fontWeight = FontWeight.Medium,
        letterSpacing = (-0.03).em,
        fontFeatureSettings = "tnum",
    )

    val Converted = TextStyle(
        fontFamily = Mono,
        fontSize = 21.sp,
        fontWeight = FontWeight.Medium,
        letterSpacing = (-0.03).em,
        fontFeatureSettings = "tnum",
    )

    val TableCell = TextStyle(
        fontFamily = Mono,
        fontSize = 11.5.sp,
        fontFeatureSettings = "tnum",
    )

    val SectionTitle = TextStyle(
        fontFamily = Sans,
        fontSize = 15.sp,
        fontWeight = FontWeight.SemiBold,
    )

    val SectionNote = TextStyle(
        fontFamily = Mono,
        fontSize = 10.sp,
        letterSpacing = 0.08.em,
    )

    val BodySmall = TextStyle(
        fontFamily = Sans,
        fontSize = 11.5.sp,
    )

    val Body = TextStyle(
        fontFamily = Sans,
        fontSize = 12.5.sp,
    )

    val SheetTitle = TextStyle(
        fontFamily = Sans,
        fontSize = 18.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = (-0.015).em,
    )

    val Button = TextStyle(
        fontFamily = Sans,
        fontSize = 14.sp,
        fontWeight = FontWeight.Medium,
    )
}
