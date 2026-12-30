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
val PlusJakartaSansFontFamily: FontFamily = if (Build.VERSION.SDK_INT >= 26) {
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

// Primary application font family & backward-compatible alias
val AppFontFamily: FontFamily = PlusJakartaSansFontFamily
val InterFontFamily: FontFamily = PlusJakartaSansFontFamily

private fun style(size: Int, leading: Int, weight: FontWeight, trackingEm: Float = 0f) = TextStyle(
    fontFamily = AppFontFamily,
    fontSize = size.sp,
    lineHeight = leading.sp,
    fontWeight = weight,
    fontSynthesis = FontSynthesis.All,
    letterSpacing = trackingEm.em
)

// Centralized Material 3 typography scale (Roboto, compact native Android hierarchy).
val Typography = Typography(
    displayLarge = style(28, 36, FontWeight.SemiBold, -0.02f),
    displayMedium = style(24, 32, FontWeight.SemiBold, -0.02f),
    displaySmall = style(20, 28, FontWeight.SemiBold, -0.015f),
    headlineLarge = style(20, 28, FontWeight.SemiBold, -0.015f),  // screen title / stat value
    headlineMedium = style(20, 28, FontWeight.SemiBold, -0.015f), // screen title
    headlineSmall = style(16, 22, FontWeight.SemiBold, -0.01f),   // section heading
    titleLarge = style(20, 28, FontWeight.SemiBold, -0.015f),     // ScreenTitle
    titleMedium = style(16, 22, FontWeight.SemiBold, -0.01f),     // SectionHeading
    titleSmall = style(15, 21, FontWeight.SemiBold, 0f),          // SubsectionHeading
    bodyLarge = style(14, 20, FontWeight.Normal, 0f),             // Body / InputValue
    bodyMedium = style(14, 20, FontWeight.Normal, 0f),            // Body
    bodySmall = style(13, 18, FontWeight.Normal, 0f),             // SupportingText
    labelLarge = style(14, 20, FontWeight.Medium, 0f),            // ButtonLabel
    labelMedium = style(12, 16, FontWeight.Medium, 0f),           // BadgeLabel / NavigationLabel
    labelSmall = style(12, 16, FontWeight.Medium, 0f)             // NavigationLabel / SectionLabel
)

@Immutable
data class ExtendedTypography(
    // Canonical semantic typography tokens
    val screenTitle: TextStyle,
    val sectionHeading: TextStyle,
    val subsectionHeading: TextStyle,
    val cardTitle: TextStyle,
    val settingsRowTitle: TextStyle,
    val body: TextStyle,
    val inputValue: TextStyle,
    val searchPlaceholder: TextStyle,
    val supportingText: TextStyle,
    val sectionLabel: TextStyle,
    val buttonLabel: TextStyle,
    val navigationLabel: TextStyle,
    val badgeLabel: TextStyle,
    // Backward-compatible semantic aliases
    val headTitle: TextStyle,
    val sectionTitle: TextStyle,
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

private val CanonicalScreenTitle = style(20, 28, FontWeight.SemiBold, -0.015f)
private val CanonicalSectionHeading = style(16, 22, FontWeight.SemiBold, -0.01f)
private val CanonicalSubsectionHeading = style(15, 21, FontWeight.SemiBold, 0f)
private val CanonicalCardTitle = style(14, 20, FontWeight.Medium, 0f)
private val CanonicalSettingsRowTitle = style(14, 20, FontWeight.Medium, 0f)
private val CanonicalBody = style(14, 20, FontWeight.Normal, 0f)
private val CanonicalInputValue = style(14, 20, FontWeight.Normal, 0f)
private val CanonicalSearchPlaceholder = style(14, 20, FontWeight.Normal, 0f)
private val CanonicalSupportingText = style(13, 18, FontWeight.Normal, 0f)
private val CanonicalSectionLabel = style(12, 16, FontWeight.SemiBold, 0.04f)
private val CanonicalButtonLabel = style(14, 20, FontWeight.Medium, 0f)
private val CanonicalNavigationLabel = style(12, 16, FontWeight.Medium, 0f)
private val CanonicalBadgeLabel = style(12, 16, FontWeight.Medium, 0f)

val AppTypographyTokens = ExtendedTypography(
    screenTitle = CanonicalScreenTitle,
    sectionHeading = CanonicalSectionHeading,
    subsectionHeading = CanonicalSubsectionHeading,
    cardTitle = CanonicalCardTitle,
    settingsRowTitle = CanonicalSettingsRowTitle,
    body = CanonicalBody,
    inputValue = CanonicalInputValue,
    searchPlaceholder = CanonicalSearchPlaceholder,
    supportingText = CanonicalSupportingText,
    sectionLabel = CanonicalSectionLabel,
    buttonLabel = CanonicalButtonLabel,
    navigationLabel = CanonicalNavigationLabel,
    badgeLabel = CanonicalBadgeLabel,
    headTitle = CanonicalScreenTitle,
    sectionTitle = CanonicalSectionHeading,
    description = CanonicalSupportingText,
    chip = CanonicalBadgeLabel,
    eyebrow = CanonicalSectionLabel,
    dockLabel = CanonicalNavigationLabel,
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

