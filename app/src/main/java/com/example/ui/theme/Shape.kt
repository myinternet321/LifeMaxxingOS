package com.example.ui.theme

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

/**
 * Centralized shape scale aligned with LIFE OS Master Design System:
 * 6dp (inline tag badges), 10dp (filter/selection chips, tile icon badges, segmented active pill),
 * 12dp (inputs, pickers, compact controls), 14dp (header icon buttons, compact grid tiles),
 * 16dp (cards, primary/secondary action buttons), 20dp (grouped cards, dialogs, FAB),
 * 24dp (hero cards, modal bottom sheets top corners), and CircleShape (avatars, status pills).
 */
object AppShapes {
    val Chip = RoundedCornerShape(6.dp)
    val Pill = RoundedCornerShape(10.dp)
    val TileIcon = RoundedCornerShape(10.dp)
    val Control = RoundedCornerShape(12.dp)
    val HeaderAction = RoundedCornerShape(14.dp)
    val Card = RoundedCornerShape(16.dp)
    val CardGroup = RoundedCornerShape(20.dp)
    val HeroCard = RoundedCornerShape(24.dp)
    val ActionButton = RoundedCornerShape(16.dp)
    val Dialog = RoundedCornerShape(20.dp)
    val BottomSheet = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    val Full = CircleShape
}

val AppMaterialShapes = Shapes(
    extraSmall = AppShapes.Chip,
    small = AppShapes.Pill,
    medium = AppShapes.Control,
    large = AppShapes.Card,
    extraLarge = AppShapes.Dialog
)
