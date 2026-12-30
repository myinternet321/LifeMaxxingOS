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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import com.example.ui.components.AppCardEditButton
import com.example.ui.components.AppCardDeleteButton
import com.example.ui.components.AppCardSelectionBadge
import com.example.ui.components.AppCircularIconButton
import com.example.ui.components.ChipStyle
import com.example.ui.components.CircularButtonStyle
import com.example.ui.components.MultiSelectState
import com.example.ui.components.SemanticChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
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
import com.example.data.model.Goal
import com.example.ui.theme.LocalExtendedColors

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun GoalsScreen(
    goals: List<Goal>,
    areas: List<Area>,
    searchQuery: String = "",
    areaFilter: String = "all",
    statusFilter: String = "all",
    onSearchChange: (String) -> Unit = {},
    onAreaFilterChange: (String) -> Unit = {},
    onStatusFilterChange: (String) -> Unit = {},
    sortState: GlobalSortState = GlobalSortState(),
    onSortStateChange: (GlobalSortState) -> Unit = {},
    onNewGoal: () -> Unit,
    onEditGoal: (Goal) -> Unit,
    onDeleteGoal: (String) -> Unit,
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
    val inSelectionMode = multiSelectState.isActive && multiSelectState.entityType == "goals"
    val today = DateUtils.today()
    val activeAreas = areas.filter { it.active }
    val areaMap = areas.associateBy { it.id }
    val sortOptions = remember(areas) { GlobalSortEngine.getGoalSortOptions(areas) }
    var showFilterDrawer by remember { mutableStateOf(false) }

    var localSearchQuery by rememberSaveable(searchQuery) { mutableStateOf(searchQuery) }
    var localAreaFilter by rememberSaveable(areaFilter) { mutableStateOf(areaFilter) }
    var localStatusFilter by rememberSaveable(statusFilter) { mutableStateOf(statusFilter) }
    var importanceFilter by rememberSaveable { mutableStateOf("all") }

    val activeFilterCount = (if (localStatusFilter != "all") 1 else 0) +
            (if (localAreaFilter != "all") 1 else 0) +
            (if (importanceFilter != "all") 1 else 0)

    val isFilterActive = localSearchQuery.isNotBlank() || activeFilterCount > 0

    val filteredGoals = remember(goals, localSearchQuery, localAreaFilter, localStatusFilter, importanceFilter, today) {
        goals.filter { g ->
            val matchesSearch = localSearchQuery.isBlank() ||
                    g.title.contains(localSearchQuery, ignoreCase = true) ||
                    g.notes.contains(localSearchQuery, ignoreCase = true)
            val matchesArea = localAreaFilter == "all" || g.cat == localAreaFilter
            val matchesImportance = importanceFilter == "all" || g.importance.toString() == importanceFilter
            val daysLeft = if (g.deadline.isNotBlank()) DateUtils.daysBetween(today, g.deadline) else null
            val matchesStatus = when (localStatusFilter.lowercase()) {
                "in_progress" -> g.progress < 100
                "completed" -> g.progress >= 100
                "behind" -> daysLeft != null && daysLeft < 0 && g.progress < 100
                else -> true
            }
            matchesSearch && matchesArea && matchesImportance && matchesStatus
        }
    }

    val displayGoals = remember(filteredGoals, sortState, sortOptions) {
        GlobalSortEngine.applySort(
            items = filteredGoals,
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
        if (importanceFilter != "all") {
            add(com.example.ui.components.ActiveFilterChip("Importance: $importanceFilter/5") {
                importanceFilter = "all"
            })
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        val displayedGoalIds = remember(displayGoals) { displayGoals.map { it.id } }
        // Sticky Header
        AppTopBar(
            title = "Goals",
            onBack = onBack,
            multiSelectState = multiSelectState,
            allDisplayedIds = displayedGoalIds,
            onSelectAllToggle = { onToggleSelectAll?.invoke(displayedGoalIds) },
            onClearMultiSelect = onClearMultiSelect,
            actions = {
                if (!inSelectionMode) {
                    AppCircularIconButton(
                        icon = Icons.Default.Add,
                        contentDescription = "Add Goal",
                        onClick = onNewGoal,
                        style = CircularButtonStyle.Tinted,
                        modifier = Modifier.testTag("add_goal_button")
                    )
                }
            }
        )

        var isSortExpanded by remember { mutableStateOf(false) }

        // Unified Filter Bar
        AppFilterBar(
            searchQuery = localSearchQuery,
            onSearchChange = {
                localSearchQuery = it
                onSearchChange(it)
            },
            isFilterDrawerOpen = showFilterDrawer,
            onToggleFilterDrawer = { showFilterDrawer = !showFilterDrawer },
            activeFilterCount = activeFilterCount,
            searchPlaceholder = "Search goals...",
            searchTestTag = "goal_search_input",
            toggleTestTag = "filter_toggle_button",
            isSortExpanded = isSortExpanded,
            onToggleSort = { isSortExpanded = !isSortExpanded },
            isSortActive = !sortState.isDefault()
        )

        // Removable applied-filter chips
        AppActiveFiltersSummary(
            chips = activeFilterChips,
            onClearAll = {
                localAreaFilter = "all"
                localStatusFilter = "all"
                importanceFilter = "all"
                localSearchQuery = ""
                onAreaFilterChange("all")
                onStatusFilterChange("all")
                onSearchChange("")
            }
        )

        // Filter Bottom Sheet (draft state committed only on Apply filters)
        var draftAreaFilter by remember(showFilterDrawer, localAreaFilter) { mutableStateOf(localAreaFilter) }
        var draftStatusFilter by remember(showFilterDrawer, localStatusFilter) { mutableStateOf(localStatusFilter) }
        var draftImportanceFilter by remember(showFilterDrawer, importanceFilter) { mutableStateOf(importanceFilter) }
        val hasDraftGoalFilters = draftAreaFilter != "all" || draftStatusFilter != "all" || draftImportanceFilter != "all"

        AppFilterDrawer(
            visible = showFilterDrawer,
            hasActiveFilters = hasDraftGoalFilters,
            onDismiss = { showFilterDrawer = false },
            onResetAll = {
                draftAreaFilter = "all"
                draftStatusFilter = "all"
                draftImportanceFilter = "all"
            },
            onApply = {
                localAreaFilter = draftAreaFilter
                localStatusFilter = draftStatusFilter
                importanceFilter = draftImportanceFilter
                onAreaFilterChange(draftAreaFilter)
                onStatusFilterChange(draftStatusFilter)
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

                    val importanceOptions = listOf(
                        "all" to "All importance",
                        "5" to "Level 5 (Crucial)",
                        "4" to "Level 4 (High)",
                        "3" to "Level 3 (Medium)",
                        "2" to "Level 2 (Low)",
                        "1" to "Level 1 (Minimal)"
                    )
                    AppDropdownFilterButton(
                        label = "Importance",
                        selectedValue = draftImportanceFilter,
                        options = importanceOptions,
                        onOptionSelected = { draftImportanceFilter = it },
                        isHighlighted = draftImportanceFilter != "all",
                        modifier = Modifier.weight(1f)
                    )
                }

                AppDropdownFilterButton(
                    label = "Status",
                    selectedValue = draftStatusFilter,
                    options = listOf(
                        "all" to "All goals",
                        "in_progress" to "In progress",
                        "completed" to "Completed",
                        "behind" to "Past deadline"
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
            itemCount = displayGoals.size,
            filterOrSortKey = displayGoals
        )
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (displayGoals.isEmpty()) {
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
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "No goals match the filters.",
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Try adjusting your search or filters.",
                                    style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                                )
                            }
                        }
                    }
                }
            } else {
                items(displayGoals, key = { it.id }) { goal ->
                    val areaName = areaMap[goal.cat]?.name ?: goal.cat
                    val daysLeft = if (goal.deadline.isNotBlank()) DateUtils.daysBetween(today, goal.deadline) else null
                    val isPastDeadline = daysLeft != null && daysLeft < 0
                    var expandedNotes by remember { mutableStateOf(false) }
                    val isSelected = multiSelectState.isSelected(goal.id)

                    val cardBorder = if (isSelected) {
                        BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary)
                    } else {
                        BorderStroke(1.dp, extended.line)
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
                            .combinedClickable(
                                onClick = {
                                    if (inSelectionMode) {
                                        onToggleSelection(goal.id)
                                    } else {
                                        onEditGoal(goal)
                                    }
                                },
                                onLongClick = {
                                    view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
                                    if (!inSelectionMode) {
                                        onStartMultiSelect("goals", goal.id)
                                    } else {
                                        onToggleSelection(goal.id)
                                    }
                                }
                            )
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    AppCardSelectionBadge(
                                        isSelected = isSelected,
                                        inSelectionMode = inSelectionMode
                                    )

                                    SemanticChip(
                                        text = areaName,
                                        style = ChipStyle.Accent
                                    )
                                }

                                Text(
                                    text = "Importance ${goal.importance}/5",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontWeight = FontWeight.Medium
                                    )
                                )
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Text(
                                text = goal.title,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${goal.progress}%",
                                    style = MaterialTheme.typography.headlineSmall.copy(
                                        fontWeight = FontWeight.Black,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                )

                                if (daysLeft != null) {
                                    SemanticChip(
                                        text = if (isPastDeadline) "Past deadline" else "${daysLeft}d left",
                                        style = if (isPastDeadline) ChipStyle.Late else ChipStyle.High
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(6.dp))

                            LinearProgressIndicator(
                                progress = { (goal.progress / 100f).coerceIn(0f, 1f) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(99.dp)),
                                color = MaterialTheme.colorScheme.primary,
                                trackColor = MaterialTheme.colorScheme.surfaceVariant
                            )

                            if (goal.notes.isNotBlank()) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = goal.notes,
                                    maxLines = if (expandedNotes) Int.MAX_VALUE else 2,
                                    overflow = TextOverflow.Ellipsis,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        lineHeight = 16.sp
                                    )
                                )
                                if (goal.notes.length > 70 && !expandedNotes) {
                                    Text(
                                        text = "View more",
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .clickable { expandedNotes = true }
                                            .padding(vertical = 2.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(6.dp))

                            Text(
                                text = "${goal.weeklyHours} hr/week protected",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontWeight = FontWeight.Medium
                                )
                            )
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

