package com.example.ui.screens

import android.view.HapticFeedbackConstants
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Search
import com.example.ui.components.AppCardEditButton
import com.example.ui.components.AppCardDeleteButton
import com.example.ui.components.AppCardSelectionBadge
import com.example.ui.components.AppCircularIconButton
import com.example.ui.components.ChipStyle
import com.example.ui.components.CircularButtonStyle
import com.example.ui.components.MultiSelectState
import com.example.ui.components.SemanticChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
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
import com.example.data.local.DateUtils
import com.example.data.model.Area
import com.example.data.model.Habit
import com.example.data.model.HabitLog
import com.example.ui.theme.LocalExtendedColors
import kotlin.math.roundToInt

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HabitsScreen(
    habits: List<Habit>,
    habitLogs: List<HabitLog>,
    areas: List<Area>,
    searchQuery: String = "",
    areaFilter: String = "all",
    statusFilter: String = "all",
    dateFilter: String = "all",
    onSearchChange: (String) -> Unit = {},
    onAreaFilterChange: (String) -> Unit = {},
    onStatusFilterChange: (String) -> Unit = {},
    onDateFilterChange: (String) -> Unit = {},
    sortState: GlobalSortState = GlobalSortState(),
    onSortStateChange: (GlobalSortState) -> Unit = {},
    onNewHabit: () -> Unit,
    onEditHabit: (Habit) -> Unit,
    onToggleHabitToday: (String) -> Unit,
    onDeleteHabit: (String) -> Unit,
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
    val inSelectionMode = multiSelectState.isActive && multiSelectState.entityType == "habits"
    val today = DateUtils.today()
    val recentStart = DateUtils.offsetDate(-6)
    val activeAreas = areas.filter { it.active }
    val areaMap = areas.associateBy { it.id }
    val sortOptions = remember(areas) { GlobalSortEngine.getHabitSortOptions(areas) }
    
    var showFilterDrawer by remember { mutableStateOf(false) }

    var localSearchQuery by rememberSaveable(searchQuery) { mutableStateOf(searchQuery) }
    var localAreaFilter by rememberSaveable(areaFilter) { mutableStateOf(areaFilter) }
    var localStatusFilter by rememberSaveable(statusFilter) { mutableStateOf(statusFilter) }
    var cadenceFilter by rememberSaveable { mutableStateOf("all") }

    val cadenceOptions = listOf(
        "all" to "All Targets",
        "daily" to "Daily (7x/wk)",
        "high" to "5–6x/wk",
        "moderate" to "3–4x/wk",
        "light" to "1–2x/wk"
    )

    val activeFilterCount = (if (localStatusFilter != "all") 1 else 0) +
            (if (localAreaFilter != "all") 1 else 0) +
            (if (cadenceFilter != "all") 1 else 0)

    val isFilterActive = localSearchQuery.isNotBlank() || activeFilterCount > 0

    val filteredHabits = remember(habits, habitLogs, localSearchQuery, localAreaFilter, localStatusFilter, cadenceFilter, today) {
        habits.filter { h ->
            val matchesSearch = localSearchQuery.isBlank() ||
                    h.name.contains(localSearchQuery, ignoreCase = true) ||
                    h.cat.contains(localSearchQuery, ignoreCase = true)
            val matchesArea = localAreaFilter == "all" || h.cat == localAreaFilter
            val isTodayLogged = habitLogs.any { it.habitId == h.id && it.date == today }
            val matchesStatus = when (localStatusFilter.lowercase()) {
                "due_today" -> !isTodayLogged
                "done_today" -> isTodayLogged
                "active" -> h.active
                else -> true
            }
            val matchesCadence = when (cadenceFilter) {
                "daily" -> h.target >= 7
                "high" -> h.target in 5..6
                "moderate" -> h.target in 3..4
                "light" -> h.target in 1..2
                else -> true
            }
            matchesSearch && matchesArea && matchesStatus && matchesCadence
        }
    }

    val displayHabits = remember(filteredHabits, sortState, sortOptions) {
        GlobalSortEngine.applySort(
            items = filteredHabits,
            sortState = sortState,
            options = sortOptions,
            getCreatedTime = { it.createdAt },
            getId = { it.id }
        )
    }

    val activeFilterChips = buildList {
        if (localStatusFilter != "all") {
            add(com.example.ui.components.ActiveFilterChip(localStatusFilter.replace("_", " ").replaceFirstChar { it.uppercase() }) {
                localStatusFilter = "all"
                onStatusFilterChange("all")
            })
        }
        if (localAreaFilter != "all") {
            add(com.example.ui.components.ActiveFilterChip(areas.find { it.id == localAreaFilter }?.name ?: localAreaFilter) {
                localAreaFilter = "all"
                onAreaFilterChange("all")
            })
        }
        if (cadenceFilter != "all") {
            add(com.example.ui.components.ActiveFilterChip(cadenceOptions.find { it.first == cadenceFilter }?.second ?: cadenceFilter) {
                cadenceFilter = "all"
            })
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        val displayedHabitIds = remember(displayHabits) { displayHabits.map { it.id } }
        // Sticky Header
        AppTopBar(
            title = "Habits",
            onBack = onBack,
            multiSelectState = multiSelectState,
            allDisplayedIds = displayedHabitIds,
            onSelectAllToggle = { onToggleSelectAll?.invoke(displayedHabitIds) },
            onClearMultiSelect = onClearMultiSelect,
            actions = {
                if (!inSelectionMode) {
                    AppCircularIconButton(
                        icon = Icons.Default.Add,
                        contentDescription = "Add Habit",
                        onClick = onNewHabit,
                        style = CircularButtonStyle.Tinted,
                        modifier = Modifier.testTag("add_habit_button")
                    )
                }
            }
        )

        var isSortExpanded by remember { mutableStateOf(false) }

        // Unified Search Bar & Filter Toggle Button
        AppFilterBar(
            searchQuery = localSearchQuery,
            onSearchChange = {
                localSearchQuery = it
                onSearchChange(it)
            },
            isFilterDrawerOpen = showFilterDrawer,
            onToggleFilterDrawer = { showFilterDrawer = !showFilterDrawer },
            activeFilterCount = activeFilterCount,
            searchPlaceholder = "Search habits...",
            searchTestTag = "habit_search_input",
            toggleTestTag = "filter_toggle_button",
            isSortExpanded = isSortExpanded,
            onToggleSort = { isSortExpanded = !isSortExpanded },
            isSortActive = !sortState.isDefault()
        )

        // Removable applied-filter chips
        AppActiveFiltersSummary(
            chips = activeFilterChips,
            onClearAll = {
                localStatusFilter = "all"
                localAreaFilter = "all"
                cadenceFilter = "all"
                localSearchQuery = ""
                onStatusFilterChange("all")
                onAreaFilterChange("all")
                onDateFilterChange("all")
                onSearchChange("")
            }
        )

        // Filter Bottom Sheet (draft state committed only on Apply filters)
        var draftStatusFilter by remember(showFilterDrawer, localStatusFilter) { mutableStateOf(localStatusFilter) }
        var draftAreaFilter by remember(showFilterDrawer, localAreaFilter) { mutableStateOf(localAreaFilter) }
        var draftCadenceFilter by remember(showFilterDrawer, cadenceFilter) { mutableStateOf(cadenceFilter) }
        val hasDraftHabitFilters = draftStatusFilter != "all" || draftAreaFilter != "all" || draftCadenceFilter != "all"

        AppFilterDrawer(
            visible = showFilterDrawer,
            hasActiveFilters = hasDraftHabitFilters,
            onDismiss = { showFilterDrawer = false },
            onResetAll = {
                draftStatusFilter = "all"
                draftAreaFilter = "all"
                draftCadenceFilter = "all"
            },
            onApply = {
                localStatusFilter = draftStatusFilter
                localAreaFilter = draftAreaFilter
                cadenceFilter = draftCadenceFilter
                onStatusFilterChange(draftStatusFilter)
                onAreaFilterChange(draftAreaFilter)
            },
            detailedFiltersContent = {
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

                    AppDropdownFilterButton(
                        label = "Target",
                        selectedValue = draftCadenceFilter,
                        options = cadenceOptions,
                        onOptionSelected = { draftCadenceFilter = it },
                        isHighlighted = draftCadenceFilter != "all",
                        modifier = Modifier.weight(1f)
                    )
                }

                AppDropdownFilterButton(
                    label = "Status",
                    selectedValue = draftStatusFilter,
                    options = listOf(
                        "all" to "All habits",
                        "due_today" to "Due today",
                        "done_today" to "Completed today",
                        "active" to "Active only"
                    ),
                    onOptionSelected = { draftStatusFilter = it },
                    isHighlighted = draftStatusFilter != "all",
                    modifier = Modifier.fillMaxWidth()
                )
            }
        )

        // Global Sort Bar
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

        // Scrollable List
        val listState = com.example.ui.components.rememberPreservedLazyListState(
            itemCount = displayHabits.size,
            filterOrSortKey = displayHabits
        )
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (displayHabits.isEmpty()) {
                item {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = androidx.compose.foundation.BorderStroke(1.dp, extended.line),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 20.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "No habits match the filters.",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 14.sp
                            )
                        }
                    }
                }
            } else {
                items(displayHabits, key = { it.id }) { habit ->
                    val isSelected = multiSelectState.isSelected(habit.id)
                    val logsCount = habitLogs.count { it.habitId == habit.id && it.date >= recentStart }
                    val isTodayLogged = habitLogs.any { it.habitId == habit.id && it.date == today }
                    val target = maxOf(1, habit.target)
                    val percent = minOf(100, ((logsCount.toDouble() / target) * 100).roundToInt())
                    val areaName = areaMap[habit.cat]?.name ?: habit.cat

                    val cardBorder = if (isSelected) {
                        androidx.compose.foundation.BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary)
                    } else {
                        androidx.compose.foundation.BorderStroke(1.dp, extended.line)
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
                            .combinedClickable(
                                onClick = {
                                    if (inSelectionMode) {
                                        onToggleSelection(habit.id)
                                    } else {
                                        onEditHabit(habit)
                                    }
                                },
                                onLongClick = {
                                    view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
                                    if (!inSelectionMode) {
                                        onStartMultiSelect("habits", habit.id)
                                    } else {
                                        onToggleSelection(habit.id)
                                    }
                                }
                            )
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top
                            ) {
                                Row(
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    AppCardSelectionBadge(
                                        isSelected = isSelected,
                                        inSelectionMode = inSelectionMode
                                    )

                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = habit.name,
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        )
                                        Text(
                                            text = "$areaName · ${habit.target} ${habit.unit}",
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                fontWeight = FontWeight.Medium
                                            )
                                        )
                                    }
                                }

                                SemanticChip(
                                    text = "$logsCount/${habit.target} ($percent%)",
                                    style = ChipStyle.Accent
                                )
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            // Bottom Actions: Check in / Undo Check in (Today) + Edit Button
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Button(
                                    onClick = { onToggleHabitToday(habit.id) },
                                    shape = RoundedCornerShape(10.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (isTodayLogged) extended.good.copy(alpha = 0.16f)
                                        else MaterialTheme.colorScheme.primary,
                                        contentColor = if (isTodayLogged) extended.good
                                        else MaterialTheme.colorScheme.onPrimary
                                    ),
                                    modifier = Modifier.height(36.dp)
                                ) {
                                    Text(
                                        text = if (isTodayLogged) "Completed Today (Undo)" else "Check in Today",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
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

