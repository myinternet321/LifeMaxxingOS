package com.example.ui.screens.calendar

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Comment
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material3.Button
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.DateUtils
import com.example.data.model.Area
import com.example.data.model.Goal
import com.example.data.model.Habit
import com.example.data.model.JournalEntry
import com.example.data.model.ScheduleEvent
import com.example.data.model.Task
import com.example.ui.theme.LocalExtendedColors
import java.util.Locale
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics

@Composable
fun MonthCalendarView(
    currentMonthDate: String, // YYYY-MM-DD
    selectedDate: String,
    items: List<UnifiedCalendarItem>,
    onSelectDate: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val extended = LocalExtendedColors.current
    val today = remember { DateUtils.today() }
    val itemsByDate = remember(items) { items.groupBy { it.date } }

    val year = DateUtils.getYear(currentMonthDate)
    val month = DateUtils.getMonth(currentMonthDate)
    val totalDays = DateUtils.daysInMonth(year, month)
    val firstDayOffset = DateUtils.firstDayOfWeekInMonth(year, month) // 0 for Mon ... 6 for Sun

    val weekdays = listOf("Mo", "Tu", "We", "Th", "Fr", "Sa", "Su")

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(0.5.dp, extended.line, RoundedCornerShape(20.dp))
            .padding(14.dp)
    ) {
        // Weekday headers
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            weekdays.forEach { dayLetter ->
                Text(
                    text = dayLetter,
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = extended.muted,
                        fontWeight = FontWeight.Medium
                    ),
                    modifier = Modifier.weight(1f),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Total grid cells = offset + days
        val totalCells = firstDayOffset + totalDays
        val rows = (totalCells + 6) / 7

        for (row in 0 until rows) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                for (col in 0 until 7) {
                    val cellIndex = (row * 7) + col
                    val dayNum = cellIndex - firstDayOffset + 1

                    val (cellDateStr, cellDisplayNum, isCurrentMonth) = when {
                        dayNum in 1..totalDays -> {
                            Triple(String.format(Locale.US, "%04d-%02d-%02d", year, month, dayNum), dayNum, true)
                        }
                        dayNum < 1 -> {
                            val prevM = if (month == 1) 12 else month - 1
                            val prevY = if (month == 1) year - 1 else year
                            val prevDays = DateUtils.daysInMonth(prevY, prevM)
                            val dNum = prevDays + dayNum
                            Triple(String.format(Locale.US, "%04d-%02d-%02d", prevY, prevM, dNum), dNum, false)
                        }
                        else -> {
                            val nextM = if (month == 12) 1 else month + 1
                            val nextY = if (month == 12) year + 1 else year
                            val dNum = dayNum - totalDays
                            Triple(String.format(Locale.US, "%04d-%02d-%02d", nextY, nextM, dNum), dNum, false)
                        }
                    }

                    val isSelected = cellDateStr == selectedDate
                    val isToday = cellDateStr == today
                    val dayActivities = itemsByDate[cellDateStr] ?: emptyList()
                    val hasTasks = dayActivities.any { it.type == ActivityTypeFilter.TASKS }
                    val hasEvents = dayActivities.any { it.type == ActivityTypeFilter.SCHEDULE }
                    val hasHabits = dayActivities.any { it.type == ActivityTypeFilter.HABITS }
                    val hasOverdue = dayActivities.any { it.isOverdue }

                    val cellBg = when {
                        isSelected -> MaterialTheme.colorScheme.primary
                        isToday -> MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                        else -> Color.Transparent
                    }

                    val textColor = when {
                        isSelected -> MaterialTheme.colorScheme.onPrimary
                        isToday -> MaterialTheme.colorScheme.primary
                        !isCurrentMonth -> MaterialTheme.colorScheme.onSurfaceVariant
                        else -> MaterialTheme.colorScheme.onSurface
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(cellBg)
                            .selectable(isSelected, role = Role.Button) { onSelectDate(cellDateStr) }
                            .semantics {
                                contentDescription = calendarDayLabel(cellDateStr, isToday, dayActivities.size, hasOverdue)
                            }
                            .padding(2.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = cellDisplayNum.toString(),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = if (isSelected || isToday) FontWeight.Medium else FontWeight.Normal,
                                color = textColor
                            )

                            // Activity indicator dots
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.height(4.dp)
                            ) {
                                if (hasOverdue) {
                                    Box(Modifier.size(3.5.dp).clip(CircleShape).background(if (isSelected) MaterialTheme.colorScheme.onPrimary else extended.bad.copy(alpha = if (isCurrentMonth) 1f else 0.4f)))
                                } else if (hasEvents) {
                                    Box(Modifier.size(3.5.dp).clip(CircleShape).background(if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary.copy(alpha = if (isCurrentMonth) 1f else 0.4f)))
                                } else if (hasTasks) {
                                    Box(Modifier.size(3.5.dp).clip(CircleShape).background(if (isSelected) MaterialTheme.colorScheme.onPrimary else extended.good.copy(alpha = if (isCurrentMonth) 1f else 0.4f)))
                                } else if (hasHabits) {
                                    Box(Modifier.size(3.5.dp).clip(CircleShape).background(if (isSelected) MaterialTheme.colorScheme.onPrimary else extended.warn.copy(alpha = if (isCurrentMonth) 1f else 0.4f)))
                                }
                            }
                        }
                    }
                }
            }
            if (row < rows - 1) {
                Spacer(modifier = Modifier.height(4.dp))
            }
        }
    }
}

@Composable
fun WeekCalendarView(
    anchorDate: String,
    selectedDate: String,
    items: List<UnifiedCalendarItem>,
    onSelectDate: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val extended = LocalExtendedColors.current
    val today = remember { DateUtils.today() }
    val weekStart = remember(anchorDate) { DateUtils.startOfWeek(anchorDate) }

    val daysOfWeek = remember(weekStart) {
        (0..6).map { offset ->
            DateUtils.offsetDays(weekStart, offset)
        }
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(0.5.dp, extended.line, RoundedCornerShape(20.dp))
            .padding(10.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        daysOfWeek.forEach { dateStr ->
            val isSelected = dateStr == selectedDate
            val isToday = dateStr == today
            val dayActivities = items.filter { it.date == dateStr }
            val completed = dayActivities.count { it.isCompleted }
            val overdue = dayActivities.count { it.isOverdue }

            val itemBg = when {
                isSelected -> MaterialTheme.colorScheme.primary
                isToday -> MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                else -> MaterialTheme.colorScheme.surfaceContainerLow
            }

            val textColor = when {
                isSelected -> MaterialTheme.colorScheme.onPrimary
                isToday -> MaterialTheme.colorScheme.primary
                else -> MaterialTheme.colorScheme.onSurface
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 56.dp)
                    .padding(horizontal = 2.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(itemBg)
                    .border(
                        0.5.dp,
                        if (isSelected) MaterialTheme.colorScheme.primary else extended.line,
                        RoundedCornerShape(12.dp)
                    )
                    .selectable(isSelected, role = Role.Button) { onSelectDate(dateStr) }
                    .semantics {
                        contentDescription = calendarDayLabel(dateStr, isToday, dayActivities.size, overdue > 0)
                    }
                    .padding(vertical = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = DateUtils.getDayOfWeek(dateStr, short = true).take(3).uppercase(),
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Normal,
                        color = textColor.copy(alpha = 0.8f)
                    )
                    Text(
                        text = DateUtils.getDayOfMonth(dateStr).toString(),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Medium,
                        color = textColor
                    )
                    Box(
                        modifier = Modifier.height(8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (overdue > 0) {
                                Box(Modifier.size(4.dp).clip(CircleShape).background(if (isSelected) MaterialTheme.colorScheme.onPrimary else extended.bad))
                            } else if (completed > 0) {
                                Box(Modifier.size(4.dp).clip(CircleShape).background(if (isSelected) MaterialTheme.colorScheme.onPrimary else extended.good))
                            } else if (dayActivities.isNotEmpty()) {
                                Box(Modifier.size(4.dp).clip(CircleShape).background(if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary))
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun calendarDayLabel(date: String, today: Boolean, count: Int, overdue: Boolean) =
    buildString {
        append(DateUtils.formatDate(date))
        if (today) append(", today")
        if (count > 0) append(", $count ${if (count == 1) "item" else "items"}")
        if (overdue) append(", overdue items")
    }

@Composable
fun DayDetailHistoryView(
    dateStr: String,
    items: List<UnifiedCalendarItem>,
    areas: List<Area>,
    habits: List<Habit>,
    onToggleTask: (String) -> Unit,
    onToggleHabitLog: (String, String) -> Unit,
    onSaveDayNote: (String, String) -> Unit,
    onUpdateJournal: (String, String, String) -> Unit = { _, _, _ -> },
    onDeleteJournal: (String) -> Unit = {},
    onOpenJournal: (String, String) -> Unit = { _, _ -> },
    onItemClick: (UnifiedCalendarItem) -> Unit,
    onNewTask: (String) -> Unit,
    onNewEvent: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val extended = LocalExtendedColors.current
    val today = remember { DateUtils.today() }
    val dayItems = items.filter { it.date == dateStr }
    val summary = remember(dateStr, dayItems) { CalendarCalculator.calculateDaySummary(dateStr, items) }

    val dayTasks = dayItems.filter { it.type == ActivityTypeFilter.TASKS }
    val dayEvents = dayItems.filter { it.type == ActivityTypeFilter.SCHEDULE }
    val dayHabitItems = dayItems.filter { it.type == ActivityTypeFilter.HABITS }
    val dayGoals = dayItems.filter { it.type == ActivityTypeFilter.GOALS }
    val dayReminders = dayItems.filter { it.type == ActivityTypeFilter.REMINDERS }
    val dayJournal = dayItems.filter { it.type == ActivityTypeFilter.JOURNAL }

    var newNoteText by remember { mutableStateOf("") }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. 360° Historical Score & Summary Card
        Card(
            shape = MaterialTheme.shapes.extraLarge,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = androidx.compose.foundation.BorderStroke(0.5.dp, extended.line),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = DateUtils.formatDateTime(dateStr),
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        )
                        Text(
                            text = if (dateStr == today) "Today" else if (dateStr < today) "Past record" else "Planned",
                            style = MaterialTheme.typography.bodySmall.copy(color = extended.muted)
                        )
                    }

                    // Productivity Score Badge
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(MaterialTheme.colorScheme.primaryContainer)
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "${summary.productivityScore}%",
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            fontWeight = FontWeight.Medium,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Stats row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    StatPill("Tasks Done", "${summary.completedCount}/${summary.totalItems}")
                    StatPill("Focus Blocks", "${dayEvents.size} (${summary.focusHours}h)")
                    StatPill("Habits Logged", "${summary.habitCompletions}")
                    if (summary.overdueCount > 0) {
                        StatPill("Overdue", "${summary.overdueCount}", isAlert = true)
                    }
                }
            }
        }

        // 2. Scheduled Time Blocks
        CalendarSectionCard(
            title = "Scheduled Time Blocks",
            count = dayEvents.size,
            onAdd = { onNewEvent(dateStr) }
        ) {
            if (dayEvents.isEmpty()) {
                Text(
                    text = "No focus blocks scheduled for this day.",
                    style = MaterialTheme.typography.bodySmall.copy(color = extended.muted),
                    modifier = Modifier.padding(vertical = 4.dp)
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    dayEvents.forEach { ev ->
                        EventTimeBlockRow(event = ev, onClick = { onItemClick(ev) })
                    }
                }
            }
        }

        // 3. Tasks Record
        CalendarSectionCard(
            title = "Tasks (${dayTasks.count { it.isCompleted }}/${dayTasks.size})",
            count = dayTasks.size,
            onAdd = { onNewTask(dateStr) }
        ) {
            if (dayTasks.isEmpty()) {
                Text(
                    text = "No tasks registered for this date.",
                    style = MaterialTheme.typography.bodySmall.copy(color = extended.muted),
                    modifier = Modifier.padding(vertical = 4.dp)
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    dayTasks.forEach { t ->
                        TaskCheckRow(
                            item = t,
                            onToggle = { onToggleTask(t.id) },
                            onClick = { onItemClick(t) }
                        )
                    }
                }
            }
        }

        // 4. Keystone Habits for this date
        CalendarSectionCard(
            title = "Habits (${dayHabitItems.size} logged)",
            count = habits.size
        ) {
            val loggedHabitIds = dayHabitItems.map { (it.originalObject as? com.example.data.model.HabitLog)?.habitId ?: it.id }
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                habits.filter { it.active }.forEach { habit ->
                    val isChecked = loggedHabitIds.contains(habit.id)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.surfaceContainerLow)
                            .minimumInteractiveComponentSize().clickable { onToggleHabitLog(habit.id, dateStr) }
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(
                                imageVector = if (isChecked) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                                contentDescription = null,
                                tint = if (isChecked) extended.good else extended.muted,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = habit.name,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = FontWeight.Normal,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        textDecoration = if (isChecked) TextDecoration.LineThrough else TextDecoration.None
                                    )
                                )
                                Text(
                                    text = "${habit.target} ${habit.unit}",
                                    style = MaterialTheme.typography.bodySmall.copy(color = extended.muted)
                                )
                            }
                        }

                        Text(
                            text = if (isChecked) "Completed" else "Check in",
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = if (isChecked) extended.good else MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Medium
                            )
                        )
                    }
                }
            }
        }

        // 5. Active Reminders on this day
        if (dayReminders.isNotEmpty()) {
            CalendarSectionCard(title = "Reminders & Alarms", count = dayReminders.size) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    dayReminders.forEach { r ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.surfaceContainerLow)
                                .minimumInteractiveComponentSize().clickable { onItemClick(r) }
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.NotificationsActive, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(text = r.title, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Normal))
                                Text(text = "${com.example.ui.theme.formatTime(r.time)} · ${r.notes}", style = MaterialTheme.typography.bodySmall.copy(color = extended.muted))
                            }
                        }
                    }
                }
            }
        }

        // 6. Day Notes & Reflections
        Card(
            shape = MaterialTheme.shapes.extraLarge,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = androidx.compose.foundation.BorderStroke(0.5.dp, extended.line),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Comment, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Notes & Reflections",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                if (dayJournal.isEmpty()) {
                    Text(
                        text = "No reflections recorded for this date yet.",
                        style = MaterialTheme.typography.bodySmall.copy(color = extended.muted)
                    )
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        dayJournal.forEach { entry ->
                            val raw = (entry.originalObject as? JournalEntry)?.text ?: entry.notes
                            CalendarNotePreviewCard(
                                title = entry.title,
                                rawText = raw,
                                date = dateStr,
                                onExpand = { onOpenJournal(entry.id, dateStr) }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Quick note input
                OutlinedTextField(
                    value = newNoteText,
                    onValueChange = { newNoteText = it },
                    placeholder = { Text("Add comment or note for this day...", style = MaterialTheme.typography.bodyMedium) },
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f),
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = extended.line
                    ),
                    trailingIcon = {
                        if (newNoteText.isNotBlank()) {
                            IconButton(
                                onClick = {
                                    onSaveDayNote(dateStr, newNoteText.trim())
                                    newNoteText = ""
                                }
                            ) {
                                Icon(Icons.Default.Send, contentDescription = "Save Note", tint = MaterialTheme.colorScheme.primary)
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("calendar_day_note_input"),
                    minLines = 2,
                    maxLines = 4
                )
            }
        }
    }
}

@Composable
fun WeekAgendaOverview(
    anchorDate: String,
    items: List<UnifiedCalendarItem>,
    onToggleTask: (String) -> Unit,
    onItemClick: (UnifiedCalendarItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val weekStart = remember(anchorDate) { DateUtils.startOfWeek(anchorDate) }
    val weekEnd = remember(anchorDate) { DateUtils.endOfWeek(anchorDate) }
    val weekItems = remember(items, weekStart, weekEnd) {
        items.filter { it.date in weekStart..weekEnd }.sortedWith(compareBy({ it.date }, { it.time.ifBlank { "23:59" } }))
    }
    AgendaListView(
        items = weekItems,
        onToggleTask = onToggleTask,
        onItemClick = onItemClick,
        modifier = modifier
    )
}

@Composable
fun AgendaDateCard(
    date: String,
    dateItems: List<UnifiedCalendarItem>,
    onToggleTask: (String) -> Unit,
    onItemClick: (UnifiedCalendarItem) -> Unit,
    isHighlighted: Boolean = false,
    modifier: Modifier = Modifier
) {
    val extended = LocalExtendedColors.current
    val s = com.example.ui.theme.AppThemeTokens.semantic
    val countLabel = if (dateItems.size == 1) "1 item" else "${dateItems.size} items"
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = androidx.compose.foundation.BorderStroke(
            width = if (isHighlighted) 1.5.dp else 1.dp,
            color = if (isHighlighted) s.primary else s.border
        ),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = DateUtils.formatDateTime(date),
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Medium),
                    color = if (isHighlighted) s.primary else s.ink
                )
                Text(
                    text = countLabel,
                    style = MaterialTheme.typography.bodySmall.copy(color = extended.muted)
                )
            }

            if (dateItems.isEmpty()) {
                Text(
                    text = "No items",
                    style = MaterialTheme.typography.bodySmall,
                    color = extended.muted
                )
            } else {
                dateItems.forEach { item ->
                    when (item.type) {
                        ActivityTypeFilter.TASKS -> {
                            TaskCheckRow(item = item, onToggle = { onToggleTask(item.id) }, onClick = { onItemClick(item) })
                        }
                        ActivityTypeFilter.SCHEDULE -> {
                            EventTimeBlockRow(event = item, onClick = { onItemClick(item) })
                        }
                        ActivityTypeFilter.JOURNAL -> {
                            val raw = (item.originalObject as? JournalEntry)?.text ?: item.notes
                            CalendarNotePreviewCard(
                                title = item.title,
                                rawText = raw,
                                date = item.date,
                                onExpand = { onItemClick(item) }
                            )
                        }
                        else -> {
                            GenericActivityRow(item = item, onClick = { onItemClick(item) })
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AgendaListView(
    items: List<UnifiedCalendarItem>,
    onToggleTask: (String) -> Unit,
    onItemClick: (UnifiedCalendarItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val extended = LocalExtendedColors.current
    val grouped = remember(items) { items.groupBy { it.date } }

    if (grouped.isEmpty()) {
        Box(
            modifier = modifier.fillMaxWidth().padding(32.dp),
            contentAlignment = Alignment.Center
        ) {
            Text("No items in this range", color = extended.muted)
        }
    } else {
        Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            grouped.forEach { (date, dateItems) ->
                AgendaDateCard(
                    date = date,
                    dateItems = dateItems,
                    onToggleTask = onToggleTask,
                    onItemClick = onItemClick
                )
            }
        }
    }
}

@Composable
fun TimelineVerticalView(
    dateStr: String,
    items: List<UnifiedCalendarItem>,
    onToggleTask: (String) -> Unit,
    onItemClick: (UnifiedCalendarItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val extended = LocalExtendedColors.current
    val dayItems = items.filter { it.date == dateStr }.sortedBy { it.time.ifBlank { "23:59" } }

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        if (dayItems.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxWidth().padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("No items for this day", color = extended.muted)
            }
        } else {
            dayItems.forEach { item ->
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
                    // Time marker
                    Box(modifier = Modifier.width(60.dp), contentAlignment = Alignment.CenterEnd) {
                        Text(
                            text = if (item.time.isNotBlank()) com.example.ui.theme.formatTime(item.time) else "All day",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium, color = extended.muted)
                        )
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    // Timeline line and node
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(
                                    when {
                                        item.isCompleted -> extended.good
                                        item.isOverdue -> extended.bad
                                        else -> MaterialTheme.colorScheme.primary
                                    }
                                )
                        )
                        Box(
                            modifier = Modifier
                                .width(2.dp)
                                .height(54.dp)
                                .background(extended.line)
                        )
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    // Item card
                    Box(modifier = Modifier.weight(1f)) {
                        when (item.type) {
                            ActivityTypeFilter.TASKS -> TaskCheckRow(item = item, onToggle = { onToggleTask(item.id) }, onClick = { onItemClick(item) })
                            ActivityTypeFilter.SCHEDULE -> EventTimeBlockRow(event = item, onClick = { onItemClick(item) })
                            ActivityTypeFilter.JOURNAL -> {
                                val raw = (item.originalObject as? JournalEntry)?.text ?: item.notes
                                CalendarNotePreviewCard(
                                    title = item.title,
                                    rawText = raw,
                                    date = item.date,
                                    onExpand = { onItemClick(item) }
                                )
                            }
                            else -> GenericActivityRow(item = item, onClick = { onItemClick(item) })
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ScheduleTimeBlockView(
    dateStr: String,
    events: List<UnifiedCalendarItem>,
    onItemClick: (UnifiedCalendarItem) -> Unit,
    onNewEvent: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val extended = LocalExtendedColors.current
    val dayEvents = events.filter { it.type == ActivityTypeFilter.SCHEDULE && it.date == dateStr }.sortedBy { it.time }

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Protected Focus Blocks",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )
            IconButton(onClick = { onNewEvent(dateStr) }) {
                Icon(Icons.Default.Add, contentDescription = "Add Block", tint = MaterialTheme.colorScheme.primary)
            }
        }

        if (dayEvents.isEmpty()) {
            Text("No time blocks configured for this date.", color = extended.muted)
        } else {
            dayEvents.forEach { ev ->
                EventTimeBlockRow(event = ev, onClick = { onItemClick(ev) })
            }
        }
    }
}

@Composable
fun GoalMilestonesCalendarView(
    items: List<UnifiedCalendarItem>,
    onItemClick: (UnifiedCalendarItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val extended = LocalExtendedColors.current
    val goalItems = items.filter { it.type == ActivityTypeFilter.GOALS }.sortedBy { it.date }

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Goal Deadlines & Milestones", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))

        if (goalItems.isEmpty()) {
            Text("No goals with scheduled deadlines found in this period.", color = extended.muted)
        } else {
            goalItems.forEach { g ->
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = androidx.compose.foundation.BorderStroke(0.5.dp, extended.line),
                    modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().clickable { onItemClick(g) }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = g.title, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold))
                            Text(text = "Target: ${DateUtils.formatDate(g.date)} · ${g.notes}", style = MaterialTheme.typography.bodySmall.copy(color = extended.muted))
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (g.isCompleted) extended.good.copy(alpha = 0.15f) else MaterialTheme.colorScheme.primary.copy(alpha = 0.12f))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = if (g.isCompleted) "Achieved" else "In Progress",
                                color = if (g.isCompleted) extended.good else MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun YearConsistencyView(
    items: List<UnifiedCalendarItem>,
    anchorDate: String,
    onSelectMonth: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val extended = LocalExtendedColors.current
    val year = DateUtils.getYear(anchorDate)

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text(
            text = "Annual Timeline ($year)",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
        )

        // 12-month grid
        val months = (1..12).toList()
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            months.chunked(3).forEach { rowMonths ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    rowMonths.forEach { m ->
                        val mDate = String.format(Locale.US, "%04d-%02d-01", year, m)
                        val mName = DateUtils.getMonthName(mDate, short = true)
                        val monthItems = items.filter { DateUtils.getYear(it.date) == year && DateUtils.getMonth(it.date) == m }
                        val completed = monthItems.count { it.isCompleted }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(76.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(MaterialTheme.colorScheme.surface)
                                .border(0.5.dp, extended.line, RoundedCornerShape(14.dp))
                                .minimumInteractiveComponentSize().clickable { onSelectMonth(mDate) }
                                .padding(8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(text = mName, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "$completed completed",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (completed > 0) extended.good else extended.muted
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CalendarAnalysisView(
    analysis: CalendarAnalysisData,
    modifier: Modifier = Modifier
) {
    val extended = LocalExtendedColors.current

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // 1. Executive Summary
        Card(
            shape = MaterialTheme.shapes.extraLarge,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = androidx.compose.foundation.BorderStroke(0.5.dp, extended.line),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Time Intelligence & Productivity Insights",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )

                Spacer(modifier = Modifier.height(14.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                    StatPill("Completion Rate", "${analysis.completionRate}%")
                    StatPill("Total Focus", "${analysis.totalFocusHours}h")
                    StatPill("Missed Items", "${analysis.totalMissed}", isAlert = analysis.totalMissed > 0)
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Planned vs Completed Bar
                Column {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Execution Ratio", style = MaterialTheme.typography.bodySmall, color = extended.muted)
                        Text("${analysis.totalCompleted} / ${analysis.totalPlanned}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    LinearProgressIndicator(
                        progress = { if (analysis.totalPlanned > 0) analysis.totalCompleted.toFloat() / analysis.totalPlanned else 0f },
                        modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(99.dp)),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                }
            }
        }

        // 2. Time Spent by Life Area
        Card(
            shape = MaterialTheme.shapes.extraLarge,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = androidx.compose.foundation.BorderStroke(0.5.dp, extended.line),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Time Spent by Life Area", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                Spacer(modifier = Modifier.height(12.dp))

                if (analysis.areaStats.isEmpty()) {
                    Text("No area-linked time logs found in this period.", color = extended.muted)
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        analysis.areaStats.forEach { stat ->
                            Column {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(stat.areaName, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                    Text("${stat.hours}h (${stat.percentage}%)", style = MaterialTheme.typography.bodySmall, color = extended.muted)
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                LinearProgressIndicator(
                                    progress = { stat.percentage / 100f },
                                    modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(99.dp)),
                                    color = MaterialTheme.colorScheme.primary,
                                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }

        // 3. Weekday vs Weekend Comparison
        Card(
            shape = MaterialTheme.shapes.extraLarge,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = androidx.compose.foundation.BorderStroke(0.5.dp, extended.line),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Consistency & Work Rhythm", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                Spacer(modifier = Modifier.height(12.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Weekday Completion", style = MaterialTheme.typography.bodySmall, color = extended.muted)
                        Text("${analysis.weekdayCompletionRate}%", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Weekend Completion", style = MaterialTheme.typography.bodySmall, color = extended.muted)
                        Text("${analysis.weekendCompletionRate}%", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Most productive day: ${analysis.mostProductiveDay}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

// ---------------- Helper Components ----------------

@Composable
private fun CalendarSectionCard(
    title: String,
    count: Int,
    onAdd: (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    val extended = LocalExtendedColors.current
    Card(
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = androidx.compose.foundation.BorderStroke(0.5.dp, extended.line),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold)
                )
                if (onAdd != null) {
                    IconButton(onClick = onAdd, modifier = Modifier.size(28.dp)) {
                        Icon(Icons.Default.Add, contentDescription = "Add", tint = MaterialTheme.colorScheme.primary)
                    }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            content()
        }
    }
}

@Composable
fun CalendarNotePreviewCard(
    title: String,
    rawText: String,
    date: String,
    onExpand: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extended = LocalExtendedColors.current
    val cleanPreview = remember(rawText) { com.example.ui.screens.getCleanPreviewText(rawText) }

    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        border = androidx.compose.foundation.BorderStroke(0.5.dp, extended.line),
        modifier = modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clickable { onExpand() }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title.ifBlank { "Daily Reflection" },
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Normal),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (cleanPreview.isNotBlank()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = cleanPreview,
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = extended.muted,
                            lineHeight = 16.sp
                        ),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            // Compact Expand button/action at the end of the card
            IconButton(
                onClick = onExpand,
                modifier = Modifier.size(32.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.OpenInNew,
                    contentDescription = "Expand Note",
                    modifier = Modifier.size(18.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
private fun TaskCheckRow(
    item: UnifiedCalendarItem,
    onToggle: () -> Unit,
    onClick: () -> Unit
) {
    val extended = LocalExtendedColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
            .minimumInteractiveComponentSize().clickable { onClick() }
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            IconButton(onClick = onToggle, modifier = Modifier.size(28.dp)) {
                Icon(
                    imageVector = if (item.isCompleted) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                    contentDescription = "Toggle Task",
                    tint = if (item.isCompleted) extended.good else if (item.isOverdue) extended.bad else extended.muted
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.Normal,
                        textDecoration = if (item.isCompleted) TextDecoration.LineThrough else TextDecoration.None
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (item.time.isNotBlank()) {
                    Text(text = com.example.ui.theme.formatTime(item.time), style = MaterialTheme.typography.bodySmall, color = extended.muted)
                }
            }
        }

        if (item.isOverdue) {
            Text("Overdue", color = extended.bad, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
private fun EventTimeBlockRow(
    event: UnifiedCalendarItem,
    onClick: () -> Unit
) {
    val extended = LocalExtendedColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
            .minimumInteractiveComponentSize().clickable { onClick() }
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(text = event.title, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Normal))
                val timeStr = if (event.endTime.isNotBlank()) "${com.example.ui.theme.formatTime(event.time)} – ${com.example.ui.theme.formatTime(event.endTime)}" else com.example.ui.theme.formatTime(event.time)
                Text(text = "$timeStr (${event.durationHours}h)", style = MaterialTheme.typography.bodySmall.copy(color = extended.muted))
            }
        }
    }
}

@Composable
private fun GenericActivityRow(
    item: UnifiedCalendarItem,
    onClick: () -> Unit
) {
    val extended = LocalExtendedColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
            .minimumInteractiveComponentSize().clickable { onClick() }
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = item.title, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Normal))
            Text(text = "${item.type.label} · ${item.notes}", style = MaterialTheme.typography.bodySmall.copy(color = extended.muted))
        }
    }
}

@Composable
fun StatPill(
    label: String,
    value: String,
    isAlert: Boolean = false
) {
    val extended = LocalExtendedColors.current
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.headlineSmall.copy(
                fontWeight = FontWeight.SemiBold,
                color = if (isAlert) extended.bad else MaterialTheme.colorScheme.onSurface
            )
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall.copy(color = extended.muted)
        )
    }
}
