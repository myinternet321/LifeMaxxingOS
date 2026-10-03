package com.example.ui.screens

import android.view.HapticFeedbackConstants
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FilterAlt
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Search
import com.example.ui.components.AppIcons
import com.example.ui.components.AppCardEditButton
import com.example.ui.components.AppCardDeleteButton
import com.example.ui.components.AppCardContextButton
import com.example.ui.components.AppCardSelectionBadge
import com.example.ui.components.MultiSelectState
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.DateUtils
import com.example.ui.components.AppActiveFiltersSummary
import com.example.ui.components.AppActiveSortSummary
import com.example.ui.components.AppDropdownFilterButton
import com.example.ui.components.AppFilterBar
import com.example.ui.components.AppFilterDrawer
import com.example.ui.components.AppTopBar
import com.example.ui.components.GlobalSortDrawer
import com.example.ui.components.GlobalSortEngine
import com.example.ui.components.GlobalSortState
import com.example.ui.components.SortDirection
import com.example.ui.components.SlidingPillTabControl
import com.example.ui.components.staggeredEntrance
import com.example.ui.components.tactileBounce
import com.example.data.model.Area
import com.example.data.model.Reminder
import com.example.data.model.Task
import com.example.ui.theme.LocalExtendedColors

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun TasksScreen(
    tasks: List<Task>,
    areas: List<Area>,
    reminders: List<Reminder> = emptyList(),
    searchQuery: String,
    areaFilter: String,
    statusFilter: String,
    priorityFilter: String = "all",
    dateFilter: String = "all",
    onSearchChange: (String) -> Unit,
    onAreaFilterChange: (String) -> Unit,
    onStatusFilterChange: (String) -> Unit,
    onPriorityFilterChange: (String) -> Unit = {},
    onDateFilterChange: (String) -> Unit = {},
    sortState: GlobalSortState = GlobalSortState(),
    onSortStateChange: (GlobalSortState) -> Unit = {},
    sortOption: String = "Default",
    onSortOptionChange: (String) -> Unit = {},
    onNewTask: () -> Unit,
    onEditTask: (Task) -> Unit,
    onToggleTask: (String) -> Unit,
    onDeleteTask: (String) -> Unit,
    onAddReminderForTask: (Task) -> Unit = {},
    onOpenReminder: (Reminder) -> Unit = {},
    multiSelectState: MultiSelectState = MultiSelectState(),
    onStartMultiSelect: (String, String) -> Unit = { _, _ -> },
    onToggleSelection: (String) -> Unit = {},
    onToggleSelectAll: ((List<String>) -> Unit)? = null,
    onClearMultiSelect: (() -> Unit)? = null,
    onBack: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val extended = LocalExtendedColors.current
    val view = LocalView.current
    val inSelectionMode = multiSelectState.isActive && multiSelectState.entityType == "tasks"
    val today = DateUtils.today()
    val activeAreas = areas.filter { it.active }
    val areaMap = areas.associateBy { it.id }
    val sortOptions = remember(areas) { GlobalSortEngine.getTaskSortOptions(areas) }
    var showFilterDrawer by remember { mutableStateOf(false) }

    val activeFilterCount = (if (statusFilter != "all") 1 else 0) +
            (if (areaFilter != "all") 1 else 0) +
            (if (priorityFilter != "all") 1 else 0) +
            (if (dateFilter != "all") 1 else 0)

    val isFilterActive = searchQuery.isNotBlank() || activeFilterCount > 0

    val filteredTasks = remember(tasks, searchQuery, areaFilter, statusFilter, priorityFilter, dateFilter, today) {
        tasks.filter { t ->
            val matchesSearch = searchQuery.isBlank() ||
                    t.title.contains(searchQuery, ignoreCase = true) ||
                    t.notes.contains(searchQuery, ignoreCase = true)
            val matchesArea = areaFilter == "all" || t.cat == areaFilter
            val matchesStatus = when (statusFilter.lowercase()) {
                "done" -> t.done
                "open" -> !t.done
                else -> true
            }
            val matchesPriority = priorityFilter == "all" || t.priority.equals(priorityFilter, ignoreCase = true)
            val matchesDate = when (dateFilter.lowercase()) {
                "today" -> t.date == today
                "upcoming" -> t.date.isNotBlank() && t.date >= today
                "overdue" -> !t.done && t.date.isNotBlank() && t.date < today
                else -> true
            }
            matchesSearch && matchesArea && matchesStatus && matchesPriority && matchesDate
        }
    }

    val displayTasks = remember(filteredTasks, sortState, sortOptions) {
        GlobalSortEngine.applySort(
            items = filteredTasks,
            sortState = sortState,
            options = sortOptions,
            getCreatedTime = { it.createdAt },
            getId = { it.id }
        )
    }

    val activeFiltersSummary = mutableListOf<String>()
    if (statusFilter != "all") activeFiltersSummary.add(statusFilter.replaceFirstChar { it.uppercase() })
    if (areaFilter != "all") activeFiltersSummary.add(areas.find { it.id == areaFilter }?.name ?: areaFilter)
    if (priorityFilter != "all") activeFiltersSummary.add(priorityFilter)
    if (dateFilter != "all") activeFiltersSummary.add(dateFilter.replaceFirstChar { it.uppercase() })

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        val displayedTaskIds = remember(displayTasks) { displayTasks.map { it.id } }
        // Sticky Header
        AppTopBar(
            title = "Tasks",
            onBack = onBack,
            multiSelectState = multiSelectState,
            allDisplayedIds = displayedTaskIds,
            onSelectAllToggle = { onToggleSelectAll?.invoke(displayedTaskIds) },
            onClearMultiSelect = onClearMultiSelect,
            actions = {
                if (!inSelectionMode) {
                    IconButton(
                        onClick = onNewTask,
                        modifier = Modifier.testTag("add_task_button")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Add Task", tint = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        )

        var isSortExpanded by remember { mutableStateOf(false) }

        // Unified Search & Filter Bar
        AppFilterBar(
            searchQuery = searchQuery,
            onSearchChange = onSearchChange,
            isFilterDrawerOpen = showFilterDrawer,
            onToggleFilterDrawer = { showFilterDrawer = !showFilterDrawer },
            activeFilterCount = activeFilterCount,
            searchPlaceholder = "Search tasks, notes...",
            searchTestTag = "task_search_input",
            toggleTestTag = "filter_toggle_button",
            isSortExpanded = isSortExpanded,
            onToggleSort = { isSortExpanded = !isSortExpanded },
            isSortActive = !sortState.isDefault()
        )

        // Active filter summary banner (when drawer closed)
        if (!showFilterDrawer) {
            AppActiveFiltersSummary(
                activeFilters = activeFiltersSummary,
                onClearAll = {
                    onStatusFilterChange("all")
                    onAreaFilterChange("all")
                    onPriorityFilterChange("all")
                    onDateFilterChange("all")
                }
            )
        }

        // Smoothly animated Filter Drawer
        AppFilterDrawer(
            visible = showFilterDrawer,
            hasActiveFilters = isFilterActive,
            onResetAll = {
                onStatusFilterChange("all")
                onAreaFilterChange("all")
                onPriorityFilterChange("all")
                onDateFilterChange("all")
            },
            primaryFilterContent = {
                val statusOptions = listOf("All Tasks", "Open", "Done")
                val selectedIndex = when (statusFilter) {
                    "open" -> 1
                    "done" -> 2
                    else -> 0
                }
                SlidingPillTabControl(
                    options = statusOptions,
                    selectedIndex = selectedIndex,
                    onOptionSelected = { idx ->
                        when (idx) {
                            1 -> onStatusFilterChange("open")
                            2 -> onStatusFilterChange("done")
                            else -> onStatusFilterChange("all")
                        }
                    }
                )
            },
            detailedFiltersContent = {
                Text(
                    text = "Detailed Filters",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                )

                // Row 1: Area & Priority
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val areaOptions = listOf("all" to "All Areas") + activeAreas.map { it.id to it.name }
                    AppDropdownFilterButton(
                        label = "Area",
                        selectedValue = areaFilter,
                        options = areaOptions,
                        onOptionSelected = onAreaFilterChange,
                        isHighlighted = areaFilter != "all",
                        modifier = Modifier.weight(1f)
                    )

                    val priorityOptions = listOf(
                        "all" to "All Priorities",
                        "Critical" to "Critical",
                        "High" to "High",
                        "Medium" to "Medium",
                        "Low" to "Low"
                    )
                    AppDropdownFilterButton(
                        label = "Priority",
                        selectedValue = priorityFilter,
                        options = priorityOptions,
                        onOptionSelected = onPriorityFilterChange,
                        isHighlighted = priorityFilter != "all",
                        modifier = Modifier.weight(1f)
                    )
                }

                // Row 2: Date
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val dateOptions = listOf("all" to "All Dates", "today" to "Today", "upcoming" to "Upcoming", "overdue" to "Overdue")
                    AppDropdownFilterButton(
                        label = "Date",
                        selectedValue = dateFilter,
                        options = dateOptions,
                        onOptionSelected = onDateFilterChange,
                        isHighlighted = dateFilter != "all",
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        )

        // Global Sort Bar (Dedicated, decoupled from filtering)
        GlobalSortDrawer(
            visible = isSortExpanded,
            sortState = sortState,
            options = sortOptions,
            onSortStateChange = onSortStateChange,
            onClose = { isSortExpanded = false },
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp)
        )

        // Active Sort Indicator Badge (if not default)
        AppActiveSortSummary(
            sortState = sortState,
            options = sortOptions,
            onResetSort = { onSortStateChange(GlobalSortState()) }
        )

        // Scrollable List
        val listState = com.example.ui.components.rememberPreservedLazyListState(
            itemCount = displayTasks.size,
            filterOrSortKey = displayTasks
        )
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 4.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (displayTasks.isEmpty()) {
                item {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 20.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            if (tasks.isEmpty()) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(40.dp)
                                )
                                Text(
                                    text = "No tasks yet",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                )
                                Text(
                                    text = "Get started by creating a task to stay organized.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Button(
                                    onClick = onNewTask,
                                    shape = RoundedCornerShape(10.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                    modifier = Modifier.testTag("create_task_empty_state_button")
                                ) {
                                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Create Task", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                }
                            } else {
                                Icon(
                                    imageVector = Icons.Default.FilterAlt,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(36.dp)
                                )
                                Text(
                                    text = "No tasks match your filters or sort",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                )
                                Text(
                                    text = "Try clearing your filters or search criteria to see all tasks.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Button(
                                    onClick = {
                                        onSearchChange("")
                                        onStatusFilterChange("all")
                                        onAreaFilterChange("all")
                                        onPriorityFilterChange("all")
                                        onDateFilterChange("all")
                                        onSortStateChange(GlobalSortState())
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                    modifier = Modifier.testTag("reset_all_filters_button")
                                ) {
                                    Icon(Icons.Default.Clear, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Reset All Filters & Sort", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                }
                            }
                        }
                    }
                }
            } else {
                itemsIndexed(displayTasks, key = { _, task -> task.id }) { index, task ->
                    val isOverdue = !task.done && task.date.isNotBlank() && task.date < today
                    val areaName = areaMap[task.cat]?.name ?: task.cat
                    var expandedNotes by remember { mutableStateOf(false) }
                    val isSelected = multiSelectState.isSelected(task.id)

                    val taskCardModifier = Modifier
                        .fillMaxWidth()
                        .staggeredEntrance(index = index)

                    val cardBorder = if (isSelected) {
                        BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary)
                    } else {
                        BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                    }
                    val cardContainerColor = if (isSelected) {
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.22f)
                    } else {
                        MaterialTheme.colorScheme.surface
                    }

                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = cardContainerColor),
                        border = cardBorder,
                        modifier = taskCardModifier.combinedClickable(
                            onClick = {
                                if (inSelectionMode) {
                                    onToggleSelection(task.id)
                                } else {
                                    onEditTask(task)
                                }
                            },
                            onLongClick = {
                                view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
                                if (!inSelectionMode) {
                                    onStartMultiSelect("tasks", task.id)
                                } else {
                                    onToggleSelection(task.id)
                                }
                            }
                        )
                    ) {
                        Column(modifier = Modifier.padding(start = 14.dp, end = 14.dp, top = 8.dp, bottom = 10.dp)) {
                            // LAYER 1: TOP ROW (Main Title & Priority Header)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = if (task.notes.isBlank()) Alignment.CenterVertically else Alignment.Top
                            ) {
                                Row(
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment = if (task.notes.isBlank()) Alignment.CenterVertically else Alignment.Top,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    // Multi-select check badge if in selection mode
                                    if (inSelectionMode) {
                                        AppCardSelectionBadge(
                                            isSelected = isSelected,
                                            inSelectionMode = true,
                                            modifier = Modifier.padding(top = if (task.notes.isBlank()) 0.dp else 8.dp)
                                        )
                                    }

                                    // Touch Target Checkbox - vertically aligned with title
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .minimumInteractiveComponentSize(),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        androidx.compose.material3.Checkbox(
                                            checked = task.done,
                                            onCheckedChange = { onToggleTask(task.id) },
                                            modifier = Modifier.testTag("task_checkbox_${task.id}")
                                        )
                                    }

                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .then(
                                                if (task.notes.isBlank()) Modifier.align(Alignment.CenterVertically)
                                                else Modifier.padding(top = 8.dp)
                                            )
                                    ) {
                                        Text(
                                            text = task.title,
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                fontWeight = FontWeight.Bold,
                                                color = if (task.done) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                                                textDecoration = if (task.done) androidx.compose.ui.text.style.TextDecoration.LineThrough else null
                                            )
                                        )
                                        if (task.notes.isNotBlank()) {
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = task.notes,
                                                maxLines = if (expandedNotes) Int.MAX_VALUE else 3,
                                                overflow = TextOverflow.Ellipsis,
                                                style = MaterialTheme.typography.bodySmall.copy(
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    lineHeight = 16.sp
                                                )
                                            )
                                            if (task.notes.length > 70 && !expandedNotes) {
                                                Text(
                                                    text = "View more",
                                                    fontSize = 11.sp,
                                                    color = MaterialTheme.colorScheme.primary,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier
                                                        .minimumInteractiveComponentSize()
                                                        .clickable { expandedNotes = true }
                                                        .padding(vertical = 4.dp)
                                                )
                                            }
                                        }
                                    }
                                }

                                // High-contrast Tonal Priority Badge (labelSmall, rounded 8.dp)
                                val priorityBg: androidx.compose.ui.graphics.Color
                                val priorityText: androidx.compose.ui.graphics.Color
                                when (task.priority.lowercase()) {
                                    "critical", "urgent" -> {
                                        priorityBg = MaterialTheme.colorScheme.errorContainer
                                        priorityText = MaterialTheme.colorScheme.onErrorContainer
                                    }
                                    "high" -> {
                                        priorityBg = androidx.compose.ui.graphics.Color(0xFFEA580C).copy(alpha = 0.18f)
                                        priorityText = androidx.compose.ui.graphics.Color(0xFFEA580C)
                                    }
                                    "medium" -> {
                                        priorityBg = androidx.compose.ui.graphics.Color(0xFFF59E0B).copy(alpha = 0.15f)
                                        priorityText = androidx.compose.ui.graphics.Color(0xFFD97706)
                                    }
                                    else -> {
                                        priorityBg = MaterialTheme.colorScheme.secondaryContainer
                                        priorityText = MaterialTheme.colorScheme.onSecondaryContainer
                                    }
                                }

                                Box(
                                    modifier = Modifier
                                        .align(if (task.notes.isBlank()) Alignment.CenterVertically else Alignment.Top)
                                        .then(if (task.notes.isNotBlank()) Modifier.padding(top = 8.dp) else Modifier)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(priorityBg)
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = task.priority,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = priorityText
                                        )
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            // LAYER 2: MIDDLE ROW (Informational Metadata Chips)
                            val taskReminders = reminders.filter { it.taskId == task.id }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 48.dp),
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Category Pill
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(99.dp))
                                        .background(MaterialTheme.colorScheme.surfaceVariant)
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = areaName,
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            fontWeight = FontWeight.Medium
                                        )
                                    )
                                }

                                // Date Pill
                                if (task.date.isNotBlank()) {
                                    val dateStr = DateUtils.formatDate(task.date)
                                    val dateBg = if (isOverdue) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.surfaceVariant
                                    val dateTextColor = if (isOverdue) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onSurfaceVariant
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(99.dp))
                                            .background(dateBg)
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            text = if (isOverdue) "Overdue · $dateStr" else dateStr,
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                color = dateTextColor,
                                                fontWeight = FontWeight.Medium
                                            )
                                        )
                                    }
                                }

                                // Time Pill
                                if (task.time.isNotBlank()) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(99.dp))
                                            .background(MaterialTheme.colorScheme.surfaceVariant)
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            text = com.example.ui.theme.formatTime(task.time),
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                fontWeight = FontWeight.Medium
                                            )
                                        )
                                    }
                                }

                                // Reminder active alert info
                                if (taskReminders.isNotEmpty()) {
                                    val firstRem = taskReminders.first()
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(99.dp))
                                            .background(MaterialTheme.colorScheme.surfaceVariant)
                                            .clickable { onOpenReminder(firstRem) }
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.NotificationsActive,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(12.dp)
                                            )
                                            Text(
                                                text = if (taskReminders.size == 1) com.example.ui.theme.formatTime(firstRem.time) else "${taskReminders.size} Alerts",
                                                style = MaterialTheme.typography.bodySmall.copy(
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            )
                                        }
                                    }
                                }
                            }

                            // LAYER 3: SEPARATOR & BOTTOM ROW (Actionable Controls Strip)
                            Spacer(modifier = Modifier.height(10.dp))
                            androidx.compose.material3.HorizontalDivider(
                                modifier = Modifier.padding(start = 48.dp),
                                thickness = 0.5.dp,
                                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                            )
                            Spacer(modifier = Modifier.height(10.dp))

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 48.dp),
                                horizontalArrangement = Arrangement.Start,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                AppCardContextButton(
                                    text = "Reminder",
                                    icon = AppIcons.Alarm,
                                    onClick = { onAddReminderForTask(task) }
                                )
                            }
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(64.dp))
            }
        }
    }
}

