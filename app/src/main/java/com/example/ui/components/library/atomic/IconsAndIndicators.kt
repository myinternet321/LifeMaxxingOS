package com.example.ui.components.library.atomic

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckBox
import androidx.compose.material.icons.filled.CheckBoxOutlineBlank
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.components.AppProgressBar
import com.example.ui.theme.AppShapes
import com.example.ui.theme.AppThemeTokens
import com.example.ui.theme.LifeMaxxingTheme

@Composable
fun AppIcon(
    icon: ImageVector,
    contentDescription: String? = null,
    modifier: Modifier = Modifier,
    tint: Color? = null,
    size: Dp = 18.dp
) {
    Icon(
        imageVector = icon,
        contentDescription = contentDescription,
        tint = tint ?: AppThemeTokens.semantic.ink2,
        modifier = modifier.size(size)
    )
}

@Composable
fun IconContainer(
    icon: ImageVector,
    modifier: Modifier = Modifier,
    size: Dp = 32.dp,
    backgroundColor: Color? = null,
    tint: Color? = null
) {
    val s = AppThemeTokens.semantic
    Box(
        modifier = modifier
            .size(size)
            .clip(AppShapes.TileIcon)
            .background(backgroundColor ?: s.primarySoft),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = null, tint = tint ?: s.primaryInk, modifier = Modifier.size(size * 0.55f))
    }
}

@Composable
fun CircularIcon(
    icon: ImageVector,
    modifier: Modifier = Modifier,
    size: Dp = 36.dp,
    backgroundColor: Color? = null,
    tint: Color? = null
) {
    val s = AppThemeTokens.semantic
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(backgroundColor ?: s.primarySoft),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = null, tint = tint ?: s.primaryInk, modifier = Modifier.size(size * 0.5f))
    }
}

@Composable
fun CheckboxIcon(checked: Boolean, modifier: Modifier = Modifier, size: Dp = 20.dp) {
    val s = AppThemeTokens.semantic
    Icon(
        imageVector = if (checked) Icons.Default.CheckBox else Icons.Default.CheckBoxOutlineBlank,
        contentDescription = null,
        tint = if (checked) s.primary else s.borderStrong,
        modifier = modifier.size(size)
    )
}

@Composable
fun StatusIcon(status: String, modifier: Modifier = Modifier, size: Dp = 16.dp) {
    val s = AppThemeTokens.semantic
    val (icon, tint) = when (status.lowercase()) {
        "completed", "done", "good" -> Icons.Default.CheckCircle to s.goodInk
        "overdue", "urgent", "error" -> Icons.Default.Error to s.lateInk
        "due", "warning", "high" -> Icons.Default.Warning to s.highInk
        else -> Icons.Default.Schedule to s.primaryInk
    }
    Icon(icon, contentDescription = status, tint = tint, modifier = modifier.size(size))
}

@Composable
fun PriorityIcon(priority: String, modifier: Modifier = Modifier, size: Dp = 16.dp) {
    val s = AppThemeTokens.semantic
    val tint = when (priority.lowercase()) {
        "urgent", "critical" -> s.lateInk
        "high" -> s.highInk
        "low" -> s.lowInk
        else -> s.mediumInk
    }
    Icon(Icons.Default.Flag, contentDescription = priority, tint = tint, modifier = modifier.size(size))
}

@Composable
fun ProgressIndicator(progress: Float, modifier: Modifier = Modifier) {
    LinearProgressBar(progress = progress, modifier = modifier)
}

@Composable
fun LinearProgressBar(progress: Float, modifier: Modifier = Modifier, fillColor: Color? = null) {
    AppProgressBar(progress = progress, modifier = modifier, fillColor = fillColor)
}

@Composable
fun CircularProgressBar(progress: Float, modifier: Modifier = Modifier, size: Dp = 36.dp, strokeWidth: Dp = 4.dp) {
    val s = AppThemeTokens.semantic
    CircularProgressIndicator(
        progress = { progress.coerceIn(0f, 1f) },
        modifier = modifier.size(size),
        color = s.primary,
        trackColor = s.surface2,
        strokeWidth = strokeWidth
    )
}

@Composable
fun LoadingIndicator(modifier: Modifier = Modifier, size: Dp = 24.dp) {
    CircularProgressIndicator(
        modifier = modifier.size(size),
        color = AppThemeTokens.semantic.primary,
        trackColor = AppThemeTokens.semantic.surface2,
        strokeWidth = 2.5.dp
    )
}

@Composable
fun NotificationDot(modifier: Modifier = Modifier, size: Dp = 7.dp) {
    val s = AppThemeTokens.semantic
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(s.danger)
            .border(1.5.dp, s.surface, CircleShape)
    )
}

@Preview(showBackground = true)
@Composable
private fun IconsAndIndicatorsPreview() {
    LifeMaxxingTheme {
        Row(
            Modifier.background(AppThemeTokens.semantic.bg).padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconContainer(Icons.Default.Notifications)
            CircularIcon(Icons.Default.CheckCircle)
            StatusIcon("completed")
            PriorityIcon("high")
            CircularProgressBar(0.75f)
            NotificationDot()
        }
    }
}
