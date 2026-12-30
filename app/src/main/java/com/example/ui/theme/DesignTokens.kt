package com.example.ui.theme

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.Shapes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Semantic palette and visual roles from design-preview/ui.css (Light & Flat Dark).
 * Android control sizes are independent dp values; browser pixels do not set touch targets.
 */
@Immutable
data class AppSemanticColors(
    val isDark: Boolean,
    val bg: Color,
    val surface: Color,
    val surface2: Color,
    val field: Color,
    val border: Color,
    val borderStrong: Color,
    val ink: Color,
    val ink2: Color,
    val muted: Color,
    val primary: Color,
    val primaryHover: Color,
    val primarySoft: Color,
    val primaryInk: Color,
    val onPrimary: Color,
    val danger: Color,
    val catA: Color,
    val catB: Color,
    val catInk: Color,
    val catSub: Color,
    val highBg: Color,
    val highInk: Color,
    val mediumBg: Color,
    val mediumInk: Color,
    val lowBg: Color,
    val lowInk: Color,
    val lateBg: Color,
    val lateInk: Color,
    val goodBg: Color,
    val goodInk: Color
)

val LightSemanticColors = AppSemanticColors(
    isDark = false,
    bg = LightBg,
    surface = LightSurface,
    surface2 = LightSurface2,
    field = LightField,
    border = LightBorder,
    borderStrong = LightBorderStrong,
    ink = LightInk,
    ink2 = LightInk2,
    muted = LightMuted,
    primary = LightPrimary,
    primaryHover = LightPrimaryHover,
    primarySoft = LightPrimarySoft,
    primaryInk = LightPrimaryInk,
    onPrimary = LightOnPrimary,
    danger = LightDanger,
    catA = LightCatA,
    catB = LightCatB,
    catInk = LightCatInk,
    catSub = LightCatSub,
    highBg = LightHighBg,
    highInk = LightHighInk,
    mediumBg = LightMediumBg,
    mediumInk = LightMediumInk,
    lowBg = LightLowBg,
    lowInk = LightLowInk,
    lateBg = LightLateBg,
    lateInk = LightLateInk,
    goodBg = LightGoodBg,
    goodInk = LightGoodInk
)

val DarkSemanticColors = AppSemanticColors(
    isDark = true,
    bg = DarkBg,
    surface = DarkSurface,
    surface2 = DarkSurface2,
    field = DarkField,
    border = DarkBorder,
    borderStrong = DarkBorderStrong,
    ink = DarkInk,
    ink2 = DarkInk2,
    muted = DarkMuted,
    primary = DarkPrimary,
    primaryHover = DarkPrimaryHover,
    primarySoft = DarkPrimarySoft,
    primaryInk = DarkPrimaryInk,
    onPrimary = DarkOnPrimary,
    danger = DarkDanger,
    catA = DarkCatA,
    catB = DarkCatB,
    catInk = DarkCatInk,
    catSub = DarkCatSub,
    highBg = DarkHighBg,
    highInk = DarkHighInk,
    mediumBg = DarkMediumBg,
    mediumInk = DarkMediumInk,
    lowBg = DarkLowBg,
    lowInk = DarkLowInk,
    lateBg = DarkLateBg,
    lateInk = DarkLateInk,
    goodBg = DarkGoodBg,
    goodInk = DarkGoodInk
)

val LocalSemanticColors = staticCompositionLocalOf { LightSemanticColors }

@Immutable
data class AppColors(
    val primary: Color,
    val primaryContainer: Color,
    val onPrimary: Color,
    val onPrimaryContainer: Color,
    val primaryFixed: Color,
    val onPrimaryFixed: Color,

    val surface: Color,
    val surfaceVariant: Color,
    val surfaceContainerLowest: Color,
    val surfaceContainerLow: Color,
    val surfaceContainer: Color,
    val surfaceContainerHigh: Color,
    val surfaceContainerHighest: Color,
    val onSurface: Color,
    val onSurfaceVariant: Color,

    val secondary: Color,
    val secondaryContainer: Color,
    val onSecondary: Color,
    val onSecondaryContainer: Color,

    val tertiary: Color,
    val tertiaryContainer: Color,
    val tertiaryFixed: Color,
    val onTertiaryContainer: Color,

    val outline: Color,
    val outlineVariant: Color,

    val error: Color,
    val errorContainer: Color,
    val onErrorContainer: Color,

    // Status colors
    val good: Color,
    val warn: Color,
    val bad: Color,
    val line: Color,
    val muted: Color
)

private fun ColorScheme.appColors(success: Color) = AppColors(
    primary = primary,
    primaryContainer = primaryContainer,
    onPrimary = onPrimary,
    onPrimaryContainer = onPrimaryContainer,
    primaryFixed = LightPrimaryContainer,
    onPrimaryFixed = LightOnPrimaryContainer,
    surface = surface,
    surfaceVariant = surfaceVariant,
    surfaceContainerLowest = surfaceContainerLowest,
    surfaceContainerLow = surfaceContainerLow,
    surfaceContainer = surfaceContainer,
    surfaceContainerHigh = surfaceContainerHigh,
    surfaceContainerHighest = surfaceContainerHighest,
    onSurface = onSurface,
    onSurfaceVariant = onSurfaceVariant,
    secondary = secondary,
    secondaryContainer = secondaryContainer,
    onSecondary = onSecondary,
    onSecondaryContainer = onSecondaryContainer,
    tertiary = tertiary,
    tertiaryContainer = tertiaryContainer,
    tertiaryFixed = LightTertiaryFixed,
    onTertiaryContainer = onTertiaryContainer,
    outline = outline,
    outlineVariant = outlineVariant,
    error = error,
    errorContainer = errorContainer,
    onErrorContainer = onErrorContainer,
    good = success,
    warn = tertiary,
    bad = error,
    line = outlineVariant,
    muted = onSurfaceVariant
)

val AppLightColors = LightColorScheme.appColors(LightGood)
val AppDarkColors = DarkColorScheme.appColors(DarkGood)
val LocalAppColors = staticCompositionLocalOf { AppLightColors }

@Immutable
data class StatusRole(val foreground: Color, val container: Color, val onContainer: Color)

@Immutable
data class StatusColors(val success: StatusRole, val warning: StatusRole, val error: StatusRole, val info: StatusRole)

private fun AppColors.statusColors(successContainer: Color, onSuccessContainer: Color) = StatusColors(
    success = StatusRole(good, successContainer, onSuccessContainer),
    warning = StatusRole(warn, tertiaryContainer, onTertiaryContainer),
    error = StatusRole(error, errorContainer, onErrorContainer),
    info = StatusRole(primary, primaryContainer, onPrimaryContainer)
)

internal val lightStatusColors = AppLightColors.statusColors(LightGoodContainer, LightOnGoodContainer)
internal val darkStatusColors = AppDarkColors.statusColors(DarkGoodContainer, DarkOnGoodContainer)
internal val LocalStatusColors = staticCompositionLocalOf { lightStatusColors }

object AppThemeTokens {
    val semantic: AppSemanticColors
        @Composable
        @ReadOnlyComposable
        get() = LocalSemanticColors.current

    val colors: AppColors
        @Composable
        @ReadOnlyComposable
        get() = LocalAppColors.current

    val status: StatusColors
        @Composable
        @ReadOnlyComposable
        get() = LocalStatusColors.current

    // Shared corner radii: Control is rounded-square; Full is for explicitly circular variants.
    object Shape {
        val Chip = RoundedCornerShape(6.dp)
        val Pill = RoundedCornerShape(8.dp)
        val TileIcon = RoundedCornerShape(9.dp)
        val Control = RoundedCornerShape(12.dp)
        val Card = RoundedCornerShape(14.dp)
        val Dialog = RoundedCornerShape(16.dp)
        val Full = CircleShape

        // Material aliases
        val ExtraSmall = Chip
        val Small = Pill
        val Medium = Control
        val Large = Card
        val ExtraLarge = Dialog
    }

    val materialShapes = Shapes(
        extraSmall = Shape.Chip,
        small = Shape.Pill,
        medium = Shape.Control,
        large = Shape.Card,
        extraLarge = Shape.Dialog
    )

    // Spacing & Gutters Tokens (4dp, 8dp, 12dp, 16dp)
    object Spacing {
        val SpaceXS: Dp = 4.dp
        val SpaceSM: Dp = 8.dp
        val SpaceMD: Dp = 12.dp
        val SpaceLG: Dp = 16.dp
        val SpaceXL: Dp = 24.dp
        val SpaceXXL: Dp = 32.dp
        val Gutter: Dp = 16.dp
        val Margin: Dp = 16.dp
    }

    object Grid {
        // Standard card/content inset; shared cards should consume this rather than literal padding.
        val PanelPadding = Spacing.SpaceLG
        val Gap = Spacing.SpaceMD
        val MinCardWidth = 144.dp
        val MaxContentWidth = 840.dp
        val DockClearance = 96.dp
    }

    object Control {
        val TouchTarget = 48.dp
        val InputHeight = 44.dp
        val IconButton = 40.dp
        val Avatar = 36.dp
        val Icon = 18.dp
        val SmallIcon = 16.dp
        val Checkbox = 20.dp
        val BadgeHeight = 23.dp
        val Stroke = 1.dp
        val AppBar = 56.dp
        val Fab = 48.dp
    }

    /** Standardized visual icon dimensions (touch targets remain >= 48dp). */
    object IconSize {
        val Chevron: Dp = 14.dp
        val InlineMeta: Dp = 16.dp
        val Toolbar: Dp = 18.dp
        val NavigationBack: Dp = 18.dp
        val SearchFilterSort: Dp = 18.dp
        val Selection: Dp = 20.dp
        val BottomNav: Dp = 20.dp
        val BulkAction: Dp = 20.dp
        val PrimaryAdd: Dp = 22.dp
    }

    /** Centralized native Android Material 3 form dimensions. */
    object Form {
        val InputRadius: Dp = 12.dp
        val InputBorderWidth: Dp = 1.dp
        val InputMinHeight: Dp = 52.dp
        val SelectorMinHeight: Dp = 52.dp
        val HorizontalPadding: Dp = 16.dp
        val FieldSpacing: Dp = 10.dp
        val PairedFieldGap: Dp = 8.dp
        val SectionSpacing: Dp = 16.dp
        val IconSize: Dp = 20.dp
        val ButtonHeight: Dp = 48.dp
        val ButtonRadius: Dp = 12.dp
    }

    object State {
        const val Hover = 0.08f
        const val Pressed = 0.12f
        const val DisabledContent = 0.45f
        const val DisabledContainer = 0.12f
    }

    // Elevation & Shadows Tokens (soft minimal in Light, flat in Dark)
    object Elevation {
        val Level0: Dp = 0.dp
        val Level1: Dp = 1.dp
        val Level2: Dp = 2.dp
        val Level3: Dp = 4.dp
        val Level4: Dp = 6.dp
        val Level5: Dp = 8.dp

        const val AmbientAlphaLow = 0.03f
        const val AmbientAlphaHigh = 0.08f
    }
}

fun Modifier.softAccentShadow(
    color: Color = Color.Black,
    alpha: Float = 0.16f,
    offsetY: Dp = 8.dp,
    blurRadius: Dp = 20.dp,
    cornerRadius: Dp = 100.dp
): Modifier = this.drawBehind {
    val shadowColor = color.copy(alpha = alpha).toArgb()
    val transparent = color.copy(alpha = 0f).toArgb()

    drawIntoCanvas { canvas ->
        val paint = Paint()
        val frameworkPaint = paint.asFrameworkPaint()
        frameworkPaint.color = transparent
        frameworkPaint.setShadowLayer(
            blurRadius.toPx(),
            0f,
            offsetY.toPx(),
            shadowColor
        )
        canvas.drawRoundRect(
            left = 0f,
            top = 0f,
            right = size.width,
            bottom = size.height,
            radiusX = cornerRadius.toPx(),
            radiusY = cornerRadius.toPx(),
            paint = paint
        )
    }
}

