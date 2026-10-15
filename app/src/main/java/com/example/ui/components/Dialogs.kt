package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.runtime.LaunchedEffect
import kotlinx.coroutines.delay
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.ui.window.DialogProperties
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Audiotrack
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.activity.compose.BackHandler
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.runtime.derivedStateOf
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.local.DateUtils
import com.example.data.model.Area
import com.example.data.model.Goal
import com.example.data.model.Habit
import com.example.data.model.Reminder
import com.example.data.model.ScheduleEvent
import com.example.data.model.Task
import com.example.ui.components.AppTopBar
import com.example.ui.theme.LocalExtendedColors
import com.example.util.CustomSound

@Composable
fun TaskDialog(
    initialTask: Task?,
    defaultAreaId: String?,
    areas: List<Area>,
    defaultDate: String? = null,
    availableHashtags: List<String> = emptyList(),
    onDismiss: () -> Unit,
    onSave: (Task) -> Unit,
    onDelete: (() -> Unit)? = null
) {
    val activeAreas = areas.filter { it.active }
    val initialCat = initialTask?.cat ?: defaultAreaId ?: activeAreas.firstOrNull()?.id ?: "music"
    val initialTitle = initialTask?.title ?: ""
    val initialDate = initialTask?.date ?: defaultDate ?: ""
    val initialTime = initialTask?.time ?: ""
    val initialPriority = initialTask?.priority ?: "Medium"
    val initialNotes = initialTask?.notes ?: ""
    val initialHashtags = initialTask?.hashtags ?: emptyList()

    var title by remember(initialTask, defaultDate, defaultAreaId) { mutableStateOf(initialTitle) }
    var cat by remember(initialTask, defaultAreaId) { mutableStateOf(initialCat) }
    var date by remember(initialTask, defaultDate) { mutableStateOf(initialDate) }
    var time by remember(initialTask) { mutableStateOf(initialTime) }
    var priority by remember(initialTask) { mutableStateOf(initialPriority) }
    var notes by remember(initialTask) { mutableStateOf(initialNotes) }
    var hashtags by remember(initialTask) { mutableStateOf(initialHashtags) }

    var areaExpanded by remember { mutableStateOf(false) }
    var priorityExpanded by remember { mutableStateOf(false) }

    val focusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current
    LaunchedEffect(Unit) {
        if (initialTask == null) {
            delay(100)
            focusRequester.requestFocus()
            keyboardController?.show()
        }
    }

LifeMaxxingDialogScaffold(
        title = if (initialTask != null) "Edit task" else "New task",
        onDismiss = onDismiss,
        onConfirm = {
            if (title.trim().isNotBlank()) {
                val taskId = initialTask?.id ?: ("t_" + System.currentTimeMillis().toString(36))
                onSave(
                    Task(
                        id = taskId,
                        title = title.trim(),
                        cat = cat,
                        date = date.trim(),
                        time = time.trim(),
                        priority = priority,
                        done = initialTask?.done ?: false,
                        notes = notes.trim(),
                        createdAt = initialTask?.createdAt ?: System.currentTimeMillis(),
                        hashtags = hashtags
                    )
                )
            }
        },
        confirmText = "Save task",
        isConfirmEnabled = title.trim().isNotBlank(),
        onDelete = null,
        onReset = {
            title = ""
            notes = ""
            priority = "Medium"
            date = ""
            time = ""
            hashtags = emptyList()
        }
    ) {
        OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            label = { Text("Title") },
            placeholder = { Text("What exactly will be done?") },
            modifier = Modifier.fillMaxWidth().focusRequester(focusRequester).testTag("task_title_input"),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Area Selector
        Box(modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = activeAreas.find { it.id == cat }?.name ?: cat,
                onValueChange = {},
                readOnly = true,
                label = { Text("Area") },
                trailingIcon = {
                    Icon(Icons.Default.ArrowDropDown, contentDescription = "Select Area")
                },
                modifier = Modifier.fillMaxWidth()
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .clickable { areaExpanded = true }
            )
            DropdownMenu(expanded = areaExpanded, onDismissRequest = { areaExpanded = false }) {
                if (activeAreas.isEmpty()) {
                    DropdownMenuItem(
                        text = { Text("None available", color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)) },
                        enabled = false,
                        onClick = {}
                    )
                } else {
                    activeAreas.forEach { a ->
                        DropdownMenuItem(
                            text = { Text(a.name) },
                            onClick = {
                                cat = a.id
                                areaExpanded = false
                            }
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            DatePickerField(
                value = date,
                onValueChange = { date = it },
                label = "Date",
                modifier = Modifier.weight(1f)
            )
            TimePickerField(
                value = time,
                onValueChange = { time = it },
                label = "Time",
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Priority Selector
        Box(modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = priority,
                onValueChange = {},
                readOnly = true,
                label = { Text("Priority") },
                trailingIcon = {
                    Icon(Icons.Default.ArrowDropDown, contentDescription = "Select Priority")
                },
                modifier = Modifier.fillMaxWidth()
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .clickable { priorityExpanded = true }
            )
            DropdownMenu(expanded = priorityExpanded, onDismissRequest = { priorityExpanded = false }) {
                listOf("Low", "Medium", "High", "Critical").forEach { p ->
                    val dotColor = when (p.lowercase()) {
                        "critical" -> MaterialTheme.colorScheme.error
                        "high" -> Color(0xFFEA580C)
                        "medium" -> Color(0xFFF59E0B)
                        else -> Color(0xFF3B82F6)
                    }
                    DropdownMenuItem(
                        text = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(dotColor)
                                )
                                Text(p)
                            }
                        },
                        onClick = {
                            priority = p
                            priorityExpanded = false
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
            value = notes,
            onValueChange = { notes = it },
            label = { Text("Notes") },
            placeholder = { Text("Add notes or details...") },
            modifier = Modifier.fillMaxWidth(),
            minLines = 3
        )

        Spacer(modifier = Modifier.height(10.dp))

        HashtagPickerField(
            selectedHashtags = hashtags,
            onHashtagsChange = { hashtags = it },
            availableHashtags = availableHashtags,
            testTag = "task_hashtag_picker"
        )
    }
}

@Composable
fun HabitDialog(
    initialHabit: Habit?,
    areas: List<Area>,
    defaultDate: String? = null,
    availableHashtags: List<String> = emptyList(),
    onDismiss: () -> Unit,
    onSave: (Habit) -> Unit,
    onDelete: (() -> Unit)? = null
) {
    val activeAreas = areas.filter { it.active }
    val initialCat = initialHabit?.cat ?: activeAreas.firstOrNull()?.id ?: "music"
    val initialName = initialHabit?.name ?: ""
    val initialTarget = initialHabit?.target ?: 5
    val initialUnit = initialHabit?.unit ?: "sessions/week"
    val initialHashtags = initialHabit?.hashtags ?: emptyList()

    var name by remember(initialHabit) { mutableStateOf(initialName) }
    var cat by remember(initialHabit) { mutableStateOf(initialCat) }
    var target by remember(initialHabit) { mutableIntStateOf(initialTarget) }
    var unit by remember(initialHabit) { mutableStateOf(initialUnit) }
    var hashtags by remember(initialHabit) { mutableStateOf(initialHashtags) }
    var areaExpanded by remember { mutableStateOf(false) }

    val focusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current
    LaunchedEffect(Unit) {
        if (initialHabit == null) {
            delay(100)
            focusRequester.requestFocus()
            keyboardController?.show()
        }
    }

LifeMaxxingDialogScaffold(
        title = if (initialHabit != null) "Edit habit" else "New habit",
        onDismiss = onDismiss,
        onConfirm = {
            if (name.trim().isNotBlank()) {
                val habitId = initialHabit?.id ?: ("h_" + System.currentTimeMillis().toString(36))
                onSave(
                    Habit(
                        id = habitId,
                        name = name.trim(),
                        cat = cat,
                        target = maxOf(1, target),
                        unit = unit.trim(),
                        active = initialHabit?.active ?: true,
                        createdAt = initialHabit?.createdAt ?: System.currentTimeMillis(),
                        hashtags = hashtags
                    )
                )
            }
        },
        confirmText = "Save habit",
        isConfirmEnabled = name.trim().isNotBlank(),
        onDelete = if (initialHabit != null) onDelete else null,
        onReset = {
            name = ""
            target = 5
            unit = "sessions/week"
            hashtags = emptyList()
        }
    ) {
        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Name") },
            placeholder = { Text("e.g. Compose music") },
            modifier = Modifier.fillMaxWidth().focusRequester(focusRequester).testTag("habit_name_input"),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(10.dp))

        Box(modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = activeAreas.find { it.id == cat }?.name ?: cat,
                onValueChange = {},
                readOnly = true,
                label = { Text("Area") },
                trailingIcon = {
                    Icon(Icons.Default.ArrowDropDown, contentDescription = "Select Area")
                },
                modifier = Modifier.fillMaxWidth()
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .clickable { areaExpanded = true }
            )
            DropdownMenu(expanded = areaExpanded, onDismissRequest = { areaExpanded = false }) {
                if (activeAreas.isEmpty()) {
                    DropdownMenuItem(
                        text = { Text("None available", color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)) },
                        enabled = false,
                        onClick = {}
                    )
                } else {
                    activeAreas.forEach { a ->
                        DropdownMenuItem(
                            text = { Text(a.name) },
                            onClick = {
                                cat = a.id
                                areaExpanded = false
                            }
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
            value = target.toString(),
            onValueChange = { target = it.toIntOrNull() ?: 1 },
            label = { Text("Weekly target") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
            value = unit,
            onValueChange = { unit = it },
            label = { Text("Unit") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(10.dp))

        HashtagPickerField(
            selectedHashtags = hashtags,
            onHashtagsChange = { hashtags = it },
            availableHashtags = availableHashtags,
            testTag = "habit_hashtag_picker"
        )
    }
}

@Composable
fun GoalDialog(
    initialGoal: Goal?,
    areas: List<Area>,
    defaultDate: String? = null,
    availableHashtags: List<String> = emptyList(),
    onDismiss: () -> Unit,
    onSave: (Goal) -> Unit,
    onDelete: (() -> Unit)? = null
) {
    val activeAreas = areas.filter { it.active }
    val initialCat = initialGoal?.cat ?: activeAreas.firstOrNull()?.id ?: "music"
    val initialTitle = initialGoal?.title ?: ""
    val initialProgress = initialGoal?.progress ?: 0
    val initialImportance = initialGoal?.importance ?: 3
    val initialWeeklyHours = initialGoal?.weeklyHours ?: 2.0
    val initialDeadline = initialGoal?.deadline ?: defaultDate ?: ""
    val initialStatus = initialGoal?.status ?: "active"
    val initialNotes = initialGoal?.notes ?: ""
    val initialHashtags = initialGoal?.hashtags ?: emptyList()

    var title by remember(initialGoal, defaultDate) { mutableStateOf(initialTitle) }
    var cat by remember(initialGoal) { mutableStateOf(initialCat) }
    var progress by remember(initialGoal) { mutableIntStateOf(initialProgress) }
    var importance by remember(initialGoal) { mutableIntStateOf(initialImportance) }
    var weeklyHours by remember(initialGoal) { mutableDoubleStateOf(initialWeeklyHours) }
    var deadline by remember(initialGoal, defaultDate) { mutableStateOf(initialDeadline) }
    var status by remember(initialGoal) { mutableStateOf(initialStatus) }
    var notes by remember(initialGoal) { mutableStateOf(initialNotes) }
    var hashtags by remember(initialGoal) { mutableStateOf(initialHashtags) }

    var areaExpanded by remember { mutableStateOf(false) }
    var statusExpanded by remember { mutableStateOf(false) }

    val focusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current
    LaunchedEffect(Unit) {
        if (initialGoal == null) {
            delay(100)
            focusRequester.requestFocus()
            keyboardController?.show()
        }
    }

LifeMaxxingDialogScaffold(
        title = if (initialGoal != null) "Edit goal" else "New goal",
        onDismiss = onDismiss,
        onConfirm = {
            if (title.trim().isNotBlank()) {
                val goalId = initialGoal?.id ?: ("g_" + System.currentTimeMillis().toString(36))
                onSave(
                    Goal(
                        id = goalId,
                        title = title.trim(),
                        cat = cat,
                        progress = progress.coerceIn(0, 100),
                        importance = importance.coerceIn(1, 5),
                        weeklyHours = maxOf(0.0, weeklyHours),
                        deadline = deadline.trim(),
                        status = status,
                        notes = notes.trim(),
                        createdAt = initialGoal?.createdAt ?: System.currentTimeMillis(),
                        hashtags = hashtags
                    )
                )
            }
        },
        confirmText = "Save goal",
        isConfirmEnabled = title.trim().isNotBlank(),
        onDelete = if (initialGoal != null) onDelete else null,
        onReset = {
            title = ""
            progress = 0
            importance = 3
            weeklyHours = 2.0
            notes = ""
            hashtags = emptyList()
        }
    ) {
        OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            label = { Text("Goal title") },
            placeholder = { Text("What outcome do you want?") },
            modifier = Modifier.fillMaxWidth().focusRequester(focusRequester).testTag("goal_title_input"),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(10.dp))

        Box(modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = activeAreas.find { it.id == cat }?.name ?: cat,
                onValueChange = {},
                readOnly = true,
                label = { Text("Area") },
                trailingIcon = {
                    Icon(Icons.Default.ArrowDropDown, contentDescription = "Select Area")
                },
                modifier = Modifier.fillMaxWidth()
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .clickable { areaExpanded = true }
            )
            DropdownMenu(expanded = areaExpanded, onDismissRequest = { areaExpanded = false }) {
                if (activeAreas.isEmpty()) {
                    DropdownMenuItem(
                        text = { Text("None available", color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)) },
                        enabled = false,
                        onClick = {}
                    )
                } else {
                    activeAreas.forEach { a ->
                        DropdownMenuItem(
                            text = { Text(a.name) },
                            onClick = {
                                cat = a.id
                                areaExpanded = false
                            }
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedTextField(
                value = progress.toString(),
                onValueChange = { progress = it.toIntOrNull() ?: 0 },
                label = { Text("Progress % (0-100)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f),
                singleLine = true
            )
            OutlinedTextField(
                value = importance.toString(),
                onValueChange = { importance = it.toIntOrNull() ?: 3 },
                label = { Text("Importance (1-5)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f),
                singleLine = true
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedTextField(
                value = weeklyHours.toString(),
                onValueChange = { weeklyHours = it.toDoubleOrNull() ?: 0.0 },
                label = { Text("Weekly Hours") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.weight(1f),
                singleLine = true
            )
            DatePickerField(
                value = deadline,
                onValueChange = { deadline = it },
                label = "Deadline",
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Box(modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = status,
                onValueChange = {},
                readOnly = true,
                label = { Text("Status") },
                trailingIcon = {
                    Icon(Icons.Default.ArrowDropDown, contentDescription = "Select Status")
                },
                modifier = Modifier.fillMaxWidth()
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .clickable { statusExpanded = true }
            )
            DropdownMenu(expanded = statusExpanded, onDismissRequest = { statusExpanded = false }) {
                listOf("active", "paused", "completed").forEach { s ->
                    DropdownMenuItem(
                        text = { Text(s) },
                        onClick = {
                            status = s
                            statusExpanded = false
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
            value = notes,
            onValueChange = { notes = it },
            label = { Text("Notes") },
            modifier = Modifier.fillMaxWidth(),
            minLines = 3
        )

        Spacer(modifier = Modifier.height(10.dp))

        HashtagPickerField(
            selectedHashtags = hashtags,
            onHashtagsChange = { hashtags = it },
            availableHashtags = availableHashtags,
            testTag = "goal_hashtag_picker"
        )
    }
}

@Composable
fun EventDialog(
    initialEvent: ScheduleEvent?,
    areas: List<Area>,
    defaultDate: String? = null,
    availableHashtags: List<String> = emptyList(),
    onDismiss: () -> Unit,
    onSave: (ScheduleEvent) -> Unit,
    onDelete: (() -> Unit)? = null
) {
    val activeAreas = areas.filter { it.active }
    val initialCat = initialEvent?.cat ?: activeAreas.firstOrNull()?.id ?: "music"
    val initialTitle = initialEvent?.title ?: ""
    val initialDate = initialEvent?.date ?: defaultDate ?: DateUtils.today()
    val initialStart = initialEvent?.start ?: "19:00"
    val initialEnd = initialEvent?.end ?: "20:30"
    val initialNotes = initialEvent?.notes ?: ""
    val initialHashtags = initialEvent?.hashtags ?: emptyList()

    var title by remember(initialEvent, defaultDate) { mutableStateOf(initialTitle) }
    var cat by remember(initialEvent) { mutableStateOf(initialCat) }
    var date by remember(initialEvent, defaultDate) { mutableStateOf(initialDate) }
    var start by remember(initialEvent) { mutableStateOf(initialStart) }
    var end by remember(initialEvent) { mutableStateOf(initialEnd) }
    var notes by remember(initialEvent) { mutableStateOf(initialNotes) }
    var hashtags by remember(initialEvent) { mutableStateOf(initialHashtags) }
    var areaExpanded by remember { mutableStateOf(false) }

    val focusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current
    LaunchedEffect(Unit) {
        if (initialEvent == null) {
            delay(100)
            focusRequester.requestFocus()
            keyboardController?.show()
        }
    }

LifeMaxxingDialogScaffold(
        title = if (initialEvent != null) "Edit block" else "New time block",
        onDismiss = onDismiss,
        onConfirm = {
            if (title.trim().isNotBlank()) {
                val eventId = initialEvent?.id ?: ("e_" + System.currentTimeMillis().toString(36))
                onSave(
                    ScheduleEvent(
                        id = eventId,
                        title = title.trim(),
                        cat = cat,
                        date = date.trim(),
                        start = start.trim(),
                        end = end.trim(),
                        notes = notes.trim(),
                        createdAt = initialEvent?.createdAt ?: System.currentTimeMillis(),
                        hashtags = hashtags
                    )
                )
            }
        },
        confirmText = "Save block",
        isConfirmEnabled = title.trim().isNotBlank(),
        onDelete = if (initialEvent != null) onDelete else null,
        onReset = {
            title = ""
            notes = ""
            start = "19:00"
            end = "20:30"
            hashtags = emptyList()
        }
    ) {
        OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            label = { Text("Title") },
            placeholder = { Text("e.g. Music deep work") },
            modifier = Modifier.fillMaxWidth().focusRequester(focusRequester).testTag("event_title_input"),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(10.dp))

        Box(modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = activeAreas.find { it.id == cat }?.name ?: cat,
                onValueChange = {},
                readOnly = true,
                label = { Text("Area") },
                trailingIcon = {
                    Icon(Icons.Default.ArrowDropDown, contentDescription = "Select Area")
                },
                modifier = Modifier.fillMaxWidth()
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .clickable { areaExpanded = true }
            )
            DropdownMenu(expanded = areaExpanded, onDismissRequest = { areaExpanded = false }) {
                if (activeAreas.isEmpty()) {
                    DropdownMenuItem(
                        text = { Text("None available", color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)) },
                        enabled = false,
                        onClick = {}
                    )
                } else {
                    activeAreas.forEach { a ->
                        DropdownMenuItem(
                            text = { Text(a.name) },
                            onClick = {
                                cat = a.id
                                areaExpanded = false
                            }
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        DatePickerField(
            value = date,
            onValueChange = { date = it },
            label = "Date",
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(10.dp))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            TimePickerField(
                value = start,
                onValueChange = { start = it },
                label = "Start Time",
                modifier = Modifier.weight(1f)
            )
            TimePickerField(
                value = end,
                onValueChange = { end = it },
                label = "End Time",
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
            value = notes,
            onValueChange = { notes = it },
            label = { Text("Notes") },
            modifier = Modifier.fillMaxWidth(),
            minLines = 2
        )

        Spacer(modifier = Modifier.height(10.dp))

        HashtagPickerField(
            selectedHashtags = hashtags,
            onHashtagsChange = { hashtags = it },
            availableHashtags = availableHashtags,
            testTag = "event_hashtag_picker"
        )
    }
}

@Composable
fun AreaDialog(
    initialArea: Area?,
    onDismiss: () -> Unit,
    onSave: (Area) -> Unit
) {
    val initialName = initialArea?.name ?: ""
    val initialIcon = initialArea?.icon ?: "spark"
    val initialWeightStr = initialArea?.weight?.toString() ?: ""
    val initialActive = initialArea?.active ?: true

    var name by remember(initialArea) { mutableStateOf(initialName) }
    var icon by remember(initialArea) { mutableStateOf(initialIcon) }
    var weightStr by remember(initialArea) { mutableStateOf(initialWeightStr) }
    var active by remember(initialArea) { mutableStateOf(initialActive) }

    var iconExpanded by remember { mutableStateOf(false) }
    var statusExpanded by remember { mutableStateOf(false) }

    val focusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current
    LaunchedEffect(Unit) {
        if (initialArea == null) {
            delay(100)
            focusRequester.requestFocus()
            keyboardController?.show()
        }
    }

    val iconOptions = listOf("spark", "data", "habit", "goal", "calendar", "bell", "settings")

    LifeMaxxingDialogScaffold(
        title = if (initialArea != null) "Edit area" else "New area",
        onDismiss = onDismiss,
        onConfirm = {
            if (name.trim().isNotBlank()) {
                val areaId = initialArea?.id
                    ?: (name.lowercase().replace(Regex("[^a-z0-9]+"), "-").trim('-') + "-" + System.currentTimeMillis().toString(36))
                val parsedWeight = weightStr.toIntOrNull() ?: 1
                onSave(
                    Area(
                        id = areaId,
                        name = name.trim(),
                        icon = icon,
                        weight = maxOf(0, parsedWeight),
                        active = active
                    )
                )
            }
        },
        confirmText = "Save area",
        isConfirmEnabled = name.trim().isNotBlank(),
        onReset = {
            name = ""
            icon = "spark"
            weightStr = ""
        }
    ) {
        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Name") },
            placeholder = { Text("e.g. Family") },
            modifier = Modifier.fillMaxWidth().focusRequester(focusRequester).testTag("area_name_input"),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(10.dp))

        Box(modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = icon,
                onValueChange = {},
                readOnly = true,
                label = { Text("Icon") },
                trailingIcon = {
                    IconButton(onClick = { iconExpanded = true }) {
                        Icon(Icons.Default.ArrowDropDown, contentDescription = "Select Icon")
                    }
                },
                modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().clickable { iconExpanded = true }
            )
            DropdownMenu(expanded = iconExpanded, onDismissRequest = { iconExpanded = false }) {
                iconOptions.forEach { ic ->
                    DropdownMenuItem(
                        text = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                AreaIcon(iconName = ic, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(ic)
                            }
                        },
                        onClick = {
                            icon = ic
                            iconExpanded = false
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
            value = weightStr,
            onValueChange = { input ->
                if (input.all { it.isDigit() }) {
                    weightStr = input
                }
            },
            label = { Text("Weight (0-20)") },
            placeholder = { Text("e.g. 1") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(10.dp))

        Box(modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = if (active) "Active" else "Disabled",
                onValueChange = {},
                readOnly = true,
                label = { Text("Status") },
                trailingIcon = {
                    IconButton(onClick = { statusExpanded = true }) {
                        Icon(Icons.Default.ArrowDropDown, contentDescription = "Select Status")
                    }
                },
                modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().clickable { statusExpanded = true }
            )
            DropdownMenu(expanded = statusExpanded, onDismissRequest = { statusExpanded = false }) {
                DropdownMenuItem(
                    text = { Text("Active") },
                    onClick = {
                        active = true
                        statusExpanded = false
                    }
                )
                DropdownMenuItem(
                    text = { Text("Disabled") },
                    onClick = {
                        active = false
                        statusExpanded = false
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ReminderDialog(
    initialReminder: Reminder?,
    tasks: List<Task> = emptyList(),
    goals: List<Goal> = emptyList(),
    areas: List<Area> = emptyList(),
    customSounds: List<CustomSound> = emptyList(),
    isPlayingSound: Boolean = false,
    availableHashtags: List<String> = emptyList(),
    onPreviewSound: (String) -> Unit = {},
    onStopSound: () -> Unit = {},
    defaultDate: String? = null,
    defaultTaskId: String? = null,
    defaultTitle: String? = null,
    defaultAreaId: String? = null,
    defaultTime: String? = null,
    onDismiss: () -> Unit,
    onSave: (Reminder) -> Unit
) {
    val activeAreas = areas.filter { it.active }
    val initialSelectedTask = tasks.find { it.id == (initialReminder?.taskId ?: defaultTaskId ?: "") }

    val initialSelectedTaskId = initialReminder?.taskId ?: defaultTaskId ?: ""
    val initialTitle = initialReminder?.title ?: defaultTitle ?: initialSelectedTask?.title ?: ""
    val initialTime = initialReminder?.time ?: defaultTime ?: "19:00"
    val initialRepeat = initialReminder?.repeat ?: "once"
    val initialCustomDays = if (initialReminder?.customDaysOfWeek?.isNotBlank() == true) {
        initialReminder.customDaysOfWeek.split(",").mapNotNull { it.trim().toIntOrNull() }.toSet()
    } else {
        setOf(1, 2, 3, 4, 5)
    }
    val initialDate = initialReminder?.date ?: defaultDate ?: DateUtils.today()
    val initialSoundUri = initialReminder?.soundUri ?: ""
    val initialSoundName = initialReminder?.soundName ?: "Default Sound"
    val initialNotes = initialReminder?.notes ?: ""
    val initialCat = initialReminder?.cat ?: defaultAreaId ?: initialSelectedTask?.cat ?: activeAreas.firstOrNull()?.id ?: "mindset"
    val initialPriority = initialReminder?.priority ?: "Medium"
    val initialAlertLevel = initialReminder?.alertLevel ?: com.example.data.model.ReminderAlertLevel.NORMAL
    val initialSoundEnabled = initialReminder?.soundEnabled ?: true
    val initialVibrationEnabled = initialReminder?.vibrationEnabled ?: true
    val initialSnoozeEnabled = initialReminder?.snoozeEnabled ?: true
    val initialVibrationPattern = initialReminder?.vibrationPattern ?: "Short"
    val initialSnoozeDurationMinutes = initialReminder?.snoozeDurationMinutes ?: 5
    val initialHashtags = initialReminder?.hashtags ?: emptyList()

    var selectedTaskId by remember(initialReminder, defaultTaskId) { mutableStateOf(initialSelectedTaskId) }
    var title by remember(initialReminder, defaultTitle, defaultTaskId) { mutableStateOf(initialTitle) }
    var time by remember(initialReminder, defaultTime) { mutableStateOf(initialTime) }
    var repeat by remember(initialReminder) { mutableStateOf(initialRepeat) }
    var customDays by remember(initialReminder) { mutableStateOf(initialCustomDays) }
    var date by remember(initialReminder, defaultDate) { mutableStateOf(initialDate) }
    var soundUri by remember(initialReminder) { mutableStateOf(initialSoundUri) }
    var soundName by remember(initialReminder) { mutableStateOf(initialSoundName) }
    var notes by remember(initialReminder) { mutableStateOf(initialNotes) }
    var cat by remember(initialReminder, defaultAreaId) { mutableStateOf(initialCat) }
    var priority by remember(initialReminder) { mutableStateOf(initialPriority) }
    var alertLevel by remember(initialReminder) { mutableStateOf(initialAlertLevel) }
    var soundEnabled by remember(initialReminder) { mutableStateOf(initialSoundEnabled) }
    var vibrationEnabled by remember(initialReminder) { mutableStateOf(initialVibrationEnabled) }
    var snoozeEnabled by remember(initialReminder) { mutableStateOf(initialSnoozeEnabled) }
    var vibrationPattern by remember(initialReminder) { mutableStateOf(initialVibrationPattern) }
    var snoozeDurationMinutes by remember(initialReminder) { mutableStateOf(initialSnoozeDurationMinutes) }
    var hashtags by remember(initialReminder) { mutableStateOf(initialHashtags) }

    var currentSubScreen by remember { mutableStateOf<String?>(null) }

    var taskPickerExpanded by remember { mutableStateOf(false) }
    var taskSearchQuery by remember { mutableStateOf("") }
    var repeatExpanded by remember { mutableStateOf(false) }
    var areaExpanded by remember { mutableStateOf(false) }
    var priorityExpanded by remember { mutableStateOf(false) }
    var alertLevelExpanded by remember { mutableStateOf(false) }

    val focusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current
    LaunchedEffect(Unit) {
        if (initialReminder == null) {
            delay(100)
            focusRequester.requestFocus()
            keyboardController?.show()
        }
    }

    val filteredTasksForPicker = remember(tasks, taskSearchQuery) {
        if (taskSearchQuery.isBlank()) tasks
        else tasks.filter { it.title.contains(taskSearchQuery, ignoreCase = true) || it.notes.contains(taskSearchQuery, ignoreCase = true) }
    }

    // Back handler for alarm option sub-screens to return to Reminder Edit page without closing editor
    BackHandler(enabled = currentSubScreen != null) {
        currentSubScreen = null
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        androidx.compose.animation.AnimatedContent(
            targetState = currentSubScreen,
            modifier = Modifier.fillMaxSize(),
            transitionSpec = {
                GlobalScreenTransitions.subScreenTransitionSpec(isForward = targetState != null)
            },
            label = "ReminderSubScreenTransition"
        ) { subScreen ->
        when (subScreen) {
            "sound" -> {
                AlarmSoundSelectionScreen(
                    currentUri = soundUri,
                    currentName = soundName,
                    isDisabled = !soundEnabled,
                    customSounds = customSounds,
                    onDismiss = { currentSubScreen = null },
                    onConfirm = { uri, name ->
                        soundUri = uri
                        soundName = name
                        currentSubScreen = null
                    }
                )
            }
            "vibration" -> {
                VibrationSelectionScreen(
                    currentPattern = vibrationPattern,
                    isDisabled = !vibrationEnabled,
                    onDismiss = { currentSubScreen = null },
                    onConfirm = { pattern ->
                        vibrationPattern = pattern
                        currentSubScreen = null
                    }
                )
            }
            "snooze" -> {
                SnoozeSelectionScreen(
                    currentMinutes = snoozeDurationMinutes,
                    isDisabled = !snoozeEnabled,
                    onDismiss = { currentSubScreen = null },
                    onConfirm = { mins ->
                        snoozeDurationMinutes = mins
                        currentSubScreen = null
                    }
                )
            }
            else -> {
                LifeMaxxingDialogScaffold(
                    title = if (initialReminder != null) "Edit reminder" else "New reminder",
                    onDismiss = onDismiss,
                    onConfirm = {
                        if (title.trim().isNotBlank()) {
                            val reminderId = initialReminder?.id ?: ("r_" + System.currentTimeMillis().toString(36))
                            val customDaysStr = if (repeat == "custom") customDays.sorted().joinToString(",") else ""
                            val source = if (selectedTaskId.isNotBlank()) "Task-linked" else (initialReminder?.source ?: "Direct")
                            val reminderStatus = when {
                                initialReminder?.enabled == false || initialReminder?.status.equals("paused", ignoreCase = true) -> "paused"
                                initialReminder != null && (initialReminder.time != time.trim() || initialReminder.date != date.trim()) -> "scheduled"
                                else -> initialReminder?.status ?: "scheduled"
                            }
                            onSave(
                                Reminder(
                                    id = reminderId,
                                    title = title.trim(),
                                    time = DateUtils.normalizeTime(time.trim()),
                                    repeat = repeat,
                                    customDaysOfWeek = customDaysStr,
                                    date = date.trim(),
                                    enabled = initialReminder?.enabled ?: true,
                                    soundUri = soundUri,
                                    soundName = soundName,
                                    notes = notes.trim(),
                                    taskId = selectedTaskId,
                                    cat = cat,
                                    priority = priority,
                                    status = reminderStatus,
                                    source = source,
                                    createdAt = initialReminder?.createdAt ?: System.currentTimeMillis(),
                                    completedAt = initialReminder?.completedAt ?: 0L,
                                    snoozedUntil = initialReminder?.snoozedUntil ?: 0L,
                                    occurrencesJson = initialReminder?.occurrencesJson ?: "[]",
                                    historyJson = initialReminder?.historyJson ?: "[]",
                                    commentsJson = initialReminder?.commentsJson ?: "[]",
                                    alertLevel = alertLevel,
                                    soundEnabled = soundEnabled,
                                    vibrationEnabled = vibrationEnabled,
                                    snoozeEnabled = snoozeEnabled,
                                    vibrationPattern = vibrationPattern,
                                    snoozeDurationMinutes = snoozeDurationMinutes,
                                    hashtags = hashtags
                                )
                            )
                        }
                    },
                    confirmText = "Save reminder",
                    isConfirmEnabled = title.trim().isNotBlank(),
                    onReset = {
                        title = ""
                        notes = ""
                        time = "19:00"
                        repeat = "once"
                        priority = "Medium"
                        soundEnabled = true
                        vibrationEnabled = true
                        snoozeEnabled = true
                        vibrationPattern = "Short"
                        snoozeDurationMinutes = 5
                        hashtags = emptyList()
                    }
                ) {
                    // Title Input
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Title") },
                        placeholder = { Text("e.g. Deep Work Session") },
                        modifier = Modifier.fillMaxWidth().focusRequester(focusRequester).testTag("reminder_title_input"),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Life Area & Priority Row
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        // Area Selector with full field clickability
                        Box(modifier = Modifier.weight(1f)) {
                            val areaName = activeAreas.find { it.id == cat }?.name ?: cat
                            OutlinedTextField(
                                value = areaName,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Area") },
                                trailingIcon = {
                                    Icon(Icons.Default.ArrowDropDown, contentDescription = "Select Area")
                                },
                                modifier = Modifier.fillMaxWidth()
                            )
                            Box(
                                modifier = Modifier
                                    .matchParentSize()
                                    .clickable { areaExpanded = true }
                            )
                            DropdownMenu(expanded = areaExpanded, onDismissRequest = { areaExpanded = false }) {
                                if (activeAreas.isEmpty()) {
                                    DropdownMenuItem(
                                        text = { Text("None available", color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)) },
                                        enabled = false,
                                        onClick = {}
                                    )
                                } else {
                                    activeAreas.forEach { a ->
                                        DropdownMenuItem(
                                            text = { Text(a.name) },
                                            onClick = {
                                                cat = a.id
                                                areaExpanded = false
                                            }
                                        )
                                    }
                                }
                            }
                        }

                        // Priority Selector with full field clickability
                        Box(modifier = Modifier.weight(1f)) {
                            OutlinedTextField(
                                value = priority,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Priority") },
                                trailingIcon = {
                                    Icon(Icons.Default.ArrowDropDown, contentDescription = "Select Priority")
                                },
                                modifier = Modifier.fillMaxWidth()
                            )
                            Box(
                                modifier = Modifier
                                    .matchParentSize()
                                    .clickable { priorityExpanded = true }
                            )
                            DropdownMenu(expanded = priorityExpanded, onDismissRequest = { priorityExpanded = false }) {
                                listOf("Low", "Medium", "High", "Urgent").forEach { p ->
                                    val dotColor = when (p.lowercase()) {
                                        "urgent", "critical" -> MaterialTheme.colorScheme.error
                                        "high" -> Color(0xFFEA580C)
                                        "medium" -> Color(0xFFF59E0B)
                                        else -> Color(0xFF3B82F6)
                                    }
                                    DropdownMenuItem(
                                        text = {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(8.dp)
                                                        .clip(CircleShape)
                                                        .background(dotColor)
                                                )
                                                Text(p)
                                            }
                                        },
                                        onClick = {
                                            priority = p
                                            priorityExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Time & Date Row
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TimePickerField(
                            value = time,
                            onValueChange = { time = it },
                            label = "Time",
                            modifier = Modifier.weight(1f)
                        )

                        DatePickerField(
                            value = date,
                            onValueChange = { date = it },
                            label = "Date",
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Recurrence Selector with full field clickability
                    Box(modifier = Modifier.fillMaxWidth()) {
                        val repeatLabel = when (repeat.lowercase()) {
                            "daily" -> "Daily"
                            "weekdays" -> "Weekdays (Mon-Fri)"
                            "weekends" -> "Weekends (Sat-Sun)"
                            "weekly" -> "Weekly"
                            "monthly" -> "Monthly"
                            "yearly" -> "Yearly"
                            "custom" -> "Custom Days"
                            else -> "Once"
                        }
                        OutlinedTextField(
                            value = repeatLabel,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Recurrence") },
                            trailingIcon = {
                                Icon(Icons.Default.ArrowDropDown, contentDescription = "Select Repeat")
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .clickable { repeatExpanded = true }
                        )
                        DropdownMenu(expanded = repeatExpanded, onDismissRequest = { repeatExpanded = false }) {
                            listOf(
                                "once" to "Once",
                                "daily" to "Daily",
                                "weekdays" to "Weekdays (Mon-Fri)",
                                "weekends" to "Weekends (Sat-Sun)",
                                "weekly" to "Weekly",
                                "monthly" to "Monthly",
                                "yearly" to "Yearly",
                                "custom" to "Custom Days of Week"
                            ).forEach { (key, label) ->
                                DropdownMenuItem(
                                    text = { Text(label) },
                                    onClick = {
                                        repeat = key
                                        repeatExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    // Custom Days Chips
                    if (repeat == "custom") {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Active Days", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            listOf(1 to "M", 2 to "T", 3 to "W", 4 to "T", 5 to "F", 6 to "S", 7 to "S").forEach { (dayNum, label) ->
                                val isSelected = customDays.contains(dayNum)
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(1f)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(
                                            if (isSelected) MaterialTheme.colorScheme.primary
                                            else MaterialTheme.colorScheme.surfaceVariant
                                        )
                                        .clickable {
                                            customDays = if (isSelected) {
                                                if (customDays.size > 1) customDays - dayNum else customDays
                                            } else {
                                                customDays + dayNum
                                            }
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = label,
                                        color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Alarm Controls (Sound, Vibration, Snooze) directly in form without heading
                    AlarmOptionRow(
                        title = "Alarm Sound",
                        enabled = soundEnabled,
                        onToggle = { soundEnabled = it },
                        valueText = if (soundEnabled) (if (soundName.isNotBlank()) soundName else "Default Notification Tone") else "Disabled",
                        onClick = { currentSubScreen = "sound" }
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    AlarmOptionRow(
                        title = "Vibration",
                        enabled = vibrationEnabled,
                        onToggle = { vibrationEnabled = it },
                        valueText = if (vibrationEnabled) vibrationPattern else "Disabled",
                        onClick = { currentSubScreen = "vibration" }
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    AlarmOptionRow(
                        title = "Snooze",
                        enabled = snoozeEnabled,
                        onToggle = { snoozeEnabled = it },
                        valueText = if (snoozeEnabled) "$snoozeDurationMinutes minutes" else "Disabled",
                        onClick = { currentSubScreen = "snooze" }
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Alert Style Selector with full field clickability
                    Box(modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = com.example.data.model.ReminderAlertLevel.label(alertLevel),
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Alert Display Style") },
                            trailingIcon = {
                                Icon(Icons.Default.ArrowDropDown, contentDescription = "Select Alert Style")
                            },
                            modifier = Modifier.fillMaxWidth().testTag("reminder_alert_level_picker")
                        )
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .clickable { alertLevelExpanded = true }
                        )
                        DropdownMenu(expanded = alertLevelExpanded, onDismissRequest = { alertLevelExpanded = false }) {
                            listOf(
                                com.example.data.model.ReminderAlertLevel.NORMAL to "Standard Alert",
                                com.example.data.model.ReminderAlertLevel.HIGH_ALERT to "High Alert (Full Screen)"
                            ).forEach { (level, label) ->
                                DropdownMenuItem(
                                    text = { Text(label) },
                                    onClick = {
                                        alertLevel = level
                                        alertLevelExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Notes Input
                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text("Notes") },
                        placeholder = { Text("Add notes or details...") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 2,
                        maxLines = 4
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    HashtagPickerField(
                        selectedHashtags = hashtags,
                        onHashtagsChange = { hashtags = it },
                        availableHashtags = availableHashtags,
                        testTag = "reminder_hashtag_picker"
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Link to Task Section with full field clickability
                    Box(modifier = Modifier.fillMaxWidth()) {
                        val linkedTaskObj = tasks.find { it.id == selectedTaskId }
                        OutlinedTextField(
                            value = if (linkedTaskObj != null) "Task: ${linkedTaskObj.title}" else "Independent Reminder (No Task Linked)",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Task Link (Optional)") },
                            leadingIcon = {
                                Icon(
                                    imageVector = if (linkedTaskObj != null) Icons.Default.TaskAlt else Icons.Default.Notifications,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            },
                            trailingIcon = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    if (selectedTaskId.isNotBlank()) {
                                        IconButton(onClick = { selectedTaskId = "" }) {
                                            Icon(Icons.Default.Close, contentDescription = "Unlink Task", modifier = Modifier.size(16.dp))
                                        }
                                    }
                                    Icon(Icons.Default.ArrowDropDown, contentDescription = "Select Task")
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .clickable { taskPickerExpanded = true }
                        )
                        DropdownMenu(
                            expanded = taskPickerExpanded,
                            onDismissRequest = { taskPickerExpanded = false },
                            modifier = Modifier.fillMaxWidth(0.9f)
                        ) {
                            DropdownMenuItem(
                                text = { Text("None (Independent Reminder)", fontWeight = FontWeight.Bold) },
                                onClick = {
                                    selectedTaskId = ""
                                    taskPickerExpanded = false
                                }
                            )
                            if (tasks.isNotEmpty()) {
                                Divider()
                                tasks.take(15).forEach { t ->
                                    DropdownMenuItem(
                                        text = {
                                            Column {
                                                Text(t.title, maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
                                                if (t.notes.isNotBlank()) {
                                                    Text(t.notes, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
                                                }
                                            }
                                        },
                                        onClick = {
                                            selectedTaskId = t.id
                                            if (title.isBlank()) title = t.title
                                            taskPickerExpanded = false
                                        }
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

@Composable
fun LifeMaxxingDialogScaffold(
    title: String,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
    confirmText: String,
    onDelete: (() -> Unit)? = null,
    onReset: (() -> Unit)? = null,
    isConfirmEnabled: Boolean = true,
    content: @Composable () -> Unit
) {
    val extended = LocalExtendedColors.current

    val density = LocalDensity.current
    val isImeVisible = WindowInsets.ime.getBottom(density) > 0
    val bottomInsets = if (isImeVisible) WindowInsets.ime else WindowInsets.navigationBars

    // No Dialog wrapper, so it renders inline in the main Box
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Header
            AppTopBar(
                title = title,
                onBack = onDismiss,
                actions = {
                    if (onReset != null) {
                        androidx.compose.material3.TextButton(
                            onClick = onReset,
                            modifier = Modifier.padding(end = 8.dp).testTag("dialog_reset_button")
                        ) {
                            Text(
                                text = "Clear",
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp
                            )
                        }
                    }
                }
            )

            // Scrollable Content
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 20.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    content()
                    Spacer(modifier = Modifier.height(20.dp))
                }

                // Sticky Footer - seamless with mobile navigation bar, occupying exact same area as bottom nav bar
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .windowInsetsPadding(bottomInsets)
                    ) {
                        androidx.compose.material3.HorizontalDivider(
                            color = extended.line,
                            thickness = 0.5.dp
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedButton(
                                onClick = onDismiss,
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.onSurfaceVariant),
                                border = androidx.compose.foundation.BorderStroke(1.dp, extended.line),
                                modifier = Modifier.weight(1f).height(48.dp).testTag("dialog_cancel_button")
                            ) {
                                Text("Cancel", fontWeight = FontWeight.Bold, maxLines = 1)
                            }

                            Button(
                                onClick = onConfirm,
                                enabled = isConfirmEnabled,
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = MaterialTheme.colorScheme.onPrimary,
                                    disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                                    disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                                ),
                                modifier = Modifier.weight(1f).height(48.dp).testTag("dialog_confirm_button")
                            ) {
                                Text(confirmText, fontWeight = FontWeight.Bold, maxLines = 1)
                            }
                        }
                    }
                }
            }
        }
    }

@Composable
fun AlarmOptionRow(
    title: String,
    enabled: Boolean,
    onToggle: (Boolean) -> Unit,
    valueText: String,
    onClick: () -> Unit
) {
    val extended = LocalExtendedColors.current
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        border = androidx.compose.foundation.BorderStroke(1.dp, extended.line)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = valueText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (enabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            androidx.compose.material3.Switch(
                checked = enabled,
                onCheckedChange = onToggle,
                modifier = Modifier.testTag("toggle_${title.lowercase().replace(' ', '_')}")
            )
        }
    }
}

@Composable
fun AlarmSoundSelectionScreen(
    currentUri: String,
    currentName: String,
    isDisabled: Boolean,
    customSounds: List<CustomSound>,
    onDismiss: () -> Unit,
    onConfirm: (String, String) -> Unit
) {
    val context = LocalContext.current
    var selectedUri by remember { mutableStateOf(currentUri) }
    var selectedName by remember { mutableStateOf(currentName) }
    var hasChanged by remember { mutableStateOf(false) }
    var playingPreviewUri by remember { mutableStateOf<String?>(null) }

    androidx.compose.runtime.DisposableEffect(Unit) {
        onDispose {
            com.example.util.SoundLibraryManager.stopPreview()
        }
    }

    LifeMaxxingDialogScaffold(
        title = "Alarm Sound",
        onDismiss = {
            com.example.util.SoundLibraryManager.stopPreview()
            onDismiss()
        },
        onConfirm = {
            com.example.util.SoundLibraryManager.stopPreview()
            onConfirm(selectedUri, selectedName)
        },
        confirmText = "OK",
        isConfirmEnabled = true,
        onReset = null
    ) {
        if (isDisabled) {
            Surface(
                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.3f),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = "Sound is currently disabled on this reminder. Setting a sound here will apply when Sound is re-enabled.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    modifier = Modifier.padding(10.dp)
                )
            }
        }

        val options = listOf(
            "" to "Default Notification Tone",
            "alarm" to "High Urgency Alarm Tone",
            "ringtone" to "Musical Ringtone"
        )

        options.forEach { (uri, name) ->
            val isSelected = selectedUri == uri
            val isPlayingThis = playingPreviewUri == uri && com.example.util.SoundLibraryManager.isPlaying()

            AppRadioOptionCard(
                selected = isSelected,
                title = name,
                onClick = {
                    selectedUri = uri
                    selectedName = name
                    hasChanged = true
                },
                trailingContent = {
                    IconButton(
                        onClick = {
                            if (isPlayingThis) {
                                com.example.util.SoundLibraryManager.stopPreview()
                                playingPreviewUri = null
                            } else {
                                com.example.util.SoundLibraryManager.playPreview(context, uri) {
                                    playingPreviewUri = null
                                }
                                playingPreviewUri = uri
                            }
                        },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = if (isPlayingThis) Icons.Default.Stop else Icons.Default.PlayArrow,
                            contentDescription = if (isPlayingThis) "Stop Preview" else "Play Preview",
                            tint = if (isPlayingThis) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            )
            Spacer(modifier = Modifier.height(6.dp))
        }

        if (customSounds.isNotEmpty()) {
            Spacer(modifier = Modifier.height(8.dp))
            Text("Custom Sounds", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.height(4.dp))
            customSounds.forEach { cs ->
                val isSelected = selectedUri == cs.filePath
                val isPlayingThis = playingPreviewUri == cs.filePath && com.example.util.SoundLibraryManager.isPlaying()

                AppRadioOptionCard(
                    selected = isSelected,
                    title = cs.name,
                    onClick = {
                        selectedUri = cs.filePath
                        selectedName = cs.name
                        hasChanged = true
                    },
                    trailingContent = {
                        IconButton(
                            onClick = {
                                if (isPlayingThis) {
                                    com.example.util.SoundLibraryManager.stopPreview()
                                    playingPreviewUri = null
                                } else {
                                    com.example.util.SoundLibraryManager.playPreview(context, cs.filePath) {
                                        playingPreviewUri = null
                                    }
                                    playingPreviewUri = cs.filePath
                                }
                            },
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                imageVector = if (isPlayingThis) Icons.Default.Stop else Icons.Default.PlayArrow,
                                contentDescription = if (isPlayingThis) "Stop Preview" else "Play Preview",
                                tint = if (isPlayingThis) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                )
                Spacer(modifier = Modifier.height(6.dp))
            }
        }
    }
}

@Composable
fun VibrationSelectionScreen(
    currentPattern: String,
    isDisabled: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    val context = LocalContext.current
    var selectedPattern by remember { mutableStateOf(currentPattern) }
    var hasChanged by remember { mutableStateOf(false) }

    LifeMaxxingDialogScaffold(
        title = "Vibration Pattern",
        onDismiss = onDismiss,
        onConfirm = {
            onConfirm(selectedPattern)
        },
        confirmText = "OK",
        isConfirmEnabled = true,
        onReset = null
    ) {
        if (isDisabled) {
            Surface(
                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.3f),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = "Vibration is currently disabled on this reminder. Setting a pattern here will apply when Vibration is re-enabled.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    modifier = Modifier.padding(10.dp)
                )
            }
        }

        val patterns = listOf("Short", "Long", "Heartbeat", "Tick-tock", "Double")
        patterns.forEach { pattern ->
            val isSelected = selectedPattern.equals(pattern, ignoreCase = true)
            AppRadioOptionCard(
                selected = isSelected,
                title = pattern,
                onClick = {
                    selectedPattern = pattern
                    hasChanged = true
                    com.example.util.VibrationHelper.vibratePattern(context, pattern)
                }
            )
            Spacer(modifier = Modifier.height(6.dp))
        }
    }
}

@Composable
fun SnoozeSelectionScreen(
    currentMinutes: Int,
    isDisabled: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (Int) -> Unit
) {
    val presetOptions = listOf(5, 10, 15, 30, 45, 60)
    var selectedMinutes by remember { mutableStateOf(currentMinutes) }
    var isCustom by remember { mutableStateOf(!presetOptions.contains(currentMinutes)) }
    var customInput by remember { mutableStateOf(if (!presetOptions.contains(currentMinutes)) currentMinutes.toString() else "") }
    var hasChanged by remember { mutableStateOf(false) }

    LifeMaxxingDialogScaffold(
        title = "Snooze Duration",
        onDismiss = onDismiss,
        onConfirm = {
            val finalMin = if (isCustom) (customInput.toIntOrNull() ?: 5) else selectedMinutes
            onConfirm(finalMin)
        },
        confirmText = "OK",
        isConfirmEnabled = !isCustom || customInput.toIntOrNull() != null,
        onReset = null
    ) {
        if (isDisabled) {
            Surface(
                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.3f),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = "Snooze is currently disabled on the reminder. You can still set your preferred snooze duration below; it will apply when Snooze is re-enabled.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }

        presetOptions.forEach { min ->
            val isSelected = !isCustom && selectedMinutes == min
            AppRadioOptionCard(
                selected = isSelected,
                title = "$min minutes",
                onClick = {
                    selectedMinutes = min
                    isCustom = false
                    hasChanged = true
                }
            )
            Spacer(modifier = Modifier.height(6.dp))
        }

        val isCustomSelected = isCustom
        AppRadioOptionCard(
            selected = isCustomSelected,
            title = "Custom duration",
            onClick = {
                isCustom = true
                hasChanged = true
            }
        )

        if (isCustom) {
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = customInput,
                onValueChange = {
                    if (it.all { char -> char.isDigit() }) {
                        customInput = it
                        hasChanged = true
                    }
                },
                label = { Text("Custom Minutes") },
                placeholder = { Text("e.g. 20") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
        }
    }
}
