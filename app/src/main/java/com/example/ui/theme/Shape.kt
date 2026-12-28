package com.example.ui.theme

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

/**
 * Centralized shape scale matching design-preview/ui.css:
 * 6dp (chips/badges), 8dp (segmented active pill, compact buttons), 9dp (tile icon badge),
 * 12dp (inputs, buttons, tiles, segmented container), 14dp (cards, category/stat cards),
 * 16dp (dialogs/sheets), and CircleShape (circular icon buttons & FAB).
 */
object AppShapes {
    val Chip = RoundedCornerShape(6.dp)
    val Pill = RoundedCornerShape(8.dp)
    val TileIcon = RoundedCornerShape(9.dp)
    val Control = RoundedCornerShape(12.dp)
    val Card = RoundedCornerShape(14.dp)
    val Dialog = RoundedCornerShape(16.dp)
    val Full = CircleShape
}

val AppMaterialShapes = Shapes(
    extraSmall = AppShapes.Chip,
    small = AppShapes.Pill,
    medium = AppShapes.Control,
    large = AppShapes.Card,
    extraLarge = AppShapes.Dialog
)
