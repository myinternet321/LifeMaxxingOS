package com.example.ui.theme

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
 * Production-Grade Jetpack Compose Design Token Architecture
 * Conforms to Material Design 3 Expressive System & WCAG AA contrast standards.
 */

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

// Light Color Palette Tokens
val AppLightColors = AppColors(
    primary = Color(0xFF3525CD),
    primaryContainer = Color(0xFF4F46E5),
    onPrimary = Color(0xFFFFFFFF),
    onPrimaryContainer = Color(0xFFDAD7FF),
    primaryFixed = Color(0xFFDAD7FF),
    onPrimaryFixed = Color(0xFF0F0069),

    surface = Color(0xFFFAF8FF),
    surfaceVariant = Color(0xFFDAE2FD),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF2F3FF),
    surfaceContainer = Color(0xFFEAEDFF),
    surfaceContainerHigh = Color(0xFFE2E7FF),
    surfaceContainerHighest = Color(0xFFDAE2FD),
    onSurface = Color(0xFF0F172A),
    onSurfaceVariant = Color(0xFF475569),

    secondary = Color(0xFF006C49),
    secondaryContainer = Color(0xFF6CF8BB),
    onSecondary = Color(0xFFFFFFFF),
    onSecondaryContainer = Color(0xFF002114),

    tertiary = Color(0xFF684000),
    tertiaryContainer = Color(0xFF885500),
    tertiaryFixed = Color(0xFFFFDDB8),
    onTertiaryContainer = Color(0xFFFFD4A4),

    outline = Color(0xFF777587),
    outlineVariant = Color(0xFFC7C4D8),

    error = Color(0xFFBA1A1A),
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF93000A),

    good = Color(0xFF006C49),
    warn = Color(0xFFD97706),
    bad = Color(0xFFBA1A1A),
    line = Color(0xFFC7C4D8),
    muted = Color(0xFF777587)
)

// Dark Color Palette Tokens
val AppDarkColors = AppColors(
    primary = Color(0xFFC3C0FF),
    primaryContainer = Color(0xFF3323CC),
    onPrimary = Color(0xFF0F0069),
    onPrimaryContainer = Color(0xFFE2DFFF),
    primaryFixed = Color(0xFFDAD7FF),
    onPrimaryFixed = Color(0xFF0F0069),

    surface = Color(0xFF131B2E),
    surfaceVariant = Color(0xFF283044),
    surfaceContainerLowest = Color(0xFF0B0F19),
    surfaceContainerLow = Color(0xFF182035),
    surfaceContainer = Color(0xFF1E263C),
    surfaceContainerHigh = Color(0xFF232B43),
    surfaceContainerHighest = Color(0xFF2A3450),
    onSurface = Color(0xFFF8FAFC),
    onSurfaceVariant = Color(0xFFCBD5E1),

    secondary = Color(0xFF006C49),
    secondaryContainer = Color(0xFF6CF8BB),
    onSecondary = Color(0xFF003824),
    onSecondaryContainer = Color(0xFF89FFD6),

    tertiary = Color(0xFF684000),
    tertiaryContainer = Color(0xFF885500),
    tertiaryFixed = Color(0xFFFFDDB8),
    onTertiaryContainer = Color(0xFFFFD4A4),

    outline = Color(0xFF777587),
    outlineVariant = Color(0xFFC7C4D8),

    error = Color(0xFFBA1A1A),
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF93000A),

    good = Color(0xFF10B981),
    warn = Color(0xFFF59E0B),
    bad = Color(0xFFEF4444),
    line = Color(0xFF283044),
    muted = Color(0xFF94A3B8)
)

val LocalAppColors = staticCompositionLocalOf { AppLightColors }

object AppThemeTokens {
    val colors: AppColors
        @Composable
        @ReadOnlyComposable
        get() = LocalAppColors.current

    // Corner Radius Tokens
    object Shape {
        val ExtraSmall = RoundedCornerShape(4.dp)
        val Small = RoundedCornerShape(8.dp)       // Buttons, Chips, Input fields
        val Medium = RoundedCornerShape(12.dp)     // Standard control containers
        val Large = RoundedCornerShape(16.dp)      // Secondary elements
        val ExtraLarge = RoundedCornerShape(20.dp) // Cards, Containers, Banners
        val Full = CircleShape                     // Pills, Floating Action Buttons
    }

    // Spacing & Gutters Tokens
    object Spacing {
        val SpaceXS: Dp = 4.dp
        val SpaceSM: Dp = 8.dp
        val SpaceMD: Dp = 12.dp
        val SpaceLG: Dp = 16.dp
        val SpaceXL: Dp = 24.dp
        val Gutter: Dp = 16.dp
        val Margin: Dp = 16.dp
    }

    // Elevation & Shadows Tokens
    object Elevation {
        val Level0: Dp = 0.dp
        val Level1: Dp = 1.dp
        val Level2: Dp = 3.dp
        val Level3: Dp = 6.dp
        val Level4: Dp = 8.dp
        val Level5: Dp = 12.dp

        // Ambient elevation alpha overlay
        const val AmbientAlphaLow = 0.03f
        const val AmbientAlphaHigh = 0.08f
    }
}

/**
 * Soft drop shadow modifier for floating elements:
 * offset Y = 8.dp, blur = 20.dp, alpha 0.45f on primary accent.
 */
fun Modifier.softAccentShadow(
    color: Color = Color(0xFF3525CD),
    alpha: Float = 0.45f,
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
