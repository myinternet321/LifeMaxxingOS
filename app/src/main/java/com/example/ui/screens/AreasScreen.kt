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
        AppTopBar(
            title = "Life Areas",
            onBack = onBack,
            multiSelectState = multiSelectState,
            allDisplayedIds = displayedAreaIds,
            onSelectAllToggle = { onToggleSelectAll?.invoke(displayedAreaIds) },
            onClearMultiSelect = onClearMultiSelect,
            actions = {
                if (!inSelectionMode) {
                    IconButton(
                        onClick = onNewArea,
                        modifier = Modifier.testTag("add_area_button")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Add Area", tint = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        )

        // Unified Search & Filter Bar
        AppFilterBar(
            searchQuery = searchQuery,
            onSearchChange = { searchQuery = it },
            isFilterDrawerOpen = showFilterDrawer,
            onToggleFilterDrawer = { showFilterDrawer = !showFilterDrawer },
            activeFilterCount = activeFilterCount,
            searchPlaceholder = "Search areas...",
            searchTestTag = "area_search_input",
            toggleTestTag = "area_filter_toggle_button",
            isSortExpanded = isSortExpanded,
            onToggleSort = { isSortExpanded = !isSortExpanded },
            isSortActive = !sortState.isDefault()
        )

        // Active filters summary banner
        if (!showFilterDrawer) {
            AppActiveFiltersSummary(
                activeFilters = activeFiltersSummary,
                onClearAll = {
                    statusFilter = "all"
                    weightFilter = "all"
                }
            )
        }

        // Reusable Filter Drawer
        AppFilterDrawer(
            visible = showFilterDrawer,
            hasActiveFilters = activeFilterCount > 0,
            onResetAll = {
                statusFilter = "all"
                weightFilter = "all"
            },
            primaryFilterContent = {
                AppFilterChipRow(
                    options = listOf(
                        "all" to "All",
                        "active" to "Active",
                        "disabled" to "Disabled"
                    ),
                    selectedKey = statusFilter,
                    onKeySelected = { statusFilter = it }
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
                    val weightOptions = listOf(
                        "all" to "All Weights",
                        "5" to "Weight 5 (Highest)",
                        "4" to "Weight 4 (High)",
                        "3" to "Weight 3 (Medium)",
                        "2" to "Weight 2 (Low)",
                        "1" to "Weight 1 (Lowest)"
                    )
                    AppDropdownFilterButton(
                        label = "Weight",
                        selectedValue = weightFilter,
                        options = weightOptions,
                        onOptionSelected = { weightFilter = it },
                        isHighlighted = weightFilter != "all",
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        )

        // Global Sort Drawer
        GlobalSortDrawer(
            visible = isSortExpanded,
            sortState = sortState,
            options = sortOptions,
            onSortStateChange = { sortState = it },
            onClose = { isSortExpanded = false },
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
        )

        // Active Sort Indicator Badge (if not default)
        AppActiveSortSummary(
            sortState = sortState,
            options = sortOptions,
            onResetSort = { sortState = GlobalSortState() }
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
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 64.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (displayAreas.isEmpty()) {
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
                                text = if (areas.isEmpty()) "No life areas yet. Add your first area!" else "No life areas match your search or filter.",
                                style = MaterialTheme.typography.bodyMedium.copy(color = extended.muted)
                            )
                        }
                    }
                }
            } else {
                items(displayAreas, key = { it.id }) { area ->
                    val targetPercent = if (area.active) ((area.weight.toDouble() / totalWeight) * 100).roundToInt() else 0
                    val isSelected = multiSelectState.selectedIds.contains(area.id)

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
                                        onToggleSelection(area.id)
                                    } else {
                                        onEditArea(area)
                                    }
                                },
                                onLongClick = {
                                    view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
                                    if (!inSelectionMode) {
                                        onStartMultiSelect("areas", area.id)
                                    } else {
                                        onToggleSelection(area.id)
                                    }
                                }
                            )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top
                            ) {
                                Row(
                                    verticalAlignment = Alignment.Top,
                                    modifier = Modifier.weight(1f),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    if (inSelectionMode) {
                                        AppCardSelectionBadge(
                                            isSelected = isSelected,
                                            inSelectionMode = true,
                                            modifier = Modifier.padding(top = 4.dp)
                                        )
                                    }

                                    Box(
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(MaterialTheme.colorScheme.surfaceVariant),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        AreaIcon(
                                            iconName = area.icon,
                                            modifier = Modifier.size(20.dp),
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                    }

                                    Spacer(modifier = Modifier.width(2.dp))

                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = area.name,
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurface
                                            ),
                                            maxLines = 1
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = "Weight: ${area.weight} · Target: $targetPercent%",
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                color = extended.muted
                                            )
                                        )
                                    }
                                }

                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(99.dp))
                                        .background(if (area.active) extended.good.copy(alpha = 0.12f) else extended.bad.copy(alpha = 0.12f))
                                        .padding(horizontal = 8.dp, vertical = 3.dp)
                                ) {
                                    Text(
                                        text = if (area.active) "Active" else "Disabled",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (area.active) extended.good else extended.bad
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                AppCardContextButton(
                                    text = if (area.active) "Disable" else "Enable",
                                    onClick = { onToggleAreaActive(area.id) },
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
