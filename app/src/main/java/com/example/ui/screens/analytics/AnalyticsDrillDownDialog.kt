package com.example.ui.screens.analytics

import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.fillMaxHeight

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.local.DateUtils
import com.example.data.model.Area
import com.example.data.model.Goal
import com.example.data.model.Habit
import com.example.data.model.HabitLog
import com.example.data.model.JournalEntry
import com.example.data.model.Reminder
import com.example.data.model.ScheduleEvent
import com.example.data.model.Task
import com.example.ui.theme.LocalExtendedColors

/**
 * Types of drill downs supported by the FAANG analytics engine
 */
sealed class AnalyticsDrillDown {
    data class DateSlice(val date: String) : AnalyticsDrillDown()
    data class AreaSlice(val areaId: String) : AnalyticsDrillDown()
    data class PrioritySlice(val priority: String) : AnalyticsDrillDown()
    data class HabitSlice(val habitId: String) : AnalyticsDrillDown()
    data class GoalSlice(val goalId: String) : AnalyticsDrillDown()
    data class MetricSlice(val title: String, val metricKey: String) : AnalyticsDrillDown()
}

@Composable
fun AnalyticsDrillDownDialog(
    drillDown: AnalyticsDrillDown,
    tasks: List<Task>,
    habits: List<Habit>,
    habitLogs: List<HabitLog>,
    goals: List<Goal>,
    areas: List<Area>,
    events: List<ScheduleEvent>,
    reminders: List<Reminder>,
    journal: List<JournalEntry>,
    onDismiss: () -> Unit
) {
    val extended = LocalExtendedColors.current
    var searchQuery by remember { mutableStateOf("") }

    // Resolve drill down header and content
    val title: String
    val subtitle: String
    val matchedTasks: List<Task>
    val matchedHabitLogs: List<Pair<HabitLog, Habit?>>
    val matchedGoals: List<Goal>
    val matchedEvents: List<ScheduleEvent>
    val matchedReminders: List<Reminder>

    when (drillDown) {
        is AnalyticsDrillDown.DateSlice -> {
            title = "Activity on ${DateUtils.formatDateTime(drillDown.date)}"
            subtitle = "All items logged on ${drillDown.date}"
            matchedTasks = tasks.filter { it.date == drillDown.date }
            matchedHabitLogs = habitLogs.filter { it.date == drillDown.date }.map { l -> Pair(l, habits.find { it.id == l.habitId }) }
            matchedGoals = emptyList()
            matchedEvents = events.filter { it.date == drillDown.date }
            matchedReminders = reminders.filter { it.date == drillDown.date }
        }
        is AnalyticsDrillDown.AreaSlice -> {
            val areaObj = areas.find { it.id == drillDown.areaId }
            val name = areaObj?.name ?: drillDown.areaId
            title = "Area Details: $name"
            subtitle = "Tasks, habits, goals and events for $name"
            matchedTasks = tasks.filter { it.cat == drillDown.areaId }
            matchedHabitLogs = habitLogs.filter { l -> habits.any { it.id == l.habitId && it.cat == drillDown.areaId } }
                .map { l -> Pair(l, habits.find { it.id == l.habitId }) }
            matchedGoals = goals.filter { it.cat == drillDown.areaId }
            matchedEvents = events.filter { it.cat == drillDown.areaId }
            matchedReminders = reminders.filter { it.cat == drillDown.areaId }
        }
        is AnalyticsDrillDown.PrioritySlice -> {
            title = "${drillDown.priority} Priority Tasks"
            subtitle = "Breakdown of tasks tagged as ${drillDown.priority}"
            matchedTasks = tasks.filter { it.priority.equals(drillDown.priority, ignoreCase = true) }
            matchedHabitLogs = emptyList()
            matchedGoals = emptyList()
            matchedEvents = emptyList()
            matchedReminders = reminders.filter { it.priority.equals(drillDown.priority, ignoreCase = true) }
        }
        is AnalyticsDrillDown.HabitSlice -> {
            val habitObj = habits.find { it.id == drillDown.habitId }
            title = "Habit History: ${habitObj?.name ?: "Habit"}"
            subtitle = "Past check-ins and completion history"
            matchedTasks = emptyList()
            matchedHabitLogs = habitLogs.filter { it.habitId == drillDown.habitId }.map { Pair(it, habitObj) }
            matchedGoals = emptyList()
            matchedEvents = emptyList()
            matchedReminders = emptyList()
        }
        is AnalyticsDrillDown.GoalSlice -> {
            val goalObj = goals.find { it.id == drillDown.goalId }
            title = "Goal Details: ${goalObj?.title ?: "Goal"}"
            subtitle = "Linked tasks, habits and progress"
            matchedTasks = tasks.filter { it.cat == goalObj?.cat }
            matchedHabitLogs = habitLogs.filter { l -> habits.any { it.id == l.habitId && it.cat == goalObj?.cat } }
                .map { l -> Pair(l, habits.find { it.id == l.habitId }) }
            matchedGoals = listOfNotNull(goalObj)
            matchedEvents = events.filter { it.cat == goalObj?.cat }
            matchedReminders = reminders.filter { it.goalId == drillDown.goalId || it.cat == goalObj?.cat }
        }
        is AnalyticsDrillDown.MetricSlice -> {
            title = drillDown.title
            subtitle = "View individual items for this metric"
            matchedTasks = when (drillDown.metricKey) {
                "overdue" -> tasks.filter { !it.done && it.date.isNotBlank() && it.date < DateUtils.today() }
                "completed" -> tasks.filter { it.done }
                else -> tasks
            }
            matchedHabitLogs = emptyList()
            matchedGoals = goals
            matchedEvents = emptyList()
            matchedReminders = when (drillDown.metricKey) {
                "overdue" -> reminders.filter { it.status.equals("overdue", ignoreCase = true) }
                "missed" -> reminders.filter { it.status.equals("missed", ignoreCase = true) }
                else -> reminders
            }
        }
    }

    // Filter by internal search query
    val filteredTasks = matchedTasks.filter {
        searchQuery.isBlank() || it.title.contains(searchQuery, ignoreCase = true) || it.notes.contains(searchQuery, ignoreCase = true)
    }
    val filteredHabitLogs = matchedHabitLogs.filter { (log, h) ->
        searchQuery.isBlank() || (h?.name?.contains(searchQuery, ignoreCase = true) == true) || log.date.contains(searchQuery)
    }
    val filteredGoals = matchedGoals.filter {
        searchQuery.isBlank() || it.title.contains(searchQuery, ignoreCase = true) || it.notes.contains(searchQuery, ignoreCase = true)
    }
    val filteredEvents = matchedEvents.filter {
        searchQuery.isBlank() || it.title.contains(searchQuery, ignoreCase = true) || it.notes.contains(searchQuery, ignoreCase = true)
    }
    val filteredReminders = matchedReminders.filter {
        searchQuery.isBlank() || it.title.contains(searchQuery, ignoreCase = true) || it.notes.contains(searchQuery, ignoreCase = true)
    }

    val totalRecords = filteredTasks.size + filteredHabitLogs.size + filteredGoals.size + filteredEvents.size + filteredReminders.size

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = androidx.compose.foundation.BorderStroke(1.dp, extended.line),
            modifier = Modifier
                .padding(horizontal = 12.dp)
                .widthIn(max = 680.dp)
                .fillMaxWidth()
                .fillMaxHeight(0.9f)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp)
            ) {
                // Header Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = title,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = extended.muted
                        )
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = extended.muted
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Search Bar inside Drill-Down
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search results") },
                    leadingIcon = {
                        Icon(Icons.Default.Search, contentDescription = null, tint = extended.muted, modifier = Modifier.size(16.dp))
                    },
                    trailingIcon = {
                        if (searchQuery.isNotBlank()) {
                            IconButton(
                                onClick = { searchQuery = "" },
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Icon(Icons.Default.Close, contentDescription = "Clear", modifier = Modifier.size(16.dp))
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = extended.line
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Cohort stats summary chip
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (totalRecords == 1) "1 result" else "$totalRecords results",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        val tasksDone = filteredTasks.count { it.done }
                        if (filteredTasks.isNotEmpty()) {
                            Text(
                                text = "Tasks: $tasksDone/${filteredTasks.size} completed",
                                style = MaterialTheme.typography.labelMedium,
                                color = extended.muted
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Scrollable content list
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (totalRecords == 0) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 36.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "No matching results",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = extended.muted
                                )
                            }
                        }
                    }

                    // 1. Tasks Section
                    if (filteredTasks.isNotEmpty()) {
                        item {
                            Text(
                                text = "TASKS (${filteredTasks.size})",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.8.sp,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        items(filteredTasks, key = { "t_${it.id}" }) { task ->
                            Card(
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                                border = androidx.compose.foundation.BorderStroke(0.5.dp, extended.line),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = if (task.done) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                                        contentDescription = null,
                                        tint = if (task.done) extended.good else extended.muted,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = task.title,
                                            fontWeight = FontWeight.Medium,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "Due: ${task.date.ifBlank { "Unscheduled" }} • Priority: ${task.priority}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = extended.muted
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // 2. Habits Section
                    if (filteredHabitLogs.isNotEmpty()) {
                        item {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "HABIT CHECK-INS (${filteredHabitLogs.size})",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.8.sp,
                                color = extended.good
                            )
                        }
                        items(filteredHabitLogs, key = { "hl_${it.first.id}" }) { (log, habit) ->
                            Card(
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                                border = androidx.compose.foundation.BorderStroke(0.5.dp, extended.line),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.FitnessCenter,
                                        contentDescription = null,
                                        tint = extended.good,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = habit?.name ?: "Habit Check-in",
                                            fontWeight = FontWeight.Medium,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "Logged on: ${log.date}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = extended.muted
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // 3. Goals Section
                    if (filteredGoals.isNotEmpty()) {
                        item {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "GOALS (${filteredGoals.size})",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.8.sp,
                                color = MaterialTheme.colorScheme.tertiary
                            )
                        }
                        items(filteredGoals, key = { "g_${it.id}" }) { goal ->
                            Card(
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                                border = androidx.compose.foundation.BorderStroke(0.5.dp, extended.line),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Flag,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.tertiary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = goal.title,
                                            fontWeight = FontWeight.Medium,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "Progress: ${goal.progress}% • Importance: ${goal.importance}/5",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = extended.muted
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // 4. Reminders Section
                    if (filteredReminders.isNotEmpty()) {
                        item {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "REMINDERS (${filteredReminders.size})",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.8.sp,
                                color = extended.warn
                            )
                        }
                        items(filteredReminders, key = { "r_${it.id}" }) { rem ->
                            Card(
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                                border = androidx.compose.foundation.BorderStroke(0.5.dp, extended.line),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Notifications,
                                        contentDescription = null,
                                        tint = extended.warn,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = rem.title,
                                            fontWeight = FontWeight.Medium,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "Time: ${rem.time} • Status: ${rem.status} • Repeat: ${rem.repeat}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = extended.muted
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // 5. Schedule Events Section
                    if (filteredEvents.isNotEmpty()) {
                        item {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "SCHEDULED BLOCKS (${filteredEvents.size})",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.8.sp,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        items(filteredEvents, key = { "ev_${it.id}" }) { ev ->
                            Card(
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                                border = androidx.compose.foundation.BorderStroke(0.5.dp, extended.line),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Schedule,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = ev.title,
                                            fontWeight = FontWeight.Medium,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "${ev.date} • ${ev.start.ifBlank { "All Day" }} - ${ev.end}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = extended.muted
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Bottom Close Button
                Button(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text("Close Inspection", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
