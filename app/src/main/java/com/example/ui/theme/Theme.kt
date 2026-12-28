package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

@Immutable
data class ExtendedColors(
    val good: Color,
    val warn: Color,
    val bad: Color,
    val line: Color,
    val accent2: Color,
    val muted: Color
)

val LocalExtendedColors = staticCompositionLocalOf {
    ExtendedColors(
        good = LightGood,
        warn = LightWarn,
        bad = LightBad,
        line = LightLine,
        accent2 = LightAccent2,
        muted = LightMuted
    )
}

val LocalIs24HourFormat = staticCompositionLocalOf { false }

@Composable
fun formatTime(timeStr: String): String {
    val is24 = LocalIs24HourFormat.current
    return com.example.data.local.DateUtils.formatTime(timeStr, is24)
}

val LightColorScheme = lightColorScheme(
    primary = LightPrimary,
    onPrimary = LightOnPrimary,
    primaryContainer = LightPrimaryContainer,
    onPrimaryContainer = LightOnPrimaryContainer,
    secondary = LightSecondary,
    onSecondary = LightOnSecondary,
    secondaryContainer = LightSecondaryContainer,
    onSecondaryContainer = LightOnSecondaryContainer,
    tertiary = LightTertiary,
    onTertiary = Color.White,
    surfaceTint = LightPrimary,
    surfaceDim = LightSurfaceContainerHighest,
    surfaceBright = LightSurfaceContainerLowest,
    inverseSurface = DarkSurfaceContainerHigh,
    inverseOnSurface = DarkTextPrimary,
    inversePrimary = DarkPrimary,
    tertiaryContainer = LightTertiaryContainer,
    onTertiaryContainer = LightOnTertiaryContainer,
    background = LightBg,
    onBackground = LightInk,
    surface = LightSurface,
    onSurface = LightInk,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightTextSecondary,
    surfaceContainerLowest = LightSurfaceContainerLowest,
    surfaceContainerLow = LightSurfaceContainerLow,
    surfaceContainer = LightSurfaceContainer,
    surfaceContainerHigh = LightSurfaceContainerHigh,
    surfaceContainerHighest = LightSurfaceContainerHighest,
    outline = LightOutline,
    outlineVariant = LightOutlineVariant,
    error = LightError,
    onError = Color.White,
    errorContainer = LightErrorContainer,
    onErrorContainer = LightOnErrorContainer
)

val DarkColorScheme = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = DarkOnPrimary,
    primaryContainer = DarkPrimaryContainer,
    onPrimaryContainer = DarkOnPrimaryContainer,
    secondary = DarkSecondary,
    onSecondary = DarkOnSecondary,
    secondaryContainer = DarkSecondaryContainer,
    onSecondaryContainer = DarkOnSecondaryContainer,
    tertiary = DarkTertiary,
    onTertiary = DarkOnTertiary,
    surfaceTint = DarkPrimary,
    surfaceDim = DarkSurfaceContainerLowest,
    surfaceBright = DarkSurfaceContainerHighest,
    inverseSurface = LightSurfaceContainerHigh,
    inverseOnSurface = LightTextPrimary,
    inversePrimary = LightPrimary,
    tertiaryContainer = DarkTertiaryContainer,
    onTertiaryContainer = DarkOnTertiaryContainer,
    background = DarkBg,
    onBackground = DarkInk,
    surface = DarkSurface,
    onSurface = DarkInk,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkTextSecondary,
    surfaceContainerLowest = DarkSurfaceContainerLowest,
    surfaceContainerLow = DarkSurfaceContainerLow,
    surfaceContainer = DarkSurfaceContainer,
    surfaceContainerHigh = DarkSurfaceContainerHigh,
    surfaceContainerHighest = DarkSurfaceContainerHighest,
    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant,
    error = DarkError,
    onError = DarkOnError,
    errorContainer = DarkErrorContainer,
    onErrorContainer = DarkOnErrorContainer
)

@Composable
fun LifeMaxxingTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val appColors = if (darkTheme) AppDarkColors else AppLightColors
    val semanticColors = if (darkTheme) DarkSemanticColors else LightSemanticColors
    val extendedColors = if (darkTheme) {
        ExtendedColors(
            good = DarkGood,
            warn = DarkWarn,
            bad = DarkBad,
            line = DarkLine,
            accent2 = DarkAccent2,
            muted = DarkMuted
        )
    } else {
        ExtendedColors(
            good = LightGood,
            warn = LightWarn,
            bad = LightBad,
            line = LightLine,
            accent2 = LightAccent2,
            muted = LightMuted
        )
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                val insetsController = WindowCompat.getInsetsController(window, view)
                insetsController.isAppearanceLightStatusBars = !darkTheme
                insetsController.isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    CompositionLocalProvider(
        LocalExtendedColors provides extendedColors,
        LocalAppColors provides appColors,
        LocalSemanticColors provides semanticColors,
        LocalStatusColors provides if (darkTheme) darkStatusColors else lightStatusColors,
        LocalAppTypography provides AppTypographyTokens
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = AppMaterialShapes,
            content = content
        )
    }
}

// Keep backward compatibility for tests
@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    LifeMaxxingTheme(darkTheme = darkTheme, content = content)
}
