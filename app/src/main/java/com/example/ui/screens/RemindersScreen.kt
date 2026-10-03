package com.example.ui.screens

import android.view.HapticFeedbackConstants
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.Audiotrack
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.EventRepeat
import androidx.compose.material.icons.filled.FilterAlt
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import com.example.ui.components.AppIcons
import com.example.ui.components.AppCardEditButton
import com.example.ui.components.AppCardDeleteButton
import com.example.ui.components.AppCardContextButton
import com.example.ui.components.AppCardSelectionBadge
import com.example.ui.components.MultiSelectState
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Snooze
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material.icons.filled.ViewAgenda
import androidx.compose.material.icons.filled.ViewDay
import androidx.compose.material.icons.filled.ViewList
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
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
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.DateUtils
import com.example.data.model.Area
import com.example.data.model.Goal
import com.example.data.model.Reminder
import com.example.data.model.ReminderAnalyticsSummary
import com.example.data.model.Task
import com.example.ui.components.AppActiveFiltersSummary
import com.example.ui.components.AppActiveSortSummary
import com.example.ui.components.AppDropdownFilterButton
import com.example.ui.components.AppFilterBar
import com.example.ui.components.AppFilterChipRow
import com.example.ui.components.AppFilterDrawer
import com.example.ui.components.AppTopBar
import com.example.ui.components.GlobalSortDrawer
import com.example.ui.components.GlobalSortEngine
import com.example.ui.components.GlobalSortState
import com.example.ui.theme.LocalExtendedColors
import com.example.util.ReminderLifecycleManager

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class, ExperimentalFoundationApi::class)
@Composable
fun RemindersScreen(
    reminders: List<Reminder>,
    allReminders: List<Reminder> = reminders,
    tasks: List<Task> = emptyList(),
    goals: List<Goal> = emptyList(),
    areas: List<Area> = emptyList(),
    analytics: ReminderAnalyticsSummary = ReminderAnalyticsSummary(),
    searchQuery: String = "",
    onSearchQueryChange: (String) -> Unit = {},
    statusFilter: String = "all",
    onStatusFilterChange: (String) -> Unit = {},
    areaFilter: String = "all",
    onAreaFilterChange: (String) -> Unit = {},
    priorityFilter: String = "all",
    onPriorityFilterChange: (String) -> Unit = {},
    dateFilter: String = "all",
    onDateFilterChange: (String) -> Unit = {},
    timeOfDayFilter: String = "all",
    onTimeOfDayFilterChange: (String) -> Unit = {},
    sourceFilter: String = "all",
    onSourceFilterChange: (String) -> Unit = {},
    viewMode: String = "list",
    onViewModeChange: (String) -> Unit = {},
    sortState: GlobalSortState = GlobalSortState(),
    onSortStateChange: (GlobalSortState) -> Unit = {},
    sortOption: String = "Default",
    onSortOptionChange: (String) -> Unit = {},
    onNewReminder: () -> Unit,
    onEditReminder: (Reminder) -> Unit,
    onOpenReminderDetails: (Reminder, String) -> Unit = { _, _ -> },
    onToggleReminder: (String, String) -> Unit = { _, _ -> },
    onCompleteReminder: (String, String, Boolean) -> Unit = { _, _, _ -> },
    onSnoozeReminder: (String, String, Int) -> Unit = { _, _, _ -> },
    onDeleteReminder: (String) -> Unit,
    onTestSound: () -> Unit,
    multiSelectState: MultiSelectState = MultiSelectState(),
    onStartMultiSelect: (String, String) -> Unit = { _, _ -> },
    onToggleSelection: (String) -> Unit = {},
    onToggleSelectAll: ((List<String>) -> Unit)? = null,
    onClearMultiSelect: (() -> Unit)? = null,
    onBack: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val extended = LocalExtendedColors.current
    val inSelectionMode = multiSelectState.isActive && multiSelectState.entityType == "reminders"
    val sortOptions = remember(areas) { GlobalSortEngine.getReminderSortOptions(areas) }
    val sortedReminders = remember(reminders, sortState, sortOptions) {
        GlobalSortEngine.applySort(
            items = reminders,
            sortState = sortState,
            options = sortOptions,
            getCreatedTime = { it.createdAt },
            getId = { it.id }
        )
    }
    var showFilterDrawer by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        val displayedReminderIds = remember(sortedReminders) { sortedReminders.map { it.id } }
        // Sticky Header with Title & Action Button
        AppTopBar(
            title = "Reminders & Alerts",
            onBack = onBack,
            multiSelectState = multiSelectState,
            allDisplayedIds = displayedReminderIds,
            onSelectAllToggle = { onToggleSelectAll?.invoke(displayedReminderIds) },
            onClearMultiSelect = onClearMultiSelect,
            actions = {
                if (!inSelectionMode) {
                    IconButton(
                        onClick = onNewReminder,
                        modifier = Modifier.testTag("add_reminder_button")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Add Reminder", tint = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        )

        // View Mode Selector Tabs
        TabRow(
            selectedTabIndex = when (viewMode) {
                "grouped" -> 1
                "timeline" -> 2
                "calendar" -> 3
                else -> 0
            },
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.primary,
            indicator = { tabPositions ->
                val tabIdx = when (viewMode) {
                    "grouped" -> 1
                    "timeline" -> 2
                    "calendar" -> 3
                    else -> 0
                }
                TabRowDefaults.SecondaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(tabPositions[tabIdx]),
                    color = MaterialTheme.colorScheme.primary
                )
            }
        ) {
            listOf("list" to "List", "grouped" to "Grouped", "timeline" to "Timeline", "calendar" to "Calendar").forEach { (mode, label) ->
                Tab(
                    selected = viewMode == mode,
                    onClick = { onViewModeChange(mode) },
                    text = {
                        Text(
                            text = label,
                            fontSize = 13.sp,
                            fontWeight = if (viewMode == mode) FontWeight.Bold else FontWeight.Medium
                        )
                    }
                )
            }
        }

        var isSortExpanded by remember { mutableStateOf(false) }

        val activeFilterCount = (if (statusFilter != "all") 1 else 0) +
            (if (areaFilter != "all") 1 else 0) +
            (if (priorityFilter != "all") 1 else 0) +
            (if (dateFilter != "all") 1 else 0) +
            (if (timeOfDayFilter != "all") 1 else 0) +
            (if (sourceFilter != "all") 1 else 0)

        // Unified Search & Filter Bar
        AppFilterBar(
            searchQuery = searchQuery,
            onSearchChange = onSearchQueryChange,
            isFilterDrawerOpen = showFilterDrawer,
            onToggleFilterDrawer = { showFilterDrawer = !showFilterDrawer },
            activeFilterCount = activeFilterCount,
            searchPlaceholder = "Search reminders, tasks, notes...",
            searchTestTag = "reminder_search_input",
            toggleTestTag = "filter_toggle_button",
            isSortExpanded = isSortExpanded,
            onToggleSort = { isSortExpanded = !isSortExpanded },
            isSortActive = !sortState.isDefault()
        )

        // Active Filter Summary Banner (visible when filter drawer is hidden to save screen space)
        val activeFiltersSummary = mutableListOf<String>()
        if (statusFilter != "all") activeFiltersSummary.add(statusFilter.replaceFirstChar { it.uppercase() })
        if (areaFilter != "all") activeFiltersSummary.add(areas.find { it.id == areaFilter }?.name ?: areaFilter)
        if (priorityFilter != "all") activeFiltersSummary.add(priorityFilter)
        if (dateFilter != "all") activeFiltersSummary.add(dateFilter.replace("_", " ").replaceFirstChar { it.uppercase() })
        if (timeOfDayFilter != "all") activeFiltersSummary.add(timeOfDayFilter.replaceFirstChar { it.uppercase() })

        // Active filters summary
        if (!showFilterDrawer) {
            AppActiveFiltersSummary(
                activeFilters = activeFiltersSummary,
                onClearAll = {
                    onStatusFilterChange("all")
                    onAreaFilterChange("all")
                    onPriorityFilterChange("all")
                    onDateFilterChange("all")
                    onTimeOfDayFilterChange("all")
                    onSourceFilterChange("all")
                }
            )
        }

        // Reusable Filter Drawer
        AppFilterDrawer(
            visible = showFilterDrawer,
            hasActiveFilters = activeFilterCount > 0,
            onResetAll = {
                onStatusFilterChange("all")
                onAreaFilterChange("all")
                onPriorityFilterChange("all")
                onDateFilterChange("all")
                onTimeOfDayFilterChange("all")
                onSourceFilterChange("all")
            },
            primaryFilterContent = {
                AppFilterChipRow(
                    options = listOf(
                        "all" to "All",
                        "today" to "Today",
                        "upcoming" to "Upcoming",
                        "due" to "Due",
                        "overdue" to "Overdue",
                        "completed" to "Completed",
                        "snoozed" to "Snoozed",
                        "paused" to "Paused",
                        "recurring" to "Recurring",
                        "task_linked" to "Task-Linked"
                    ),
                    selectedKey = statusFilter,
                    onKeySelected = onStatusFilterChange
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

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val areaOptions = listOf("all" to "All Areas") + areas.filter { it.active }.map { it.id to it.name }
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
                        "Urgent" to "Urgent",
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

                val is24H = com.example.ui.theme.LocalIs24HourFormat.current
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val dateOptions = listOf(
                        "all" to "All Dates",
                        "today" to "Today",
                        "tomorrow" to "Tomorrow",
                        "this_week" to "This Week",
                        "next_week" to "Next Week",
                        "this_month" to "This Month",
                        "past" to "Past Due"
                    )
                    AppDropdownFilterButton(
                        label = "Date",
                        selectedValue = dateFilter,
                        options = dateOptions,
                        onOptionSelected = onDateFilterChange,
                        isHighlighted = dateFilter != "all",
                        modifier = Modifier.weight(1f)
                    )

                    val timeOptions = listOf(
                        "all" to "All Times",
                        "morning" to if (is24H) "Morning (05:00–12:00)" else "Morning (5 AM–12 PM)",
                        "afternoon" to if (is24H) "Afternoon (12:00–17:00)" else "Afternoon (12 PM–5 PM)",
                        "evening" to if (is24H) "Evening (17:00–21:00)" else "Evening (5 PM–9 PM)",
                        "night" to if (is24H) "Night (21:00–05:00)" else "Night (9 PM–5 AM)"
                    )
                    AppDropdownFilterButton(
                        label = "Time",
                        selectedValue = timeOfDayFilter,
                        options = timeOptions,
                        onOptionSelected = onTimeOfDayFilterChange,
                        isHighlighted = timeOfDayFilter != "all",
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        )

        // Global Sort Bar (Dedicated, completely separate from filters)
        if (viewMode == "list" || viewMode == "grouped") {
            GlobalSortDrawer(
                visible = isSortExpanded,
                sortState = sortState,
                options = sortOptions,
                onSortStateChange = onSortStateChange,
                onClose = { isSortExpanded = false },
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
            )

            // Active Sort Indicator Badge (if not default)
            AppActiveSortSummary(
                sortState = sortState,
                options = sortOptions,
                onResetSort = { onSortStateChange(GlobalSortState()) }
            )
        }

        // Main Content Area based on ViewMode
        when (viewMode) {
            "grouped" -> {
                GroupedRemindersView(
                    reminders = sortedReminders,
                    tasks = tasks,
                    areas = areas,
                    onOpenReminder = onOpenReminderDetails,
                    onEditReminder = onEditReminder,
                    onToggleReminder = onToggleReminder,
                    onCompleteReminder = onCompleteReminder,
                    onSnoozeReminder = onSnoozeReminder,
                    onDeleteReminder = onDeleteReminder,
                    onTestSound = onTestSound,
                    multiSelectState = multiSelectState,
                    onStartMultiSelect = onStartMultiSelect,
                    onToggleSelection = onToggleSelection
                )
            }
            "timeline" -> {
                TimelineRemindersView(
                    reminders = reminders,
                    tasks = tasks,
                    areas = areas,
                    onOpenReminder = onOpenReminderDetails,
                    onToggleReminder = onToggleReminder,
                    onCompleteReminder = onCompleteReminder,
                    multiSelectState = multiSelectState,
                    onStartMultiSelect = onStartMultiSelect,
                    onToggleSelection = onToggleSelection
                )
            }
            "calendar" -> {
                CalendarRemindersView(
                    reminders = allReminders,
                    tasks = tasks,
                    areas = areas,
                    onOpenReminder = onOpenReminderDetails,
                    onEditReminder = onEditReminder,
                    onToggleReminder = onToggleReminder,
                    onCompleteReminder = onCompleteReminder,
                    onSnoozeReminder = onSnoozeReminder,
                    onDeleteReminder = onDeleteReminder,
                    multiSelectState = multiSelectState,
                    onStartMultiSelect = onStartMultiSelect,
                    onToggleSelection = onToggleSelection
                )
            }
            else -> {
                // List View (Default)
                ListRemindersView(
                    reminders = sortedReminders,
                    allReminders = allReminders,
                    tasks = tasks,
                    areas = areas,
                    onOpenReminder = onOpenReminderDetails,
                    onEditReminder = onEditReminder,
                    onToggleReminder = onToggleReminder,
                    onCompleteReminder = onCompleteReminder,
                    onSnoozeReminder = onSnoozeReminder,
                    onDeleteReminder = onDeleteReminder,
                    onTestSound = onTestSound,
                    onNewReminder = onNewReminder,
                    multiSelectState = multiSelectState,
                    onStartMultiSelect = onStartMultiSelect,
                    onToggleSelection = onToggleSelection
                )
            }
        }
    }
}

@Composable
private fun ListRemindersView(
    reminders: List<Reminder>,
    allReminders: List<Reminder> = emptyList(),
    tasks: List<Task>,
    areas: List<Area>,
    onOpenReminder: (Reminder, String) -> Unit,
    onEditReminder: (Reminder) -> Unit,
    onToggleReminder: (String, String) -> Unit,
    onCompleteReminder: (String, String, Boolean) -> Unit,
    onSnoozeReminder: (String, String, Int) -> Unit,
    onDeleteReminder: (String) -> Unit,
    onTestSound: () -> Unit,
    onNewReminder: () -> Unit = {},
    multiSelectState: MultiSelectState = MultiSelectState(),
    onStartMultiSelect: (String, String) -> Unit = { _, _ -> },
    onToggleSelection: (String) -> Unit = {}
) {
    val extended = LocalExtendedColors.current
    val todayStr = DateUtils.today()
    val inSelectionMode = multiSelectState.isActive && multiSelectState.entityType == "reminders"
    val listState = com.example.ui.components.rememberPreservedLazyListState(
        itemCount = reminders.size,
        filterOrSortKey = reminders
    )

    LazyColumn(
        state = listState,
        modifier = Modifier
            .fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {


        if (reminders.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = androidx.compose.foundation.BorderStroke(1.dp, extended.line),
                    modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp)
                ) {
                    Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (allReminders.isEmpty()) {
                                Icon(Icons.Default.Notifications, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(40.dp))
                                Text(text = "No reminders yet", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.onSurface)
                                Text(text = "Create a reminder to stay notified on your schedule.", style = MaterialTheme.typography.bodySmall, color = extended.muted)
                                Spacer(modifier = Modifier.height(4.dp))
                                Button(
                                    onClick = onNewReminder,
                                    shape = RoundedCornerShape(10.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                    modifier = Modifier.testTag("create_reminder_empty_state_button")
                                ) {
                                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Create Reminder", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                }
                            } else {
                                Icon(Icons.Default.NotificationsOff, contentDescription = null, tint = extended.muted, modifier = Modifier.size(36.dp))
                                Text(text = "No matching reminders found.", color = extended.muted, fontSize = 14.sp)
                            }
                        }
                    }
                }
            }
        } else {
            items(reminders, key = { it.id }) { reminder ->
                val occDate = remember(reminder, todayStr) {
                    ReminderLifecycleManager.getNextOccurrence(reminder, todayStr)?.date ?: reminder.date
                }
                val isSelected = multiSelectState.selectedIds.contains(reminder.id)
                ReminderItemCard(
                    reminder = reminder,
                    targetDate = occDate,
                    tasks = tasks,
                    areas = areas,
                    onOpen = { onOpenReminder(reminder, occDate) },
                    onEdit = { onEditReminder(reminder) },
                    onToggle = { onToggleReminder(reminder.id, occDate) },
                    onComplete = { onCompleteReminder(reminder.id, occDate, false) },
                    onSnooze = { onSnoozeReminder(reminder.id, occDate, 5) },
                    onDelete = { onDeleteReminder(reminder.id) },
                    isSelected = isSelected,
                    inSelectionMode = inSelectionMode,
                    onStartMultiSelect = onStartMultiSelect,
                    onToggleSelection = onToggleSelection
                )
            }
        }
    }
}

@Composable
private fun GroupedRemindersView(
    reminders: List<Reminder>,
    tasks: List<Task>,
    areas: List<Area>,
    onOpenReminder: (Reminder, String) -> Unit,
    onEditReminder: (Reminder) -> Unit,
    onToggleReminder: (String, String) -> Unit,
    onCompleteReminder: (String, String, Boolean) -> Unit,
    onSnoozeReminder: (String, String, Int) -> Unit,
    onDeleteReminder: (String) -> Unit,
    onTestSound: () -> Unit,
    multiSelectState: MultiSelectState = MultiSelectState(),
    onStartMultiSelect: (String, String) -> Unit = { _, _ -> },
    onToggleSelection: (String) -> Unit = {}
) {
    val extended = LocalExtendedColors.current
    val now = remember { System.currentTimeMillis() }
    val todayStr = DateUtils.today()
    val inSelectionMode = multiSelectState.isActive && multiSelectState.entityType == "reminders"

    val paused = remember(reminders) {
        reminders.filter { !it.enabled || it.status.equals("paused", ignoreCase = true) }
    }
    val activeReminders = remember(reminders) {
        reminders.filter { it.enabled && !it.status.equals("paused", ignoreCase = true) }
    }

    val dueNow = remember(activeReminders, now) {
        activeReminders.filter {
            val status = ReminderLifecycleManager.evaluateStatus(it, todayStr, now)
            val occStatus = ReminderLifecycleManager.getOccurrenceForDate(it, todayStr, now)?.status
            status == "due" || occStatus == "due"
        }
    }
    val overdue = remember(activeReminders, dueNow, now) {
        activeReminders.filter { reminder ->
            if (dueNow.any { it.id == reminder.id }) return@filter false
            val status = ReminderLifecycleManager.evaluateStatus(reminder, todayStr, now)
            val occStatus = ReminderLifecycleManager.getOccurrenceForDate(reminder, todayStr, now)?.status
            status == "overdue" || occStatus == "overdue"
        }
    }
    val snoozed = remember(activeReminders, dueNow, overdue, now) {
        activeReminders.filter { reminder ->
            if (dueNow.any { it.id == reminder.id } || overdue.any { it.id == reminder.id }) return@filter false
            val status = ReminderLifecycleManager.evaluateStatus(reminder, todayStr, now)
            val occStatus = ReminderLifecycleManager.getOccurrenceForDate(reminder, todayStr, now)?.status
            status == "snoozed" || occStatus == "snoozed"
        }
    }
    val upcoming = remember(activeReminders, dueNow, overdue, snoozed, now) {
        activeReminders.filter { reminder ->
            if (dueNow.any { it.id == reminder.id } || overdue.any { it.id == reminder.id } || snoozed.any { it.id == reminder.id }) return@filter false
            val status = ReminderLifecycleManager.evaluateStatus(reminder, todayStr, now)
            (status in listOf("scheduled", "upcoming", "rescheduled")) ||
                ReminderLifecycleManager.hasUpcomingOccurrence(reminder, todayStr, now)
        }
    }
    val missed = remember(activeReminders, dueNow, overdue, snoozed, upcoming, now) {
        activeReminders.filter { reminder ->
            if (dueNow.any { it.id == reminder.id } || overdue.any { it.id == reminder.id } || snoozed.any { it.id == reminder.id } || upcoming.any { it.id == reminder.id }) return@filter false
            val status = ReminderLifecycleManager.evaluateStatus(reminder, todayStr, now)
            val occStatus = ReminderLifecycleManager.getOccurrenceForDate(reminder, todayStr, now)?.status
            status == "missed" || occStatus == "missed"
        }
    }
    val completed = remember(activeReminders, dueNow, overdue, snoozed, upcoming, missed, now) {
        activeReminders.filter { reminder ->
            if (dueNow.any { it.id == reminder.id } || overdue.any { it.id == reminder.id } || snoozed.any { it.id == reminder.id } || upcoming.any { it.id == reminder.id } || missed.any { it.id == reminder.id }) return@filter false
            val status = ReminderLifecycleManager.evaluateStatus(reminder, todayStr, now)
            val occStatus = ReminderLifecycleManager.getOccurrenceForDate(reminder, todayStr, now)?.status
            status == "completed" || occStatus == "completed" || ReminderLifecycleManager.getCompletedOccurrences(reminder).isNotEmpty()
        }
    }

    val listState = com.example.ui.components.rememberPreservedLazyListState(
        itemCount = reminders.size,
        filterOrSortKey = reminders
    )

    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        if (dueNow.isNotEmpty()) {
            item {
                ReminderSectionHeader(title = "Due Right Now (${dueNow.size})", color = extended.warn)
            }
            items(dueNow, key = { "dueNow_${it.id}" }) { r ->
                val occDate = remember(r, todayStr) { ReminderLifecycleManager.getNextOccurrence(r, todayStr)?.date ?: r.date }
                val isSelected = multiSelectState.selectedIds.contains(r.id)
                ReminderItemCard(reminder = r, targetDate = occDate, tasks = tasks, areas = areas, onOpen = { onOpenReminder(r, occDate) }, onEdit = { onEditReminder(r) }, onToggle = { onToggleReminder(r.id, occDate) }, onComplete = { onCompleteReminder(r.id, occDate, false) }, onSnooze = { onSnoozeReminder(r.id, occDate, 5) }, onDelete = { onDeleteReminder(r.id) }, isSelected = isSelected, inSelectionMode = inSelectionMode, onStartMultiSelect = onStartMultiSelect, onToggleSelection = onToggleSelection)
            }
        }

        if (overdue.isNotEmpty()) {
            item {
                ReminderSectionHeader(title = "Overdue (${overdue.size})", color = extended.bad)
            }
            items(overdue, key = { "overdue_${it.id}" }) { r ->
                val occDate = remember(r, todayStr) { ReminderLifecycleManager.getNextOccurrence(r, todayStr)?.date ?: r.date }
                val isSelected = multiSelectState.selectedIds.contains(r.id)
                ReminderItemCard(reminder = r, targetDate = occDate, tasks = tasks, areas = areas, onOpen = { onOpenReminder(r, occDate) }, onEdit = { onEditReminder(r) }, onToggle = { onToggleReminder(r.id, occDate) }, onComplete = { onCompleteReminder(r.id, occDate, false) }, onSnooze = { onSnoozeReminder(r.id, occDate, 5) }, onDelete = { onDeleteReminder(r.id) }, isSelected = isSelected, inSelectionMode = inSelectionMode, onStartMultiSelect = onStartMultiSelect, onToggleSelection = onToggleSelection)
            }
        }

        if (snoozed.isNotEmpty()) {
            item {
                ReminderSectionHeader(title = "Snoozed (${snoozed.size})", color = Color(0xFF9C27B0))
            }
            items(snoozed, key = { "snoozed_${it.id}" }) { r ->
                val occDate = remember(r, todayStr) { ReminderLifecycleManager.getNextOccurrence(r, todayStr)?.date ?: r.date }
                val isSelected = multiSelectState.selectedIds.contains(r.id)
                ReminderItemCard(reminder = r, targetDate = occDate, tasks = tasks, areas = areas, onOpen = { onOpenReminder(r, occDate) }, onEdit = { onEditReminder(r) }, onToggle = { onToggleReminder(r.id, occDate) }, onComplete = { onCompleteReminder(r.id, occDate, false) }, onSnooze = { onSnoozeReminder(r.id, occDate, 5) }, onDelete = { onDeleteReminder(r.id) }, isSelected = isSelected, inSelectionMode = inSelectionMode, onStartMultiSelect = onStartMultiSelect, onToggleSelection = onToggleSelection)
            }
        }

        if (upcoming.isNotEmpty()) {
            item {
                ReminderSectionHeader(title = "Scheduled & Upcoming (${upcoming.size})", color = MaterialTheme.colorScheme.primary)
            }
            items(upcoming, key = { "upcoming_${it.id}" }) { r ->
                val occDate = remember(r, todayStr) { ReminderLifecycleManager.getNextOccurrence(r, todayStr)?.date ?: r.date }
                val isSelected = multiSelectState.selectedIds.contains(r.id)
                ReminderItemCard(reminder = r, targetDate = occDate, tasks = tasks, areas = areas, onOpen = { onOpenReminder(r, occDate) }, onEdit = { onEditReminder(r) }, onToggle = { onToggleReminder(r.id, occDate) }, onComplete = { onCompleteReminder(r.id, occDate, false) }, onSnooze = { onSnoozeReminder(r.id, occDate, 5) }, onDelete = { onDeleteReminder(r.id) }, isSelected = isSelected, inSelectionMode = inSelectionMode, onStartMultiSelect = onStartMultiSelect, onToggleSelection = onToggleSelection)
            }
        }

        if (missed.isNotEmpty()) {
            item {
                ReminderSectionHeader(title = "Missed (${missed.size})", color = Color(0xFFE65100))
            }
            items(missed, key = { "missed_${it.id}" }) { r ->
                val occDate = remember(r, todayStr) { ReminderLifecycleManager.getNextOccurrence(r, todayStr)?.date ?: r.date }
                val isSelected = multiSelectState.selectedIds.contains(r.id)
                ReminderItemCard(reminder = r, targetDate = occDate, tasks = tasks, areas = areas, onOpen = { onOpenReminder(r, occDate) }, onEdit = { onEditReminder(r) }, onToggle = { onToggleReminder(r.id, occDate) }, onComplete = { onCompleteReminder(r.id, occDate, false) }, onSnooze = { onSnoozeReminder(r.id, occDate, 5) }, onDelete = { onDeleteReminder(r.id) }, isSelected = isSelected, inSelectionMode = inSelectionMode, onStartMultiSelect = onStartMultiSelect, onToggleSelection = onToggleSelection)
            }
        }

        if (completed.isNotEmpty()) {
            item {
                ReminderSectionHeader(title = "Completed (${completed.size})", color = extended.good)
            }
            items(completed, key = { "completed_${it.id}" }) { r ->
                val occDate = remember(r, todayStr) { ReminderLifecycleManager.getNextOccurrence(r, todayStr)?.date ?: r.date }
                val isSelected = multiSelectState.selectedIds.contains(r.id)
                ReminderItemCard(reminder = r, targetDate = occDate, tasks = tasks, areas = areas, onOpen = { onOpenReminder(r, occDate) }, onEdit = { onEditReminder(r) }, onToggle = { onToggleReminder(r.id, occDate) }, onComplete = { onCompleteReminder(r.id, occDate, false) }, onSnooze = { onSnoozeReminder(r.id, occDate, 5) }, onDelete = { onDeleteReminder(r.id) }, isSelected = isSelected, inSelectionMode = inSelectionMode, onStartMultiSelect = onStartMultiSelect, onToggleSelection = onToggleSelection)
            }
        }

        if (paused.isNotEmpty()) {
            item {
                ReminderSectionHeader(title = "Paused (${paused.size})", color = extended.warn)
            }
            items(paused, key = { "paused_${it.id}" }) { r ->
                val occDate = remember(r, todayStr) { ReminderLifecycleManager.getNextOccurrence(r, todayStr)?.date ?: r.date }
                val isSelected = multiSelectState.selectedIds.contains(r.id)
                ReminderItemCard(reminder = r, targetDate = occDate, tasks = tasks, areas = areas, onOpen = { onOpenReminder(r, occDate) }, onEdit = { onEditReminder(r) }, onToggle = { onToggleReminder(r.id, occDate) }, onComplete = { onCompleteReminder(r.id, occDate, false) }, onSnooze = { onSnoozeReminder(r.id, occDate, 5) }, onDelete = { onDeleteReminder(r.id) }, isSelected = isSelected, inSelectionMode = inSelectionMode, onStartMultiSelect = onStartMultiSelect, onToggleSelection = onToggleSelection)
            }
        }
    }
}

@Composable
private fun ReminderSectionHeader(title: String, color: Color) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = color)
        )
    }
}

@Composable
private fun TimelineRemindersView(
    reminders: List<Reminder>,
    tasks: List<Task>,
    areas: List<Area>,
    onOpenReminder: (Reminder, String) -> Unit,
    onToggleReminder: (String, String) -> Unit,
    onCompleteReminder: (String, String, Boolean) -> Unit,
    multiSelectState: MultiSelectState = MultiSelectState(),
    onStartMultiSelect: (String, String) -> Unit = { _, _ -> },
    onToggleSelection: (String) -> Unit = {}
) {
    val extended = LocalExtendedColors.current
    var selectedDate by remember { mutableStateOf(DateUtils.today()) }

    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        // Date Selector Bar
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(
                onClick = { selectedDate = DateUtils.offsetDate(-1, selectedDate) },
                shape = RoundedCornerShape(8.dp),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                modifier = Modifier.height(30.dp)
            ) {
                Text("‹ Prev", fontSize = 11.sp)
            }

            Text(
                text = "${DateUtils.formatDate(selectedDate)} (${DateUtils.getDayOfWeek(selectedDate)})",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
            )

            Button(
                onClick = { selectedDate = DateUtils.offsetDate(1, selectedDate) },
                shape = RoundedCornerShape(8.dp),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                modifier = Modifier.height(30.dp)
            ) {
                Text("Next ›", fontSize = 11.sp)
            }
        }

        val dayOccurrences = remember(reminders, selectedDate) {
            ReminderLifecycleManager.getOccurrencesForDate(reminders, selectedDate).sortedBy { it.time }
        }

        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            (0..23).forEach { hour ->
                val hourPrefix = String.format("%02d", hour)
                val hourOccurrences = dayOccurrences.filter { occ ->
                    val rHour = occ.time.split(":").firstOrNull()?.trim() ?: ""
                    rHour == hourPrefix || rHour == "$hour"
                }

                item {
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
                        Text(
                            text = "$hourPrefix:00",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = extended.muted),
                            modifier = Modifier.width(48.dp).padding(top = 4.dp)
                        )

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .border(
                                    width = 1.dp,
                                    color = if (hourOccurrences.isNotEmpty()) MaterialTheme.colorScheme.primary.copy(alpha = 0.3f) else extended.line,
                                    shape = RoundedCornerShape(10.dp)
                                )
                                .background(
                                    if (hourOccurrences.isNotEmpty()) MaterialTheme.colorScheme.surface
                                    else MaterialTheme.colorScheme.surface.copy(alpha = 0.3f)
                                )
                                .padding(8.dp)
                        ) {
                            if (hourOccurrences.isEmpty()) {
                                Text("—", fontSize = 11.sp, color = extended.muted.copy(alpha = 0.5f))
                            } else {
                                hourOccurrences.forEach { occ ->
                                    val r = occ.reminder
                                    val isDone = occ.status == "completed"
                                    val (occStatusLabel, occStatusIcon) = when {
                                        occ.status.equals("completed", ignoreCase = true) -> "Completed" to Icons.Default.CheckCircle
                                        occ.status.equals("snoozed", ignoreCase = true) -> "Snoozed" to Icons.Default.Snooze
                                        occ.status.equals("dismissed", ignoreCase = true) -> "Dismissed" to Icons.Default.Close
                                        occ.status.equals("overdue", ignoreCase = true) -> "Overdue" to Icons.Default.Error
                                        occ.status.equals("due", ignoreCase = true) -> "Due Now" to Icons.Default.Alarm
                                        occ.status.equals("missed", ignoreCase = true) -> "Missed" to Icons.Default.NotificationsOff
                                        occ.status.equals("pending", ignoreCase = true) -> "Pending" to Icons.Default.Schedule
                                        occ.status.equals("upcoming", ignoreCase = true) -> "Upcoming" to Icons.Default.Schedule
                                        occ.status.equals("scheduled", ignoreCase = true) -> "Scheduled" to Icons.Default.Schedule
                                        else -> "Scheduled" to Icons.Default.Schedule
                                    }
                                    val occStatusColor = when {
                                        occ.status.equals("completed", ignoreCase = true) -> extended.good
                                        occ.status.equals("snoozed", ignoreCase = true) -> Color(0xFF9C27B0)
                                        occ.status.equals("dismissed", ignoreCase = true) -> extended.muted
                                        occ.status.equals("overdue", ignoreCase = true) -> extended.bad
                                        occ.status.equals("due", ignoreCase = true) -> extended.bad
                                        occ.status.equals("missed", ignoreCase = true) -> extended.bad
                                        else -> MaterialTheme.colorScheme.primary
                                    }

                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(8.dp))
                                            .minimumInteractiveComponentSize().clickable { onOpenReminder(r, occ.date) }
                                            .padding(vertical = 4.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "${com.example.ui.theme.formatTime(occ.time)} · ${r.title}",
                                                style = MaterialTheme.typography.bodySmall.copy(
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (isDone) extended.muted else MaterialTheme.colorScheme.onSurface,
                                                    textDecoration = if (isDone) androidx.compose.ui.text.style.TextDecoration.LineThrough else null
                                                )
                                            )
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Icon(
                                                    imageVector = occStatusIcon,
                                                    contentDescription = null,
                                                    tint = occStatusColor,
                                                    modifier = Modifier.size(11.dp)
                                                )
                                                Text(
                                                    text = "$occStatusLabel${if (r.notes.isNotBlank()) " · ${r.notes}" else ""}",
                                                    style = MaterialTheme.typography.labelSmall.copy(color = occStatusColor),
                                                    maxLines = 1
                                                )
                                            }
                                        }

                                        if (isDone) {
                                            OutlinedButton(
                                                onClick = { onCompleteReminder(r.id, occ.date, false) },
                                                shape = RoundedCornerShape(8.dp),
                                                border = BorderStroke(1.dp, extended.line),
                                                colors = ButtonDefaults.outlinedButtonColors(
                                                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                                                ),
                                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                                modifier = Modifier.height(28.dp)
                                            ) {
                                                Icon(Icons.AutoMirrored.Filled.Undo, contentDescription = "Undo", modifier = Modifier.size(12.dp))
                                                Spacer(modifier = Modifier.width(3.dp))
                                                Text("Undo", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                            }
                                        } else {
                                            Button(
                                                onClick = { onCompleteReminder(r.id, occ.date, false) },
                                                shape = RoundedCornerShape(8.dp),
                                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = extended.good,
                                                    contentColor = Color.White
                                                ),
                                                modifier = Modifier.height(28.dp)
                                            ) {
                                                Icon(Icons.Default.CheckCircle, contentDescription = "Complete", modifier = Modifier.size(12.dp))
                                                Spacer(modifier = Modifier.width(3.dp))
                                                Text("Done", fontSize = 11.sp, fontWeight = FontWeight.Bold)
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
}

@Composable
private fun CalendarRemindersView(
    reminders: List<Reminder>,
    tasks: List<Task>,
    areas: List<Area>,
    onOpenReminder: (Reminder, String) -> Unit,
    onEditReminder: (Reminder) -> Unit,
    onToggleReminder: (String, String) -> Unit,
    onCompleteReminder: (String, String, Boolean) -> Unit,
    onSnoozeReminder: (String, String, Int) -> Unit,
    onDeleteReminder: (String) -> Unit,
    multiSelectState: MultiSelectState = MultiSelectState(),
    onStartMultiSelect: (String, String) -> Unit = { _, _ -> },
    onToggleSelection: (String) -> Unit = {}
) {
    val extended = LocalExtendedColors.current
    var selectedDate by remember { mutableStateOf(DateUtils.today()) }
    var calendarViewMode by remember { mutableStateOf("14-Day") }
    val inSelectionMode = multiSelectState.isActive && multiSelectState.entityType == "reminders"

    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        // View mode selector (Day, 14-Day, All)
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("Day", "14-Day", "All").forEach { mode ->
                val isSelected = calendarViewMode == mode
                FilterChip(
                    selected = isSelected,
                    onClick = { calendarViewMode = mode },
                    label = { Text(mode, fontSize = 12.sp) }
                )
            }
        }

        if (calendarViewMode != "All") {
            val dateOffsets = remember { (-14..14).toList() }
            val selectedOffsetIndex = remember(selectedDate) {
                dateOffsets.indexOfFirst { DateUtils.offsetDate(it) == selectedDate }.let { if (it == -1) 14 else it }
            }
            val initialCenteredIndex = remember { (selectedOffsetIndex - 3).coerceAtLeast(0) }
            val lazyListState = rememberLazyListState(initialFirstVisibleItemIndex = initialCenteredIndex)

            LaunchedEffect(selectedDate) {
                val targetIndex = (selectedOffsetIndex - 3).coerceAtLeast(0)
                if (lazyListState.firstVisibleItemIndex != targetIndex) {
                    lazyListState.scrollToItem(targetIndex)
                }
            }

            androidx.compose.foundation.lazy.LazyRow(
                state = lazyListState,
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(dateOffsets) { offset ->
                    val dateStr = DateUtils.offsetDate(offset)
                    val isSelected = dateStr == selectedDate
                    val count = reminders.count { ReminderLifecycleManager.isDateMatchingRecurrence(it, dateStr) }

                    Column(
                        modifier = Modifier
                            .width(48.dp)
                            .height(56.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface)
                            .border(1.dp, if (isSelected) MaterialTheme.colorScheme.primary else extended.line, RoundedCornerShape(12.dp))
                            .minimumInteractiveComponentSize().clickable { selectedDate = dateStr }
                            .padding(horizontal = 4.dp, vertical = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = DateUtils.getDayOfWeek(dateStr, short = true),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) MaterialTheme.colorScheme.onPrimary else extended.muted
                        )
                        Text(
                            text = dateStr.takeLast(2),
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                        )
                        // Dedicated reserved indicator slot so cell height never changes
                        Box(
                            modifier = Modifier.size(6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            if (count > 0) {
                                Box(
                                    modifier = Modifier
                                        .size(5.dp)
                                        .clip(CircleShape)
                                        .background(if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary)
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = if (calendarViewMode == "All") "All Reminders" else "Reminders on ${DateUtils.formatDate(selectedDate)}",
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
        )

        val dayOccurrences = remember(reminders, selectedDate, calendarViewMode) {
            if (calendarViewMode == "All") {
                reminders.mapNotNull { rem ->
                    ReminderLifecycleManager.getOccurrenceForDate(rem, selectedDate)
                }
            } else {
                ReminderLifecycleManager.getOccurrencesForDate(reminders, selectedDate)
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(top = 8.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (dayOccurrences.isEmpty()) {
                item {
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = androidx.compose.foundation.BorderStroke(1.dp, extended.line),
                        modifier = Modifier.fillMaxWidth().padding(top = 12.dp)
                    ) {
                        Box(modifier = Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                            Text("No reminders for this day", color = extended.muted, fontSize = 13.sp)
                        }
                    }
                }
            } else {
                items(dayOccurrences, key = { it.id }) { occ ->
                    val isSelected = multiSelectState.selectedIds.contains(occ.reminder.id)
                    ReminderItemCard(
                        reminder = occ.reminder,
                        targetDate = occ.date,
                        tasks = tasks,
                        areas = areas,
                        onOpen = { onOpenReminder(occ.reminder, occ.date) },
                        onEdit = { onEditReminder(occ.reminder) },
                        onToggle = { onToggleReminder(occ.reminder.id, occ.date) },
                        onComplete = { onCompleteReminder(occ.reminder.id, occ.date, false) },
                        onSnooze = { onSnoozeReminder(occ.reminder.id, occ.date, 5) },
                        onDelete = { onDeleteReminder(occ.reminder.id) },
                        isSelected = isSelected,
                        inSelectionMode = inSelectionMode,
                        onStartMultiSelect = onStartMultiSelect,
                        onToggleSelection = onToggleSelection
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ReminderItemCard(
    reminder: Reminder,
    targetDate: String = DateUtils.today(),
    tasks: List<Task> = emptyList(),
    areas: List<Area> = emptyList(),
    onOpen: () -> Unit,
    onEdit: () -> Unit,
    onToggle: () -> Unit,
    onComplete: () -> Unit,
    onSnooze: () -> Unit,
    onDelete: () -> Unit = {},
    isSelected: Boolean = false,
    inSelectionMode: Boolean = false,
    onStartMultiSelect: (String, String) -> Unit = { _, _ -> },
    onToggleSelection: (String) -> Unit = {}
) {
    val extended = LocalExtendedColors.current
    val view = LocalView.current
    val now = remember { System.currentTimeMillis() }
    val effectiveStatus = remember(reminder, targetDate, now) { ReminderLifecycleManager.evaluateStatus(reminder, targetDate, now) }
    val linkedTask = remember(reminder.taskId, tasks) { tasks.find { it.id == reminder.taskId } }
    val area = remember(reminder.cat, areas) { areas.find { it.id == reminder.cat } }

    val occ = remember(reminder, targetDate) {
        ReminderLifecycleManager.getOccurrenceForDate(reminder, targetDate)
    }
    val effectiveTime = occ?.time?.ifBlank { reminder.time } ?: reminder.time
    val effectiveDate = occ?.date?.ifBlank { targetDate.ifBlank { reminder.date } } ?: (targetDate.ifBlank { reminder.date })
    val isPostponed = reminder.status.equals("rescheduled", ignoreCase = true) ||
        reminder.status.equals("postponed", ignoreCase = true) ||
        occ?.status.equals("postponed", ignoreCase = true) ||
        (occ?.note?.contains("postpone", ignoreCase = true) == true)

    val is24Hour = com.example.ui.theme.LocalIs24HourFormat.current
    val isDismissed = effectiveStatus.equals("dismissed", ignoreCase = true)
    val isCompleted = effectiveStatus.equals("completed", ignoreCase = true)
    val isCancelled = effectiveStatus.equals("cancelled", ignoreCase = true)
    val isSnoozed = !isDismissed && !isCompleted && !isCancelled && (effectiveStatus.equals("snoozed", ignoreCase = true) || reminder.snoozedUntil > now)
    val snoozedUntilText = if (isSnoozed && reminder.snoozedUntil > now) {
        val remainingMins = ((reminder.snoozedUntil - now) / 60000L).coerceAtLeast(1)
        val pattern = if (is24Hour) "HH:mm" else "h:mm a"
        val timeFormat = java.text.SimpleDateFormat(pattern, java.util.Locale.getDefault())
        val formattedSnoozeTime = timeFormat.format(java.util.Date(reminder.snoozedUntil))
        "Snoozed · ${remainingMins}m (until $formattedSnoozeTime)"
    } else {
        "Snoozed"
    }

    val statusColor = when {
        isCompleted -> extended.good
        isDismissed -> extended.muted
        isCancelled -> extended.muted
        effectiveStatus.equals("paused", ignoreCase = true) || !reminder.enabled -> extended.warn
        isSnoozed -> Color(0xFFAB47BC)
        isPostponed -> extended.warn
        effectiveStatus.equals("missed", ignoreCase = true) -> Color(0xFFE65100)
        effectiveStatus.equals("overdue", ignoreCase = true) -> extended.bad
        effectiveStatus.equals("due", ignoreCase = true) -> extended.warn
        else -> MaterialTheme.colorScheme.primary
    }

    val cardBorder = if (isSelected) {
        BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary)
    } else {
        BorderStroke(
            1.dp,
            if (effectiveStatus in listOf("due", "overdue")) statusColor.copy(alpha = 0.5f) else extended.line
        )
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
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .minimumInteractiveComponentSize()
            .combinedClickable(
                onClick = {
                    if (inSelectionMode) {
                        onToggleSelection(reminder.id)
                    } else {
                        onOpen()
                    }
                },
                onLongClick = {
                    view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
                    if (!inSelectionMode) {
                        onStartMultiSelect("reminders", reminder.id)
                    } else {
                        onToggleSelection(reminder.id)
                    }
                }
            )
            .testTag("reminder_item_${reminder.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, end = 14.dp, top = 8.dp, bottom = 10.dp)
        ) {
            // Top Pill Badges Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (inSelectionMode) {
                        AppCardSelectionBadge(
                            isSelected = isSelected,
                            inSelectionMode = true
                        )
                    }

                    val (itemStatusLabel, itemStatusIcon) = when {
                        effectiveStatus.equals("completed", ignoreCase = true) -> "Completed" to Icons.Default.CheckCircle
                        effectiveStatus.equals("dismissed", ignoreCase = true) -> "Dismissed" to Icons.Default.Close
                        effectiveStatus.equals("cancelled", ignoreCase = true) -> "Cancelled" to Icons.Default.Close
                        effectiveStatus.equals("paused", ignoreCase = true) || !reminder.enabled -> "Paused" to Icons.Default.Pause
                        isSnoozed -> (if (reminder.snoozedUntil > now) "Snoozed · ${((reminder.snoozedUntil - now) / 60000L).coerceAtLeast(1)}m" else "Snoozed") to Icons.Default.Snooze
                        isPostponed -> "Postponed" to Icons.Default.Schedule
                        effectiveStatus.equals("missed", ignoreCase = true) -> "Missed" to Icons.Default.NotificationsOff
                        effectiveStatus.equals("overdue", ignoreCase = true) -> "Overdue" to Icons.Default.Error
                        effectiveStatus.equals("due", ignoreCase = true) -> "Due Now" to Icons.Default.Alarm
                        effectiveStatus.equals("pending", ignoreCase = true) -> "Pending" to Icons.Default.Schedule
                        effectiveStatus.equals("upcoming", ignoreCase = true) -> "Upcoming" to Icons.Default.Schedule
                        effectiveStatus.equals("rescheduled", ignoreCase = true) -> "Postponed" to Icons.Default.Schedule
                        effectiveStatus.equals("scheduled", ignoreCase = true) -> "Scheduled" to Icons.Default.Schedule
                        else -> "Scheduled" to Icons.Default.Schedule
                    }
                    Surface(
                        shape = RoundedCornerShape(99.dp),
                        color = statusColor.copy(alpha = 0.16f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(itemStatusIcon, contentDescription = null, tint = statusColor, modifier = Modifier.size(11.dp))
                            Text(
                                text = itemStatusLabel,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = statusColor
                            )
                        }
                    }

                    if (area != null) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(99.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                .padding(horizontal = 7.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = area.name,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // Interactive State Toggle Button (FAANG Standard)
                val isActive = reminder.enabled
                val stateBg = if (isActive) extended.good.copy(alpha = 0.2f) else extended.warn.copy(alpha = 0.2f)
                val stateBorder = if (isActive) extended.good.copy(alpha = 0.4f) else extended.warn.copy(alpha = 0.4f)
                val stateText = if (isActive) extended.good else extended.warn
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = stateBg,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clickable { onToggle() }
                        .testTag("reminder_state_toggle_${reminder.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(stateText)
                        )
                        Text(
                            text = if (isActive) "Active" else "Paused",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = stateText
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Reminder Title & Time
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = reminder.title,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = if (effectiveStatus == "completed") extended.muted else MaterialTheme.colorScheme.onSurface,
                            textDecoration = if (effectiveStatus == "completed") androidx.compose.ui.text.style.TextDecoration.LineThrough else null
                        ),
                        maxLines = 2
                    )

                    Spacer(modifier = Modifier.height(2.dp))

                    val dateLabel = if (effectiveDate.isNotBlank()) " · ${DateUtils.formatDate(effectiveDate)}" else ""
                    val timeString = com.example.ui.theme.formatTime(effectiveTime)
                    val baseStyle = MaterialTheme.typography.bodySmall.copy(color = extended.muted).toSpanStyle()
                    val selectedDayStyle = androidx.compose.ui.text.SpanStyle(
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                    
                    Text(
                        text = androidx.compose.ui.text.buildAnnotatedString {
                            withStyle(baseStyle) { append("$timeString · ") }
                            if (reminder.repeat.lowercase() == "custom") {
                                val selectedDays = reminder.customDaysOfWeek.split(",")
                                val days = listOf(1 to "M", 2 to "T", 3 to "W", 4 to "T", 5 to "F", 6 to "S", 7 to "S")
                                days.forEach { (num, label) ->
                                    if (selectedDays.contains(num.toString())) {
                                        withStyle(selectedDayStyle) { append(label) }
                                    } else {
                                        withStyle(baseStyle) { append(label) }
                                    }
                                }
                            } else {
                                val repeatLabel = when (reminder.repeat.lowercase()) {
                                    "daily" -> "Daily"
                                    "weekdays" -> "Weekdays"
                                    "weekends" -> "Weekends"
                                    "weekly" -> "Weekly"
                                    "monthly" -> "Monthly"
                                    "yearly" -> "Yearly"
                                    else -> "Once"
                                }
                                withStyle(baseStyle) { append(repeatLabel) }
                            }
                            withStyle(baseStyle) { append(dateLabel) }
                        },
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            // Linked Task Pill
            if (linkedTask != null) {
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.TaskAlt,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "Task: ${linkedTask.title}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.primary
                        ),
                        maxLines = 1
                    )
                }
            }

            // Notes Preview (Sensible Max Height with Expand/Collapse)
            if (reminder.notes.isNotBlank()) {
                var notesExpanded by remember { mutableStateOf(false) }
                val isLong = reminder.notes.length > 70
                Spacer(modifier = Modifier.height(4.dp))
                Column {
                    Text(
                        text = reminder.notes,
                        style = MaterialTheme.typography.bodySmall.copy(color = extended.muted),
                        maxLines = if (notesExpanded) 8 else 1,
                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                    )
                    if (isLong) {
                        Text(
                            text = if (notesExpanded) "Show less" else "Show more",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            ),
                            modifier = Modifier
                                .clickable { notesExpanded = !notesExpanded }
                                .padding(vertical = 2.dp)
                        )
                    }
                }
            }

            // Sound Name
            if (reminder.soundName.isNotBlank() && reminder.soundName != "Default Sound") {
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Icon(Icons.Default.Audiotrack, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(12.dp))
                    Text(
                        text = reminder.soundName,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            // Active Snooze Banner
            if (isSnoozed) {
                Spacer(modifier = Modifier.height(6.dp))
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color(0xFFAB47BC).copy(alpha = 0.12f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFAB47BC).copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Default.Snooze, contentDescription = null, tint = Color(0xFFAB47BC), modifier = Modifier.size(14.dp))
                        Text(
                            text = snoozedUntilText,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFAB47BC)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = extended.line)
            Spacer(modifier = Modifier.height(8.dp))

            // Quick Actions Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    val isPaused = !reminder.enabled || effectiveStatus.equals("paused", ignoreCase = true)
                    val isActionable = effectiveStatus in listOf("due", "overdue", "snoozed") || isSnoozed

                    if (isPaused) {
                        Button(
                            onClick = onToggle,
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = Color.White
                            ),
                            modifier = Modifier.height(30.dp).testTag("reminder_resume_button_${reminder.id}")
                        ) {
                            Icon(Icons.Default.Pause, contentDescription = "Resume", modifier = Modifier.size(12.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Resume", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    } else if (effectiveStatus == "completed") {
                        OutlinedButton(
                            onClick = onComplete,
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = MaterialTheme.colorScheme.onSurface
                            ),
                            border = androidx.compose.foundation.BorderStroke(1.dp, extended.line),
                            modifier = Modifier.height(30.dp).testTag("reminder_undo_button_${reminder.id}")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Undo, contentDescription = "Undo", modifier = Modifier.size(12.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Undo", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        }
                    } else {
                        Button(
                            onClick = onComplete,
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = extended.good,
                                contentColor = Color.White
                            ),
                            modifier = Modifier.height(30.dp)
                        ) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(12.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Done", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }

                        if (isActionable) {
                            OutlinedButton(
                                onClick = onSnooze,
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, extended.line),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                modifier = Modifier.height(30.dp)
                            ) {
                                Icon(Icons.Default.Snooze, contentDescription = null, modifier = Modifier.size(12.dp))
                                Spacer(modifier = Modifier.width(3.dp))
                                Text("+5m", fontSize = 11.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}
