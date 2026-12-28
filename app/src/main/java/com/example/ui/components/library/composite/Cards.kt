package com.example.ui.components.library.composite

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.TrackChanges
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.components.CategoryCard as SharedCategoryCard
import com.example.ui.components.ChipStyle
import com.example.ui.components.SemanticChip
import com.example.ui.components.priorityKindFor
import com.example.ui.components.statusKindFor
import com.example.ui.components.StatCard as SharedStatCard
import com.example.ui.components.UnifiedItemCard
import com.example.ui.components.library.atomic.Avatar
import com.example.ui.components.library.atomic.CaptionText
import com.example.ui.components.library.atomic.CardTitle
import com.example.ui.components.library.atomic.EyebrowText
import com.example.ui.components.library.atomic.IconContainer
import com.example.ui.components.library.atomic.LinearProgressBar
import com.example.ui.components.library.atomic.PriorityBadge
import com.example.ui.components.library.atomic.SectionTitle
import com.example.ui.components.library.atomic.Subtitle
import com.example.ui.theme.AppShapes
import com.example.ui.theme.AppThemeTokens
import com.example.ui.theme.AppThemeTypography
import com.example.ui.theme.LifeMaxxingTheme

@Composable
fun BasicCard(
    modifier: Modifier = Modifier,
    padding: PaddingValues = PaddingValues(14.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val s = AppThemeTokens.semantic
    Surface(
        modifier = modifier.fillMaxWidth().then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        shape = AppShapes.Card,
        color = s.surface,
        border = BorderStroke(1.dp, s.border),
        shadowElevation = if (s.isDark) 0.dp else 1.dp
    ) {
        Column(Modifier.fillMaxWidth().padding(padding), verticalArrangement = Arrangement.spacedBy(10.dp), content = content)
    }
}

@Composable
fun ElevatedCard(
    modifier: Modifier = Modifier,
    elevation: Dp = 3.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val s = AppThemeTokens.semantic
    Surface(
        modifier = modifier.fillMaxWidth().then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        shape = AppShapes.Card,
        color = s.surface,
        border = BorderStroke(1.dp, s.border),
        shadowElevation = if (s.isDark) 0.dp else elevation
    ) {
        Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp), content = content)
    }
}

@Composable
fun OutlinedCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val s = AppThemeTokens.semantic
    Surface(
        modifier = modifier.fillMaxWidth().then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        shape = AppShapes.Card,
        color = s.surface,
        border = BorderStroke(1.dp, s.borderStrong),
        shadowElevation = 0.dp
    ) {
        Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp), content = content)
    }
}

@Composable
fun CategoryCard(
    name: String,
    itemCount: Int,
    doneCount: Int,
    progressPct: Int,
    isAlternate: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    SharedCategoryCard(name, itemCount, doneCount, progressPct, isAlternate, onClick, modifier)
}

@Composable
fun TaskCard(
    title: String,
    priority: String,
    isDone: Boolean,
    onToggleDone: () -> Unit,
    modifier: Modifier = Modifier,
    description: String? = null,
    tags: List<String> = emptyList(),
    statusText: String = "In Progress",
    isOverdue: Boolean = false,
    dueText: String? = null,
    onRemind: (() -> Unit)? = null,
    onClick: (() -> Unit)? = null
) {
    UnifiedItemCard(
        title = title,
        description = description,
        isDone = isDone,
        showCheckbox = true,
        onToggleDone = onToggleDone,
        badge = {
            priorityKindFor(priority)?.let { PriorityBadge(it) }
                ?: PriorityBadge(priority)
        },
        tags = tags,
        footerStatusText = statusText,
        footerStatusKind = statusKindFor(statusText),
        footerStatusIcon = Icons.Default.Schedule,
        footerStatusLate = isOverdue,
        footerRightText = dueText,
        footerActionLabel = if (onRemind != null) "Remind" else null,
        footerActionIcon = if (onRemind != null) Icons.Default.Notifications else null,
        onFooterAction = onRemind,
        onClick = onClick,
        modifier = modifier
    )
}

@Composable
fun HabitCard(
    title: String,
    count: Int,
    target: Int,
    isDoneToday: Boolean,
    onCheckIn: () -> Unit,
    modifier: Modifier = Modifier,
    unit: String = "sessions / week",
    tags: List<String> = emptyList(),
    onClick: (() -> Unit)? = null
) {
    val pct = if (target > 0) ((count * 100) / target).coerceIn(0, 100) else 0
    UnifiedItemCard(
        title = title,
        subtitle = "$target $unit",
        isDone = isDoneToday,
        onToggleDone = onCheckIn,
        badge = { SemanticChip("$count/$target", style = if (pct >= 80) ChipStyle.Good else ChipStyle.Accent) },
        tags = tags,
        progress = pct / 100f,
        footerStatusText = "$pct% weekly target",
        footerStatusIcon = Icons.Default.Schedule,
        footerActionLabel = "Check in",
        footerActionIcon = Icons.Default.Check,
        onFooterAction = onCheckIn,
        completedFooterLabel = "Completed today",
        onClick = onClick,
        modifier = modifier
    )
}

@Composable
fun GoalCard(
    title: String,
    progressPct: Int,
    modifier: Modifier = Modifier,
    description: String? = null,
    tags: List<String> = emptyList(),
    targetDateLabel: String = "Target Ongoing",
    onClick: (() -> Unit)? = null
) {
    val clamped = progressPct.coerceIn(0, 100)
    UnifiedItemCard(
        title = title,
        description = description,
        badge = { SemanticChip("$clamped%", style = if (clamped >= 70) ChipStyle.Good else ChipStyle.Accent) },
        tags = tags,
        progress = clamped / 100f,
        footerStatusText = "Milestone",
        footerStatusIcon = Icons.Default.TrackChanges,
        footerRightText = targetDateLabel,
        onClick = onClick,
        modifier = modifier
    )
}

@Composable
fun ReminderCard(
    title: String,
    timeLabel: String,
    priority: String,
    isDone: Boolean,
    onComplete: () -> Unit,
    modifier: Modifier = Modifier,
    description: String? = null,
    tags: List<String> = emptyList(),
    isLate: Boolean = false,
    onClick: (() -> Unit)? = null
) {
    UnifiedItemCard(
        title = title,
        description = description,
        isDone = isDone,
        onToggleDone = onComplete,
        badge = {
            priorityKindFor(priority)?.let { PriorityBadge(it) }
                ?: PriorityBadge(priority)
        },
        tags = tags,
        footerStatusText = timeLabel,
        footerStatusIcon = Icons.Default.Notifications,
        footerStatusLate = isLate,
        footerActionLabel = "Complete",
        footerActionIcon = Icons.Default.Check,
        onFooterAction = onComplete,
        onClick = onClick,
        modifier = modifier
    )
}

@Composable
fun ScheduleCard(
    title: String,
    startTimeLabel: String,
    dateLabel: String,
    modifier: Modifier = Modifier,
    endTimeLabel: String? = null,
    description: String? = null,
    tags: List<String> = emptyList(),
    onClick: (() -> Unit)? = null
) {
    val range = if (!endTimeLabel.isNullOrBlank()) "$startTimeLabel – $endTimeLabel" else startTimeLabel
    UnifiedItemCard(
        title = title,
        description = description,
        badge = { SemanticChip(startTimeLabel, style = ChipStyle.Accent, icon = Icons.Default.Schedule) },
        tags = tags,
        footerStatusText = dateLabel,
        footerStatusIcon = Icons.Default.CalendarToday,
        footerRightText = range,
        onClick = onClick,
        modifier = modifier
    )
}

@Composable
fun JournalCard(
    title: String,
    dateLabel: String,
    modifier: Modifier = Modifier,
    previewText: String? = null,
    tags: List<String> = emptyList(),
    onClick: (() -> Unit)? = null
) {
    UnifiedItemCard(
        title = title,
        description = previewText,
        badge = { SemanticChip("Note", style = ChipStyle.Neutral) },
        tags = tags,
        footerStatusText = "Entry",
        footerStatusIcon = Icons.Default.EditNote,
        footerRightText = dateLabel,
        onClick = onClick,
        modifier = modifier
    )
}

@Composable
fun StatCard(
    icon: ImageVector,
    label: String,
    value: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    SharedStatCard(icon, label, value, subtitle, onClick, modifier)
}

@Composable
fun MetricCard(
    label: String,
    value: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    val s = AppThemeTokens.semantic
    val typo = AppThemeTypography.typography
    BasicCard(modifier = modifier, onClick = onClick) {
        CaptionText(label)
        Text(value, style = typo.headlineLarge, color = s.ink)
        CaptionText(subtitle)
    }
}

@Composable
fun ProgressCard(
    title: String,
    progressPct: Int,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    val clamped = progressPct.coerceIn(0, 100)
    BasicCard(modifier = modifier) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            CardTitle(title, modifier = Modifier.weight(1f))
            SemanticChip("$clamped%", style = if (clamped >= 70) ChipStyle.Good else ChipStyle.Accent)
        }
        LinearProgressBar(progress = clamped / 100f)
        CaptionText(subtitle)
    }
}

@Composable
fun SummaryCard(
    eyebrow: String,
    title: String,
    badgeText: String,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit = {}
) {
    BasicCard(modifier = modifier) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                EyebrowText(eyebrow)
                CardTitle(title)
            }
            SemanticChip(badgeText, style = ChipStyle.Accent)
        }
        content()
    }
}

@Composable
fun AnalyticsCard(
    title: String,
    subtitle: String? = null,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    BasicCard(modifier = modifier) {
        SectionTitle(title)
        if (!subtitle.isNullOrBlank()) Subtitle(subtitle)
        content()
    }
}

@Composable
fun ProfileCard(
    initials: String,
    name: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    BasicCard(modifier = modifier, onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Avatar(initials)
            Column(Modifier.weight(1f)) {
                CardTitle(name)
                Subtitle(subtitle)
            }
        }
    }
}

@Composable
fun FeatureCard(
    icon: ImageVector,
    title: String,
    description: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    BasicCard(modifier = modifier, onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            IconContainer(icon)
            Column(Modifier.weight(1f)) {
                CardTitle(title)
                Subtitle(description)
            }
        }
    }
}

@Composable
fun ExpandableCard(
    title: String,
    modifier: Modifier = Modifier,
    initiallyExpanded: Boolean = false,
    content: @Composable ColumnScope.() -> Unit
) {
    val s = AppThemeTokens.semantic
    var expanded by remember { mutableStateOf(initiallyExpanded) }
    BasicCard(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth().clickable { expanded = !expanded },
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            CardTitle(title, modifier = Modifier.weight(1f))
            Icon(
                imageVector = if (expanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                contentDescription = if (expanded) "Collapse" else "Expand",
                tint = s.muted,
                modifier = Modifier.size(20.dp)
            )
        }
        AnimatedVisibility(visible = expanded) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp), content = content)
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun CardsPreview() {
    LifeMaxxingTheme {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            TaskCard("Optimize vector latency", "High", false, {}, tags = listOf("AI", "Backend"), dueText = "Due 28 Dec")
            ProgressCard("Weekly execution", 78, "7 of 9 tasks completed")
        }
    }
}
