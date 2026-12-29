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
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.FilterChip
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.widthIn
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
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
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.only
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
        confirmText = "Save",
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
            modifier = Modifier.fillMaxWidth().focusRequester(focusRequester).testTag("task_title_input"),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Area Selector
        Box(modifier = Modifier.fillMaxWidth()) {
            PickerField("Area", activeAreas.find { it.id == cat }?.name ?: cat, AppIcons.Dropdown, onOpen = { areaExpanded = true })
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

        FormFields {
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
            PickerField("Priority", priority, AppIcons.Dropdown, onOpen = { priorityExpanded = true })
            DropdownMenu(expanded = priorityExpanded, onDismissRequest = { priorityExpanded = false }) {
                listOf("Low", "Medium", "High", "Critical").forEach { p ->
                    val dotColor = when (p.lowercase()) {
                        "critical" -> MaterialTheme.colorScheme.error
                        "high" -> MaterialTheme.colorScheme.tertiary
                        "medium" -> MaterialTheme.colorScheme.secondary
                        else -> MaterialTheme.colorScheme.primary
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
        confirmText = "Save",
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
            PickerField("Area", activeAreas.find { it.id == cat }?.name ?: cat, AppIcons.Dropdown, onOpen = { areaExpanded = true })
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
        confirmText = "Save",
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
            PickerField("Area", activeAreas.find { it.id == cat }?.name ?: cat, AppIcons.Dropdown, onOpen = { areaExpanded = true })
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

        FormFields {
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

        FormFields {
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
            PickerField("Status", status, AppIcons.Dropdown, onOpen = { statusExpanded = true })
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
        confirmText = "Save",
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
            PickerField("Area", activeAreas.find { it.id == cat }?.name ?: cat, AppIcons.Dropdown, onOpen = { areaExpanded = true })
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

        FormFields {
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
        confirmText = "Save",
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
            PickerField("Icon", icon, getAreaIcon(icon), onOpen = { iconExpanded = true })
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
            PickerField("Status", if (active) "Active" else "Disabled", AppIcons.Dropdown, onOpen = { statusExpanded = true })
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
                    confirmText = "Save",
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
                    FormFields {
                        // Area Selector with full field clickability
                        Box(modifier = Modifier.weight(1f)) {
                            val areaName = activeAreas.find { it.id == cat }?.name ?: cat
                            PickerField("Area", areaName, AppIcons.Dropdown, onOpen = { areaExpanded = true })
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
                            PickerField("Priority", priority, AppIcons.Dropdown, onOpen = { priorityExpanded = true })
                            DropdownMenu(expanded = priorityExpanded, onDismissRequest = { priorityExpanded = false }) {
                                listOf("Low", "Medium", "High", "Urgent").forEach { p ->
                                    val dotColor = when (p.lowercase()) {
                                        "urgent", "critical" -> MaterialTheme.colorScheme.error
                                        "high" -> MaterialTheme.colorScheme.tertiary
                                        "medium" -> MaterialTheme.colorScheme.secondary
                                        else -> MaterialTheme.colorScheme.primary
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
                    FormFields {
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
                        PickerField("Repeat", repeatLabel, AppIcons.Dropdown, onOpen = { repeatExpanded = true })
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
                        Text("Days", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(modifier = Modifier.height(4.dp))
                        FlowRow(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            listOf("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday").forEachIndexed { index, day ->
                                val dayNum = index + 1
                                val isSelected = customDays.contains(dayNum)
                                FilterChip(
                                    selected = isSelected,
                                    onClick = {
                                        customDays = if (isSelected) {
                                            if (customDays.size > 1) customDays - dayNum else customDays
                                        } else customDays + dayNum
                                    },
                                    label = { Text(day.take(3)) },
                                    modifier = Modifier.semantics { contentDescription = day }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Alarm Controls (Sound, Vibration, Snooze) directly in form without heading
                    AlarmOptionRow(
                        title = "Alarm Sound",
                        enabled = soundEnabled,
                        onToggle = { soundEnabled = it },
                        valueText = soundName.ifBlank { "Default Notification Tone" },
                        onClick = { currentSubScreen = "sound" }
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    AlarmOptionRow(
                        title = "Vibration",
                        enabled = vibrationEnabled,
                        onToggle = { vibrationEnabled = it },
                        valueText = vibrationPattern,
                        onClick = { currentSubScreen = "vibration" }
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    AlarmOptionRow(
                        title = "Snooze",
                        enabled = snoozeEnabled,
                        onToggle = { snoozeEnabled = it },
                        valueText = "$snoozeDurationMinutes minutes",
                        onClick = { currentSubScreen = "snooze" }
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Alert Style Selector with full field clickability
                    Box(modifier = Modifier.fillMaxWidth()) {
                        PickerField(
                            "Alert style", com.example.data.model.ReminderAlertLevel.label(alertLevel), AppIcons.Dropdown,
                            modifier = Modifier.testTag("reminder_alert_level_picker"),
                            onOpen = { alertLevelExpanded = true }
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
                        PickerField(
                            label = "Linked task",
                            value = linkedTaskObj?.title ?: "None",
                            icon = Icons.Default.TaskAlt,
                            onOpen = { taskPickerExpanded = true },
                            onClear = if (selectedTaskId.isNotBlank()) ({ selectedTaskId = "" }) else null
                        )
                        DropdownMenu(
                            expanded = taskPickerExpanded,
                            onDismissRequest = { taskPickerExpanded = false },
                            modifier = Modifier.fillMaxWidth(0.9f)
                        ) {
                            DropdownMenuItem(
                                text = { Text("None", fontWeight = FontWeight.Bold) },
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FormFields(content: @Composable RowScope.() -> Unit) {
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            maxItemsInEachRow = if (maxWidth >= 340.dp * LocalDensity.current.fontScale) 2 else 1,
            horizontalArrangement = Arrangement.spacedBy(com.example.ui.theme.AppThemeTokens.Form.PairedFieldGap),
            verticalArrangement = Arrangement.spacedBy(com.example.ui.theme.AppThemeTokens.Form.FieldSpacing),
            content = content
        )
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
    val s = com.example.ui.theme.AppThemeTokens.semantic
    val typo = com.example.ui.theme.AppThemeTypography.typography

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = s.bg
    ) {
        BoxWithConstraints(
            Modifier.fillMaxSize()
                .windowInsetsPadding(WindowInsets.ime.union(WindowInsets.navigationBars).only(WindowInsetsSides.Bottom))
        ) {
            val shortViewport = maxHeight < 260.dp * LocalDensity.current.fontScale
            val header: @Composable () -> Unit = {
                AppTopBar(title = title, onBack = onDismiss, actions = {
                    if (onReset != null) {
                        TextButton(onClick = onReset, modifier = Modifier.testTag("dialog_reset_button")) {
                            Text("Clear", style = typo.description.copy(fontWeight = FontWeight.SemiBold), color = s.muted)
                        }
                    }
                })
            }
            Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
                if (!shortViewport) header()
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .widthIn(max = 620.dp)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                ) {
                    if (shortViewport) header()
                    Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp)) {
                        AppSurfaceCard(
                            contentPadding = PaddingValues(14.dp),
                            verticalSpacing = 2.dp
                        ) {
                            content()
                        }
                    }
                }
                Surface(
                    color = s.surface,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        androidx.compose.material3.HorizontalDivider(
                            color = s.border,
                            thickness = 1.dp
                        )
                        Row(
                            modifier = Modifier
                                .widthIn(max = 620.dp)
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = if (shortViewport) 4.dp else 10.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Button(
                                onClick = onDismiss,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(com.example.ui.theme.AppThemeTokens.Form.ButtonHeight)
                                    .testTag("dialog_cancel_button"),
                                shape = com.example.ui.theme.AppThemeTokens.Shape.Control,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = s.surface2,
                                    contentColor = s.ink
                                ),
                                border = androidx.compose.foundation.BorderStroke(1.dp, s.border),
                                elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp)
                            ) {
                                Text("Cancel", style = typo.body.copy(fontSize = 15.sp, fontWeight = FontWeight.Medium), maxLines = 1)
                            }

                            Button(
                                onClick = onConfirm,
                                enabled = isConfirmEnabled,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(com.example.ui.theme.AppThemeTokens.Form.ButtonHeight)
                                    .testTag("dialog_confirm_button"),
                                shape = com.example.ui.theme.AppThemeTokens.Shape.Control,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = s.primary,
                                    contentColor = s.onPrimary,
                                    disabledContainerColor = s.primary.copy(alpha = 0.45f),
                                    disabledContentColor = s.onPrimary.copy(alpha = 0.85f)
                                ),
                                elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp)
                            ) {
                                Text(confirmText, style = typo.body.copy(fontSize = 15.sp, fontWeight = FontWeight.Medium), maxLines = 1)
                            }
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
    val s = com.example.ui.theme.AppThemeTokens.semantic
    val typo = com.example.ui.theme.AppThemeTypography.typography
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = com.example.ui.theme.AppThemeTokens.Control.TouchTarget)
                .clickable(onClick = onClick)
                .padding(vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = typo.body.copy(fontSize = 15.sp, fontWeight = FontWeight.Normal),
                    color = if (enabled) s.ink else s.ink.copy(alpha = com.example.ui.theme.AppThemeTokens.State.DisabledContent)
                )
                Text(
                    text = valueText,
                    style = typo.description.copy(fontSize = 13.sp, fontWeight = FontWeight.Normal),
                    color = if (enabled) s.primaryInk else s.muted.copy(alpha = com.example.ui.theme.AppThemeTokens.State.DisabledContent)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            androidx.compose.material3.Switch(
                checked = enabled,
                onCheckedChange = onToggle,
                colors = androidx.compose.material3.SwitchDefaults.colors(
                    checkedThumbColor = s.onPrimary,
                    checkedTrackColor = s.primary,
                    uncheckedThumbColor = s.muted,
                    uncheckedTrackColor = s.surface2,
                    uncheckedBorderColor = s.borderStrong
                ),
                modifier = Modifier.semantics { contentDescription = title }
                    .testTag("toggle_${title.lowercase().replace(' ', '_')}")
            )
        }
        androidx.compose.material3.HorizontalDivider(thickness = 1.dp, color = s.border)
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
        title = "Sound",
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
                    text = "Sound is off. This choice applies when sound is on.",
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
                        modifier = Modifier.size(48.dp)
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
            Text("Custom sounds", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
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
                            modifier = Modifier.size(48.dp)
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
        title = "Vibration",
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
                    text = "Vibration is off. This pattern applies when vibration is on.",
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
        title = "Snooze",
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
                    text = "Snooze is off. This duration applies when snooze is on.",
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
