@file:OptIn(ExperimentalTextApi::class)

package duxtami.gramly.app.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import duxtami.gramly.app.R

/**
 * Google Sans Flex variable font families tuned with expressive roundness (ROND)
 * and optical sizing (opsz) axes across display and body text hierarchies,
 * matching LastTrack's Material 3 Expressive typography system.
 */
private fun googleSansFlexFamily(roundness: Float, opticalSize: Float): FontFamily = FontFamily(
    Font(
        resId = R.font.google_sans_flex,
        weight = FontWeight.Normal,
        variationSettings = FontVariation.Settings(
            FontVariation.weight(400),
            FontVariation.Setting("ROND", roundness),
            FontVariation.Setting("opsz", opticalSize),
        ),
    ),
    Font(
        resId = R.font.google_sans_flex,
        weight = FontWeight.Medium,
        variationSettings = FontVariation.Settings(
            FontVariation.weight(500),
            FontVariation.Setting("ROND", roundness),
            FontVariation.Setting("opsz", opticalSize),
        ),
    ),
    Font(
        resId = R.font.google_sans_flex,
        weight = FontWeight.SemiBold,
        variationSettings = FontVariation.Settings(
            FontVariation.weight(600),
            FontVariation.Setting("ROND", roundness),
            FontVariation.Setting("opsz", opticalSize),
        ),
    ),
    Font(
        resId = R.font.google_sans_flex,
        weight = FontWeight.Bold,
        variationSettings = FontVariation.Settings(
            FontVariation.weight(700),
            FontVariation.Setting("ROND", roundness),
            FontVariation.Setting("opsz", opticalSize),
        ),
    ),
    Font(
        resId = R.font.google_sans_flex,
        weight = FontWeight.ExtraBold,
        variationSettings = FontVariation.Settings(
            FontVariation.weight(800),
            FontVariation.Setting("ROND", roundness),
            FontVariation.Setting("opsz", opticalSize),
        ),
    ),
    Font(
        resId = R.font.google_sans_flex,
        weight = FontWeight.Black,
        variationSettings = FontVariation.Settings(
            FontVariation.weight(900),
            FontVariation.Setting("ROND", roundness),
            FontVariation.Setting("opsz", opticalSize),
        ),
    ),
)

val DisplayFontFamily: FontFamily = googleSansFlexFamily(roundness = 100f, opticalSize = 32f)
val BodyFontFamily: FontFamily = googleSansFlexFamily(roundness = 55f, opticalSize = 16f)

/**
 * A one-off Roboto Flex family pinned to an exact weight/width on the variation
 * axes. Used by the hero numeral so its weight and width can animate smoothly.
 */
@Composable
fun rememberRobotoFlexAxis(weightAxis: Int, width: Float = 100f): FontFamily =
    remember(weightAxis, width) {
        FontFamily(
            Font(
                resId = R.font.roboto_flex,
                variationSettings = FontVariation.Settings(
                    FontVariation.weight(weightAxis.coerceIn(100, 1000)),
                    FontVariation.width(width),
                ),
            )
        )
    }

private val Base = Typography()

val ExpressiveTypography = Typography(
    displayLarge = Base.displayLarge.copy(
        fontFamily = DisplayFontFamily,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-1.0).sp,
    ),
    displayMedium = Base.displayMedium.copy(
        fontFamily = DisplayFontFamily,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.75).sp,
    ),
    displaySmall = Base.displaySmall.copy(
        fontFamily = DisplayFontFamily,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.5).sp,
    ),
    headlineLarge = Base.headlineLarge.copy(
        fontFamily = DisplayFontFamily,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.5).sp,
        lineHeight = 38.sp,
    ),
    headlineMedium = Base.headlineMedium.copy(
        fontFamily = DisplayFontFamily,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = (-0.25).sp,
    ),
    headlineSmall = Base.headlineSmall.copy(
        fontFamily = DisplayFontFamily,
        fontWeight = FontWeight.SemiBold,
    ),
    titleLarge = Base.titleLarge.copy(
        fontFamily = DisplayFontFamily,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.2).sp,
    ),
    titleMedium = Base.titleMedium.copy(
        fontFamily = DisplayFontFamily,
        fontWeight = FontWeight.SemiBold,
    ),
    titleSmall = Base.titleSmall.copy(
        fontFamily = BodyFontFamily,
        fontWeight = FontWeight.SemiBold,
    ),
    bodyLarge = Base.bodyLarge.copy(
        fontFamily = BodyFontFamily,
        fontWeight = FontWeight.Normal,
    ),
    bodyMedium = Base.bodyMedium.copy(
        fontFamily = BodyFontFamily,
        fontWeight = FontWeight.Normal,
    ),
    bodySmall = Base.bodySmall.copy(
        fontFamily = BodyFontFamily,
        fontWeight = FontWeight.Normal,
    ),
    labelLarge = Base.labelLarge.copy(
        fontFamily = BodyFontFamily,
        fontWeight = FontWeight.SemiBold,
    ),
    labelMedium = Base.labelMedium.copy(
        fontFamily = BodyFontFamily,
        fontWeight = FontWeight.SemiBold,
    ),
    labelSmall = Base.labelSmall.copy(
        fontFamily = BodyFontFamily,
        fontWeight = FontWeight.Medium,
    ),
)
