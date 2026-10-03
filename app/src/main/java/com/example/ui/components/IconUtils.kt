package com.example.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.TrackChanges
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

fun getAreaIcon(iconName: String): ImageVector {
    return when (iconName.lowercase()) {
        "spark" -> Icons.Default.AutoAwesome
        "data" -> Icons.Default.Storage
        "habit" -> Icons.Default.FitnessCenter
        "goal" -> Icons.Default.TrackChanges
        "calendar" -> Icons.Default.CalendarToday
        "bell" -> Icons.Default.Notifications
        "settings" -> Icons.Default.Settings
        else -> Icons.Default.Flag
    }
}

@Composable
fun AreaIcon(
    iconName: String,
    modifier: Modifier = Modifier,
    tint: Color = Color.Unspecified
) {
    Icon(
        imageVector = getAreaIcon(iconName),
        contentDescription = iconName,
        modifier = modifier,
        tint = tint
    )
}
