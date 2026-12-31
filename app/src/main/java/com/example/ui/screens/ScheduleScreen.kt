package com.example.ui.screens

import android.view.HapticFeedbackConstants
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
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
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.example.data.model.ScheduleEvent
import com.example.ui.theme.LocalExtendedColors

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ScheduleScreen(
    events: List<ScheduleEvent>,
    areas: List<Area>,
    sortState: GlobalSortState = GlobalSortState(),
    onSortStateChange: (GlobalSortState) -> Unit = {},
    onNewEvent: () -> Unit,
    onEditEvent: (ScheduleEvent) -> Unit,
    onDeleteEvent: (String) -> Unit,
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
    val inSelectionMode = multiSelectState.isActive && (multiSelectState.entityType == "schedule" || multiSelectState.entityType == "events")
    val is24Hour = com.example.ui.theme.LocalIs24HourFormat.current
    val areaMap = areas.associateBy { it.id }
    val sortOptions = remember(areas) { GlobalSortEngine.getEventSortOptions(areas) }

    var searchQuery by remember { mutableStateOf("") }
    var selectedArea by remember { mutableStateOf("all") }
    var selectedDateFilter by remember { mutableStateOf("all") } // "all", "today", "upcoming", "past"
    var showFilterDrawer by remember { mutableStateOf(false) }

    val todayStr = remember { DateUtils.today() }

    val activeFilterCount = (if (selectedDateFilter != "all") 1 else 0) +
            (if (selectedArea != "all") 1 else 0)

    val isFilterActive = searchQuery.isNotBlank() || activeFilterCount > 0

    val filteredEvents = remember(events, searchQuery, selectedArea, selectedDateFilter) {
        events.filter { event ->
            val matchesSearch = searchQuery.isBlank() ||
                    event.title.contains(searchQuery, ignoreCase = true) ||
                    event.notes.contains(searchQuery, ignoreCase = true)

            val matchesArea = selectedArea == "all" || event.cat == selectedArea

            val matchesDate = when (selectedDateFilter.lowercase()) {
                "today" -> event.date == todayStr
                "upcoming" -> event.date >= todayStr
                "past" -> event.date < todayStr
                else -> true
            }

            matchesSearch && matchesArea && matchesDate
        }
    }

    val displayEvents = remember(filteredEvents, sortState, sortOptions) {
        GlobalSortEngine.applySort(
            items = filteredEvents,
            sortState = sortState,
            options = sortOptions,
            getCreatedTime = { it.createdAt },
            getId = { it.id }
        )
    }

    val activeFiltersSummary = mutableListOf<String>()
    if (selectedDateFilter != "all") {
        activeFiltersSummary.add(
            when (selectedDateFilter) {
                "today" -> "Today"
                "upcoming" -> "Upcoming"
                "past" -> "Past"
                else -> selectedDateFilter
            }
        )
    }
    if (selectedArea != "all") {
        activeFiltersSummary.add(areaMap[selectedArea]?.name ?: selectedArea)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        val displayedEventIds = remember(displayEvents) { displayEvents.map { it.id } }
        var isSearchActive by remember { mutableStateOf(searchQuery.isNotEmpty()) }

        // Sticky Header with Expandable Search + Combined Filter & Sort + Add
        AppTopBar(
            title = "Schedule",
            onBack = onBack,
            multiSelectState = multiSelectState,
            allDisplayedIds = displayedEventIds,
            onSelectAllToggle = { onToggleSelectAll?.invoke(displayedEventIds) },
            onClearMultiSelect = onClearMultiSelect,
            searchActive = isSearchActive,
            searchQuery = searchQuery,
            onSearchQueryChange = { searchQuery = it },
            onSearchActiveChange = { isSearchActive = it },
            searchPlaceholder = "Search blocks...",
            searchTestTag = "schedule_search_input",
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
                        testTag = "filter_toggle_button"
                    )
                    com.example.ui.components.AppCircularIconButton(
                        icon = com.example.ui.components.AppIcons.Add,
                        contentDescription = "Add Block",
                        onClick = onNewEvent,
                        style = com.example.ui.components.CircularButtonStyle.Tinted,
                        modifier = Modifier.testTag("add_event_button")
                    )
                }
            }
        )

        // Removable applied-filter chips
        val activeFilterChips = buildList {
            if (selectedDateFilter != "all") {
                add(com.example.ui.components.ActiveFilterChip(selectedDateFilter.replaceFirstChar { it.uppercase() }) {
                    selectedDateFilter = "all"
                })
            }
            if (selectedArea != "all") {
                add(com.example.ui.components.ActiveFilterChip(areas.find { it.id == selectedArea }?.name ?: selectedArea) {
                    selectedArea = "all"
                })
            }
        }
        AppActiveFiltersSummary(
            chips = activeFilterChips,
            onClearAll = {
                selectedDateFilter = "all"
                selectedArea = "all"
            }
        )

        // Active Sort Indicator Badge (if not default)
        AppActiveSortSummary(
            sortState = sortState,
            options = sortOptions,
            onResetSort = { onSortStateChange(GlobalSortState()) }
        )

        // Combined Filter & Sort Bottom Sheet
        var draftSortState by remember(showFilterDrawer, sortState) { mutableStateOf(sortState) }
        var draftDateFilter by remember(showFilterDrawer, selectedDateFilter) { mutableStateOf(selectedDateFilter) }
        var draftAreaFilter by remember(showFilterDrawer, selectedArea) { mutableStateOf(selectedArea) }

        com.example.ui.components.AppFilterSortSheet(
            visible = showFilterDrawer,
            onDismiss = { showFilterDrawer = false },
            sortOptions = sortOptions,
            draftSortState = draftSortState,
            onDraftSortChange = { draftSortState = it },
            onResetDraft = {
                draftSortState = GlobalSortState()
                draftDateFilter = "all"
                draftAreaFilter = "all"
            },
            onApply = {
                onSortStateChange(draftSortState)
                selectedDateFilter = draftDateFilter
                selectedArea = draftAreaFilter
            },
            filtersContent = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    AppDropdownFilterButton(
                        label = "Date",
                        selectedValue = draftDateFilter,
                        options = listOf(
                            "all" to "All blocks",
                            "today" to "Today",
                            "upcoming" to "Upcoming",
                            "past" to "Past"
                        ),
                        onOptionSelected = { draftDateFilter = it },
                        isHighlighted = draftDateFilter != "all",
                        modifier = Modifier.weight(1f)
                    )

                    val areaOptions = listOf("all" to "All areas") + areas.filter { it.active }.map { it.id to it.name }
                    AppDropdownFilterButton(
                        label = "Area",
                        selectedValue = draftAreaFilter,
                        options = areaOptions,
                        onOptionSelected = { draftAreaFilter = it },
                        isHighlighted = draftAreaFilter != "all",
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        )

        // Scrollable List
        val listState = com.example.ui.components.rememberPreservedLazyListState(
            itemCount = displayEvents.size,
            filterOrSortKey = displayEvents
        )
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            if (displayEvents.isEmpty()) {
                item {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = androidx.compose.foundation.BorderStroke(1.dp, extended.line),
                        modifier = Modifier.fillMaxWidth().padding(vertical = 20.dp)
                    ) {
                        Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "No time blocks found.",
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Schedule time for high-importance goals.",
                                    style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                                )
                            }
                        }
                    }
                }
            } else {
                items(displayEvents, key = { it.id }) { event ->
                    var isExpanded by remember { mutableStateOf(false) }
                    val areaName = areaMap[event.cat]?.name ?: event.cat
                    val dateStr = DateUtils.formatDate(event.date)
                    val isSelected = multiSelectState.selectedIds.contains(event.id)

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
                            .clip(RoundedCornerShape(16.dp))
                            .minimumInteractiveComponentSize()
                            .combinedClickable(
                                onClick = {
                                    if (inSelectionMode) {
                                        onToggleSelection(event.id)
                                    } else {
                                        onEditEvent(event)
                                    }
                                },
                                onLongClick = {
                                    view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
                                    if (!inSelectionMode) {
                                        onStartMultiSelect("schedule", event.id)
                                    } else {
                                        onToggleSelection(event.id)
                                    }
                                }
                            )
                    ) {
                        Column(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    if (inSelectionMode) {
                                        AppCardSelectionBadge(
                                            isSelected = isSelected,
                                            inSelectionMode = true
                                        )
                                    }

                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = event.title,
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        )
                                        Spacer(modifier = Modifier.height(3.dp))
                                        val formattedStart = DateUtils.formatTime(event.start, is24Hour)
                                        val formattedEnd = DateUtils.formatTime(event.end, is24Hour)
                                        Text(
                                            text = "$dateStr · $formattedStart–$formattedEnd · $areaName",
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                fontWeight = FontWeight.Medium
                                            )
                                        )
                                    }
                                }
                            }

                            if (event.notes.isNotBlank()) {
                                Spacer(modifier = Modifier.height(8.dp))
                                val isLongNote = event.notes.length > 100 || event.notes.contains("\n")
                                Text(
                                    text = event.notes,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontSize = 12.sp
                                    ),
                                    maxLines = if (isExpanded) Int.MAX_VALUE else 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (isLongNote) {
                                    TextButton(
                                        onClick = { isExpanded = !isExpanded },
                                        contentPadding = PaddingValues(0.dp),
                                        modifier = Modifier.height(26.dp)
                                    ) {
                                        Text(
                                            text = if (isExpanded) "Show less" else "View more",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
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

