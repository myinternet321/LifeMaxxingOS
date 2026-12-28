package com.example.ui.theme

import android.os.Build
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontSynthesis
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.example.R

// Variations require API 26. Below that, declare only the bundled default (400) face:
// synthesis is an approximation, not exact 500/600/700/800 static-weight rendering.
@OptIn(ExperimentalTextApi::class)
val PlusJakartaSansFontFamily = if (Build.VERSION.SDK_INT >= 26) {
    FontFamily(
        Font(
            resId = R.font.plus_jakarta_sans,
            weight = FontWeight.Normal,
            variationSettings = FontVariation.Settings(FontVariation.weight(400))
        ),
        Font(
            resId = R.font.plus_jakarta_sans,
            weight = FontWeight.Medium,
            variationSettings = FontVariation.Settings(FontVariation.weight(500))
        ),
        Font(
            resId = R.font.plus_jakarta_sans,
            weight = FontWeight.SemiBold,
            variationSettings = FontVariation.Settings(FontVariation.weight(600))
        ),
        Font(
            resId = R.font.plus_jakarta_sans,
            weight = FontWeight.Bold,
            variationSettings = FontVariation.Settings(FontVariation.weight(700))
        ),
        Font(
            resId = R.font.plus_jakarta_sans,
            weight = FontWeight.ExtraBold,
            variationSettings = FontVariation.Settings(FontVariation.weight(800))
        )
    )
} else {
    FontFamily(Font(resId = R.font.plus_jakarta_sans, weight = FontWeight.Normal))
}

// Backward-compatible alias
val InterFontFamily = PlusJakartaSansFontFamily

private fun style(size: Int, leading: Int, weight: FontWeight, trackingEm: Float = 0f) = TextStyle(
    fontFamily = PlusJakartaSansFontFamily,
    fontSize = size.sp,
    lineHeight = leading.sp,
    fontWeight = weight,
    fontSynthesis = FontSynthesis.All,
    letterSpacing = trackingEm.em
)

// Android role sizes are deliberate sp values, not a scale factor over the browser preview.
// Material and extended roles share this readable hierarchy in both Light and Dark.
val Typography = Typography(
    displayLarge = style(30, 36, FontWeight.Bold, -0.025f),
    displayMedium = style(24, 30, FontWeight.Bold, -0.025f),
    displaySmall = style(21, 27, FontWeight.Bold, -0.025f),
    headlineLarge = style(22, 28, FontWeight.Bold, -0.025f),   // h1 / stat value
    headlineMedium = style(21, 27, FontWeight.Bold, -0.02f),   // screen title
    headlineSmall = style(18, 24, FontWeight.Bold, -0.015f),
    titleLarge = style(21, 27, FontWeight.Bold, -0.02f),       // screen title
    titleMedium = style(16, 22, FontWeight.Bold, -0.015f),     // section title
    titleSmall = style(15, 21, FontWeight.Bold, 0f),           // compact card title
    bodyLarge = style(15, 22, FontWeight.Medium, 0f),
    bodyMedium = style(14, 20, FontWeight.Medium, 0f),         // body
    bodySmall = style(13, 18, FontWeight.Normal, 0f),          // secondary text
    labelLarge = style(14, 20, FontWeight.SemiBold, 0f),       // button labels
    labelMedium = style(12, 16, FontWeight.SemiBold, 0f),      // tab text / chips / field labels
    labelSmall = style(11, 14, FontWeight.SemiBold, 0f)        // compact metadata / dock
)

@Immutable
data class ExtendedTypography(
    val headTitle: TextStyle,
    val sectionTitle: TextStyle,
    val cardTitle: TextStyle,
    val body: TextStyle,
    val description: TextStyle,
    val chip: TextStyle,
    val eyebrow: TextStyle,
    val dockLabel: TextStyle,
    // Legacy aliases preserved for compatibility
    val headlineLarge: TextStyle,
    val headlineMedium: TextStyle,
    val headlineSmall: TextStyle,
    val titleMedium: TextStyle,
    val bodyLarge: TextStyle,
    val bodyMedium: TextStyle,
    val labelMedium: TextStyle,
    val labelSmall: TextStyle,
    val labelExtraSmall: TextStyle
)

val AppTypographyTokens = ExtendedTypography(
    headTitle = Typography.titleLarge,
    sectionTitle = Typography.titleMedium,
    cardTitle = style(16, 22, FontWeight.Bold, 0f),
    body = Typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
    description = Typography.bodySmall,
    chip = style(11, 15, FontWeight.SemiBold, 0f),
    eyebrow = style(11, 14, FontWeight.Bold, 0.08f),
    dockLabel = Typography.labelSmall,
    headlineLarge = Typography.headlineLarge,
    headlineMedium = Typography.headlineMedium,
    headlineSmall = Typography.headlineSmall,
    titleMedium = Typography.titleMedium,
    bodyLarge = Typography.bodyLarge,
    bodyMedium = Typography.bodyMedium,
    labelMedium = Typography.labelMedium,
    labelSmall = Typography.labelSmall,
    labelExtraSmall = Typography.labelSmall
)

val LocalAppTypography = staticCompositionLocalOf { AppTypographyTokens }

object AppThemeTypography {
    val typography: ExtendedTypography
        @Composable
        @ReadOnlyComposable
        get() = LocalAppTypography.current
}

