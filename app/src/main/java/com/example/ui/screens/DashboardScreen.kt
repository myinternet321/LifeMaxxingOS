package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Undo
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.DateUtils
import com.example.data.model.Area
import com.example.data.model.Goal
import com.example.data.model.Habit
import com.example.data.model.HabitLog
import com.example.data.model.InsightItem
import com.example.data.model.NextBestAction
import com.example.data.model.Reminder
import com.example.data.model.ScheduleEvent
import com.example.data.model.Task
import com.example.ui.components.LifeMaxxingHeader
import com.example.ui.components.tactileBounce
import com.example.ui.components.AnimatedRadialProgressRing
import com.example.ui.components.GlassmorphicCard
import com.example.ui.theme.LocalExtendedColors
import com.example.util.ReminderLifecycleManager
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun DashboardScreen(
    tasks: List<Task>,
    habits: List<Habit>,
    habitLogs: List<HabitLog>,
    goals: List<Goal>,
    areas: List<Area>,
    events: List<ScheduleEvent>,
    reminders: List<Reminder>,
    habitScore: Int,
    goalScore: Int,
    balanceScore: Int,
    lifeScore: Int,
    nextBestAction: NextBestAction,
    insights: List<InsightItem>,
    areaScoreCalculator: (String) -> Int,
    onNavigate: (String) -> Unit,
    onOpenArea: (String) -> Unit,
    onOpenGoal: (Goal) -> Unit,
    onOpenReminder: (Reminder) -> Unit,
    onOpenEvent: (ScheduleEvent) -> Unit,
    onOpenTask: (Task) -> Unit,
    onToggleTask: (String) -> Unit,
    onToggleHabit: (String, String) -> Unit,
    onNewTask: () -> Unit,
    onNewReminder: () -> Unit,
    onOpenReminders: () -> Unit,
    onOpenMore: () -> Unit,
    onOpenTodayTasks: () -> Unit = { onNavigate("tasks") },
    onOpenTodayHabits: () -> Unit = { onNavigate("habits") },
    onOpenTodayReminders: () -> Unit = { onNavigate("reminders") },
    onOpenTodayActivities: () -> Unit = { onNavigate("calendar") },
    onToggleReminder: ((String) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val extended = LocalExtendedColors.current
    val today = DateUtils.today()

    // Date formatting for header greeting
    val dateFormat = SimpleDateFormat("EEEE, MMMM d", Locale.getDefault())
    val formattedDate = rememberSafeDate(dateFormat, today)

    val todayTasks = tasks.filter { it.date == today }
    val doneCount = todayTasks.count { it.done }
    val openCount = todayTasks.count { !it.done }
    val execPercent = if (todayTasks.isNotEmpty()) (doneCount * 100) / todayTasks.size else 0
    val overdueCount = tasks.count { !it.done && it.date.isNotBlank() && it.date < today }

    val activeHabits = habits.filter { it.active }
    val todayHabitLogs = habitLogs.filter { it.date == today }
    val habitDoneCount = todayHabitLogs.size

    val todayRemindersOccurrences = remember(reminders, today) {
        ReminderLifecycleManager.getOccurrencesForDate(reminders, today)
    }
    val remindersDoneCount = todayRemindersOccurrences.count { it.status == "completed" }
    val remindersTotalCount = todayRemindersOccurrences.size

    val todayEvents = events.filter { it.date == today }
    val activeGoals = goals.filter { it.status == "active" }

    Column(
        modifier = modifier.fillMaxSize()
    ) {
        // 1. HEADER (Reminders and More only, no app name or settings/theme clutter)
        LifeMaxxingHeader(
            onOpenReminders = onOpenReminders
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Greeting & Date Banner
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                                MaterialTheme.colorScheme.surface
                            )
                        )
                    )
                    .border(1.dp, extended.line, RoundedCornerShape(20.dp))
                    .padding(18.dp)
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = formattedDate,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = extended.muted,
                                    fontWeight = FontWeight.SemiBold
                                )
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Welcome to your Dashboard",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Execute today’s priorities with clarity and balance.",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = extended.muted,
                                    lineHeight = 18.sp
                                )
                            )
                        }

                        // Prominent Animated Radial Progress Ring
                        val completionRatio = if (todayTasks.isNotEmpty()) doneCount.toFloat() / todayTasks.size else 0.75f
                        AnimatedRadialProgressRing(
                            progress = completionRatio,
                            modifier = Modifier.size(56.dp),
                            strokeWidth = 6.dp,
                            primaryColor = MaterialTheme.colorScheme.primary,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.height(14.dp))

                    // Quick Action Grid (4 buttons)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        QuickButton(
                            label = "Add task",
                            icon = Icons.Default.CheckCircle,
                            modifier = Modifier.weight(1f)
                        ) { onNewTask() }

                        QuickButton(
                            label = "Reminder",
                            icon = Icons.Default.Notifications,
                            modifier = Modifier.weight(1f)
                        ) { onNewReminder() }

                        QuickButton(
                            label = "Plan day",
                            icon = Icons.Default.CalendarToday,
                            modifier = Modifier.weight(1f)
                        ) { onNavigate("schedule") }

                        QuickButton(
                            label = "Optimize",
                            icon = Icons.Default.AutoAwesome,
                            modifier = Modifier.weight(1f)
                        ) { onNavigate("coach") }
                    }
                }
            }

            // 2. TODAY OVERVIEW — FIRST PRIORITY
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = androidx.compose.foundation.BorderStroke(1.dp, extended.line),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Today Overview",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        )
                        OutlinedButton(
                            onClick = { onNavigate("schedule") },
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, extended.line),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.5f),
                                contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                            modifier = Modifier.height(30.dp)
                        ) {
                            Text("Plan", fontSize = 11.sp, fontWeight = FontWeight.Medium)
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // 4 Interactive Summary Cards Grid
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TodayMetricTile(
                            title = "Tasks",
                            value = "$doneCount/${todayTasks.size}",
                            sub = if (overdueCount > 0) "$overdueCount overdue" else "On track",
                            isAlert = overdueCount > 0,
                            modifier = Modifier.weight(1f)
                        ) { onOpenTodayTasks() }

                        TodayMetricTile(
                            title = "Habits",
                            value = "$habitDoneCount/${activeHabits.size}",
                            sub = "Consistency",
                            modifier = Modifier.weight(1f)
                        ) { onOpenTodayHabits() }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TodayMetricTile(
                            title = "Reminders",
                            value = if (remindersTotalCount > 0) "$remindersDoneCount/$remindersTotalCount" else "${reminders.count { it.enabled }}",
                            sub = if (remindersTotalCount > 0) "$remindersDoneCount completed" else "Active alerts",
                            modifier = Modifier.weight(1f)
                        ) { onOpenTodayReminders() }

                        TodayMetricTile(
                            title = "Activities",
                            value = "${todayEvents.size}",
                            sub = "Scheduled",
                            modifier = Modifier.weight(1f)
                        ) { onOpenTodayActivities() }
                    }
                }
            }

            // 3. NEXT UP (Next best action + upcoming queue)
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = androidx.compose.foundation.BorderStroke(1.dp, extended.line),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Next Up",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        )
                        OutlinedButton(
                            onClick = { onNavigate("tasks") },
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, extended.line),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.5f),
                                contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                            modifier = Modifier.height(30.dp)
                        ) {
                            Text("View all", fontSize = 11.sp, fontWeight = FontWeight.Medium)
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    // Persistent task list so completing a task NEVER causes the card to disappear
                    var displayedTaskIds by remember { mutableStateOf<List<String>>(emptyList()) }
                    val upcomingTasks = remember(tasks, today, displayedTaskIds) {
                        val todayTasksList = tasks.filter { it.date == today }
                        val baseCandidateIds = if (todayTasksList.isNotEmpty()) {
                            todayTasksList.sortedBy { it.time.ifBlank { "23:59" } }.map { it.id }
                        } else {
                            tasks.filter { it.date.isBlank() || !it.done }.take(6).map { it.id }
                        }
                        val persistentIds = (displayedTaskIds + baseCandidateIds).distinct()
                        val matchingTasks = tasks.filter { it.id in persistentIds }
                        val currentList = matchingTasks.sortedWith(
                            compareBy<Task> { t ->
                                val idx = displayedTaskIds.indexOf(t.id)
                                if (idx >= 0) idx else 1000
                            }.thenBy { it.time.ifBlank { "23:59" } }
                        ).take(8)
                        if (displayedTaskIds.isEmpty() || !displayedTaskIds.containsAll(currentList.map { it.id })) {
                            displayedTaskIds = currentList.map { it.id }
                        }
                        currentList
                    }

                    if (upcomingTasks.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "All caught up for now!",
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Add a task or plan your day to stay focused.",
                                    style = MaterialTheme.typography.bodySmall.copy(color = extended.muted)
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Button(
                                    onClick = onNewTask,
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text("Add Task")
                                }
                            }
                        }
                    } else {
                        upcomingTasks.forEach { t ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 3.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(
                                        if (t.done) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f)
                                        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                                    )
                                    .minimumInteractiveComponentSize()
                                    .clickable { onOpenTask(t) }
                                    .padding(horizontal = 8.dp, vertical = 4.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                androidx.compose.material3.Checkbox(
                                    checked = t.done,
                                    onCheckedChange = { onToggleTask(t.id) }
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = t.title,
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontWeight = FontWeight.SemiBold,
                                            color = if (t.done) extended.muted else MaterialTheme.colorScheme.onSurface,
                                            textDecoration = if (t.done) androidx.compose.ui.text.style.TextDecoration.LineThrough else null
                                        ),
                                        maxLines = 1
                                    )
                                    val areaName = areas.find { it.id == t.cat }?.name ?: t.cat
                                    val timeStr = if (t.time.isNotBlank()) " · ${com.example.ui.theme.formatTime(t.time)}" else ""
                                    Text(
                                        text = "$areaName$timeStr",
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            color = extended.muted,
                                            fontSize = 11.sp
                                        )
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 4. UPCOMING REMINDERS
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = androidx.compose.foundation.BorderStroke(1.dp, extended.line),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Upcoming Reminders",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        )
                        OutlinedButton(
                            onClick = { onNavigate("reminders") },
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, extended.line),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.5f),
                                contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                            modifier = Modifier.height(30.dp)
                        ) {
                            Text("View all", fontSize = 11.sp, fontWeight = FontWeight.Medium)
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    val importantOccurrences = remember(todayRemindersOccurrences, reminders, today) {
                        if (todayRemindersOccurrences.isNotEmpty()) {
                            todayRemindersOccurrences.take(4)
                        } else {
                            reminders.take(3).mapNotNull {
                                ReminderLifecycleManager.getOccurrenceForDate(it, today) ?: ReminderLifecycleManager.getNextOccurrence(it, today)
                            }
                        }
                    }

                    if (importantOccurrences.isEmpty()) {
                        Text(
                            text = "No pending reminders.",
                            style = MaterialTheme.typography.bodySmall.copy(color = extended.muted)
                        )
                    } else {
                        importantOccurrences.forEach { occ ->
                            val r = occ.reminder
                            val isCompleted = occ.status == "completed"
                            val occStatusColor = when (occ.status) {
                                "completed" -> extended.good
                                "due" -> extended.warn
                                "overdue" -> extended.bad
                                "snoozed" -> Color(0xFF9C27B0)
                                else -> MaterialTheme.colorScheme.primary
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        if (isCompleted) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f)
                                        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                                    )
                                    .minimumInteractiveComponentSize().clickable { onOpenReminder(r) }
                                    .padding(10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = r.title,
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontWeight = FontWeight.SemiBold,
                                            color = if (isCompleted) extended.muted else MaterialTheme.colorScheme.onSurface,
                                            textDecoration = if (isCompleted) androidx.compose.ui.text.style.TextDecoration.LineThrough else null
                                        ),
                                        maxLines = 1
                                    )
                                    val timeLabel = if (occ.time.isNotBlank()) "at ${com.example.ui.theme.formatTime(occ.time)}" else ""
                                    Text(
                                        text = "${DateUtils.formatDate(occ.date)} $timeLabel · ${occ.status.replaceFirstChar { it.uppercase() }}",
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            color = if (isCompleted) extended.muted else occStatusColor,
                                            fontSize = 11.sp
                                        )
                                    )
                                }

                                if (onToggleReminder != null) {
                                    if (isCompleted) {
                                        Button(
                                            onClick = { onToggleReminder(r.id) },
                                            shape = RoundedCornerShape(8.dp),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = extended.good.copy(alpha = 0.15f),
                                                contentColor = extended.good
                                            ),
                                            modifier = Modifier.height(32.dp)
                                        ) {
                                            Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(14.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Done", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        }
                                    } else {
                                        Button(
                                            onClick = { onToggleReminder(r.id) },
                                            shape = RoundedCornerShape(8.dp),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                                                contentColor = MaterialTheme.colorScheme.primary
                                            ),
                                            modifier = Modifier.height(32.dp)
                                        ) {
                                            Text("Done", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                } else {
                                    Icon(
                                        imageVector = if (isCompleted) Icons.Default.CheckCircle else Icons.Default.Notifications,
                                        contentDescription = null,
                                        tint = if (isCompleted) extended.good else MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 5. LIFE PROGRESS (Goals & Life Areas)
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = androidx.compose.foundation.BorderStroke(1.dp, extended.line),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Life Progress",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        )
                        OutlinedButton(
                            onClick = { onNavigate("goals") },
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, extended.line),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.5f),
                                contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                            modifier = Modifier.height(30.dp)
                        ) {
                            Text("View all", fontSize = 11.sp, fontWeight = FontWeight.Medium)
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    val topGoals = activeGoals.sortedByDescending { it.progress }.take(2)
                    if (topGoals.isEmpty()) {
                        Text(
                            text = "No active goals set yet. Tap 'View all' to add goals.",
                            style = MaterialTheme.typography.bodySmall.copy(color = extended.muted)
                        )
                    } else {
                        topGoals.forEach { g ->
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 6.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                                    .minimumInteractiveComponentSize().clickable { onOpenGoal(g) }
                                    .padding(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = g.title,
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        ),
                                        maxLines = 1,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        text = "${g.progress}%",
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                LinearProgressIndicator(
                                    progress = { (g.progress / 100f).coerceIn(0f, 1f) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(99.dp)),
                                    color = MaterialTheme.colorScheme.primary,
                                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Life areas summary
                    val activeAreas = areas.filter { it.active }.take(3)
                    activeAreas.forEach { a ->
                        val aScore = areaScoreCalculator(a.id)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = a.name,
                                style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurface)
                            )
                            Text(
                                text = "$aScore%",
                                style = MaterialTheme.typography.bodySmall.copy(color = extended.muted, fontWeight = FontWeight.SemiBold)
                            )
                        }
                    }
                }
            }

            // 6. LIFE INTELLIGENCE (Actionable Insights)
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = androidx.compose.foundation.BorderStroke(1.dp, extended.line),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .minimumInteractiveComponentSize().clickable { onNavigate("coach") }
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Life Intelligence",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        )
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    val displayInsights = insights.take(2)
                    if (displayInsights.isEmpty()) {
                        Text(
                            text = "System is running optimally. No critical flags.",
                            style = MaterialTheme.typography.bodySmall.copy(color = extended.muted)
                        )
                    } else {
                        displayInsights.forEach { ins ->
                            val borderColor = when (ins.type) {
                                "bad" -> extended.bad
                                "warn" -> extended.warn
                                else -> extended.good
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                                    .border(0.5.dp, extended.line, RoundedCornerShape(10.dp))
                            ) {
                                Box(
                                    modifier = Modifier
                                        .width(4.dp)
                                        .height(48.dp)
                                        .background(borderColor)
                                )
                                Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
                                    Text(
                                        text = ins.title,
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    )
                                    Text(
                                        text = ins.text,
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            color = extended.muted,
                                            fontSize = 11.sp
                                        ),
                                        maxLines = 2
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 7. WEEKLY PROGRESS
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = androidx.compose.foundation.BorderStroke(1.dp, extended.line),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Weekly Progress",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        )
                        OutlinedButton(
                            onClick = { onNavigate("analytics") },
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, extended.line),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.5f),
                                contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                            modifier = Modifier.height(30.dp)
                        ) {
                            Text("View Analytics", fontSize = 11.sp, fontWeight = FontWeight.Medium)
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        WeeklyMetricBox(
                            label = "Execution",
                            value = "$execPercent%",
                            modifier = Modifier.weight(1f)
                        )
                        WeeklyMetricBox(
                            label = "Habits",
                            value = "$habitScore%",
                            modifier = Modifier.weight(1f)
                        )
                        WeeklyMetricBox(
                            label = "Goals",
                            value = "$goalScore%",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(64.dp))
        }
    }
}

@Composable
private fun QuickButton(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val extended = LocalExtendedColors.current

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(0.5.dp, extended.line, RoundedCornerShape(12.dp))
            .tactileBounce(onClick = onClick)
            .padding(vertical = 10.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1
        )
    }
}

@Composable
private fun TodayMetricTile(
    title: String,
    value: String,
    sub: String,
    isAlert: Boolean = false,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val extended = LocalExtendedColors.current
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)),
        border = androidx.compose.foundation.BorderStroke(0.5.dp, extended.line),
        modifier = modifier.tactileBounce(onClick = onClick)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodySmall.copy(
                    color = extended.muted,
                    fontSize = 11.sp
                )
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = if (isAlert) extended.bad else MaterialTheme.colorScheme.onSurface
                )
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = sub,
                style = MaterialTheme.typography.bodySmall.copy(
                    color = if (isAlert) extended.bad else extended.muted,
                    fontSize = 10.sp
                ),
                maxLines = 1
            )
        }
    }
}

@Composable
private fun WeeklyMetricBox(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    val extended = LocalExtendedColors.current
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)),
        border = androidx.compose.foundation.BorderStroke(0.5.dp, extended.line),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall.copy(
                    color = extended.muted,
                    fontSize = 10.sp
                )
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            )
        }
    }
}

private fun rememberSafeDate(formatter: SimpleDateFormat, dateStr: String): String {
    return try {
        val parsed = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).parse(dateStr)
        if (parsed != null) formatter.format(parsed) else dateStr
    } catch (e: Exception) {
        dateStr
    }
}
