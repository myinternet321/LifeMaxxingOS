package com.example.ui.screens

import android.view.HapticFeedbackConstants
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import com.example.ui.components.AppCardEditButton
import com.example.ui.components.AppCardDeleteButton
import com.example.ui.components.AppCardContextButton
import com.example.ui.components.AppCardSelectionBadge
import com.example.ui.components.MultiSelectState
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Area
import com.example.ui.components.AppActiveFiltersSummary
import com.example.ui.components.AppActiveSortSummary
import com.example.ui.components.AppDropdownFilterButton
import com.example.ui.components.AppFilterBar
import com.example.ui.components.AppFilterChipRow
import com.example.ui.components.AppFilterDrawer
import com.example.ui.components.AppTopBar
import com.example.ui.components.AreaIcon
import com.example.ui.components.GlobalSortDrawer
import com.example.ui.components.GlobalSortEngine
import com.example.ui.components.GlobalSortState
import com.example.ui.components.rememberPreservedLazyListState
import com.example.ui.theme.LocalExtendedColors
import kotlin.math.max
import kotlin.math.roundToInt

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AreasScreen(
    areas: List<Area>,
    onNewArea: () -> Unit,
    onEditArea: (Area) -> Unit,
    onToggleAreaActive: (String) -> Unit,
    onDeleteArea: (String) -> Unit,
    tasks: List<com.example.data.model.Task> = emptyList(),
    habits: List<com.example.data.model.Habit> = emptyList(),
    habitLogs: List<com.example.data.model.HabitLog> = emptyList(),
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
    val inSelectionMode = multiSelectState.isActive && multiSelectState.entityType == "areas"
    val totalWeight = max(1, areas.filter { it.active }.sumOf { it.weight })
    val today = remember { com.example.data.local.DateUtils.today() }
    val todayDoneHabitIds = remember(habitLogs, today) {
        habitLogs.filter { it.date == today }.map { it.habitId }.toSet()
    }

    var searchQuery by rememberSaveable { mutableStateOf("") }
    var statusFilter by rememberSaveable { mutableStateOf("all") }
    var weightFilter by rememberSaveable { mutableStateOf("all") }
    var sortState by remember { mutableStateOf(GlobalSortState()) }
    var showFilterDrawer by remember { mutableStateOf(false) }
    var isSortExpanded by remember { mutableStateOf(false) }

    val sortOptions = remember { GlobalSortEngine.getAreaSortOptions() }

    val filteredAreas = remember(areas, searchQuery, statusFilter, weightFilter) {
        areas.filter { a ->
            val matchesQuery = searchQuery.isBlank() ||
                a.name.contains(searchQuery, ignoreCase = true) ||
                a.id.contains(searchQuery, ignoreCase = true)

            val matchesStatus = when (statusFilter) {
                "active" -> a.active
                "disabled" -> !a.active
                else -> true
            }

            val matchesWeight = when (weightFilter) {
                "all" -> true
                else -> a.weight == (weightFilter.toIntOrNull() ?: a.weight)
            }

            matchesQuery && matchesStatus && matchesWeight
        }
    }

    val displayAreas = remember(filteredAreas, sortState, sortOptions) {
        GlobalSortEngine.applySort(
            items = filteredAreas,
            sortState = sortState,
            options = sortOptions,
            getCreatedTime = { 0L },
            getId = { it.id }
        )
    }

    val activeFilterCount = (if (statusFilter != "all") 1 else 0) +
        (if (weightFilter != "all") 1 else 0)

    val activeFiltersSummary = mutableListOf<String>()
    if (statusFilter != "all") activeFiltersSummary.add(statusFilter.replaceFirstChar { it.uppercase() })
    if (weightFilter != "all") activeFiltersSummary.add("Weight $weightFilter")

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        val displayedAreaIds = remember(displayAreas) { displayAreas.map { it.id } }
        var isSearchActive by remember { mutableStateOf(searchQuery.isNotEmpty()) }

        AppTopBar(
            title = "Life Areas",
            onBack = onBack,
            multiSelectState = multiSelectState,
            allDisplayedIds = displayedAreaIds,
            onSelectAllToggle = { onToggleSelectAll?.invoke(displayedAreaIds) },
            onClearMultiSelect = onClearMultiSelect,
            searchActive = isSearchActive,
            searchQuery = searchQuery,
            onSearchQueryChange = { searchQuery = it },
            onSearchActiveChange = { isSearchActive = it },
            searchPlaceholder = "Search areas...",
            searchTestTag = "area_search_input",
            actions = {
                if (!inSelectionMode) {
                    com.example.ui.components.AppHeaderSearchAction(
                        onClick = { isSearchActive = true },
                        hasActiveQuery = searchQuery.isNotBlank()
                    )
                    com.example.ui.components.AppFilterSortAction(
                        onClick = { showFilterDrawer = true },
                        activeFilterCount = activeFilterCount,
                        isSortActive = !sortState.isDefault(),
                        isOpen = showFilterDrawer,
                        testTag = "area_filter_toggle_button"
                    )
                    com.example.ui.components.AppCircularIconButton(
                        icon = Icons.Default.Add,
                        contentDescription = "Add Area",
                        onClick = onNewArea,
                        style = com.example.ui.components.CircularButtonStyle.Tinted,
                        modifier = Modifier.testTag("add_area_button")
                    )
                }
            }
        )

        // Removable applied-filter chips
        val activeFilterChips = buildList {
            if (statusFilter != "all") {
                add(com.example.ui.components.ActiveFilterChip(statusFilter.replaceFirstChar { it.uppercase() }) {
                    statusFilter = "all"
                })
            }
            if (weightFilter != "all") {
                add(com.example.ui.components.ActiveFilterChip("Weight: ${weightFilter.replaceFirstChar { it.uppercase() }}") {
                    weightFilter = "all"
                })
            }
        }
        AppActiveFiltersSummary(
            chips = activeFilterChips,
            onClearAll = {
                statusFilter = "all"
                weightFilter = "all"
            }
        )

        // Active Sort Indicator Badge (if not default)
        AppActiveSortSummary(
            sortState = sortState,
            options = sortOptions,
            onResetSort = { sortState = GlobalSortState() }
        )

        // Combined Filter & Sort Bottom Sheet
        var draftSortState by remember(showFilterDrawer, sortState) { mutableStateOf(sortState) }
        var draftStatusFilter by remember(showFilterDrawer, statusFilter) { mutableStateOf(statusFilter) }
        var draftWeightFilter by remember(showFilterDrawer, weightFilter) { mutableStateOf(weightFilter) }

        com.example.ui.components.AppFilterSortSheet(
            visible = showFilterDrawer,
            onDismiss = { showFilterDrawer = false },
            sortOptions = sortOptions,
            draftSortState = draftSortState,
            onDraftSortChange = { draftSortState = it },
            onResetDraft = {
                draftSortState = GlobalSortState()
                draftStatusFilter = "all"
                draftWeightFilter = "all"
            },
            onApply = {
                sortState = draftSortState
                statusFilter = draftStatusFilter
                weightFilter = draftWeightFilter
            },
            filtersContent = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    AppDropdownFilterButton(
                        label = "Status",
                        selectedValue = draftStatusFilter,
                        options = listOf(
                            "all" to "All status",
                            "active" to "Active",
                            "disabled" to "Disabled"
                        ),
                        onOptionSelected = { draftStatusFilter = it },
                        isHighlighted = draftStatusFilter != "all",
                        modifier = Modifier.weight(1f)
                    )

                    val weightOptions = listOf(
                        "all" to "All weights",
                        "5" to "Weight 5 (Highest)",
                        "4" to "Weight 4 (High)",
                        "3" to "Weight 3 (Medium)",
                        "2" to "Weight 2 (Low)",
                        "1" to "Weight 1 (Lowest)"
                    )
                    AppDropdownFilterButton(
                        label = "Weight",
                        selectedValue = draftWeightFilter,
                        options = weightOptions,
                        onOptionSelected = { draftWeightFilter = it },
                        isHighlighted = draftWeightFilter != "all",
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        )

        val listState = rememberPreservedLazyListState(
            itemCount = displayAreas.size,
            filterOrSortKey = displayAreas
        )

        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 64.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (displayAreas.isEmpty()) {
                item {
                    com.example.ui.components.EmptyStateCard(
                        title = if (areas.isEmpty()) "No life areas yet" else "No items found",
                        description = if (areas.isEmpty()) "Add your first life area to organize tasks and habits." else "Try a different search or filter.",
                        actionLabel = if (areas.isEmpty()) "Add area" else null,
                        onAction = if (areas.isEmpty()) onNewArea else null
                    )
                }
            } else {
                val rows = displayAreas.chunked(2)
                items(rows.size, key = { rowIdx -> rows[rowIdx].joinToString("_") { it.id } }) { rowIdx ->
                    val pair = rows[rowIdx]
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        pair.forEachIndexed { colIdx, area ->
                            val index = rowIdx * 2 + colIdx
                            val isSelected = multiSelectState.selectedIds.contains(area.id)
                            val areaTasks = tasks.filter { it.cat == area.id }
                            val areaHabits = habits.filter { it.cat == area.id && it.active }
                            val totalItems = areaTasks.size + areaHabits.size
                            val doneItems = areaTasks.count { it.done } + areaHabits.count { it.id in todayDoneHabitIds }
                            val pct = if (totalItems > 0) ((doneItems * 100) / totalItems).coerceIn(0, 100) else 0

                            Box(modifier = Modifier.weight(1f)) {
                                com.example.ui.components.CategoryCard(
                                    name = area.name,
                                    itemCount = totalItems,
                                    doneCount = doneItems,
                                    progressPct = pct,
                                    isAlternate = index % 2 == 1,
                                    isSelected = isSelected,
                                    isActive = area.active,
                                    onClick = {
                                        if (inSelectionMode) onToggleSelection(area.id)
                                        else onEditArea(area)
                                    },
                                    onLongClick = {
                                        view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
                                        if (!inSelectionMode) onStartMultiSelect("areas", area.id)
                                        else onToggleSelection(area.id)
                                    }
                                )
                                if (inSelectionMode) {
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(6.dp)
                                    ) {
                                        AppCardSelectionBadge(
                                            isSelected = isSelected,
                                            inSelectionMode = true
                                        )
                                    }
                                }
                            }
                        }
                        if (pair.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}
