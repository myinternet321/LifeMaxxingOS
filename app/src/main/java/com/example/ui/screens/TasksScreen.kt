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
import com.example.data.local.DateUtils
import com.example.ui.components.AppActiveFiltersSummary
import com.example.ui.components.AppActiveSortSummary
import com.example.ui.components.AppPrimaryButton
import com.example.ui.components.AppDropdownFilterButton
import com.example.ui.components.AppFilterBar
import com.example.ui.components.AppFilterDrawer
import com.example.ui.components.horizontalTabSwipe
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

    val activeFilterChips = buildList {
        if (statusFilter != "all") {
            add(com.example.ui.components.ActiveFilterChip(statusFilter.replaceFirstChar { it.uppercase() }) {
                onStatusFilterChange("all")
            })
        }
        if (areaFilter != "all") {
            add(com.example.ui.components.ActiveFilterChip(areas.find { it.id == areaFilter }?.name ?: areaFilter) {
                onAreaFilterChange("all")
            })
        }
        if (priorityFilter != "all") {
            add(com.example.ui.components.ActiveFilterChip(priorityFilter) {
                onPriorityFilterChange("all")
            })
        }
        if (dateFilter != "all") {
            add(com.example.ui.components.ActiveFilterChip(dateFilter.replaceFirstChar { it.uppercase() }) {
                onDateFilterChange("all")
            })
        }
    }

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
                    com.example.ui.components.AppCircularIconButton(
                        icon = Icons.Default.Add,
                        contentDescription = "Add Task",
                        onClick = onNewTask,
                        style = com.example.ui.components.CircularButtonStyle.Tinted,
                        modifier = Modifier.testTag("add_task_button")
                    )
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
            searchPlaceholder = "Search tasks...",
            searchTestTag = "task_search_input",
            toggleTestTag = "filter_toggle_button",
            isSortExpanded = isSortExpanded,
            onToggleSort = { isSortExpanded = !isSortExpanded },
            isSortActive = !sortState.isDefault()
        )

        // Active | Completed | All Segmented Tabs
        val selectedSegment = when (statusFilter.lowercase()) {
            "open", "active" -> "Active"
            "done", "completed" -> "Completed"
            else -> "All"
        }
        com.example.ui.components.AppSegmentedTabs(
            options = listOf("Active", "Completed", "All"),
            selected = selectedSegment,
            onSelect = { tab ->
                onStatusFilterChange(
                    when (tab) {
                        "Active" -> "open"
                        "Completed" -> "done"
                        else -> "all"
                    }
                )
            },
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        )

        // Removable applied-filter chips (shown only when filters are active)
        AppActiveFiltersSummary(
            chips = activeFilterChips,
            onClearAll = {
                onStatusFilterChange("all")
                onAreaFilterChange("all")
                onPriorityFilterChange("all")
                onDateFilterChange("all")
            }
        )

        // Filter Bottom Sheet (draft state committed only on Apply filters)
        var draftAreaFilter by remember(showFilterDrawer, areaFilter) { mutableStateOf(areaFilter) }
        var draftPriorityFilter by remember(showFilterDrawer, priorityFilter) { mutableStateOf(priorityFilter) }
        var draftDateFilter by remember(showFilterDrawer, dateFilter) { mutableStateOf(dateFilter) }
        val hasDraftFilters = draftAreaFilter != "all" || draftPriorityFilter != "all" || draftDateFilter != "all"

        AppFilterDrawer(
            visible = showFilterDrawer,
            hasActiveFilters = hasDraftFilters,
            onDismiss = { showFilterDrawer = false },
            onResetAll = {
                draftAreaFilter = "all"
                draftPriorityFilter = "all"
                draftDateFilter = "all"
            },
            onApply = {
                onAreaFilterChange(draftAreaFilter)
                onPriorityFilterChange(draftPriorityFilter)
                onDateFilterChange(draftDateFilter)
            },
            detailedFiltersContent = {
                // Row 1: Area & Priority side by side
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val areaOptions = listOf("all" to "All areas") + activeAreas.map { it.id to it.name }
                    AppDropdownFilterButton(
                        label = "Area",
                        selectedValue = draftAreaFilter,
                        options = areaOptions,
                        onOptionSelected = { draftAreaFilter = it },
                        isHighlighted = draftAreaFilter != "all",
                        modifier = Modifier.weight(1f)
                    )

                    val priorityOptions = listOf(
                        "all" to "All priorities",
                        "Critical" to "Critical",
                        "High" to "High",
                        "Medium" to "Medium",
                        "Low" to "Low"
                    )
                    AppDropdownFilterButton(
                        label = "Priority",
                        selectedValue = draftPriorityFilter,
                        options = priorityOptions,
                        onOptionSelected = { draftPriorityFilter = it },
                        isHighlighted = draftPriorityFilter != "all",
                        modifier = Modifier.weight(1f)
                    )
                }

                // Row 2: Date full width
                val dateOptions = listOf(
                    "all" to "Any date",
                    "today" to "Today",
                    "upcoming" to "Upcoming",
                    "overdue" to "Overdue"
                )
                AppDropdownFilterButton(
                    label = "Date",
                    selectedValue = draftDateFilter,
                    options = dateOptions,
                    onOptionSelected = { draftDateFilter = it },
                    isHighlighted = draftDateFilter != "all",
                    modifier = Modifier.fillMaxWidth()
                )
            }
        )

        // Global Sort Bar (Dedicated, decoupled from filtering)
        GlobalSortDrawer(
            visible = isSortExpanded,
            sortState = sortState,
            options = sortOptions,
            onSortStateChange = onSortStateChange,
            onClose = { isSortExpanded = false },
            title = "Sort tasks",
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
                .fillMaxWidth()
                .horizontalTabSwipe(
                    tabKeys = listOf("Active", "Completed", "All"),
                    selectedKey = selectedSegment,
                    onSelect = { tab ->
                        onStatusFilterChange(
                            when (tab) {
                                "Active" -> "open"
                                "Completed" -> "done"
                                else -> "all"
                            }
                        )
                    }
                ),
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
                                AppPrimaryButton(
                                    text = "Create Task",
                                    onClick = onNewTask,
                                    shape = RoundedCornerShape(10.dp),
                                    icon = Icons.Default.Add,
                                    testTag = "create_task_empty_state_button"
                                )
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
                                AppPrimaryButton(
                                    text = "Reset All Filters & Sort",
                                    onClick = {
                                        onSearchChange("")
                                        onStatusFilterChange("all")
                                        onAreaFilterChange("all")
                                        onPriorityFilterChange("all")
                                        onDateFilterChange("all")
                                        onSortStateChange(GlobalSortState())
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    icon = Icons.Default.Clear,
                                    testTag = "reset_all_filters_button"
                                )
                            }
                        }
                    }
                }
            } else {
                itemsIndexed(displayTasks, key = { _, task -> task.id }) { index, task ->
                    val isOverdue = !task.done && task.date.isNotBlank() && task.date < today
                    val areaName = areaMap[task.cat]?.name ?: task.cat
                    val isSelected = multiSelectState.isSelected(task.id)
                    val taskReminders = reminders.filter { it.taskId == task.id }
                    val statusLabel = when {
                        isOverdue -> "Overdue"
                        task.date.isNotBlank() && task.date > today -> "Upcoming"
                        else -> "In Progress"
                    }
                    val dueText = buildString {
                        if (task.date.isNotBlank()) {
                            append("Due ")
                            append(DateUtils.formatDate(task.date))
                            if (task.time.isNotBlank()) {
                                append(" · ")
                                append(com.example.ui.theme.formatTime(task.time))
                            }
                        } else if (task.time.isNotBlank()) {
                            append(com.example.ui.theme.formatTime(task.time))
                        }
                    }
                    val tagList = buildList {
                        if (areaName.isNotBlank()) add(areaName)
                        addAll(task.hashtags.map { it.removePrefix("#") })
                    }

                    com.example.ui.components.UnifiedItemCard(
                        title = task.title,
                        description = task.notes.takeIf { it.isNotBlank() },
                        isDone = task.done,
                        showCheckbox = true,
                        onToggleDone = {
                            if (inSelectionMode) onToggleSelection(task.id) else onToggleTask(task.id)
                        },
                        inSelectionMode = inSelectionMode,
                        badge = {
                            com.example.ui.components.priorityKindFor(task.priority)?.let {
                                com.example.ui.components.PriorityBadge(it)
                            } ?: com.example.ui.components.PriorityBadge(task.priority)
                        },
                        tags = tagList,
                        footerStatusText = statusLabel,
                        footerStatusKind = com.example.ui.components.statusKindFor(statusLabel),
                        footerStatusIcon = com.example.ui.components.LucideIcons.AlarmClock,
                        footerStatusLate = isOverdue,
                        footerRightText = dueText.takeIf { it.isNotBlank() },
                        footerActionLabel = if (taskReminders.isNotEmpty()) "Alert" else "Remind",
                        footerActionIcon = if (taskReminders.isNotEmpty()) com.example.ui.components.LucideIcons.Bell else com.example.ui.components.LucideIcons.AlarmClock,
                        onFooterAction = {
                            if (taskReminders.isNotEmpty()) onOpenReminder(taskReminders.first())
                            else onAddReminderForTask(task)
                        },
                        isSelected = isSelected,
                        onClick = {
                            if (inSelectionMode) onToggleSelection(task.id) else onEditTask(task)
                        },
                        onLongClick = {
                            view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
                            if (!inSelectionMode) onStartMultiSelect("tasks", task.id) else onToggleSelection(task.id)
                        },
                        modifier = Modifier.staggeredEntrance(index = index)
                    )
                }
            }

            item {
                Spacer(modifier = Modifier.height(64.dp))
            }
        }
    }
}

