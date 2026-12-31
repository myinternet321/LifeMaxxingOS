package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Today
import com.example.ui.components.AppIcons
import com.example.ui.components.AppSearchField
import com.example.ui.components.horizontalTabSwipe
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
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
import com.example.data.local.DateUtils
import com.example.data.model.Area
import com.example.data.model.Goal
import com.example.data.model.Habit
import com.example.data.model.HabitLog
import com.example.data.model.JournalEntry
import com.example.data.model.Reminder
import com.example.data.model.ReminderOccurrence
import com.example.data.model.ScheduleEvent
import com.example.data.model.Task
import com.example.ui.components.AppTopBar
import com.example.ui.screens.calendar.ActivityTypeFilter
import com.example.ui.screens.calendar.AgendaDateCard
import com.example.ui.screens.calendar.AgendaListView
import com.example.ui.screens.calendar.CalendarAnalysisView
import com.example.ui.screens.calendar.CalendarCalculator
import com.example.ui.screens.calendar.CalendarFilterState
import com.example.ui.screens.calendar.CalendarViewMode
import com.example.ui.screens.calendar.DayDetailHistoryView
import com.example.ui.screens.calendar.GoalMilestonesCalendarView
import com.example.ui.screens.calendar.MonthCalendarView
import com.example.ui.screens.calendar.ScheduleTimeBlockView
import com.example.ui.screens.calendar.StatusFilter
import com.example.ui.screens.calendar.TimeRangePreset
import com.example.ui.screens.calendar.TimelineVerticalView
import com.example.ui.screens.calendar.UnifiedCalendarItem
import com.example.ui.screens.calendar.WeekAgendaOverview
import com.example.ui.screens.calendar.WeekCalendarView
import com.example.ui.screens.calendar.YearConsistencyView
import com.example.ui.theme.LocalExtendedColors

@Composable
fun CalendarScreen(
    tasks: List<Task>,
    habits: List<Habit>,
    habitLogs: List<HabitLog>,
    events: List<ScheduleEvent>,
    reminders: List<Reminder>,
    areas: List<Area>,
    journalEntries: List<JournalEntry>,
    goals: List<Goal> = emptyList(),
    contextualDate: String = "",
    onDateSelected: (String) -> Unit = {},
    onToggleTask: (String) -> Unit,
    onToggleHabitLog: (String, String) -> Unit = { _, _ -> },
    onNewTask: (String) -> Unit,
    onNewGoal: (String) -> Unit = {},
    onNewHabit: (String) -> Unit = {},
    onNewEvent: (String) -> Unit,
    onNewReminder: (String) -> Unit = {},
    onOpenTask: (Task) -> Unit = {},
    onOpenHabit: (Habit) -> Unit = {},
    onOpenGoal: (Goal) -> Unit = {},
    onOpenEvent: (ScheduleEvent) -> Unit = {},
    onOpenReminder: (Reminder, String) -> Unit = { _, _ -> },
    onOpenJournal: (String, String) -> Unit = { _, _ -> },
    onSaveDayNote: (String, String) -> Unit,
    onUpdateJournal: (String, String, String) -> Unit = { _, _, _ -> },
    onDeleteJournal: (String) -> Unit = {},
    onDeleteTask: (String) -> Unit = {},
    onDeleteEvent: (String) -> Unit = {},
    onBack: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val extended = LocalExtendedColors.current
    val today = remember { DateUtils.today() }

    // Selected date starts from contextual date if available, else today
    var selectedDate by remember {
        mutableStateOf(if (contextualDate.isNotBlank()) contextualDate else today)
    }

    // Default Calendar view is MONTH (Requirement 2)
    var currentViewMode by remember { mutableStateOf(CalendarViewMode.MONTH) }

    // Independent Search and Filter States (Requirement 7)
    var isSearchBarOpen by remember { mutableStateOf(false) }
    var isFilterBarOpen by remember { mutableStateOf(false) }
    var filterState by remember { mutableStateOf(CalendarFilterState()) }

    var selectedItemDetail by remember { mutableStateOf<UnifiedCalendarItem?>(null) }
    var isAddMenuOpen by remember { mutableStateOf(false) }
    var showYearPicker by remember { mutableStateOf(false) }

    // Sync selected date with parent ViewModel
    val updateDate: (String) -> Unit = { newDate ->
        selectedDate = newDate
        onDateSelected(newDate)
    }

    // Build unified time-intelligence database (Cached & anchored to today for instant date switching)
    val allUnifiedItems = remember(tasks, events, habits, habitLogs, goals, reminders, journalEntries, today) {
        CalendarCalculator.buildUnifiedItems(
            tasks = tasks,
            events = events,
            habits = habits,
            habitLogs = habitLogs,
            goals = goals,
            reminders = reminders,
            journal = journalEntries,
            currentDate = today
        )
    }

    // Filtered items based on independent search query and filters
    val filteredItems = remember(allUnifiedItems, filterState, selectedDate) {
        CalendarCalculator.filterItems(allUnifiedItems, filterState, selectedDate)
    }

    // Deep-dive item click handler (Requirement 8 & 9)
    val handleItemClick: (UnifiedCalendarItem) -> Unit = { item ->
        if (item.type == ActivityTypeFilter.JOURNAL) {
            onOpenJournal(item.id, item.date)
        } else {
            when (val obj = item.originalObject) {
                is Task -> onOpenTask(obj)
                is Habit -> onOpenHabit(obj)
                is Goal -> onOpenGoal(obj)
                is ReminderOccurrence -> onOpenReminder(obj.reminder, obj.date)
                is Reminder -> onOpenReminder(obj, item.date)
                is ScheduleEvent -> onOpenEvent(obj)
                else -> { selectedItemDetail = item }
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        val hasCustomRange = !filterState.customStartDate.isNullOrBlank() && !filterState.customEndDate.isNullOrBlank()
        val hasCalendarFilters = hasCustomRange ||
            filterState.timeRange != TimeRangePreset.THIS_MONTH ||
            filterState.typeFilter != ActivityTypeFilter.ALL ||
            filterState.statusFilter != StatusFilter.ALL
        val calendarActiveFilterCount = (if (hasCustomRange || filterState.timeRange != TimeRangePreset.THIS_MONTH) 1 else 0) +
            (if (filterState.typeFilter != ActivityTypeFilter.ALL) 1 else 0) +
            (if (filterState.statusFilter != StatusFilter.ALL) 1 else 0)

        // 1. Sticky Native Top Bar with Expandable Header Search
        AppTopBar(
            title = "Calendar",
            onBack = onBack,
            searchActive = isSearchBarOpen,
            searchQuery = filterState.searchQuery,
            onSearchQueryChange = { filterState = filterState.copy(searchQuery = it) },
            onSearchActiveChange = { isSearchBarOpen = it },
            searchPlaceholder = "Search calendar items...",
            searchTestTag = "calendar_search_input",
            actions = {
                // Today button
                Button(
                    onClick = { updateDate(today) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (selectedDate == today) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = if (selectedDate == today) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
                    ),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    modifier = Modifier.height(34.dp).testTag("calendar_today_button")
                ) {
                    Icon(AppIcons.Calendar, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(5.dp))
                    Text("Today", fontSize = 12.sp, fontWeight = FontWeight.Medium)
                }

                // Expandable Header Search action (coherent with all other screens)
                com.example.ui.components.AppHeaderSearchAction(
                    onClick = { isSearchBarOpen = true },
                    hasActiveQuery = filterState.searchQuery.isNotBlank(),
                    testTag = "calendar_search_toggle_button"
                )

                // Filter action (coherent with all other screens)
                com.example.ui.components.AppFilterSortAction(
                    onClick = { isFilterBarOpen = !isFilterBarOpen },
                    activeFilterCount = calendarActiveFilterCount,
                    isOpen = isFilterBarOpen,
                    testTag = "calendar_filter_button"
                )
            }
        )

        // 2. View Mode Selector Bar (Month is default)
        com.example.ui.components.AppSegmentedTabs(
            tabs = CalendarViewMode.values().map { mode ->
                com.example.ui.components.AppSegmentedTabItem(key = mode, label = mode.label)
            },
            selectedKey = currentViewMode,
            onSelect = { currentViewMode = it },
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        )

        // 3. Removable applied-filter chips (shown only when Calendar filters are active)
        val calendarFilterChips = buildList {
            if (hasCustomRange) {
                val rangeLabel = "${DateUtils.formatDate(filterState.customStartDate!!)} – ${DateUtils.formatDate(filterState.customEndDate!!)}"
                add(com.example.ui.components.ActiveFilterChip(rangeLabel) {
                    filterState = filterState.copy(customStartDate = null, customEndDate = null)
                })
            } else if (filterState.timeRange != TimeRangePreset.THIS_MONTH) {
                add(com.example.ui.components.ActiveFilterChip(filterState.timeRange.label) {
                    filterState = filterState.copy(timeRange = TimeRangePreset.THIS_MONTH)
                })
            }
            if (filterState.typeFilter != ActivityTypeFilter.ALL) {
                add(com.example.ui.components.ActiveFilterChip(filterState.typeFilter.label) {
                    filterState = filterState.copy(typeFilter = ActivityTypeFilter.ALL)
                })
            }
            if (filterState.statusFilter != StatusFilter.ALL) {
                add(com.example.ui.components.ActiveFilterChip(filterState.statusFilter.label) {
                    filterState = filterState.copy(statusFilter = StatusFilter.ALL)
                })
            }
        }
        com.example.ui.components.AppActiveFiltersSummary(
            chips = calendarFilterChips,
            onClearAll = {
                filterState = filterState.copy(
                    timeRange = TimeRangePreset.THIS_MONTH,
                    typeFilter = ActivityTypeFilter.ALL,
                    statusFilter = StatusFilter.ALL,
                    customStartDate = null,
                    customEndDate = null
                )
            }
        )

        // Filter Bottom Sheet (preset or custom From/To date range; closing preserves Search)
        var draftFilterState by remember(isFilterBarOpen, filterState) { mutableStateOf(filterState) }

        com.example.ui.components.AppFilterSortSheet<UnifiedCalendarItem>(
            visible = isFilterBarOpen,
            onDismiss = { isFilterBarOpen = false },
            title = "Filter",
            onResetDraft = {
                draftFilterState = draftFilterState.copy(
                    timeRange = TimeRangePreset.THIS_MONTH,
                    typeFilter = ActivityTypeFilter.ALL,
                    statusFilter = StatusFilter.ALL,
                    customStartDate = null,
                    customEndDate = null
                )
            },
            onApply = {
                val appliedCustom = !draftFilterState.customStartDate.isNullOrBlank() && !draftFilterState.customEndDate.isNullOrBlank()
                filterState = filterState.copy(
                    timeRange = draftFilterState.timeRange,
                    typeFilter = draftFilterState.typeFilter,
                    statusFilter = draftFilterState.statusFilter,
                    customStartDate = draftFilterState.customStartDate,
                    customEndDate = draftFilterState.customEndDate
                )
                if (appliedCustom) {
                    currentViewMode = CalendarViewMode.AGENDA
                }
            },
            filtersContent = {
                // Custom 2-date range (From / To)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    com.example.ui.components.DatePickerField(
                        value = draftFilterState.customStartDate ?: "",
                        onValueChange = { start ->
                            draftFilterState = draftFilterState.copy(
                                customStartDate = start.ifBlank { null }
                            )
                        },
                        label = "From date",
                        modifier = Modifier.weight(1f)
                    )
                    com.example.ui.components.DatePickerField(
                        value = draftFilterState.customEndDate ?: "",
                        onValueChange = { end ->
                            draftFilterState = draftFilterState.copy(
                                customEndDate = end.ifBlank { null }
                            )
                        },
                        label = "To date",
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    com.example.ui.components.AppDropdownFilterButton(
                        label = "Range",
                        selectedValue = draftFilterState.timeRange.name,
                        options = TimeRangePreset.values().map { it.name to it.label },
                        onOptionSelected = { key ->
                            draftFilterState = draftFilterState.copy(
                                timeRange = TimeRangePreset.valueOf(key),
                                customStartDate = null,
                                customEndDate = null
                            )
                        },
                        isHighlighted = draftFilterState.timeRange != TimeRangePreset.THIS_MONTH &&
                            draftFilterState.customStartDate.isNullOrBlank(),
                        modifier = Modifier.weight(1f)
                    )

                    com.example.ui.components.AppDropdownFilterButton(
                        label = "Type",
                        selectedValue = draftFilterState.typeFilter.name,
                        options = ActivityTypeFilter.values().map { it.name to it.label },
                        onOptionSelected = { key ->
                            draftFilterState = draftFilterState.copy(typeFilter = ActivityTypeFilter.valueOf(key))
                        },
                        isHighlighted = draftFilterState.typeFilter != ActivityTypeFilter.ALL,
                        modifier = Modifier.weight(1f)
                    )
                }

                com.example.ui.components.AppFilterChoiceGroup(
                    label = "Status",
                    options = StatusFilter.values().map { it.name to it.label },
                    selectedKey = draftFilterState.statusFilter.name,
                    onSelect = { key ->
                        draftFilterState = draftFilterState.copy(statusFilter = StatusFilter.valueOf(key))
                    }
                )
            }
        )

        // 5. Date Navigation Bar (for Day, Week, Month)
        if (currentViewMode != CalendarViewMode.AGENDA) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = {
                        val newDate = when (currentViewMode) {
                            CalendarViewMode.MONTH -> DateUtils.offsetMonths(selectedDate, -1)
                            CalendarViewMode.WEEK -> DateUtils.offsetDays(selectedDate, -7)
                            else -> DateUtils.offsetDays(selectedDate, -1)
                        }
                        updateDate(newDate)
                    }
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Previous")
                }

                Surface(
                    onClick = { showYearPicker = true },
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                    border = BorderStroke(1.dp, extended.line),
                    modifier = Modifier.clip(RoundedCornerShape(12.dp))
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = when (currentViewMode) {
                                    CalendarViewMode.MONTH -> DateUtils.formatMonthYear(selectedDate)
                                    CalendarViewMode.WEEK -> "Week of ${DateUtils.formatDate(selectedDate)}"
                                    else -> DateUtils.formatFullDate(selectedDate)
                                },
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Medium)
                            )
                        }
                        Icon(
                            imageVector = Icons.Default.ArrowDropDown,
                            contentDescription = "Select Year",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                IconButton(
                    onClick = {
                        val newDate = when (currentViewMode) {
                            CalendarViewMode.MONTH -> DateUtils.offsetMonths(selectedDate, 1)
                            CalendarViewMode.WEEK -> DateUtils.offsetDays(selectedDate, 7)
                            else -> DateUtils.offsetDays(selectedDate, 1)
                        }
                        updateDate(newDate)
                    }
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Next")
                }
            }
        }

        // 6. View Mode Content Container (consistent directional slide on tab click and swipe)
        val weekListState = rememberLazyListState()
        val coroutineScope = rememberCoroutineScope()

        com.example.ui.components.AppTabContent(
            tabKeys = CalendarViewMode.values().toList(),
            selectedKey = currentViewMode,
            onSelect = { currentViewMode = it },
            label = "calendar_tab_transition",
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) { activeMode ->
            if (activeMode == CalendarViewMode.WEEK) {
                val weekStart = remember(selectedDate) { DateUtils.startOfWeek(selectedDate) }
                val weekDates = remember(weekStart) {
                    (0..6).map { offset -> DateUtils.offsetDays(weekStart, offset) }
                }
                val weekItemsByDate = remember(filteredItems, weekDates) {
                    val set = weekDates.toSet()
                    filteredItems
                        .filter { it.date in set }
                        .sortedWith(compareBy({ it.date }, { it.time.ifBlank { "23:59" } }))
                        .groupBy { it.date }
                }
                val daysToShow = remember(weekDates, weekItemsByDate, selectedDate) {
                    weekDates.filter { d -> !weekItemsByDate[d].isNullOrEmpty() || d == selectedDate }
                }

                Column(modifier = Modifier.fillMaxSize()) {
                    Box(modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp)) {
                        WeekCalendarView(
                            anchorDate = selectedDate,
                            selectedDate = selectedDate,
                            items = allUnifiedItems,
                            onSelectDate = { tappedDate ->
                                updateDate(tappedDate)
                                val targetIdx = daysToShow.indexOf(tappedDate).takeIf { it >= 0 } ?: 0
                                coroutineScope.launch {
                                    weekListState.animateScrollToItem(targetIdx)
                                }
                            }
                        )
                    }
                    LazyColumn(
                        state = weekListState,
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 8.dp, bottom = 96.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(daysToShow, key = { it }) { dayDate ->
                            AgendaDateCard(
                                date = dayDate,
                                dateItems = weekItemsByDate[dayDate].orEmpty(),
                                onToggleTask = onToggleTask,
                                onItemClick = handleItemClick,
                                isHighlighted = dayDate == selectedDate
                            )
                        }
                    }
                }
            } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 6.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                when (activeMode) {
                    CalendarViewMode.MONTH -> {
                        item {
                            MonthCalendarView(
                                currentMonthDate = selectedDate,
                                selectedDate = selectedDate,
                                items = allUnifiedItems,
                                onSelectDate = { updateDate(it) }
                            )
                        }
                        item {
                            DayDetailHistoryView(
                                dateStr = selectedDate,
                                items = filteredItems,
                                areas = areas,
                                habits = habits,
                                onToggleTask = onToggleTask,
                                onToggleHabitLog = onToggleHabitLog,
                                onSaveDayNote = onSaveDayNote,
                                onUpdateJournal = onUpdateJournal,
                                onDeleteJournal = onDeleteJournal,
                                onOpenJournal = onOpenJournal,
                                onItemClick = handleItemClick,
                                onNewTask = onNewTask,
                                onNewEvent = onNewEvent
                            )
                        }
                    }

                    CalendarViewMode.WEEK -> Unit

                    CalendarViewMode.DAY -> {
                        item {
                            WeekCalendarView(
                                anchorDate = selectedDate,
                                selectedDate = selectedDate,
                                items = allUnifiedItems,
                                onSelectDate = { updateDate(it) }
                            )
                        }
                        item {
                            TimelineVerticalView(
                                dateStr = selectedDate,
                                items = filteredItems,
                                onToggleTask = onToggleTask,
                                onItemClick = handleItemClick
                            )
                        }
                    }

                    CalendarViewMode.AGENDA -> {
                        item {
                            AgendaListView(
                                items = filteredItems,
                                onToggleTask = onToggleTask,
                                onItemClick = handleItemClick
                            )
                        }
                    }
                }
            }
            }
        }
    }

    // Item Detail Fallback Dialog (if not recognized)
    selectedItemDetail?.let { item ->
        AlertDialog(
            onDismissRequest = { selectedItemDetail = null },
            title = {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Type: ${item.type.label}", fontSize = 12.sp, color = extended.muted)
                    Text("Date: ${DateUtils.formatDateTime(item.date)}", fontSize = 12.sp)
                    if (item.time.isNotBlank()) {
                        Text("Time: ${com.example.ui.theme.formatTime(item.time)}${if (item.endTime.isNotBlank()) " – ${com.example.ui.theme.formatTime(item.endTime)}" else ""}", fontSize = 12.sp)
                    }
                    if (item.notes.isNotBlank()) {
                        Text("Notes: ${item.notes}", fontSize = 13.sp)
                    }
                    Text("Status: ${if (item.isCompleted) "Completed" else if (item.isOverdue) "Overdue" else "Pending"}", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            },
            confirmButton = {
                if (item.type == ActivityTypeFilter.TASKS) {
                    Button(
                        onClick = {
                            onToggleTask(item.id)
                            selectedItemDetail = null
                        }
                    ) {
                        Text(if (item.isCompleted) "Mark Incomplete" else "Mark Done")
                    }
                } else {
                    Button(onClick = { selectedItemDetail = null }) {
                        Text("Close")
                    }
                }
            },
            dismissButton = {
                if (item.type == ActivityTypeFilter.TASKS) {
                    TextButton(onClick = { selectedItemDetail = null }) {
                        Text("Close")
                    }
                }
            }
        )
    }

    // Contextual Quick Add Dialog from Calendar (Defaulting to selected date)
    if (isAddMenuOpen) {
        AlertDialog(
            onDismissRequest = { isAddMenuOpen = false },
            title = { Text("Create for ${DateUtils.formatDate(selectedDate)}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = {
                            isAddMenuOpen = false
                            onNewTask(selectedDate)
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Add New Task")
                    }
                    Button(
                        onClick = {
                            isAddMenuOpen = false
                            onNewHabit(selectedDate)
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Add New Habit")
                    }
                    Button(
                        onClick = {
                            isAddMenuOpen = false
                            onNewGoal(selectedDate)
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Add New Goal")
                    }
                    Button(
                        onClick = {
                            isAddMenuOpen = false
                            onNewEvent(selectedDate)
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Add Time Block")
                    }
                    Button(
                        onClick = {
                            isAddMenuOpen = false
                            onNewReminder(selectedDate)
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Add Reminder")
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { isAddMenuOpen = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Year Picker Dialog
    if (showYearPicker) {
        val currentSelectedYear = remember(selectedDate) { DateUtils.getYear(selectedDate) }
        val currentActualYear = remember(today) { DateUtils.getYear(today) }
        CalendarYearPickerDialog(
            selectedYear = currentSelectedYear,
            currentYear = currentActualYear,
            onYearSelected = { newYear ->
                val newDate = DateUtils.setYear(selectedDate, newYear)
                updateDate(newDate)
                showYearPicker = false
            },
            onDismiss = { showYearPicker = false }
        )
    }
}

@Composable
fun CalendarYearPickerDialog(
    selectedYear: Int,
    currentYear: Int,
    onYearSelected: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    val extended = LocalExtendedColors.current
    val years = remember { (1970..2060).toList() }
    val initialIndex = remember { (years.indexOf(selectedYear).coerceAtLeast(0) / 3).coerceAtLeast(0) }
    val gridState = rememberLazyGridState(initialFirstVisibleItemIndex = initialIndex)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Select Year",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                )
                TextButton(
                    onClick = {
                        onYearSelected(currentYear)
                    }
                ) {
                    Text("Today ($currentYear)", fontWeight = FontWeight.Bold)
                }
            }
        },
        text = {
            Box(
                modifier = Modifier
                    .height(280.dp)
                    .fillMaxWidth()
            ) {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    state = gridState,
                    contentPadding = PaddingValues(vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(years) { year ->
                        val isSelected = year == selectedYear
                        val isCurrent = year == currentYear
                        Surface(
                            onClick = { onYearSelected(year) },
                            shape = RoundedCornerShape(10.dp),
                            color = when {
                                isSelected -> MaterialTheme.colorScheme.primary
                                isCurrent -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                                else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                            },
                            border = BorderStroke(
                                1.dp,
                                if (isSelected) MaterialTheme.colorScheme.primary else extended.line
                            ),
                            modifier = Modifier
                                .height(44.dp)
                                .clip(RoundedCornerShape(10.dp))
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.fillMaxSize()
                            ) {
                                Text(
                                    text = year.toString(),
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = if (isSelected || isCurrent) FontWeight.Bold else FontWeight.Normal,
                                        color = when {
                                            isSelected -> MaterialTheme.colorScheme.onPrimary
                                            isCurrent -> MaterialTheme.colorScheme.onPrimaryContainer
                                            else -> MaterialTheme.colorScheme.onSurface
                                        }
                                    )
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
