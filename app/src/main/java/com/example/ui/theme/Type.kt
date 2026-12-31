package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontSynthesis
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.example.R

// LIFE OS Master Design System Font Family: bundled static Poppins weights (400/500/600/700)
val PoppinsFontFamily: FontFamily = FontFamily(
    Font(resId = R.font.poppins_regular, weight = FontWeight.Normal),
    Font(resId = R.font.poppins_medium, weight = FontWeight.Medium),
    Font(resId = R.font.poppins_semibold, weight = FontWeight.SemiBold),
    Font(resId = R.font.poppins_bold, weight = FontWeight.Bold)
)

// Primary application font family & backward-compatible aliases
val AppFontFamily: FontFamily = PoppinsFontFamily
val PlusJakartaSansFontFamily: FontFamily = PoppinsFontFamily
val InterFontFamily: FontFamily = PoppinsFontFamily

private fun style(size: Int, leading: Int, weight: FontWeight, trackingEm: Float = 0f) = TextStyle(
    fontFamily = AppFontFamily,
    fontSize = size.sp,
    lineHeight = leading.sp,
    fontWeight = weight,
    fontSynthesis = FontSynthesis.All,
    letterSpacing = trackingEm.em
)

// Centralized Material 3 typography scale (Poppins, LIFE OS Master hierarchy).
val Typography = Typography(
    displayLarge = style(28, 34, FontWeight.SemiBold, -0.01f),
    displayMedium = style(26, 32, FontWeight.SemiBold, -0.01f),
    displaySmall = style(22, 28, FontWeight.SemiBold, -0.01f),
    headlineLarge = style(26, 32, FontWeight.SemiBold, -0.01f),   // main tab title / hero stat
    headlineMedium = style(22, 28, FontWeight.SemiBold, -0.01f),  // sheet / form title
    headlineSmall = style(18, 24, FontWeight.SemiBold, -0.01f),   // section heading
    titleLarge = style(20, 26, FontWeight.SemiBold, -0.01f),      // ScreenTitle
    titleMedium = style(16, 22, FontWeight.SemiBold, -0.005f),    // SectionHeading
    titleSmall = style(15, 21, FontWeight.SemiBold, 0f),          // SubsectionHeading
    bodyLarge = style(15, 22, FontWeight.Normal, 0f),             // Primary row / body
    bodyMedium = style(14, 21, FontWeight.Normal, 0f),            // Body / InputValue
    bodySmall = style(12, 17, FontWeight.Normal, 0f),             // SupportingText / Meta
    labelLarge = style(15, 20, FontWeight.SemiBold, 0f),          // Action ButtonLabel
    labelMedium = style(12, 16, FontWeight.Medium, 0f),           // NavigationLabel / Chip
    labelSmall = style(11, 15, FontWeight.SemiBold, 0.04f)        // BadgeLabel / Eyebrow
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

private val CanonicalScreenTitle = style(20, 26, FontWeight.SemiBold, -0.01f)
private val CanonicalSectionHeading = style(18, 24, FontWeight.SemiBold, -0.01f)
private val CanonicalSubsectionHeading = style(15, 21, FontWeight.SemiBold, 0f)
private val CanonicalCardTitle = style(15, 21, FontWeight.Medium, 0f)
private val CanonicalSettingsRowTitle = style(15, 21, FontWeight.Medium, 0f)
private val CanonicalBody = style(14, 21, FontWeight.Normal, 0f)
private val CanonicalInputValue = style(14, 20, FontWeight.Normal, 0f)
private val CanonicalSearchPlaceholder = style(14, 20, FontWeight.Normal, 0f)
private val CanonicalSupportingText = style(12, 17, FontWeight.Normal, 0f)
private val CanonicalSectionLabel = style(12, 16, FontWeight.SemiBold, 0.08f)
private val CanonicalButtonLabel = style(15, 20, FontWeight.SemiBold, 0f)
private val CanonicalNavigationLabel = style(12, 16, FontWeight.Medium, 0f)
private val CanonicalBadgeLabel = style(11, 15, FontWeight.SemiBold, 0f)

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

