package com.example.ui.components.library.composite

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.ui.components.ChipStyle
import com.example.ui.components.SemanticChip
import com.example.ui.components.library.atomic.CaptionText
import com.example.ui.components.library.atomic.CardTitle
import com.example.ui.components.library.atomic.Checkbox
import com.example.ui.components.library.atomic.CompactButton
import com.example.ui.components.library.atomic.Divider
import com.example.ui.components.library.atomic.IconButton
import com.example.ui.components.library.atomic.IconContainer
import com.example.ui.components.library.atomic.LinearProgressBar
import com.example.ui.components.library.atomic.PriorityBadge
import com.example.ui.components.library.atomic.Subtitle
import com.example.ui.components.library.atomic.Switch
import com.example.ui.components.priorityKindFor
import com.example.ui.theme.AppShapes
import com.example.ui.theme.AppThemeTokens
import com.example.ui.theme.AppThemeTypography
import com.example.ui.theme.LifeMaxxingTheme

@Composable
fun BasicListItem(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
    onClick: (() -> Unit)? = null
) {
    val s = AppThemeTokens.semantic
    Surface(
        modifier = modifier.fillMaxWidth().then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        shape = AppShapes.Control,
        color = s.surface,
        border = BorderStroke(1.dp, s.border)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (leading != null) leading()
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                CardTitle(title, maxLines = 1)
                if (!subtitle.isNullOrBlank()) Subtitle(subtitle, maxLines = 1)
            }
            if (trailing != null) trailing()
        }
    }
}

@Composable
fun TaskListItem(
    title: String,
    subtitle: String?,
    priority: String,
    isDone: Boolean,
    onToggleDone: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val s = AppThemeTokens.semantic
    val typo = AppThemeTypography.typography
    Surface(
        modifier = modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = AppShapes.Control,
        color = s.surface,
        border = BorderStroke(1.dp, s.border)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Checkbox(checked = isDone, onCheckedChange = { onToggleDone() })
            Column(Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = typo.cardTitle.copy(textDecoration = if (isDone) TextDecoration.LineThrough else TextDecoration.None),
                    color = if (isDone) s.muted else s.ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (!subtitle.isNullOrBlank()) CaptionText(subtitle)
            }
            priorityKindFor(priority)?.let { PriorityBadge(it) } ?: PriorityBadge(priority)
        }
    }
}

@Composable
fun HabitListItem(
    title: String,
    count: Int,
    target: Int,
    isDoneToday: Boolean,
    onCheckIn: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val pct = if (target > 0) ((count * 100) / target).coerceIn(0, 100) else 0
    BasicListItem(
        title = title,
        subtitle = "$count/$target sessions ($pct%)",
        trailing = {
            CompactButton(
                text = if (isDoneToday) "Done" else "Check in",
                icon = Icons.Default.Check,
                onClick = onCheckIn
            )
        },
        onClick = onClick,
        modifier = modifier
    )
}

@Composable
fun ReminderListItem(
    title: String,
    timeLabel: String,
    priority: String,
    isDone: Boolean,
    onComplete: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    BasicListItem(
        title = title,
        subtitle = timeLabel,
        leading = { IconContainer(Icons.Default.Notifications) },
        trailing = {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                priorityKindFor(priority)?.let { PriorityBadge(it) } ?: PriorityBadge(priority)
                if (!isDone) CompactButton("Done", onClick = onComplete)
            }
        },
        onClick = onClick,
        modifier = modifier
    )
}

@Composable
fun ScheduleListItem(
    title: String,
    timeRange: String,
    category: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    BasicListItem(
        title = title,
        subtitle = category,
        leading = { IconContainer(Icons.Default.Schedule) },
        trailing = { SemanticChip(timeRange, style = ChipStyle.Accent) },
        onClick = onClick,
        modifier = modifier
    )
}

@Composable
fun GoalListItem(
    title: String,
    progressPct: Int,
    deadlineLabel: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val clamped = progressPct.coerceIn(0, 100)
    BasicCard(modifier = modifier, onClick = onClick) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            CardTitle(title, modifier = Modifier.weight(1f), maxLines = 1)
            SemanticChip("$clamped%", style = if (clamped >= 70) ChipStyle.Good else ChipStyle.Accent)
        }
        LinearProgressBar(clamped / 100f)
        CaptionText(deadlineLabel)
    }
}

@Composable
fun SettingsListItem(
    title: String,
    subtitle: String? = null,
    checked: Boolean? = null,
    onCheckedChange: ((Boolean) -> Unit)? = null,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    when {
        checked != null && onCheckedChange != null -> {
            SettingsSwitchRow(
                title = title,
                subtitle = subtitle,
                checked = checked,
                onCheckedChange = onCheckedChange,
                modifier = modifier
            )
        }
        onClick != null -> {
            SettingsNavigationRow(
                title = title,
                subtitle = subtitle,
                onClick = onClick,
                modifier = modifier
            )
        }
        else -> {
            BasicListItem(
                title = title,
                subtitle = subtitle,
                modifier = modifier
            )
        }
    }
}

@Composable
fun NavigationListItem(
    icon: ImageVector,
    title: String,
    subtitle: String? = null,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val s = AppThemeTokens.semantic
    BasicListItem(
        title = title,
        subtitle = subtitle,
        leading = { IconContainer(icon) },
        trailing = { Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = s.muted, modifier = Modifier.size(18.dp)) },
        onClick = onClick,
        modifier = modifier
    )
}

@Composable
fun SelectableListItem(
    title: String,
    selected: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null
) {
    val s = AppThemeTokens.semantic
    Surface(
        modifier = modifier.fillMaxWidth().clickable(onClick = onToggle),
        shape = AppShapes.Control,
        color = if (selected) s.primarySoft.copy(alpha = 0.4f) else s.surface,
        border = BorderStroke(if (selected) 1.5.dp else 1.dp, if (selected) s.primary else s.border)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Checkbox(checked = selected, onCheckedChange = { onToggle() })
            Column(Modifier.weight(1f)) {
                CardTitle(title, maxLines = 1)
                if (!subtitle.isNullOrBlank()) Subtitle(subtitle, maxLines = 1)
            }
        }
    }
}

@Composable
fun SwipeableListItem(
    title: String,
    subtitle: String? = null,
    onClick: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    BasicListItem(
        title = title,
        subtitle = subtitle,
        trailing = {
            IconButton(
                icon = Icons.Default.Delete,
                contentDescription = "Delete $title",
                onClick = onDelete,
                tint = AppThemeTokens.semantic.danger
            )
        },
        onClick = onClick,
        modifier = modifier
    )
}

@Composable
fun ExpandableListItem(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    expandedContent: @Composable () -> Unit
) {
    val s = AppThemeTokens.semantic
    var expanded by remember { mutableStateOf(false) }
    BasicCard(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth().clickable { expanded = !expanded },
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                CardTitle(title, maxLines = 1)
                if (!subtitle.isNullOrBlank()) Subtitle(subtitle, maxLines = 1)
            }
            Icon(
                imageVector = if (expanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                contentDescription = if (expanded) "Collapse" else "Expand",
                tint = s.muted
            )
        }
        AnimatedVisibility(visible = expanded) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Divider()
                expandedContent()
            }
        }
    }
}

@Composable
fun <T> GroupedList(
    items: List<T>,
    modifier: Modifier = Modifier,
    itemContent: @Composable (T) -> Unit
) {
    BasicCard(modifier = modifier) {
        items.forEachIndexed { index, item ->
            itemContent(item)
            if (index < items.lastIndex) Divider()
        }
    }
}

@Composable
fun <T> SectionedList(
    sections: List<Pair<String, List<T>>>,
    modifier: Modifier = Modifier,
    itemContent: @Composable (T) -> Unit
) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        sections.forEach { (header, items) ->
            SectionHeader(title = header)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items.forEach { itemContent(it) }
            }
        }
    }
}

@Composable
fun <T> ReorderableList(
    items: List<T>,
    label: (T) -> String,
    onMove: (fromIndex: Int, toIndex: Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        items.forEachIndexed { index, item ->
            BasicListItem(
                title = label(item),
                trailing = {
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        IconButton(
                            icon = Icons.Default.ArrowUpward,
                            contentDescription = "Move up",
                            enabled = index > 0,
                            onClick = { if (index > 0) onMove(index, index - 1) }
                        )
                        IconButton(
                            icon = Icons.Default.ArrowDownward,
                            contentDescription = "Move down",
                            enabled = index < items.lastIndex,
                            onClick = { if (index < items.lastIndex) onMove(index, index + 1) }
                        )
                    }
                }
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ListComponentsPreview() {
    LifeMaxxingTheme {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            TaskListItem("Review PR", "AI Engineering · 09:00", "High", false, {}, {})
            HabitListItem("Deep work", 4, 5, false, {}, {})
            SettingsListItem("24-hour time", "Use 24h clock", checked = true, onCheckedChange = {})
        }
    }
}
