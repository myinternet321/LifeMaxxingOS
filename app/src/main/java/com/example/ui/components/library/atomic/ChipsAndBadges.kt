package com.example.ui.components.library.atomic

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.content.res.Configuration
import com.example.ui.components.ChipStyle
import com.example.ui.components.CompactInteractiveTarget
import com.example.ui.components.PriorityKind
import com.example.ui.components.SemanticChip
import com.example.ui.components.StatusKind
import com.example.ui.components.statusLabelFor
import com.example.ui.components.statusKindFor
import com.example.ui.components.statusStyleFor
import com.example.ui.theme.AppShapes
import com.example.ui.theme.AppThemeTokens
import com.example.ui.theme.AppThemeTypography
import com.example.ui.theme.LifeMaxxingTheme

@Composable
fun BasicChip(
    text: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null
) {
    SemanticChip(text = text, style = ChipStyle.Neutral, icon = icon, modifier = modifier)
}

@Composable
fun SelectableChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null
) {
    val s = AppThemeTokens.semantic
    val typo = AppThemeTypography.typography
    CompactInteractiveTarget(
        onClick = onClick,
        modifier = modifier.padding(vertical = 6.dp),
        role = Role.Checkbox,
        selected = selected
    ) {
        Row(
            modifier = Modifier
                .heightIn(min = 36.dp)
                .clip(AppShapes.Pill)
                .background(if (selected) s.primarySoft else s.surface)
                .border(
                    width = if (selected) 1.5.dp else 1.dp,
                    color = if (selected) s.primary else s.border,
                    shape = AppShapes.Pill
                )
                .padding(horizontal = 14.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (icon != null) {
                Icon(icon, contentDescription = null, tint = if (selected) s.primaryInk else s.ink2, modifier = Modifier.size(14.dp))
            }
            Text(
                text = text,
                style = typo.supportingText.copy(
                    fontSize = 13.sp,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
                ),
                color = if (selected) s.primaryInk else s.ink2,
                maxLines = 1
            )
        }
    }
}

@Composable
fun FilterChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null
) {
    SelectableChip(text = text, selected = selected, onClick = onClick, modifier = modifier, icon = icon)
}

@Composable
fun InputChip(
    text: String,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier
) {
    RemovableTag(text = text, onRemove = onRemove, modifier = modifier)
}

@Composable
fun AssistChip(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null
) {
    val s = AppThemeTokens.semantic
    val typo = AppThemeTypography.typography
    CompactInteractiveTarget(
        onClick = onClick,
        modifier = modifier.padding(vertical = 10.dp)
    ) {
        Row(
            modifier = Modifier
                .heightIn(min = 28.dp)
                .clip(AppShapes.Pill)
                .background(s.surface)
                .border(1.dp, s.border, AppShapes.Pill)
                .padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            if (icon != null) {
                Icon(icon, contentDescription = null, tint = s.primaryInk, modifier = Modifier.size(13.dp))
            }
            Text(text, style = typo.chip, color = s.ink2, maxLines = 1)
        }
    }
}

@Composable
fun StatusChip(
    status: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null
) {
    // Normalize only styling; compatibility labels remain verbatim.
    SemanticChip(
        text = status,
        style = statusKindFor(status)?.let(::statusStyleFor) ?: statusStyleFor(status),
        icon = icon,
        modifier = modifier
    )
}

/**
 * Typed status chip with the approved semantic style and canonical label.
 * The icon remains decorative and can be supplied by the caller.
 */
@Composable
fun StatusChip(
    status: StatusKind,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null
) {
    SemanticChip(
        text = statusLabelFor(status),
        style = statusStyleFor(status),
        icon = icon,
        modifier = modifier
    )
}

@Composable
fun PriorityBadge(priority: String, modifier: Modifier = Modifier) {
    com.example.ui.components.PriorityBadge(priority = priority, modifier = modifier)
}

@Composable
fun PriorityBadge(
    priority: PriorityKind,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null
) {
    com.example.ui.components.PriorityBadge(priority = priority, modifier = modifier, icon = icon)
}

@Composable
fun CountBadge(count: Int, modifier: Modifier = Modifier) {
    val s = AppThemeTokens.semantic
    Box(
        modifier = modifier
            .heightIn(min = 20.dp)
            .clip(CircleShape)
            .background(s.primarySoft)
            .padding(horizontal = 7.dp, vertical = 2.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = count.toString(),
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = s.primaryInk
        )
    }
}

@Composable
fun NotificationBadge(count: Int, modifier: Modifier = Modifier) {
    val s = AppThemeTokens.semantic
    if (count <= 0) return
    Box(
        modifier = modifier
            .heightIn(min = 18.dp)
            .clip(CircleShape)
            .background(s.danger)
            .padding(horizontal = 6.dp, vertical = 1.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = if (count > 99) "99+" else count.toString(),
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = s.onPrimary
        )
    }
}

@Composable
fun CategoryTag(name: String, modifier: Modifier = Modifier) {
    SemanticChip(text = name, style = ChipStyle.Neutral, modifier = modifier)
}

@Composable
fun RemovableTag(
    text: String,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier
) {
    val s = AppThemeTokens.semantic
    val typo = AppThemeTypography.typography
    CompactInteractiveTarget(onClick = onRemove, modifier = modifier, contentDescription = "Remove $text") {
        Row(
            modifier = Modifier
                .heightIn(min = 24.dp)
                .clip(AppShapes.Chip)
                .background(s.surface2)
                .padding(start = 8.dp, end = 0.dp, top = 3.dp, bottom = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(0.dp)
        ) {
            Text(text, style = typo.chip, color = s.ink2, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Box(
                modifier = Modifier
                    .size(14.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = null,
                    tint = s.muted,
                    modifier = Modifier.size(14.dp)
                )
            }
        }
    }
}

@Preview(name = "Light", showBackground = true)
@Preview(name = "Dark", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun ChipsAndBadgesPreview() {
    LifeMaxxingTheme {
        Column(Modifier.background(AppThemeTokens.semantic.bg).padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                PriorityBadge(PriorityKind.Urgent)
                PriorityBadge(PriorityKind.High)
                PriorityBadge(PriorityKind.Medium)
                PriorityBadge(PriorityKind.Low)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                StatusChip(StatusKind.InProgress, icon = Icons.Default.Schedule)
                StatusChip(StatusKind.Completed, icon = Icons.Default.CheckCircle)
                CountBadge(12)
                NotificationBadge(3)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                StatusChip(StatusKind.Overdue)
                StatusChip(StatusKind.Due)
                StatusChip(StatusKind.Paused)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                StatusChip(StatusKind.Upcoming)
                StatusChip(StatusKind.Scheduled)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                CategoryTag("AI Engineering")
                RemovableTag("Focus", onRemove = {})
                FilterChip("Today", selected = true, onClick = {})
            }
        }
    }
}
