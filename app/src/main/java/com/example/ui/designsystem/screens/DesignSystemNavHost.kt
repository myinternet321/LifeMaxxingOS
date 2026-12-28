package com.example.ui.designsystem.screens

import androidx.compose.animation.AnimatedContent
import com.example.ui.components.GlobalScreenTransitions
import com.example.ui.theme.AppThemeTokens
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Domain
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.ui.designsystem.components.FloatingBottomNavigationBar
import com.example.ui.designsystem.components.TaskCardItemState
import com.example.ui.designsystem.components.TaskPriority
import com.example.ui.theme.LifeMaxxingTheme

sealed class DesignSystemScreen(val route: String) {
    object Dashboard : DesignSystemScreen("dashboard")
    object Tasks : DesignSystemScreen("tasks")
    object Calendar : DesignSystemScreen("calendar")
    object Settings : DesignSystemScreen("settings")
}

private val routeOrder = listOf(DesignSystemScreen.Dashboard, DesignSystemScreen.Tasks,
    DesignSystemScreen.Calendar, DesignSystemScreen.Settings).map { it.route }

/**
 * Root Architecture for Design System showcasing Tasks, Dashboard, Calendar, and Settings
 * with FloatingBottomNavigationBar and centralized state hoisting.
 */
@Composable
fun DesignSystemAppScaffold(
    modifier: Modifier = Modifier,
    initialRoute: String = DesignSystemScreen.Tasks.route
) {
    var currentRoute by remember { mutableStateOf(initialRoute) }

    // Shared / Hoisted Task State
    var tasks by remember {
        mutableStateOf(
            listOf(
                TaskCardItemState(
                    id = "1",
                    title = "Production-grade Design System Tokens",
                    isCompleted = false,
                    priority = TaskPriority.HIGH,
                    dateText = "Today",
                    timeText = "11:00",
                    tagText = "Architecture"
                ),
                TaskCardItemState(
                    id = "2",
                    title = "Audit WCAG AA Contrast Ratios",
                    isCompleted = false,
                    priority = TaskPriority.MEDIUM,
                    dateText = "Tomorrow",
                    tagText = "Accessibility"
                ),
                TaskCardItemState(
                    id = "3",
                    title = "Verify Light and Dark mode rendering",
                    isCompleted = true,
                    priority = TaskPriority.LOW,
                    dateText = "Today",
                    tagText = "Design"
                )
            )
        )
    }

    var searchQuery by remember { mutableStateOf("") }
    var selectedTaskTab by remember { mutableIntStateOf(0) }
    var isFilterPanelOpen by remember { mutableStateOf(false) }
    var currentThemeMode by remember { mutableStateOf(AppThemeMode.SYSTEM) }
    var selectedDomain by remember { mutableStateOf("All") }
    var selectedCalendarDate by remember { mutableStateOf("2026-10-12") }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        AnimatedContent(
            targetState = currentRoute,
            transitionSpec = {
                if (routeOrder.indexOf(targetState) >= routeOrder.indexOf(initialState)) {
                    GlobalScreenTransitions.forwardSlideTransition()
                } else {
                    GlobalScreenTransitions.backwardSlideTransition()
                }
            },
            label = "screen_content",
            modifier = Modifier.fillMaxSize()
        ) { route ->
            when (route) {
                DesignSystemScreen.Tasks.route -> {
                    DesignSystemTasksView(
                        searchQuery = searchQuery,
                        onSearchQueryChange = { searchQuery = it },
                        selectedTab = selectedTaskTab,
                        onTabSelected = { selectedTaskTab = it },
                        isFilterPanelOpen = isFilterPanelOpen,
                        onToggleFilterPanel = { isFilterPanelOpen = !isFilterPanelOpen },
                        tasks = tasks,
                        onTaskCheckedChange = { id, checked ->
                            tasks = tasks.map { if (it.id == id) it.copy(isCompleted = checked) else it }
                        },
                        onTaskReminderClick = {},
                        onTaskEditClick = {},
                        onTaskDeleteClick = { id ->
                            tasks = tasks.filter { it.id != id }
                        },
                        filterRows = emptyList(),
                        onToggleRowExpand = {},
                        onOptionSelected = { _, _ -> },
                        onResetFilters = {}
                    )
                }

                DesignSystemScreen.Dashboard.route -> {
                    val completed = tasks.count { it.isCompleted }
                    val total = tasks.size
                    val progress = if (total > 0) completed.toFloat() / total.toFloat() else 0f

                    DesignSystemDashboardView(
                        progressPercent = progress,
                        completedTasksCount = completed,
                        totalTasksCount = total,
                        metrics = listOf(
                            DashboardMetricData("Tasks done", "$completed", Icons.Outlined.CheckCircle, AppThemeTokens.colors.good),
                            DashboardMetricData("Streak", "14 days", Icons.Outlined.LocalFireDepartment, MaterialTheme.colorScheme.tertiary),
                            DashboardMetricData("Focus time", "4.2h", Icons.Outlined.Schedule, MaterialTheme.colorScheme.primary),
                            DashboardMetricData("Domains", "3", Icons.Outlined.Domain, MaterialTheme.colorScheme.secondary)
                        )
                    )
                }

                DesignSystemScreen.Calendar.route -> {
                    DesignSystemCalendarView(
                        selectedDate = selectedCalendarDate,
                        onDateSelected = { selectedCalendarDate = it },
                        days = listOf(
                            CalendarDayItem("Mon", "12", "2026-10-12", hasEvents = true, isToday = true),
                            CalendarDayItem("Tue", "13", "2026-10-13", hasEvents = false),
                            CalendarDayItem("Wed", "14", "2026-10-14", hasEvents = true),
                            CalendarDayItem("Thu", "15", "2026-10-15", hasEvents = false),
                            CalendarDayItem("Fri", "16", "2026-10-16", hasEvents = true)
                        ),
                        agendaItems = listOf(
                            AgendaTimelineItem("1", "10:00", "Token System Integration", "Architecture"),
                            AgendaTimelineItem("2", "15:00", "Design Review & Polish", "Design")
                        ),
                        undatedItems = listOf(
                            AgendaTimelineItem("3", null, "Audit backlog items", "General")
                        ),
                        onToggleCompleted = { _, _ -> }
                    )
                }

                DesignSystemScreen.Settings.route -> {
                    DesignSystemSettingsView(
                        currentThemeMode = currentThemeMode,
                        onThemeModeChange = { currentThemeMode = it },
                        selectedDomain = selectedDomain,
                        domains = listOf("All", "Career", "Health", "Personal"),
                        onDomainSelected = { selectedDomain = it },
                        datasetsCount = 3,
                        onManageDatasetsClick = {},
                        onImportDataClick = {},
                        onExportDataClick = {}
                    )
                }
            }
        }

        // Docked Floating Bottom Navigation Bar
        FloatingBottomNavigationBar(
            currentRoute = currentRoute,
            onItemSelected = { currentRoute = it },
            onFabClick = {
                // Floating Action Button action (e.g. Create new item)
            },
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}

@Preview(name = "AppScaffold - Light", showBackground = true)
@Composable
private fun AppScaffoldLightPreview() {
    LifeMaxxingTheme(darkTheme = false) {
        DesignSystemAppScaffold(initialRoute = DesignSystemScreen.Tasks.route)
    }
}

@Preview(name = "AppScaffold - Dark", showBackground = true)
@Composable
private fun AppScaffoldDarkPreview() {
    LifeMaxxingTheme(darkTheme = true) {
        DesignSystemAppScaffold(initialRoute = DesignSystemScreen.Dashboard.route)
    }
}
