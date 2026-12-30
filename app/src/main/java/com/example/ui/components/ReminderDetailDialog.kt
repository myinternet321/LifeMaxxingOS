package com.example.ui.components

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.Audiotrack
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Snooze
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.local.DateUtils
import com.example.data.model.Area
import com.example.data.model.Goal
import com.example.data.model.Reminder
import com.example.data.model.Task
import com.example.ui.theme.AppThemeTokens
import com.example.ui.theme.AppThemeTypography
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
    val s = AppThemeTokens.semantic
    val typo = AppThemeTypography.typography
    val now = remember { System.currentTimeMillis() }
    val effectiveStatus = remember(reminder, targetDate) {
        ReminderLifecycleManager.evaluateStatus(reminder, targetDate, now)
    }

    val linkedTask = remember(reminder.taskId, tasks) {
        tasks.find { it.id == reminder.taskId }
    }
    val area = remember(reminder.cat, areas) {
        areas.find { it.id == reminder.cat }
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

    val isPaused = !reminder.enabled || effectiveStatus.equals("paused", ignoreCase = true)
    val isCompleted = effectiveStatus.equals("completed", ignoreCase = true)
    val isRecurring = reminder.repeat.lowercase() !in listOf("once", "")

    val (statusLabel, statusIcon, statusBg, statusInk) = when {
        isCompleted -> Quadruple("Completed", Icons.Default.CheckCircle, s.goodBg, s.goodInk)
        effectiveStatus.equals("snoozed", ignoreCase = true) -> Quadruple("Snoozed", Icons.Default.Snooze, s.primarySoft, s.primaryInk)
        effectiveStatus.equals("dismissed", ignoreCase = true) -> Quadruple("Dismissed", Icons.Default.Close, s.surface2, s.muted)
        effectiveStatus.equals("cancelled", ignoreCase = true) -> Quadruple("Cancelled", Icons.Default.Close, s.surface2, s.muted)
        isPaused -> Quadruple("Paused", Icons.Default.Pause, s.highBg, s.highInk)
        effectiveStatus.equals("missed", ignoreCase = true) -> Quadruple("Missed", Icons.Default.NotificationsOff, s.lateBg, s.lateInk)
        effectiveStatus.equals("overdue", ignoreCase = true) -> Quadruple("Overdue", Icons.Default.Error, s.lateBg, s.lateInk)
        effectiveStatus.equals("due", ignoreCase = true) -> Quadruple("Due now", Icons.Default.Alarm, s.highBg, s.highInk)
        effectiveStatus.equals("rescheduled", ignoreCase = true) -> Quadruple("Rescheduled", Icons.Default.Schedule, s.primarySoft, s.primaryInk)
        effectiveStatus.equals("upcoming", ignoreCase = true) -> Quadruple("Upcoming", Icons.Default.Schedule, s.primarySoft, s.primaryInk)
        else -> Quadruple("Scheduled", Icons.Default.Schedule, s.primarySoft, s.primaryInk)
    }

    val metadataLine = remember(reminder.priority, area) {
        listOfNotNull(
            reminder.priority.takeIf { it.isNotBlank() },
            area?.name?.takeIf { it.isNotBlank() }
        ).joinToString(" · ")
    }

    val displayDate = if (targetDate.isNotBlank()) targetDate else if (reminder.date.isNotBlank()) reminder.date else DateUtils.today()
    val timeAndDateText = "${com.example.ui.theme.formatTime(reminder.time)} · ${DateUtils.formatDate(displayDate)}"
    val repeatText = when (reminder.repeat.lowercase()) {
        "daily" -> "Repeats daily"
        "weekdays" -> "Repeats Mon–Fri"
        "weekends" -> "Repeats weekends"
        "weekly" -> "Repeats weekly"
        "monthly" -> "Repeats monthly"
        "yearly" -> "Repeats yearly"
        "custom" -> "Repeats custom (${reminder.customDaysOfWeek})"
        else -> "One-time reminder"
    }

    val timeFormatter = remember { SimpleDateFormat("MMM d, yyyy · HH:mm", Locale.US) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = s.surface,
            border = BorderStroke(1.dp, s.borderStrong),
            shadowElevation = 0.dp,
            modifier = Modifier
                .widthIn(max = 560.dp)
                .fillMaxWidth(0.92f)
                .imePadding()
                .padding(vertical = 16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // 1. Status indicator + Close button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(99.dp))
                            .background(statusBg)
                            .padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = statusIcon,
                            contentDescription = null,
                            tint = statusInk,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = statusLabel,
                            style = typo.chip.copy(fontSize = 12.sp, fontWeight = FontWeight.SemiBold),
                            color = statusInk,
                            maxLines = 1
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clickable(role = Role.Button, onClick = onDismiss),
                        contentAlignment = Alignment.CenterEnd
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(s.surface2),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = LucideIcons.X,
                                contentDescription = "Close",
                                tint = s.ink2,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                // 2. Title & 3. Priority / Area metadata
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = reminder.title,
                        style = typo.sectionTitle.copy(
                            fontSize = 18.sp,
                            lineHeight = 24.sp,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = s.ink
                    )
                    if (metadataLine.isNotBlank()) {
                        Text(
                            text = metadataLine,
                            style = typo.description.copy(
                                fontSize = 14.sp,
                                lineHeight = 20.sp,
                                fontWeight = FontWeight.Normal
                            ),
                            color = s.muted
                        )
                    }
                }

                // 4. Date, time, and recurrence
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = LucideIcons.Clock,
                            contentDescription = null,
                            tint = s.muted,
                            modifier = Modifier.size(AppThemeTokens.IconSize.InlineMeta)
                        )
                        Text(
                            text = timeAndDateText,
                            style = typo.body.copy(fontSize = 14.sp, fontWeight = FontWeight.Normal),
                            color = s.ink
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = LucideIcons.Calendar,
                            contentDescription = null,
                            tint = s.muted,
                            modifier = Modifier.size(AppThemeTokens.IconSize.InlineMeta)
                        )
                        Text(
                            text = repeatText,
                            style = typo.body.copy(fontSize = 14.sp, fontWeight = FontWeight.Normal),
                            color = s.ink
                        )
                    }

                    if (reminder.soundName.isNotBlank() && reminder.soundName != "Default Sound") {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Audiotrack,
                                contentDescription = null,
                                tint = s.primaryInk,
                                modifier = Modifier.size(AppThemeTokens.IconSize.InlineMeta)
                            )
                            Text(
                                text = reminder.soundName,
                                style = typo.body.copy(fontSize = 14.sp, fontWeight = FontWeight.Medium),
                                color = s.primaryInk
                            )
                        }
                    }
                }

                // Linked Task (flat compact row if present)
                if (linkedTask != null) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(s.surface2)
                            .then(
                                if (onOpenLinkedTask != null) {
                                    Modifier.clickable(role = Role.Button) { onOpenLinkedTask(linkedTask) }
                                } else Modifier
                            )
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.TaskAlt,
                            contentDescription = null,
                            tint = if (linkedTask.done) s.goodInk else s.primaryInk,
                            modifier = Modifier.size(20.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = linkedTask.title,
                                style = typo.body.copy(fontSize = 14.sp, fontWeight = FontWeight.Medium),
                                color = s.ink,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (linkedTask.done) "Task completed" else "Linked task",
                                style = typo.chip.copy(fontSize = 12.sp, fontWeight = FontWeight.Normal),
                                color = if (linkedTask.done) s.goodInk else s.muted
                            )
                        }
                        if (onOpenLinkedTask != null) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = "Open linked task",
                                tint = s.muted,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                // 5. Notes / context
                if (reminder.notes.isNotBlank()) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Notes",
                            style = typo.description.copy(fontSize = 13.sp, fontWeight = FontWeight.Medium),
                            color = s.ink2
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(s.surface2)
                                .padding(12.dp)
                        ) {
                            Text(
                                text = reminder.notes,
                                style = typo.body.copy(
                                    fontSize = 14.sp,
                                    lineHeight = 20.sp,
                                    fontWeight = FontWeight.Normal
                                ),
                                color = s.ink
                            )
                        }
                    }
                }

                // Optional linked task completion toggle
                if (linkedTask != null && !linkedTask.done && !isCompleted && !isPaused) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .toggleable(
                                value = completeTaskAlso,
                                role = Role.Checkbox,
                                onValueChange = { completeTaskAlso = it }
                            ),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Checkbox(
                            checked = completeTaskAlso,
                            onCheckedChange = null,
                            colors = CheckboxDefaults.colors(checkedColor = s.primary)
                        )
                        Text(
                            text = "Complete linked task",
                            style = typo.body.copy(fontSize = 14.sp, fontWeight = FontWeight.Normal),
                            color = s.ink
                        )
                    }
                }

                // 6. Primary + Secondary Actions
                if (isPaused) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = onToggle,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = s.primary,
                                contentColor = s.onPrimary
                            ),
                            elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp),
                            modifier = Modifier
                                .weight(1.3f)
                                .heightIn(min = 48.dp)
                                .testTag("reminder_detail_resume_button")
                        ) {
                            Text(
                                text = "Resume",
                                style = typo.body.copy(fontSize = 15.sp, fontWeight = FontWeight.Medium),
                                maxLines = 1
                            )
                        }

                        TextButton(
                            onClick = onEdit,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .minimumInteractiveComponentSize()
                        ) {
                            Text(
                                text = "Edit",
                                style = typo.body.copy(fontSize = 14.sp, fontWeight = FontWeight.Medium),
                                color = s.primaryInk,
                                maxLines = 1
                            )
                        }

                        if (isRecurring) {
                            TextButton(
                                onClick = onSkipOccurrence,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .minimumInteractiveComponentSize()
                            ) {
                                Text(
                                    text = "Skip",
                                    style = typo.body.copy(fontSize = 14.sp, fontWeight = FontWeight.Medium),
                                    color = s.primaryInk,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (isCompleted) {
                                OutlinedButton(
                                    onClick = { onComplete(false) },
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, s.borderStrong),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = s.ink),
                                    modifier = Modifier
                                        .weight(1.2f)
                                        .heightIn(min = 48.dp)
                                        .testTag("reminder_undo_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.Undo,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Undo",
                                        style = typo.body.copy(fontSize = 14.sp, fontWeight = FontWeight.Medium),
                                        maxLines = 1
                                    )
                                }
                            } else {
                                Button(
                                    onClick = { onComplete(completeTaskAlso) },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = s.primary,
                                        contentColor = s.onPrimary
                                    ),
                                    elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp),
                                    modifier = Modifier
                                        .weight(1.3f)
                                        .heightIn(min = 48.dp)
                                        .testTag("reminder_complete_button")
                                ) {
                                    Text(
                                        text = "Done",
                                        style = typo.body.copy(fontSize = 15.sp, fontWeight = FontWeight.Medium),
                                        maxLines = 1
                                    )
                                }
                            }

                            TextButton(
                                onClick = onEdit,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .minimumInteractiveComponentSize()
                            ) {
                                Text(
                                    text = "Edit",
                                    style = typo.body.copy(fontSize = 14.sp, fontWeight = FontWeight.Medium),
                                    color = s.primaryInk,
                                    maxLines = 1
                                )
                            }

                            if (isRecurring) {
                                TextButton(
                                    onClick = onSkipOccurrence,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .minimumInteractiveComponentSize()
                                ) {
                                    Text(
                                        text = "Skip",
                                        style = typo.body.copy(fontSize = 14.sp, fontWeight = FontWeight.Medium),
                                        color = s.primaryInk,
                                        maxLines = 1
                                    )
                                }
                            }
                        }

                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            if (!isCompleted) {
                                TextButton(
                                    onClick = {
                                        isReschedulePickerOpen = false
                                        isSnoozePickerOpen = !isSnoozePickerOpen
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("reminder_snooze_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Snooze,
                                        contentDescription = null,
                                        tint = s.primaryInk,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Snooze",
                                        style = typo.body.copy(fontSize = 14.sp, fontWeight = FontWeight.Medium),
                                        color = s.primaryInk
                                    )
                                }
                            }

                            TextButton(
                                onClick = {
                                    isSnoozePickerOpen = false
                                    isReschedulePickerOpen = !isReschedulePickerOpen
                                },
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("reminder_reschedule_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Alarm,
                                    contentDescription = null,
                                    tint = s.primaryInk,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Postpone",
                                    style = typo.body.copy(fontSize = 14.sp, fontWeight = FontWeight.Medium),
                                    color = s.primaryInk
                                )
                            }

                            if (!effectiveStatus.equals("cancelled", ignoreCase = true) && !isCompleted) {
                                TextButton(
                                    onClick = onCancelReminder,
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                    modifier = Modifier.heightIn(min = 48.dp)
                                ) {
                                    Text(
                                        text = "Cancel",
                                        style = typo.body.copy(fontSize = 14.sp, fontWeight = FontWeight.Medium),
                                        color = s.muted
                                    )
                                }
                            }
                        }
                    }
                }

                // Expandable Snooze picker
                if (isSnoozePickerOpen) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(s.surface2)
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Snooze for",
                            style = typo.description.copy(fontSize = 13.sp, fontWeight = FontWeight.SemiBold),
                            color = s.ink2
                        )
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(5, 10, 15, 30, 60, 1440).forEach { mins ->
                                val label = when (mins) {
                                    60 -> "1 hour"
                                    1440 -> "Tomorrow"
                                    else -> "$mins min"
                                }
                                OutlinedButton(
                                    onClick = {
                                        isSnoozePickerOpen = false
                                        onSnooze(mins)
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, s.borderStrong),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        containerColor = s.surface,
                                        contentColor = s.ink
                                    ),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                    modifier = Modifier.heightIn(min = 48.dp)
                                ) {
                                    Text(
                                        text = label,
                                        style = typo.body.copy(fontSize = 13.sp, fontWeight = FontWeight.Medium)
                                    )
                                }
                            }
                        }
                    }
                }

                // Expandable Reschedule picker
                if (isReschedulePickerOpen) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(s.surface2)
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "New schedule",
                            style = typo.description.copy(fontSize = 13.sp, fontWeight = FontWeight.SemiBold),
                            color = s.ink2
                        )
                        DatePickerField(
                            value = newDate,
                            onValueChange = { newDate = it },
                            label = "Date",
                            modifier = Modifier.fillMaxWidth()
                        )
                        TimePickerField(
                            value = newTime,
                            onValueChange = { newTime = it },
                            label = "Time",
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            Button(
                                onClick = {
                                    isReschedulePickerOpen = false
                                    onReschedule(newDate, newTime)
                                },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = s.primary,
                                    contentColor = s.onPrimary
                                ),
                                elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp),
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Text(
                                    text = "Reschedule",
                                    style = typo.body.copy(fontSize = 14.sp, fontWeight = FontWeight.Medium)
                                )
                            }
                        }
                    }
                }

                // 7. Add a note
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Add a note",
                        style = typo.description.copy(fontSize = 13.sp, fontWeight = FontWeight.Medium),
                        color = s.ink2
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = commentText,
                            onValueChange = { commentText = it },
                            placeholder = {
                                Text(
                                    text = "Add a note",
                                    style = typo.body.copy(fontSize = 14.sp, fontWeight = FontWeight.Normal),
                                    color = s.muted
                                )
                            },
                            textStyle = typo.body.copy(fontSize = 14.sp, color = s.ink),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = s.primary,
                                unfocusedBorderColor = s.borderStrong,
                                focusedContainerColor = s.surface,
                                unfocusedContainerColor = s.surface,
                                cursorColor = s.primary
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                        )
                        Button(
                            onClick = {
                                if (commentText.isNotBlank()) {
                                    onAddComment(commentText.trim())
                                    commentText = ""
                                }
                            },
                            enabled = commentText.isNotBlank(),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = s.primary,
                                contentColor = s.onPrimary,
                                disabledContainerColor = s.primary.copy(alpha = 0.45f),
                                disabledContentColor = s.onPrimary
                            ),
                            elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp),
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            modifier = Modifier.height(48.dp)
                        ) {
                            Text(
                                text = "Add",
                                style = typo.body.copy(fontSize = 14.sp, fontWeight = FontWeight.Medium)
                            )
                        }
                    }
                }

                // Existing notes / comments
                if (comments.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        comments.forEach { c ->
                            var isEditing by remember(c.id) { mutableStateOf(false) }
                            var editText by remember(c.id, c.text) { mutableStateOf(c.text) }

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(s.surface2)
                                    .padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                if (isEditing) {
                                    OutlinedTextField(
                                        value = editText,
                                        onValueChange = { editText = it },
                                        modifier = Modifier.fillMaxWidth(),
                                        singleLine = true,
                                        shape = RoundedCornerShape(10.dp)
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.End,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        TextButton(
                                            onClick = { isEditing = false },
                                            modifier = Modifier.heightIn(min = 48.dp)
                                        ) {
                                            Text("Cancel", color = s.muted)
                                        }
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Button(
                                            onClick = {
                                                if (editText.isNotBlank()) {
                                                    onEditComment(c.id, editText.trim())
                                                    isEditing = false
                                                }
                                            },
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier.heightIn(min = 48.dp)
                                        ) {
                                            Text("Save")
                                        }
                                    }
                                } else {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = c.text,
                                                style = typo.body.copy(fontSize = 14.sp, fontWeight = FontWeight.Normal),
                                                color = s.ink
                                            )
                                            Text(
                                                text = timeFormatter.format(Date(c.timestamp)),
                                                style = typo.chip.copy(fontSize = 11.sp, fontWeight = FontWeight.Normal),
                                                color = s.muted
                                            )
                                        }
                                        Row {
                                            IconButton(
                                                onClick = { isEditing = true },
                                                modifier = Modifier.size(48.dp)
                                            ) {
                                                Icon(
                                                    imageVector = LucideIcons.Pencil,
                                                    contentDescription = "Edit note",
                                                    tint = s.muted,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                            IconButton(
                                                onClick = { onDeleteComment(c.id) },
                                                modifier = Modifier.size(48.dp)
                                            ) {
                                                Icon(
                                                    imageVector = LucideIcons.Trash2,
                                                    contentDescription = "Delete note",
                                                    tint = s.danger,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // 8. Destructive action: clearly labeled "Delete reminder"
                TextButton(
                    onClick = onDelete,
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Icon(
                        imageVector = LucideIcons.Trash2,
                        contentDescription = null,
                        tint = s.danger,
                        modifier = Modifier.size(AppThemeTokens.IconSize.Toolbar)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Delete reminder",
                        style = typo.body.copy(fontSize = 14.sp, fontWeight = FontWeight.Medium),
                        color = s.danger
                    )
                }
            }
        }
    }
}

private data class Quadruple<A, B, C, D>(
    val first: A,
    val second: B,
    val third: C,
    val fourth: D
)
