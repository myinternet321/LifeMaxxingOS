package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckBox
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.TrackChanges
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.DateUtils
import com.example.data.model.Area
import com.example.data.model.Goal
import com.example.data.model.Habit
import com.example.data.model.HabitLog
import com.example.data.model.Reminder
import com.example.data.model.ScheduleEvent
import com.example.data.model.Task
import com.example.ui.components.AppCircularIconButton
import com.example.ui.components.AppIcons
import com.example.ui.components.AppSegmentedTabItem
import com.example.ui.components.AppSegmentedTabs
import com.example.ui.components.AppTabContent
import com.example.ui.components.AppTopBar
import com.example.ui.components.AreaIcon
import com.example.ui.components.CircularButtonStyle
import com.example.ui.components.CompactInteractiveTarget
import com.example.ui.components.LucideIcons
import com.example.ui.theme.AppShapes
import com.example.ui.theme.AppThemeTokens
import com.example.ui.theme.AppThemeTypography
import com.example.util.HashtagUtils

private enum class AreaWorkspaceTab(val label: String) {
    OVERVIEW("Overview"),
    ITEMS("Items"),
    ACTIVITY("Activity")
}

private enum class AreaItemFilter(val label: String) {
    ALL("All"),
    TASKS("Tasks"),
    HABITS("Habits"),
    GOALS("Goals"),
    REMINDERS("Reminders")
}

private data class AreaActivityRecord(
    val id: String,
    val title: String,
    val typeLabel: String,
    val date: String,
    val icon: ImageVector
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AreaWorkspaceScreen(
    areaId: String,
    areas: List<Area>,
    tasks: List<Task>,
    habits: List<Habit>,
    habitLogs: List<HabitLog>,
    goals: List<Goal>,
    areaScore: Int,
    onBack: () -> Unit,
    onNewTaskInArea: (String) -> Unit,
    onToggleTask: (String) -> Unit,
    onToggleHabitToday: (String) -> Unit,
    reminders: List<Reminder> = emptyList(),
    events: List<ScheduleEvent> = emptyList(),
    onNavigate: (String) -> Unit = {},
    onOpenTask: ((Task) -> Unit)? = null,
    onOpenHabit: ((Habit) -> Unit)? = null,
    onOpenGoal: ((Goal) -> Unit)? = null,
    onOpenReminder: ((Reminder) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val s = AppThemeTokens.semantic
    val typo = AppThemeTypography.typography
    val area = areas.find { it.id == areaId } ?: Area(areaId, areaId, "spark", 1, true)
    val today = remember { DateUtils.today() }

    val areaTasks = remember(tasks, areaId) { tasks.filter { it.cat == areaId } }
    val areaHabits = remember(habits, areaId) { habits.filter { it.cat == areaId } }
    val areaGoals = remember(goals, areaId) { goals.filter { it.cat == areaId } }
    val areaReminders = remember(reminders, areaId) { reminders.filter { it.cat == areaId } }
    val areaEvents = remember(events, areaId) { events.filter { it.cat == areaId } }

    val areaTags = remember(areaTasks, areaHabits, areaGoals, areaReminders) {
        buildSet {
            areaTasks.forEach { it.hashtags.forEach { t -> HashtagUtils.normalize(t).takeIf(String::isNotBlank)?.let(::add) } }
            areaHabits.forEach { it.hashtags.forEach { t -> HashtagUtils.normalize(t).takeIf(String::isNotBlank)?.let(::add) } }
            areaGoals.forEach { it.hashtags.forEach { t -> HashtagUtils.normalize(t).takeIf(String::isNotBlank)?.let(::add) } }
            areaReminders.forEach { it.hashtags.forEach { t -> HashtagUtils.normalize(t).takeIf(String::isNotBlank)?.let(::add) } }
        }.toList().sorted()
    }

    var selectedTab by remember { mutableStateOf(AreaWorkspaceTab.OVERVIEW) }
    var itemFilter by remember { mutableStateOf(AreaItemFilter.ALL) }
    var selectedTags by remember { mutableStateOf<Set<String>>(emptySet()) }

    val filteredTasks = remember(areaTasks, selectedTags) {
        if (selectedTags.isEmpty()) areaTasks
        else areaTasks.filter { it.hashtags.any { t -> HashtagUtils.normalize(t) in selectedTags } }
    }
    val filteredHabits = remember(areaHabits, selectedTags) {
        if (selectedTags.isEmpty()) areaHabits
        else areaHabits.filter { it.hashtags.any { t -> HashtagUtils.normalize(t) in selectedTags } }
    }
    val filteredGoals = remember(areaGoals, selectedTags) {
        if (selectedTags.isEmpty()) areaGoals
        else areaGoals.filter { it.hashtags.any { t -> HashtagUtils.normalize(t) in selectedTags } }
    }
    val filteredReminders = remember(areaReminders, selectedTags) {
        if (selectedTags.isEmpty()) areaReminders
        else areaReminders.filter { it.hashtags.any { t -> HashtagUtils.normalize(t) in selectedTags } }
    }

    val activityRecords = remember(areaTasks, areaHabits, habitLogs, areaEvents, areaReminders) {
        val habitNameMap = areaHabits.associateBy({ it.id }, { it.name })
        buildList {
            areaTasks.filter { it.done }.forEach { t ->
                add(AreaActivityRecord("t_${t.id}", t.title, "Task completed", t.date.ifBlank { today }, Icons.Default.CheckBox))
            }
            habitLogs.filter { it.habitId in habitNameMap }.forEach { log ->
                add(AreaActivityRecord("hl_${log.id}", habitNameMap[log.habitId] ?: "Habit", "Habit logged", log.date, Icons.Default.FitnessCenter))
            }
            areaEvents.forEach { ev ->
                add(AreaActivityRecord("ev_${ev.id}", ev.title, "Time block", ev.date, LucideIcons.Calendar))
            }
            areaReminders.filter { it.status == "completed" }.forEach { r ->
                add(AreaActivityRecord("r_${r.id}", r.title, "Reminder completed", r.date.ifBlank { today }, Icons.Default.Notifications))
            }
        }.sortedByDescending { it.date }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(s.bg)
    ) {
        AppTopBar(
            title = area.name,
            subtitle = "Life area",
            onBack = onBack,
            actions = {
                AppCircularIconButton(
                    icon = AppIcons.Add,
                    contentDescription = "Add Task",
                    onClick = { onNewTaskInArea(area.id) },
                    style = CircularButtonStyle.Tinted,
                    modifier = Modifier.testTag("add_task_in_area_button")
                )
            }
        )

        AppSegmentedTabs(
            tabs = AreaWorkspaceTab.values().map { AppSegmentedTabItem(key = it, label = it.label) },
            selectedKey = selectedTab,
            onSelect = { selectedTab = it },
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        )

        AppTabContent(
            tabKeys = AreaWorkspaceTab.values().toList(),
            selectedKey = selectedTab,
            onSelect = { selectedTab = it },
            label = "area_workspace_tab_transition",
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) { activeTab ->
            when (activeTab) {
                AreaWorkspaceTab.OVERVIEW -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = AppThemeTokens.Grid.DockClearance),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Area Score Hero Card
                        item {
                            Surface(
                                shape = AppShapes.Card,
                                color = s.surface,
                                border = BorderStroke(1.dp, s.border),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(IntrinsicSize.Min)
                                        .padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(AppShapes.Control)
                                            .background(s.primarySoft),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        AreaIcon(
                                            iconName = area.icon,
                                            modifier = Modifier.size(22.dp),
                                            tint = s.primary
                                        )
                                    }

                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = "Area score",
                                            style = typo.supportingText,
                                            color = s.muted
                                        )
                                        Text(
                                            text = "$areaScore%",
                                            style = typo.headlineMedium,
                                            color = s.ink
                                        )
                                        LinearProgressIndicator(
                                            progress = { (areaScore / 100f).coerceIn(0f, 1f) },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(6.dp)
                                                .clip(AppShapes.Full),
                                            color = s.primary,
                                            trackColor = s.heroTrack
                                        )
                                    }

                                    Box(
                                        modifier = Modifier
                                            .width(1.dp)
                                            .fillMaxHeight()
                                            .background(s.divider)
                                    )

                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        AreaInlineCount(count = areaGoals.size, singular = "goal", plural = "goals")
                                        AreaInlineCount(count = areaHabits.size, singular = "habit", plural = "habits")
                                    }
                                }
                            }
                        }

                        // Goal progress card
                        item {
                            AreaSectionCard(title = "Goal progress") {
                                if (areaGoals.isEmpty()) {
                                    Text("No goals yet", style = typo.supportingText, color = s.muted)
                                } else {
                                    areaGoals.take(3).forEachIndexed { idx, g ->
                                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = g.title,
                                                    style = typo.cardTitle.copy(fontSize = 14.sp, fontWeight = FontWeight.Medium),
                                                    color = s.ink,
                                                    maxLines = 2,
                                                    overflow = TextOverflow.Ellipsis,
                                                    modifier = Modifier.weight(1f)
                                                )
                                                Spacer(Modifier.width(8.dp))
                                                Text(
                                                    text = "${g.progress}%",
                                                    style = typo.cardTitle.copy(fontSize = 14.sp, fontWeight = FontWeight.Medium),
                                                    color = s.primary
                                                )
                                            }
                                            LinearProgressIndicator(
                                                progress = { (g.progress / 100f).coerceIn(0f, 1f) },
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(6.dp)
                                                    .clip(AppShapes.Full),
                                                color = s.primary,
                                                trackColor = s.heroTrack
                                            )
                                        }
                                        if (idx < minOf(areaGoals.size, 3) - 1) {
                                            HorizontalDivider(thickness = 1.dp, color = s.divider)
                                        }
                                    }
                                }
                            }
                        }

                        // Habit rhythm card
                        item {
                            AreaSectionCard(title = "Habit rhythm") {
                                if (areaHabits.isEmpty()) {
                                    Text("No habits yet", style = typo.supportingText, color = s.muted)
                                } else {
                                    areaHabits.take(3).forEachIndexed { idx, h ->
                                        val isDoneToday = habitLogs.any { it.habitId == h.id && it.date == today }
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(
                                                modifier = Modifier.weight(1f),
                                                verticalArrangement = Arrangement.spacedBy(2.dp)
                                            ) {
                                                Text(
                                                    text = h.name,
                                                    style = typo.cardTitle.copy(fontSize = 14.sp, fontWeight = FontWeight.Medium),
                                                    color = s.ink,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    text = "Target: ${h.target} ${h.unit}",
                                                    style = typo.supportingText,
                                                    color = s.muted
                                                )
                                            }
                                            Spacer(Modifier.width(8.dp))
                                            AreaStatusPill(
                                                label = if (isDoneToday) "Completed" else "Check in",
                                                isPositive = isDoneToday,
                                                onClick = { onToggleHabitToday(h.id) }
                                            )
                                        }
                                        if (idx < minOf(areaHabits.size, 3) - 1) {
                                            HorizontalDivider(thickness = 1.dp, color = s.divider)
                                        }
                                    }
                                }
                            }
                        }

                        // Task preview card
                        item {
                            AreaSectionCard(title = "Task preview") {
                                if (areaTasks.isEmpty()) {
                                    Text("No tasks yet", style = typo.supportingText, color = s.muted)
                                } else {
                                    areaTasks.take(3).forEachIndexed { idx, t ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            AreaTaskCheckbox(checked = t.done, onToggle = { onToggleTask(t.id) })
                                            Text(
                                                text = t.title,
                                                style = typo.cardTitle.copy(fontSize = 14.sp, fontWeight = FontWeight.Medium),
                                                color = s.ink,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f)
                                            )
                                            AreaStatusPill(
                                                label = if (t.done) "Completed" else "Done",
                                                isPositive = t.done,
                                                onClick = { onToggleTask(t.id) }
                                            )
                                        }
                                        if (idx < minOf(areaTasks.size, 3) - 1) {
                                            HorizontalDivider(thickness = 1.dp, color = s.divider)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                AreaWorkspaceTab.ITEMS -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = AppThemeTokens.Grid.DockClearance),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Type filter pills
                        item {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                AreaItemFilter.values().forEach { filter ->
                                    val selected = itemFilter == filter
                                    Surface(
                                        onClick = { itemFilter = filter },
                                        shape = AppShapes.Pill,
                                        color = if (selected) s.primarySoft else s.surface,
                                        border = BorderStroke(
                                            width = if (selected) 1.5.dp else 1.dp,
                                            color = if (selected) s.primary else s.border
                                        )
                                    ) {
                                        Text(
                                            text = filter.label,
                                            style = typo.supportingText.copy(
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Medium
                                            ),
                                            color = if (selected) s.primaryInk else s.ink2,
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                        )
                                    }
                                }
                            }
                        }

                        // Compact Tag Filter control (opens searchable multi-select bottom sheet)
                        if (areaTags.isNotEmpty()) {
                            item {
                                com.example.ui.components.AppTagFilter(
                                    availableTags = areaTags,
                                    selectedTags = selectedTags,
                                    onApplyTags = { selectedTags = it }
                                )
                            }
                        }

                        when (itemFilter) {
                            AreaItemFilter.ALL -> {
                                val hasAny = filteredTasks.isNotEmpty() || filteredGoals.isNotEmpty() ||
                                    filteredHabits.isNotEmpty() || filteredReminders.isNotEmpty()

                                if (!hasAny) {
                                    item {
                                        AreaEmptyState(
                                            icon = LucideIcons.Folder,
                                            title = "No items in this area",
                                            subtitle = if (selectedTags.isNotEmpty()) {
                                                "No items match the selected tags."
                                            } else {
                                                "Items associated with ${area.name} will appear here."
                                            }
                                        )
                                    }
                                } else {
                                    if (filteredTasks.isNotEmpty()) {
                                        item {
                                            AreaItemsGroupCard(
                                                icon = Icons.Default.CheckBox,
                                                title = "Tasks",
                                                actionLabel = "View all",
                                                onAction = { itemFilter = AreaItemFilter.TASKS }
                                            ) {
                                                filteredTasks.take(3).forEachIndexed { idx, t ->
                                                    AreaTaskRowContent(
                                                        task = t,
                                                        onToggle = { onToggleTask(t.id) },
                                                        onClick = { onOpenTask?.invoke(t) }
                                                    )
                                                    if (idx < minOf(filteredTasks.size, 3) - 1) {
                                                        HorizontalDivider(thickness = 1.dp, color = s.divider)
                                                    }
                                                }
                                            }
                                        }
                                    }

                                    if (filteredGoals.isNotEmpty()) {
                                        item {
                                            AreaItemsGroupCard(
                                                icon = Icons.Default.TrackChanges,
                                                title = "Goals",
                                                actionLabel = "View all",
                                                onAction = { itemFilter = AreaItemFilter.GOALS }
                                            ) {
                                                filteredGoals.take(3).forEachIndexed { idx, g ->
                                                    AreaGoalRowContent(
                                                        goal = g,
                                                        onClick = { onOpenGoal?.invoke(g) }
                                                    )
                                                    if (idx < minOf(filteredGoals.size, 3) - 1) {
                                                        HorizontalDivider(thickness = 1.dp, color = s.divider)
                                                    }
                                                }
                                            }
                                        }
                                    }

                                    if (filteredHabits.isNotEmpty()) {
                                        item {
                                            AreaItemsGroupCard(
                                                icon = Icons.Default.FitnessCenter,
                                                title = "Habits",
                                                actionLabel = "View all",
                                                onAction = { itemFilter = AreaItemFilter.HABITS }
                                            ) {
                                                filteredHabits.take(3).forEachIndexed { idx, h ->
                                                    val isDoneToday = habitLogs.any { it.habitId == h.id && it.date == today }
                                                    AreaHabitRowContent(
                                                        habit = h,
                                                        isDoneToday = isDoneToday,
                                                        onToggleToday = { onToggleHabitToday(h.id) },
                                                        onClick = { onOpenHabit?.invoke(h) }
                                                    )
                                                    if (idx < minOf(filteredHabits.size, 3) - 1) {
                                                        HorizontalDivider(thickness = 1.dp, color = s.divider)
                                                    }
                                                }
                                            }
                                        }
                                    }

                                    if (filteredReminders.isNotEmpty()) {
                                        item {
                                            AreaItemsGroupCard(
                                                icon = Icons.Default.Notifications,
                                                title = "Reminders",
                                                actionLabel = "View all",
                                                onAction = { itemFilter = AreaItemFilter.REMINDERS }
                                            ) {
                                                filteredReminders.take(3).forEachIndexed { idx, r ->
                                                    AreaReminderRowContent(
                                                        reminder = r,
                                                        onClick = { onOpenReminder?.invoke(r) }
                                                    )
                                                    if (idx < minOf(filteredReminders.size, 3) - 1) {
                                                        HorizontalDivider(thickness = 1.dp, color = s.divider)
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            // DIRECT MODE: Tasks
                            AreaItemFilter.TASKS -> {
                                if (filteredTasks.isEmpty()) {
                                    item {
                                        AreaEmptyState(
                                            icon = Icons.Default.CheckBox,
                                            title = "No tasks in this area",
                                            subtitle = "Tasks associated with this area will appear here."
                                        )
                                    }
                                } else {
                                    items(filteredTasks, key = { it.id }) { t ->
                                        Surface(
                                            onClick = { onOpenTask?.invoke(t) },
                                            shape = AppShapes.Card,
                                            color = s.surface,
                                            border = BorderStroke(1.dp, s.border),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Box(modifier = Modifier.padding(14.dp)) {
                                                AreaTaskRowContent(
                                                    task = t,
                                                    onToggle = { onToggleTask(t.id) },
                                                    onClick = null
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            // DIRECT MODE: Habits
                            AreaItemFilter.HABITS -> {
                                if (filteredHabits.isEmpty()) {
                                    item {
                                        AreaEmptyState(
                                            icon = Icons.Default.FitnessCenter,
                                            title = "No habits in this area",
                                            subtitle = "Habits associated with this area will appear here."
                                        )
                                    }
                                } else {
                                    items(filteredHabits, key = { it.id }) { h ->
                                        val isDoneToday = habitLogs.any { it.habitId == h.id && it.date == today }
                                        Surface(
                                            onClick = { onOpenHabit?.invoke(h) },
                                            shape = AppShapes.Card,
                                            color = s.surface,
                                            border = BorderStroke(1.dp, s.border),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Box(modifier = Modifier.padding(14.dp)) {
                                                AreaHabitRowContent(
                                                    habit = h,
                                                    isDoneToday = isDoneToday,
                                                    onToggleToday = { onToggleHabitToday(h.id) },
                                                    onClick = null
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            // DIRECT MODE: Goals
                            AreaItemFilter.GOALS -> {
                                if (filteredGoals.isEmpty()) {
                                    item {
                                        AreaEmptyState(
                                            icon = Icons.Default.TrackChanges,
                                            title = "No goals in this area",
                                            subtitle = "Goals associated with this area will appear here."
                                        )
                                    }
                                } else {
                                    items(filteredGoals, key = { it.id }) { g ->
                                        Surface(
                                            onClick = { onOpenGoal?.invoke(g) },
                                            shape = AppShapes.Card,
                                            color = s.surface,
                                            border = BorderStroke(1.dp, s.border),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Box(modifier = Modifier.padding(14.dp)) {
                                                AreaGoalRowContent(
                                                    goal = g,
                                                    onClick = null
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            // DIRECT MODE: Reminders
                            AreaItemFilter.REMINDERS -> {
                                if (filteredReminders.isEmpty()) {
                                    item {
                                        AreaEmptyState(
                                            icon = Icons.Default.Notifications,
                                            title = "No reminders in this area",
                                            subtitle = "Reminders associated with this area will appear here."
                                        )
                                    }
                                } else {
                                    items(filteredReminders, key = { it.id }) { r ->
                                        Surface(
                                            onClick = { onOpenReminder?.invoke(r) },
                                            shape = AppShapes.Card,
                                            color = s.surface,
                                            border = BorderStroke(1.dp, s.border),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Box(modifier = Modifier.padding(14.dp)) {
                                                AreaReminderRowContent(
                                                    reminder = r,
                                                    onClick = null
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                AreaWorkspaceTab.ACTIVITY -> {
                    if (activityRecords.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = LucideIcons.Calendar,
                                    contentDescription = null,
                                    tint = s.muted,
                                    modifier = Modifier.size(36.dp)
                                )
                                Text(
                                    text = "No recorded activity yet",
                                    style = typo.subsectionHeading,
                                    color = s.ink,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = "Activity appears here when it's recorded for this life area.",
                                    style = typo.supportingText,
                                    color = s.muted,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = AppThemeTokens.Grid.DockClearance),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(activityRecords, key = { it.id }) { rec ->
                                Surface(
                                    shape = AppShapes.Card,
                                    color = s.surface,
                                    border = BorderStroke(1.dp, s.border),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(34.dp)
                                                .clip(AppShapes.TileIcon)
                                                .background(s.primarySoft),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = rec.icon,
                                                contentDescription = null,
                                                tint = s.primaryInk,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = rec.title,
                                                style = typo.cardTitle.copy(fontSize = 14.sp, fontWeight = FontWeight.Medium),
                                                color = s.ink,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = "${rec.typeLabel} · ${DateUtils.formatDate(rec.date)}",
                                                style = typo.supportingText,
                                                color = s.muted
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
}

@Composable
private fun AreaInlineCount(count: Int, singular: String, plural: String) {
    val s = AppThemeTokens.semantic
    val typo = AppThemeTypography.typography
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = count.toString(),
            style = typo.subsectionHeading,
            color = s.ink
        )
        Text(
            text = if (count == 1) singular else plural,
            style = typo.supportingText,
            color = s.muted
        )
    }
}

@Composable
private fun AreaSectionCard(
    title: String,
    content: @Composable () -> Unit
) {
    val s = AppThemeTokens.semantic
    val typo = AppThemeTypography.typography
    Surface(
        shape = AppShapes.Card,
        color = s.surface,
        border = BorderStroke(1.dp, s.border),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = title,
                style = typo.subsectionHeading,
                color = s.ink,
                modifier = Modifier.semantics { heading() }
            )
            content()
        }
    }
}

@Composable
private fun AreaItemsGroupCard(
    icon: ImageVector,
    title: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    footerLabel: String? = null,
    onFooterClick: (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    val s = AppThemeTokens.semantic
    val typo = AppThemeTypography.typography
    Surface(
        shape = AppShapes.Card,
        color = s.surface,
        border = BorderStroke(1.dp, s.border),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = s.ink2,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = title,
                            style = typo.subsectionHeading,
                            color = s.ink,
                            modifier = Modifier.semantics { heading() }
                        )
                    }
                    if (actionLabel != null && onAction != null) {
                        CompactInteractiveTarget(onClick = onAction) {
                            Text(
                                text = actionLabel,
                                style = typo.supportingText.copy(fontSize = 13.sp, fontWeight = FontWeight.Medium),
                                color = s.primary
                            )
                        }
                    }
                }
                content()
            }
            if (footerLabel != null && onFooterClick != null) {
                HorizontalDivider(thickness = 1.dp, color = s.divider)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .clickable(role = Role.Button, onClick = onFooterClick)
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = footerLabel,
                        style = typo.cardTitle.copy(fontSize = 14.sp, fontWeight = FontWeight.Medium),
                        color = s.ink
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = s.muted,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun AreaTaskCheckbox(checked: Boolean, onToggle: () -> Unit) {
    val s = AppThemeTokens.semantic
    val shape = RoundedCornerShape(6.dp)
    CompactInteractiveTarget(onClick = onToggle, role = Role.Checkbox, selected = checked) {
        Box(
            modifier = Modifier
                .size(20.dp)
                .clip(shape)
                .background(if (checked) s.primary else Color.Transparent)
                .then(if (!checked) Modifier.border(1.5.dp, s.borderStrong, shape) else Modifier),
            contentAlignment = Alignment.Center
        ) {
            if (checked) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    tint = s.onPrimary,
                    modifier = Modifier.size(13.dp)
                )
            }
        }
    }
}

@Composable
private fun AreaEmptyState(
    icon: ImageVector,
    title: String,
    subtitle: String
) {
    val s = AppThemeTokens.semantic
    val typo = AppThemeTypography.typography
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = s.muted,
            modifier = Modifier.size(32.dp)
        )
        Text(
            text = title,
            style = typo.sectionHeading,
            color = s.ink,
            textAlign = TextAlign.Center
        )
        Text(
            text = subtitle,
            style = typo.supportingText,
            color = s.muted,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun AreaTaskRowContent(
    task: Task,
    onToggle: () -> Unit,
    onClick: (() -> Unit)?
) {
    val s = AppThemeTokens.semantic
    val typo = AppThemeTypography.typography
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        AreaTaskCheckbox(checked = task.done, onToggle = onToggle)
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = task.title,
                style = typo.body.copy(fontSize = 14.sp, fontWeight = FontWeight.Normal),
                color = if (task.done) s.muted else s.ink,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            val meta = buildList {
                if (task.date.isNotBlank()) add(DateUtils.formatDate(task.date))
                if (task.done) add("Completed")
            }.joinToString(" · ")
            if (meta.isNotBlank()) {
                Text(text = meta, style = typo.supportingText, color = s.muted)
            }
        }
        AreaStatusPill(
            label = if (task.done) "Undo" else "Done",
            isPositive = task.done,
            onClick = onToggle
        )
    }
}

@Composable
private fun AreaGoalRowContent(
    goal: Goal,
    onClick: (() -> Unit)?
) {
    val s = AppThemeTokens.semantic
    val typo = AppThemeTypography.typography
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = goal.title,
                style = typo.body.copy(fontSize = 14.sp, fontWeight = FontWeight.Normal),
                color = s.ink,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = "${goal.progress}%",
                style = typo.supportingText.copy(fontSize = 13.sp, fontWeight = FontWeight.Medium),
                color = s.primary
            )
        }
        LinearProgressIndicator(
            progress = { (goal.progress / 100f).coerceIn(0f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(AppShapes.Full),
            color = s.primary,
            trackColor = s.heroTrack
        )
    }
}

@Composable
private fun AreaHabitRowContent(
    habit: Habit,
    isDoneToday: Boolean,
    onToggleToday: () -> Unit,
    onClick: (() -> Unit)?
) {
    val s = AppThemeTokens.semantic
    val typo = AppThemeTypography.typography
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = habit.name,
                style = typo.body.copy(fontSize = 14.sp, fontWeight = FontWeight.Normal),
                color = s.ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "Target: ${habit.target} ${habit.unit}",
                style = typo.supportingText,
                color = s.muted
            )
        }
        Spacer(Modifier.width(8.dp))
        AreaStatusPill(
            label = if (isDoneToday) "Completed" else "Check in",
            isPositive = isDoneToday,
            onClick = onToggleToday
        )
    }
}

@Composable
private fun AreaReminderRowContent(
    reminder: Reminder,
    onClick: (() -> Unit)?
) {
    val s = AppThemeTokens.semantic
    val typo = AppThemeTypography.typography
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = reminder.title,
                style = typo.body.copy(fontSize = 14.sp, fontWeight = FontWeight.Normal),
                color = s.ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            val meta = buildList {
                if (reminder.time.isNotBlank()) add(com.example.ui.theme.formatTime(reminder.time))
                if (reminder.date.isNotBlank()) add(DateUtils.formatDate(reminder.date))
            }.joinToString(" · ")
            if (meta.isNotBlank()) {
                Text(text = meta, style = typo.supportingText, color = s.muted)
            }
        }
    }
}

@Composable
private fun AreaStatusPill(
    label: String,
    isPositive: Boolean,
    onClick: () -> Unit
) {
    val s = AppThemeTokens.semantic
    val typo = AppThemeTypography.typography
    CompactInteractiveTarget(onClick = onClick) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .background(if (isPositive) s.goodBg else s.primarySoft)
                .padding(horizontal = 10.dp, vertical = 5.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                style = typo.supportingText.copy(fontWeight = FontWeight.Medium),
                color = if (isPositive) s.goodInk else s.primaryInk,
                maxLines = 1
            )
        }
    }
}
