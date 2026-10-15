package com.example.ui.designsystem.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.FilterList
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.ui.designsystem.components.AppSearchAndFilterBar
import com.example.ui.designsystem.components.AppTopBar
import com.example.ui.designsystem.components.AppTopBarActionButton
import com.example.ui.designsystem.components.DetailedFilterPanelCard
import com.example.ui.designsystem.components.FilterSelectorRowData
import com.example.ui.designsystem.components.SegmentedPillControl
import com.example.ui.designsystem.components.SegmentedTabItem
import com.example.ui.designsystem.components.TaskCardItem
import com.example.ui.designsystem.components.TaskCardItemState
import com.example.ui.designsystem.components.TaskPriority
import com.example.ui.theme.AppThemeTokens
import com.example.ui.theme.LifeMaxxingTheme

/**
 * Tasks View (Primary reference with Feed, Filter Strip, and Floating Controls).
 * Conforms to MD3 Expressive architecture with state hoisting.
 */
@Composable
fun DesignSystemTasksView(
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    selectedTab: Int,
    onTabSelected: (Int) -> Unit,
    isFilterPanelOpen: Boolean,
    onToggleFilterPanel: () -> Unit,
    tasks: List<TaskCardItemState>,
    onTaskCheckedChange: (taskId: String, isChecked: Boolean) -> Unit,
    onTaskReminderClick: (taskId: String) -> Unit,
    onTaskEditClick: (taskId: String) -> Unit,
    onTaskDeleteClick: (taskId: String) -> Unit,
    filterRows: List<FilterSelectorRowData>,
    onToggleRowExpand: (String) -> Unit,
    onOptionSelected: (String, String) -> Unit,
    onResetFilters: () -> Unit,
    modifier: Modifier = Modifier,
    onSortClick: () -> Unit = {}
) {
    Scaffold(
        topBar = {
            AppTopBar(
                title = "Tasks",
                navigationIcon = Icons.Outlined.CheckCircle,
                actions = {
                    AppTopBarActionButton(
                        icon = Icons.Outlined.Notifications,
                        contentDescription = "Notifications",
                        onClick = {}
                    )
                }
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = innerPadding.calculateTopPadding())
        ) {
            Spacer(modifier = Modifier.height(AppThemeTokens.Spacing.SpaceSM))

            // Search and Action Bar
            AppSearchAndFilterBar(
                query = searchQuery,
                onQueryChange = onSearchQueryChange,
                isFilterActive = isFilterPanelOpen,
                onFilterClick = onToggleFilterPanel,
                onSortClick = onSortClick
            )

            Spacer(modifier = Modifier.height(AppThemeTokens.Spacing.SpaceMD))

            // Segmented Pill Control
            Box(modifier = Modifier.padding(horizontal = AppThemeTokens.Spacing.Gutter)) {
                SegmentedPillControl(
                    tabs = listOf(
                        SegmentedTabItem("All", tasks.size),
                        SegmentedTabItem("Active", tasks.count { !it.isCompleted }),
                        SegmentedTabItem("Done", tasks.count { it.isCompleted })
                    ),
                    selectedIndex = selectedTab,
                    onTabSelected = onTabSelected
                )
            }

            Spacer(modifier = Modifier.height(AppThemeTokens.Spacing.SpaceSM))

            // Filter Panel Card (Animated reveal)
            AnimatedVisibility(
                visible = isFilterPanelOpen,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = AppThemeTokens.Spacing.Gutter, vertical = 6.dp)
                ) {
                    DetailedFilterPanelCard(
                        filterRows = filterRows,
                        onToggleExpand = onToggleRowExpand,
                        onOptionSelected = onOptionSelected,
                        onResetFilters = onResetFilters
                    )
                }
            }

            // Task Feed List
            val filteredTasks = tasks.filter {
                when (selectedTab) {
                    1 -> !it.isCompleted
                    2 -> it.isCompleted
                    else -> true
                }
            }.filter {
                if (searchQuery.isBlank()) true else it.title.contains(searchQuery, ignoreCase = true)
            }

            if (filteredTasks.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No tasks found",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.outline
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("tasks_feed_lazy_column"),
                    contentPadding = PaddingValues(
                        start = AppThemeTokens.Spacing.Gutter,
                        end = AppThemeTokens.Spacing.Gutter,
                        top = AppThemeTokens.Spacing.SpaceSM,
                        bottom = 96.dp // Bottom clearance for FloatingBottomNavigationBar
                    ),
                    verticalArrangement = Arrangement.spacedBy(AppThemeTokens.Spacing.SpaceMD)
                ) {
                    items(filteredTasks, key = { it.id }) { task ->
                        TaskCardItem(
                            task = task,
                            onCheckedChange = { isChecked ->
                                onTaskCheckedChange(task.id, isChecked)
                            },
                            onReminderClick = { onTaskReminderClick(task.id) },
                            onEditClick = { onTaskEditClick(task.id) },
                            onDeleteClick = { onTaskDeleteClick(task.id) }
                        )
                    }
                }
            }
        }
    }
}

@Preview(name = "DesignSystemTasksView - Light", showBackground = true)
@Composable
private fun TasksViewLightPreview() {
    LifeMaxxingTheme(darkTheme = false) {
        var query by remember { mutableStateOf("") }
        var tab by remember { mutableIntStateOf(0) }
        var filterOpen by remember { mutableStateOf(false) }

        DesignSystemTasksView(
            searchQuery = query,
            onSearchQueryChange = { query = it },
            selectedTab = tab,
            onTabSelected = { tab = it },
            isFilterPanelOpen = filterOpen,
            onToggleFilterPanel = { filterOpen = !filterOpen },
            tasks = listOf(
                TaskCardItemState(
                    id = "1",
                    title = "Integrate Design System Tokens and WCAG AA Palette",
                    isCompleted = false,
                    priority = TaskPriority.HIGH,
                    dateText = "Today",
                    timeText = "10:30",
                    tagText = "Architecture"
                ),
                TaskCardItemState(
                    id = "2",
                    title = "Implement AppTopBar and Segmented Pill Control",
                    isCompleted = true,
                    priority = TaskPriority.MEDIUM,
                    dateText = "Yesterday",
                    tagText = "Components"
                )
            ),
            onTaskCheckedChange = { _, _ -> },
            onTaskReminderClick = {},
            onTaskEditClick = {},
            onTaskDeleteClick = {},
            filterRows = listOf(
                FilterSelectorRowData("priority", "Priority", "All", listOf("All", "High", "Medium", "Low"))
            ),
            onToggleRowExpand = {},
            onOptionSelected = { _, _ -> },
            onResetFilters = {}
        )
    }
}

@Preview(name = "DesignSystemTasksView - Dark", showBackground = true)
@Composable
private fun TasksViewDarkPreview() {
    LifeMaxxingTheme(darkTheme = true) {
        var query by remember { mutableStateOf("") }
        var tab by remember { mutableIntStateOf(1) }
        var filterOpen by remember { mutableStateOf(false) }

        DesignSystemTasksView(
            searchQuery = query,
            onSearchQueryChange = { query = it },
            selectedTab = tab,
            onTabSelected = { tab = it },
            isFilterPanelOpen = filterOpen,
            onToggleFilterPanel = { filterOpen = !filterOpen },
            tasks = listOf(
                TaskCardItemState(
                    id = "1",
                    title = "Integrate Design System Tokens and WCAG AA Palette",
                    isCompleted = false,
                    priority = TaskPriority.HIGH,
                    dateText = "Today",
                    timeText = "10:30",
                    tagText = "Architecture"
                )
            ),
            onTaskCheckedChange = { _, _ -> },
            onTaskReminderClick = {},
            onTaskEditClick = {},
            onTaskDeleteClick = {},
            filterRows = emptyList(),
            onToggleRowExpand = {},
            onOptionSelected = { _, _ -> },
            onResetFilters = {}
        )
    }
}
