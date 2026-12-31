package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.Audiotrack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Snooze
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.DateUtils
import com.example.data.model.Area
import com.example.data.model.Goal
import com.example.data.model.Reminder
import com.example.data.model.Task
import com.example.ui.components.library.composite.AppAlertDialog
import com.example.ui.theme.AppThemeTokens
import com.example.ui.theme.AppThemeTypography
import com.example.util.ReminderLifecycleManager
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Compact native Android Modal Bottom Sheet for Reminder Quick Actions.
 * Preserves the [ReminderDetailDialog] entry point for seamless caller compatibility.
 */
@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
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
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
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
    var isAddNoteExpanded by remember { mutableStateOf(false) }
    var completeTaskAlso by remember { mutableStateOf(linkedTask != null && !linkedTask.done) }
    var isSnoozePickerOpen by remember { mutableStateOf(false) }
    var isReschedulePickerOpen by remember { mutableStateOf(false) }
    var isMoreMenuExpanded by remember { mutableStateOf(false) }
    var showDeleteConfirmDialog by remember { mutableStateOf(false) }
    var newDate by remember { mutableStateOf(if (reminder.date.isNotBlank()) reminder.date else DateUtils.today()) }
    var newTime by remember { mutableStateOf(if (reminder.time.isNotBlank()) reminder.time else "09:00") }
    val noteFocusRequester = remember { FocusRequester() }

    LaunchedEffect(isAddNoteExpanded) {
        if (isAddNoteExpanded) {
            noteFocusRequester.requestFocus()
        }
    }

    val isPaused = !reminder.enabled || effectiveStatus.equals("paused", ignoreCase = true)
    val isCompleted = effectiveStatus.equals("completed", ignoreCase = true)
    val isCancelled = effectiveStatus.equals("cancelled", ignoreCase = true)
    val isRecurring = reminder.repeat.lowercase() !in listOf("once", "")
    val canSnooze = !isPaused && !isCompleted && !isCancelled

    val (statusLabel, statusIcon, statusBg, statusInk) = when {
        isCompleted -> Quadruple("Completed", Icons.Default.CheckCircle, s.goodBg, s.goodInk)
        effectiveStatus.equals("snoozed", ignoreCase = true) -> Quadruple("Snoozed", Icons.Default.Snooze, s.primarySoft, s.primaryInk)
        effectiveStatus.equals("dismissed", ignoreCase = true) -> Quadruple("Dismissed", Icons.Default.Close, s.surface2, s.muted)
        isCancelled -> Quadruple("Cancelled", Icons.Default.Close, s.surface2, s.muted)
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

    val is24Hour = com.example.ui.theme.LocalIs24HourFormat.current
    val timeFormatter = remember(is24Hour) {
        SimpleDateFormat(if (is24Hour) "MMM d, yyyy · HH:mm" else "MMM d, yyyy · h:mm a", Locale.getDefault())
    }

    if (showDeleteConfirmDialog) {
        AppAlertDialog(
            title = "Delete reminder?",
            message = "This will permanently remove '${reminder.title}' and cancel its scheduled alarms.",
            dismissLabel = "Cancel",
            confirmLabel = "Delete",
            isDestructive = true,
            onDismiss = { showDeleteConfirmDialog = false },
            onConfirm = {
                showDeleteConfirmDialog = false
                onDelete()
            }
        )
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        containerColor = s.surface,
        contentColor = s.ink,
        tonalElevation = 0.dp,
        dragHandle = { AppControlSheetDragHandle() },
        modifier = Modifier.testTag("reminder_quick_actions_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // 1. Status chip + Close button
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
                            style = typo.badgeLabel.copy(fontWeight = FontWeight.SemiBold),
                            color = statusInk,
                            maxLines = 1
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(AppThemeTokens.Control.TouchTarget)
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
                                modifier = Modifier.size(AppThemeTokens.IconSize.Toolbar)
                            )
                        }
                    }
                }

                // 2. Reminder title & 3. Priority / Life Area
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = reminder.title,
                        style = typo.sectionHeading.copy(
                            fontSize = 18.sp,
                            lineHeight = 24.sp,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = s.ink,
                        modifier = Modifier.semantics { heading() }
                    )
                    if (metadataLine.isNotBlank()) {
                        Text(
                            text = metadataLine,
                            style = typo.supportingText,
                            color = s.muted
                        )
                    }
                }

                // 4. Date, time, and recurrence
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = LucideIcons.Clock,
                            contentDescription = null,
                            tint = s.muted,
                            modifier = Modifier.size(AppThemeTokens.IconSize.InlineMeta)
                        )
                        Text(
                            text = timeAndDateText,
                            style = typo.body,
                            color = s.ink
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = LucideIcons.Calendar,
                            contentDescription = null,
                            tint = s.muted,
                            modifier = Modifier.size(AppThemeTokens.IconSize.InlineMeta)
                        )
                        Text(
                            text = repeatText,
                            style = typo.body,
                            color = s.ink
                        )
                    }

                    if (reminder.soundName.isNotBlank() && reminder.soundName != "Default Sound") {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Audiotrack,
                                contentDescription = null,
                                tint = s.primaryInk,
                                modifier = Modifier.size(AppThemeTokens.IconSize.InlineMeta)
                            )
                            Text(
                                text = reminder.soundName,
                                style = typo.body.copy(fontWeight = FontWeight.Medium),
                                color = s.primaryInk
                            )
                        }
                    }
                }

                // Linked task compact row (if linked)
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
                            modifier = Modifier.size(AppThemeTokens.IconSize.InlineMeta)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = linkedTask.title,
                                style = typo.cardTitle,
                                color = s.ink,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (linkedTask.done) "Task completed" else "Linked task",
                                style = typo.badgeLabel,
                                color = if (linkedTask.done) s.goodInk else s.muted
                            )
                        }
                        if (onOpenLinkedTask != null) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = "Open linked task",
                                tint = s.muted,
                                modifier = Modifier.size(AppThemeTokens.IconSize.InlineMeta)
                            )
                        }
                    }
                }

                // Optional linked task completion checkbox
                if (linkedTask != null && !linkedTask.done && !isCompleted && !isPaused) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = AppThemeTokens.Control.TouchTarget)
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
                            style = typo.body,
                            color = s.ink
                        )
                    }
                }

                // 5. Notes section (existing notes + compact "+ Add note" toggle)
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (reminder.notes.isNotBlank() || comments.isNotEmpty()) {
                        Text(
                            text = "Notes",
                            style = typo.supportingText.copy(fontWeight = FontWeight.Medium),
                            color = s.muted
                        )
                    }

                    if (reminder.notes.isNotBlank()) {
                        Text(
                            text = reminder.notes,
                            style = typo.body,
                            color = s.ink
                        )
                    }

                    if (comments.isNotEmpty()) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            comments.forEach { c ->
                                var isEditing by remember(c.id) { mutableStateOf(false) }
                                var editText by remember(c.id, c.text) { mutableStateOf(c.text) }

                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(s.surface2)
                                        .padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    if (isEditing) {
                                        OutlinedTextField(
                                            value = editText,
                                            onValueChange = { editText = it },
                                            modifier = Modifier.fillMaxWidth(),
                                            singleLine = true,
                                            textStyle = typo.inputValue.copy(color = s.ink),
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
                                                Text("Cancel", style = typo.buttonLabel, color = s.muted)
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
                                                Text("Save", style = typo.buttonLabel)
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
                                                    style = typo.body,
                                                    color = s.ink
                                                )
                                                Text(
                                                    text = timeFormatter.format(Date(c.timestamp)),
                                                    style = typo.supportingText.copy(fontSize = 11.sp),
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
                                                        modifier = Modifier.size(AppThemeTokens.IconSize.InlineMeta)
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
                                                        modifier = Modifier.size(AppThemeTokens.IconSize.InlineMeta)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (!isAddNoteExpanded) {
                        TextButton(
                            onClick = { isAddNoteExpanded = true },
                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 6.dp),
                            modifier = Modifier
                                .heightIn(min = AppThemeTokens.Control.TouchTarget)
                                .testTag("reminder_add_note_toggle")
                        ) {
                            Icon(
                                imageVector = LucideIcons.Plus,
                                contentDescription = null,
                                tint = s.primaryInk,
                                modifier = Modifier.size(AppThemeTokens.IconSize.InlineMeta)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Add note",
                                style = typo.buttonLabel.copy(fontWeight = FontWeight.Medium),
                                color = s.primaryInk
                            )
                        }
                    }

                    AnimatedVisibility(visible = isAddNoteExpanded) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = commentText,
                                onValueChange = { commentText = it },
                                placeholder = {
                                    Text(
                                        text = "Add a note",
                                        style = typo.inputValue,
                                        color = s.muted
                                    )
                                },
                                textStyle = typo.inputValue.copy(color = s.ink),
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
                                    .heightIn(min = AppThemeTokens.Control.TouchTarget)
                                    .focusRequester(noteFocusRequester)
                            )
                            Button(
                                onClick = {
                                    if (commentText.isNotBlank()) {
                                        onAddComment(commentText.trim())
                                        commentText = ""
                                        isAddNoteExpanded = false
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
                                Text("Add", style = typo.buttonLabel)
                            }
                        }
                    }
                }

                // Expandable Snooze Picker
                AnimatedVisibility(visible = isSnoozePickerOpen) {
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
                            style = typo.sectionLabel,
                            color = s.muted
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
                                    Text(label, style = typo.buttonLabel.copy(fontSize = 13.sp))
                                }
                            }
                        }
                    }
                }

                // Expandable Postpone / Reschedule Picker
                AnimatedVisibility(visible = isReschedulePickerOpen) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(s.surface2)
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Postpone to",
                            style = typo.sectionLabel,
                            color = s.muted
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
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("reminder_reschedule_button")
                            ) {
                                Text("Save schedule", style = typo.buttonLabel)
                            }
                        }
                    }
                }
            }

            // 6. Primary Action Row: [ Done / Resume / Undo ] [ Snooze ] [ ... ]
            HorizontalDivider(thickness = 1.dp, color = s.border)
            val sheetButtonStyle = typo.buttonLabel.copy(fontSize = 14.sp, fontWeight = FontWeight.Medium)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Primary filled action based on reminder state
                when {
                    isPaused -> {
                        Button(
                            onClick = onToggle,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = s.primary,
                                contentColor = s.onPrimary
                            ),
                            elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("reminder_detail_resume_button")
                        ) {
                            Text("Resume", style = sheetButtonStyle, maxLines = 1)
                        }
                    }

                    isCompleted -> {
                        Button(
                            onClick = { onComplete(false) },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = s.primary,
                                contentColor = s.onPrimary
                            ),
                            elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("reminder_undo_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Undo,
                                contentDescription = null,
                                modifier = Modifier.size(AppThemeTokens.IconSize.InlineMeta)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Undo", style = sheetButtonStyle, maxLines = 1)
                        }
                    }

                    else -> {
                        Button(
                            onClick = { onComplete(completeTaskAlso) },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = s.primary,
                                contentColor = s.onPrimary
                            ),
                            elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("reminder_complete_button")
                        ) {
                            Icon(
                                imageVector = LucideIcons.Check,
                                contentDescription = null,
                                modifier = Modifier.size(AppThemeTokens.IconSize.InlineMeta)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Done", style = sheetButtonStyle, maxLines = 1)
                        }
                    }
                }

                // Secondary outlined Snooze action (only when valid)
                if (canSnooze) {
                    OutlinedButton(
                        onClick = {
                            isReschedulePickerOpen = false
                            isSnoozePickerOpen = !isSnoozePickerOpen
                        },
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, if (isSnoozePickerOpen) s.primary else s.borderStrong),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = if (isSnoozePickerOpen) s.primarySoft else s.surface,
                            contentColor = s.ink
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("reminder_snooze_button")
                    ) {
                        Icon(
                            imageVector = LucideIcons.AlarmClock,
                            contentDescription = null,
                            modifier = Modifier.size(AppThemeTokens.IconSize.InlineMeta)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Snooze", style = sheetButtonStyle, maxLines = 1)
                    }
                }

                // Secondary outlined icon-only [...] contextual menu button matching Snooze styling
                Box {
                    OutlinedButton(
                        onClick = { isMoreMenuExpanded = true },
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, if (isMoreMenuExpanded) s.primary else s.borderStrong),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = if (isMoreMenuExpanded) s.primarySoft else s.surface,
                            contentColor = s.ink
                        ),
                        contentPadding = PaddingValues(0.dp),
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("reminder_more_actions_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.MoreHoriz,
                            contentDescription = "More options",
                            tint = s.ink,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    val moreMenuItems = buildList {
                        add(
                            AppContextMenuItem(
                                label = "Edit reminder",
                                icon = LucideIcons.Pencil,
                                onClick = onEdit
                            )
                        )
                        if (!isCompleted && !isCancelled) {
                            add(
                                AppContextMenuItem(
                                    label = "Postpone",
                                    icon = LucideIcons.Clock,
                                    onClick = {
                                        isSnoozePickerOpen = false
                                        isReschedulePickerOpen = true
                                    }
                                )
                            )
                        }
                        if (isRecurring && !isCompleted && !isCancelled) {
                            add(
                                AppContextMenuItem(
                                    label = "Skip occurrence",
                                    icon = Icons.Default.FastForward,
                                    onClick = onSkipOccurrence
                                )
                            )
                        }
                        if (!isCancelled && !isCompleted) {
                            add(
                                AppContextMenuItem(
                                    label = "Cancel reminder",
                                    icon = LucideIcons.X,
                                    onClick = onCancelReminder
                                )
                            )
                        }
                        add(
                            AppContextMenuItem(
                                label = "Delete reminder",
                                icon = LucideIcons.Trash2,
                                isDestructive = true,
                                showDividerBefore = true,
                                onClick = { showDeleteConfirmDialog = true }
                            )
                        )
                    }

                    AppContextMenu(
                        expanded = isMoreMenuExpanded,
                        onDismissRequest = { isMoreMenuExpanded = false },
                        items = moreMenuItems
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
