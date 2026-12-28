package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// ==========================================================================
// Unified LifeMaxxing OS Color Tokens (Light & Flat Dark)
// ==========================================================================

// Light Mode Tokens
val LightBg = Color(0xFFF6F7FB)
val LightSurface = Color(0xFFFFFFFF)
val LightSurface2 = Color(0xFFF1F3F9)
val LightField = Color(0xFFFFFFFF)
val LightBorder = Color(0xFFE4E8F2)
val LightBorderStrong = Color(0xFFD3DAE8)
val LightInk = Color(0xFF141824)
val LightInk2 = Color(0xFF3B4459)
val LightMuted = Color(0xFF78829A)

val LightPrimary = Color(0xFF2563EB)
val LightPrimaryHover = Color(0xFF1D4ED8)
val LightPrimarySoft = Color(0xFFEAF1FF)
val LightPrimaryInk = Color(0xFF2563EB)
val LightOnPrimary = Color(0xFFFFFFFF)
val LightDanger = Color(0xFFEF4444)

val LightCatA = Color(0xFF4F6EF7)
val LightCatB = Color(0xFF2B86F6)
val LightCatInk = Color(0xFFFFFFFF)
val LightCatSub = Color(0xFFE6EEFF)

// Light Semantic Status & Priority Badges
val LightHighBg = Color(0xFFFEF3C7)
val LightHighInk = Color(0xFFB45309)
val LightMediumBg = Color(0xFFDBEAFE)
val LightMediumInk = Color(0xFF1D4ED8)
val LightLowBg = Color(0xFFDCFCE7)
val LightLowInk = Color(0xFF15803D)
val LightLateBg = Color(0xFFFEE2E2)
val LightLateInk = Color(0xFFB91C1C)
val LightGoodBg = Color(0xFFDCFCE7)
val LightGoodInk = Color(0xFF16A34A)

// Dark Mode Tokens (Strictly Flat — Zero Gradients)
val DarkBg = Color(0xFF11141C)
val DarkSurface = Color(0xFF181C26)
val DarkSurface2 = Color(0xFF202635)
val DarkField = Color(0xFF151923)
val DarkBorder = Color(0xFF262D3F)
val DarkBorderStrong = Color(0xFF343E56)
val DarkInk = Color(0xFFF3F5FA)
val DarkInk2 = Color(0xFFCDD4E5)
val DarkMuted = Color(0xFF8E99B2)

val DarkPrimary = Color(0xFF3B82F6)
val DarkPrimaryHover = Color(0xFF2563EB)
val DarkPrimarySoft = Color(0xFF1D2C4A)
val DarkPrimaryInk = Color(0xFF7AB3FF)
val DarkOnPrimary = Color(0xFFFFFFFF)
val DarkDanger = Color(0xFFF87171)

val DarkCatA = Color(0xFF243B6B)
val DarkCatB = Color(0xFF1E3A5F)
val DarkCatInk = Color(0xFFF3F5FA)
val DarkCatSub = Color(0xFFB7C8EA)

// Dark Semantic Status & Priority Badges
val DarkHighBg = Color(0x29F59E0B) // rgba(245, 158, 11, 0.16)
val DarkHighInk = Color(0xFFFBBF24)
val DarkMediumBg = Color(0x2E3B82F6) // rgba(59, 130, 246, 0.18)
val DarkMediumInk = Color(0xFF60A5FA)
val DarkLowBg = Color(0x2922C55E) // rgba(34, 197, 94, 0.16)
val DarkLowInk = Color(0xFF4ADE80)
val DarkLateBg = Color(0x2EEF4444) // rgba(239, 68, 68, 0.18)
val DarkLateInk = Color(0xFFF87171)
val DarkGoodBg = Color(0x2922C55E) // rgba(34, 197, 94, 0.16)
val DarkGoodInk = Color(0xFF4ADE80)

// Material 3 Compatibility Aliases
val LightPrimaryContainer = LightPrimarySoft
val LightOnPrimaryContainer = LightPrimaryInk
val LightSecondary = LightInk2
val LightOnSecondary = Color.White
val LightSecondaryContainer = LightSurface2
val LightOnSecondaryContainer = LightInk
val LightTertiary = LightHighInk
val LightTertiaryContainer = LightHighBg
val LightOnTertiaryContainer = LightHighInk
val LightTertiaryFixed = LightTertiaryContainer

val LightSurfaceContainerLowest = LightBg
val LightSurfaceContainerLow = LightSurface
val LightSurfaceContainer = LightSurface
val LightSurfaceContainerHigh = LightSurface2
val LightSurfaceContainerHighest = LightBorder
val LightSurfaceVariant = LightSurface2
val LightTextPrimary = LightInk
val LightTextSecondary = LightMuted
val LightOutline = LightBorderStrong
val LightOutlineVariant = LightBorder

val LightError = LightDanger
val LightErrorContainer = LightLateBg
val LightOnErrorContainer = LightLateInk
val LightGood = LightGoodInk
val LightGoodContainer = LightGoodBg
val LightOnGoodContainer = LightLowInk
val LightWarn = LightHighInk
val LightBad = LightLateInk
val LightBackground = LightBg
val LightInputBase = LightField
val LightLine = LightBorder
val LightAccent = LightPrimary
val LightAccent2 = LightHighInk

val DarkPrimaryContainer = DarkPrimarySoft
val DarkOnPrimaryContainer = DarkPrimaryInk
val DarkSecondary = DarkInk2
val DarkOnSecondary = DarkBg
val DarkSecondaryContainer = DarkSurface2
val DarkOnSecondaryContainer = DarkInk
val DarkTertiary = DarkHighInk
val DarkOnTertiary = DarkBg
val DarkTertiaryContainer = DarkHighBg
val DarkOnTertiaryContainer = DarkHighInk
val DarkTertiaryFixed = LightTertiaryFixed

val DarkSurfaceContainerLowest = DarkBg
val DarkSurfaceContainerLow = DarkField
val DarkSurfaceContainer = DarkSurface
val DarkSurfaceContainerHigh = DarkSurface2
val DarkSurfaceContainerHighest = DarkBorderStrong
val DarkSurfaceVariant = DarkSurface2
val DarkTextPrimary = DarkInk
val DarkTextSecondary = DarkMuted
val DarkOutline = DarkBorderStrong
val DarkOutlineVariant = DarkBorder

val DarkError = DarkDanger
val DarkOnError = DarkBg
val DarkErrorContainer = DarkLateBg
val DarkOnErrorContainer = DarkLateInk
val DarkGood = DarkGoodInk
val DarkGoodContainer = DarkGoodBg
val DarkOnGoodContainer = DarkLowInk
val DarkWarn = DarkHighInk
val DarkBad = DarkLateInk
val DarkBackground = DarkBg
val DarkInputBase = DarkField
val DarkLine = DarkBorder
val DarkAccent = DarkPrimary
val DarkAccent2 = DarkHighInk

