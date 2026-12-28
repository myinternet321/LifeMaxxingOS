package com.example.ui.components.library.specialized

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.ui.components.ChipStyle
import com.example.ui.components.SemanticChip
import com.example.ui.components.priorityKindFor
import com.example.ui.components.statusKindFor
import com.example.ui.components.library.atomic.CaptionText
import com.example.ui.components.library.atomic.CardTitle
import com.example.ui.components.library.atomic.CompactButton
import com.example.ui.components.library.atomic.LinearProgressBar
import com.example.ui.components.library.atomic.PriorityBadge
import com.example.ui.components.library.atomic.StatusChip
import com.example.ui.components.library.atomic.Subtitle
import com.example.ui.components.library.composite.BasicCard
import com.example.ui.components.library.composite.HabitCard
import com.example.ui.components.library.composite.ProgressSummary
import com.example.ui.components.library.composite.ReminderCard
import com.example.ui.components.library.composite.SectionHeader
import com.example.ui.components.library.composite.TaskCard
import com.example.ui.theme.AppShapes
import com.example.ui.theme.AppThemeTokens
import com.example.ui.theme.AppThemeTypography
import com.example.ui.theme.LifeMaxxingTheme

@Composable
fun TaskItem(
    title: String,
    priority: String,
    isDone: Boolean,
    onToggleDone: () -> Unit,
    modifier: Modifier = Modifier,
    description: String? = null,
    tags: List<String> = emptyList(),
    dueText: String? = null,
    isOverdue: Boolean = false,
    onClick: (() -> Unit)? = null
) {
    TaskCard(
        title = title,
        priority = priority,
        isDone = isDone,
        onToggleDone = onToggleDone,
        description = description,
        tags = tags,
        statusText = if (isOverdue) "Overdue" else "In Progress",
        isOverdue = isOverdue,
        dueText = dueText,
        onClick = onClick,
        modifier = modifier
    )
}

@Composable
fun <T> TaskGroup(
    title: String,
    tasks: List<T>,
    modifier: Modifier = Modifier,
    itemContent: @Composable (T) -> Unit
) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SectionHeader("$title (${tasks.size})")
        tasks.forEach { itemContent(it) }
    }
}

@Composable
fun TaskProgress(done: Int, total: Int, modifier: Modifier = Modifier) {
    ProgressSummary("Tasks", done, total, modifier)
}

@Composable
fun TaskPriorityIndicator(priority: String, modifier: Modifier = Modifier) {
    priorityKindFor(priority)?.let { PriorityBadge(priority = it, modifier = modifier) }
        ?: PriorityBadge(priority = priority, modifier = modifier)
}

@Composable
fun HabitTracker(
    title: String,
    count: Int,
    target: Int,
    isDoneToday: Boolean,
    onCheckIn: () -> Unit,
    modifier: Modifier = Modifier,
    tags: List<String> = emptyList()
) {
    HabitCard(title, count, target, isDoneToday, onCheckIn, modifier, tags = tags)
}

@Composable
fun HabitCheckIn(
    isDoneToday: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    CompactButton(
        text = if (isDoneToday) "Completed today" else "Check in",
        icon = Icons.Default.Check,
        onClick = onToggle,
        modifier = modifier
    )
}

@Composable
fun HabitStreakIndicator(streakDays: Int, modifier: Modifier = Modifier) {
    SemanticChip(
        text = "$streakDays d",
        style = if (streakDays > 0) ChipStyle.High else ChipStyle.Neutral,
        icon = Icons.Default.LocalFireDepartment,
        modifier = modifier
    )
}

@Composable
fun WeeklyHabitGrid(
    dayStatuses: List<Pair<String, Boolean>>,
    onDayClick: (Int) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val s = AppThemeTokens.semantic
    val typo = AppThemeTypography.typography
    Row(modifier = modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        dayStatuses.forEachIndexed { idx, (label, done) ->
            Column(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 42.dp)
                    .clip(AppShapes.Pill)
                    .background(if (done) s.primary else s.surface2)
                    .border(1.dp, if (done) s.primary else s.border, AppShapes.Pill)
                    .clickable { onDayClick(idx) }
                    .padding(vertical = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterVertically)
            ) {
                Text(label, style = typo.dockLabel, color = if (done) s.onPrimary else s.muted)
                if (done) {
                    Icon(Icons.Default.Check, contentDescription = null, tint = s.onPrimary, modifier = Modifier.size(12.dp))
                }
            }
        }
    }
}

@Composable
fun CompletionSummary(completed: Int, total: Int, label: String = "Completed", modifier: Modifier = Modifier) {
    val pct = if (total > 0) ((completed * 100) / total).coerceIn(0, 100) else 0
    BasicCard(modifier = modifier) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            CardTitle(label)
            Text("$pct%", style = AppThemeTypography.typography.body.copy(fontWeight = FontWeight.Bold), color = AppThemeTokens.semantic.primaryInk)
        }
        LinearProgressBar(pct / 100f)
        CaptionText("$completed of $total done")
    }
}

@Composable
fun ReminderItem(
    title: String,
    timeLabel: String,
    priority: String,
    isDone: Boolean,
    onComplete: () -> Unit,
    modifier: Modifier = Modifier,
    description: String? = null,
    onClick: (() -> Unit)? = null
) {
    ReminderCard(title, timeLabel, priority, isDone, onComplete, modifier, description = description, onClick = onClick)
}

@Composable
fun ReminderTimeLabel(timeText: String, modifier: Modifier = Modifier) {
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Icon(Icons.Default.Schedule, contentDescription = null, tint = AppThemeTokens.semantic.primaryInk, modifier = Modifier.size(13.dp))
        CaptionText(timeText)
    }
}

@Composable
fun ReminderRepeatLabel(repeatText: String, modifier: Modifier = Modifier) {
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Icon(Icons.Default.Repeat, contentDescription = null, tint = AppThemeTokens.semantic.muted, modifier = Modifier.size(13.dp))
        CaptionText(repeatText)
    }
}

@Composable
fun ReminderStatus(status: String, modifier: Modifier = Modifier) {
    statusKindFor(status)?.let { StatusChip(status = it, modifier = modifier) }
        ?: StatusChip(status = status, modifier = modifier)
}

@Composable
fun ReminderNotification(
    title: String,
    timeLabel: String,
    onComplete: () -> Unit,
    onSnooze: () -> Unit,
    modifier: Modifier = Modifier
) {
    val s = AppThemeTokens.semantic
    BasicCard(modifier = modifier) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(Modifier.size(32.dp).clip(CircleShape).background(s.primarySoft), contentAlignment = Alignment.Center) {
                Icon(Icons.Default.Notifications, contentDescription = null, tint = s.primaryInk, modifier = Modifier.size(16.dp))
            }
            Column(Modifier.weight(1f)) {
                CardTitle(title, maxLines = 1)
                Subtitle(timeLabel)
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            CompactButton("Snooze", onClick = onSnooze, modifier = Modifier.weight(1f))
            CompactButton("Complete", icon = Icons.Default.Check, onClick = onComplete, modifier = Modifier.weight(1f))
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun TaskHabitReminderPreview() {
    LifeMaxxingTheme {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            WeeklyHabitGrid(listOf("Mo" to true, "Tu" to true, "We" to false, "Th" to true, "Fr" to false, "Sa" to false, "Su" to false))
            ReminderNotification("Evening Wind Down", "9:30 PM", {}, {})
        }
    }
}
