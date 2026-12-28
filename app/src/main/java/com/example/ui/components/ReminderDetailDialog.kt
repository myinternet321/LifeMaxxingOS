package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.toggleable
import androidx.compose.ui.semantics.Role
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.Audiotrack
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.EventRepeat
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Snooze
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.local.DateUtils
import com.example.data.model.Area
import com.example.data.model.Goal
import com.example.data.model.Reminder
import com.example.data.model.Task
import com.example.ui.theme.LocalExtendedColors
import com.example.util.ReminderLifecycleManager
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ReminderDetailDialog(
    reminder: Reminder,
    targetDate: String = DateUtils.today(),
    tasks: List<Task> = emptyList(),
    goals: List<Goal> = emptyList(),
    areas: List<Area> = emptyList(),
    onDismiss: () -> Unit,
    onComplete: (Boolean) -> Unit,
    onSnooze: (Int) -> Unit,
    onReschedule: (String, String) -> Unit,
    onSkipOccurrence: () -> Unit,
    onCancelReminder: () -> Unit,
    onToggle: () -> Unit = {},
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onAddComment: (String) -> Unit,
    onEditComment: (String, String) -> Unit = { _, _ -> },
    onDeleteComment: (String) -> Unit = {},
    onOpenLinkedTask: ((Task) -> Unit)? = null
) {
    val extended = LocalExtendedColors.current
    val now = remember { System.currentTimeMillis() }
    val effectiveStatus = remember(reminder, targetDate) {
        ReminderLifecycleManager.evaluateStatus(reminder, targetDate, now)
    }

    val linkedTask = remember(reminder.taskId, tasks) {
        tasks.find { it.id == reminder.taskId }
    }
    val linkedGoal = remember(reminder.goalId, goals) {
        goals.find { it.id == reminder.goalId }
    }
    val area = remember(reminder.cat, areas) {
        areas.find { it.id == reminder.cat }
    }

    val historyEntries = remember(reminder.historyJson) {
        ReminderLifecycleManager.parseHistory(reminder.historyJson)
    }
    val comments = remember(reminder.commentsJson) {
        ReminderLifecycleManager.parseComments(reminder.commentsJson)
    }

    var commentText by remember { mutableStateOf("") }
    var completeTaskAlso by remember { mutableStateOf(linkedTask != null && !linkedTask.done) }
    var isSnoozePickerOpen by remember { mutableStateOf(false) }
    var isReschedulePickerOpen by remember { mutableStateOf(false) }
    var newDate by remember { mutableStateOf(if (reminder.date.isNotBlank()) reminder.date else DateUtils.today()) }
    var newTime by remember { mutableStateOf(if (reminder.time.isNotBlank()) reminder.time else "09:00") }

    val statusColor = when (effectiveStatus.lowercase()) {
        "completed" -> extended.good
        "due" -> extended.warn
        "overdue" -> extended.bad
        "snoozed" -> MaterialTheme.colorScheme.tertiary
        "missed" -> MaterialTheme.colorScheme.error
        "dismissed" -> extended.muted
        "cancelled" -> extended.muted
        "paused" -> extended.warn
        "upcoming" -> MaterialTheme.colorScheme.primary
        else -> if (!reminder.enabled) extended.warn else MaterialTheme.colorScheme.primary
    }

    val priorityColor = when (reminder.priority.lowercase()) {
        "urgent", "critical" -> extended.bad
        "high" -> MaterialTheme.colorScheme.tertiary
        "medium" -> MaterialTheme.colorScheme.secondary
        "low" -> extended.muted
        else -> MaterialTheme.colorScheme.primary
    }

    val timeFormatter = remember { SimpleDateFormat("MMM d, yyyy · HH:mm", Locale.US) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = MaterialTheme.shapes.extraLarge,
            color = MaterialTheme.colorScheme.surface,
            border = androidx.compose.foundation.BorderStroke(1.dp, extended.line),
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxWidth(0.94f)
                .padding(vertical = 16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp)
            ) {
                // Header: Title & Close Button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        FlowRow(
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            val (statusLabel, statusIcon) = when {
                                effectiveStatus.equals("completed", ignoreCase = true) -> "Completed" to Icons.Default.CheckCircle
                                effectiveStatus.equals("snoozed", ignoreCase = true) -> "Snoozed" to Icons.Default.Snooze
                                effectiveStatus.equals("dismissed", ignoreCase = true) -> "Dismissed" to Icons.Default.Close
                                effectiveStatus.equals("cancelled", ignoreCase = true) -> "Cancelled" to Icons.Default.Close
                                effectiveStatus.equals("paused", ignoreCase = true) || !reminder.enabled -> "Paused" to Icons.Default.Pause
                                effectiveStatus.equals("missed", ignoreCase = true) -> "Missed" to Icons.Default.NotificationsOff
                                effectiveStatus.equals("due", ignoreCase = true) -> "Due Now" to Icons.Default.Alarm
                                effectiveStatus.equals("overdue", ignoreCase = true) -> "Overdue" to Icons.Default.Error
                                effectiveStatus.equals("pending", ignoreCase = true) -> "Pending" to Icons.Default.Schedule
                                effectiveStatus.equals("upcoming", ignoreCase = true) -> "Upcoming" to Icons.Default.Schedule
                                effectiveStatus.equals("rescheduled", ignoreCase = true) -> "Rescheduled" to Icons.Default.Schedule
                                effectiveStatus.equals("scheduled", ignoreCase = true) -> "Scheduled" to Icons.Default.Schedule
                                else -> "Scheduled" to Icons.Default.Schedule
                            }
                            Surface(
                                shape = RoundedCornerShape(99.dp),
                                color = statusColor.copy(alpha = 0.15f),
                                border = androidx.compose.foundation.BorderStroke(1.dp, statusColor.copy(alpha = 0.35f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(statusIcon, contentDescription = null, tint = statusColor, modifier = Modifier.size(12.dp))
                                    Text(
                                        text = statusLabel,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = statusColor
                                    )
                                }
                            }

                            if (reminder.priority.isNotBlank()) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(99.dp))
                                        .background(priorityColor.copy(alpha = 0.12f))
                                        .padding(horizontal = 8.dp, vertical = 3.dp)
                                ) {
                                    Text(
                                        text = reminder.priority,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = priorityColor
                                    )
                                }
                            }

                            if (area != null) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(99.dp))
                                        .background(MaterialTheme.colorScheme.surfaceVariant)
                                        .padding(horizontal = 8.dp, vertical = 3.dp)
                                ) {
                                    Text(
                                        text = area.name,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = reminder.title,
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        )
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Schedule Timing Card
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.background),
                    border = androidx.compose.foundation.BorderStroke(1.dp, extended.line),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Schedule,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Time: ${com.example.ui.theme.formatTime(reminder.time)}",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                            )
                            val displayDate = if (targetDate.isNotBlank()) targetDate else if (reminder.date.isNotBlank()) reminder.date else DateUtils.today()
                            Text(
                                text = "· ${DateUtils.formatDate(displayDate)}",
                                style = MaterialTheme.typography.bodyMedium.copy(color = extended.muted)
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.EventRepeat,
                                contentDescription = null,
                                tint = extended.muted,
                                modifier = Modifier.size(18.dp)
                            )
                            val repeatText = when (reminder.repeat.lowercase()) {
                                "daily" -> "Repeats Daily"
                                "weekdays" -> "Repeats Mon–Fri (Weekdays)"
                                "weekends" -> "Repeats Weekends"
                                "weekly" -> "Repeats Weekly"
                                "monthly" -> "Repeats Monthly"
                                "yearly" -> "Repeats Yearly"
                                "custom" -> "Custom Days (${reminder.customDaysOfWeek})"
                                else -> "One-time Alert"
                            }
                            Text(
                                text = repeatText,
                                style = MaterialTheme.typography.bodySmall.copy(color = extended.muted)
                            )
                        }

                        if (reminder.soundName.isNotBlank() && reminder.soundName != "Default Sound") {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Audiotrack,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "Sound: ${reminder.soundName}",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                )
                            }
                        }
                    }
                }

                // Linked Entities Section (Task / Goal)
                if (linkedTask != null || linkedGoal != null) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Linked Connections",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = extended.muted
                        )
                    )
                    Spacer(modifier = Modifier.height(6.dp))

                    if (linkedTask != null) {
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                            border = androidx.compose.foundation.BorderStroke(1.dp, extended.line),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.TaskAlt,
                                        contentDescription = null,
                                        tint = if (linkedTask.done) extended.good else MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Column {
                                        Text(
                                            text = linkedTask.title,
                                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                            maxLines = 1
                                        )
                                        Text(
                                            text = if (linkedTask.done) "Task Completed" else "Task Pending",
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                color = if (linkedTask.done) extended.good else extended.muted
                                            )
                                        )
                                    }
                                }

                                if (onOpenLinkedTask != null) {
                                    IconButton(
                                        onClick = { onOpenLinkedTask(linkedTask) },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                            contentDescription = "Open Task",
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Notes / Description
                if (reminder.notes.isNotBlank()) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Notes & Context",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = extended.muted
                        )
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = reminder.notes,
                            style = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurface),
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                HorizontalDivider(color = extended.line)
                Spacer(modifier = Modifier.height(16.dp))

                // Action Controls Section
                Text(
                    text = "Actions",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = extended.muted
                    )
                )
                Spacer(modifier = Modifier.height(8.dp))

                // Complete Option with linked task completion checkbox
                if (linkedTask != null && !linkedTask.done && effectiveStatus != "completed") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .toggleable(value = completeTaskAlso, role = Role.Checkbox, onValueChange = { completeTaskAlso = it })
                            .heightIn(min = 48.dp)
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = completeTaskAlso,
                            onCheckedChange = null,
                            colors = CheckboxDefaults.colors(checkedColor = MaterialTheme.colorScheme.primary)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Complete linked task",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium)
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                }

                // Action Buttons Row (Resume / Done, Snooze, Postpone / Undo)
                val isPaused = !reminder.enabled || effectiveStatus.equals("paused", ignoreCase = true)
                if (isPaused) {
                    Button(
                        onClick = onToggle,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("reminder_detail_resume_button")
                    ) {
                        Text("Resume", style = MaterialTheme.typography.labelLarge)
                    }
                } else {
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (effectiveStatus == "completed") {
                            OutlinedButton(
                                onClick = { onComplete(false) },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = MaterialTheme.colorScheme.onSurface
                                ),
                                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp),
                                border = androidx.compose.foundation.BorderStroke(1.dp, extended.line),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("reminder_undo_button")
                            ) {
                                Icon(Icons.AutoMirrored.Filled.Undo, contentDescription = null, modifier = Modifier.size(15.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Undo", fontWeight = FontWeight.Bold, fontSize = 12.sp, maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
                            }
                        } else {
                            Button(
                                onClick = { onComplete(completeTaskAlso) },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = MaterialTheme.colorScheme.onPrimary
                                ),
                                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("reminder_complete_button")
                            ) {
                                Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(15.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Done", fontWeight = FontWeight.Bold, fontSize = 12.sp, maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
                            }

                            OutlinedButton(
                                onClick = { isSnoozePickerOpen = !isSnoozePickerOpen },
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("reminder_snooze_button")
                            ) {
                                Icon(Icons.Default.Snooze, contentDescription = null, modifier = Modifier.size(15.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Snooze", fontWeight = FontWeight.SemiBold, fontSize = 12.sp, maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
                            }
                        }

                        OutlinedButton(
                            onClick = { isReschedulePickerOpen = !isReschedulePickerOpen },
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("reminder_reschedule_button")
                        ) {
                            Icon(Icons.Default.Alarm, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Postpone", fontWeight = FontWeight.SemiBold, fontSize = 12.sp, maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
                        }
                    }
                }

                // Snooze options panel
                if (isSnoozePickerOpen) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = "Snooze for",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                listOf(5, 10, 15, 30, 60, 1440).forEach { mins ->
                                    val label = when (mins) {
                                        60 -> "1 hour"
                                        1440 -> "Tomorrow"
                                        else -> "$mins min"
                                    }
                                    Button(
                                        onClick = {
                                            isSnoozePickerOpen = false
                                            onSnooze(mins)
                                        },
                                        shape = RoundedCornerShape(10.dp),
                                        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                            contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                                        ),
                                        modifier = Modifier.heightIn(min = 48.dp)
                                    ) {
                                        Text(label, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                                    }
                                }
                            }
                        }
                    }
                }

                // Reschedule options panel
                if (isReschedulePickerOpen) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = "New schedule",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            DatePickerField(
                                value = newDate,
                                onValueChange = { newDate = it },
                                label = "Date",
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            TimePickerField(
                                value = newTime,
                                onValueChange = { newTime = it },
                                label = "Time",
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                                Button(
                                    onClick = {
                                        isReschedulePickerOpen = false
                                        onReschedule(newDate, newTime)
                                    },
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text("Reschedule", style = MaterialTheme.typography.labelLarge)
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Secondary Actions (Edit, Skip, Cancel, Delete)
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    OutlinedButton(
                        onClick = onEdit,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Edit", fontSize = 12.sp)
                    }

                    if (reminder.repeat.lowercase() !in listOf("once", "")) {
                        OutlinedButton(
                            onClick = onSkipOccurrence,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Text("Skip", fontSize = 12.sp)
                        }
                    }

                    if (effectiveStatus != "cancelled" && effectiveStatus != "completed") {
                        OutlinedButton(
                            onClick = onCancelReminder,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Text("Cancel", fontSize = 12.sp, color = extended.bad)
                        }
                    }

                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Delete",
                            tint = extended.bad,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                HorizontalDivider(color = extended.line)
                Spacer(modifier = Modifier.height(14.dp))

                // Add Comment / Note
                Text(
                    text = "Add note",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = extended.muted
                    )
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    OutlinedTextField(
                        value = commentText,
                        onValueChange = { commentText = it },
                        placeholder = { Text("Log observation", fontSize = 12.sp) },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp)
                    )
                    Button(
                        onClick = {
                            if (commentText.isNotBlank()) {
                                onAddComment(commentText.trim())
                                commentText = ""
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Icon(Icons.Default.Send, contentDescription = "Add", modifier = Modifier.size(16.dp))
                    }
                }

                // Comments List
                if (comments.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        comments.forEach { c ->
                            var isEditing by remember(c.id) { mutableStateOf(false) }
                            var editText by remember(c.id, c.text) { mutableStateOf(c.text) }

                            Card(
                                shape = RoundedCornerShape(10.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    if (isEditing) {
                                        OutlinedTextField(
                                            value = editText,
                                            onValueChange = { editText = it },
                                            modifier = Modifier.fillMaxWidth(),
                                            singleLine = true,
                                            shape = RoundedCornerShape(8.dp)
                                        )
                                        Row(
                                            modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                                            horizontalArrangement = Arrangement.End,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            OutlinedButton(onClick = { isEditing = false }, shape = RoundedCornerShape(8.dp)) {
                                                Text("Cancel", fontSize = 12.sp)
                                            }
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Button(
                                                onClick = {
                                                    if (editText.isNotBlank()) {
                                                        onEditComment(c.id, editText.trim())
                                                        isEditing = false
                                                    }
                                                },
                                                shape = RoundedCornerShape(8.dp)
                                            ) {
                                                Text("Save", fontSize = 12.sp)
                                            }
                                        }
                                    } else {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = c.text,
                                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                                modifier = Modifier.weight(1f)
                                            )
                                            Row {
                                                IconButton(
                                                    onClick = { isEditing = true },
                                                    modifier = Modifier.size(28.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.Edit,
                                                        contentDescription = "Edit comment",
                                                        tint = extended.muted,
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                }
                                                IconButton(
                                                    onClick = { onDeleteComment(c.id) },
                                                    modifier = Modifier.size(28.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.Delete,
                                                        contentDescription = "Delete comment",
                                                        tint = extended.bad,
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                }
                                            }
                                        }
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = timeFormatter.format(Date(c.timestamp)),
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                color = extended.muted,
                                                fontSize = 10.sp
                                            )
                                        )
                                    }
                                }
                            }
                        }
                    }
                }


            }
        }
    }
}
