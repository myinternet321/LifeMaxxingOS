package com.example.ui.screens

import androidx.compose.foundation.selection.selectable
import androidx.compose.ui.semantics.Role

import androidx.activity.compose.BackHandler
import com.example.ui.components.GlobalScreenTransitions
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import com.example.ui.components.AppSearchField
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.DateUtils
import com.example.data.model.Area
import com.example.data.model.Goal
import com.example.data.model.Habit
import com.example.data.model.HabitLog
import com.example.data.model.JournalEntry
import com.example.data.model.Reminder
import com.example.data.model.ScheduleEvent
import com.example.data.model.Task
import com.example.ui.components.AppTopBar
import com.example.ui.screens.analytics.AnalyticsDrillDown
import com.example.ui.screens.analytics.AnalyticsDrillDownDialog
import com.example.ui.screens.analytics.AnalyticsEngine
import com.example.ui.screens.analytics.AnalyticsSnapshot
import com.example.ui.screens.analytics.AnalyticsTab
import com.example.ui.screens.analytics.AreaEquilibriumCard
import com.example.ui.screens.analytics.BehavioralPatternsCard
import com.example.ui.screens.analytics.CorePillarsTriad
import com.example.ui.screens.analytics.GoalTrajectoryCard
import com.example.ui.screens.analytics.HabitConsistencyRow
import com.example.ui.screens.analytics.InsightCard
import com.example.ui.screens.analytics.LifePulseHeroCard
import com.example.ui.screens.analytics.MultiSeriesExecutionChart
import com.example.ui.screens.analytics.TimeWindow
import com.example.ui.screens.analytics.WorkloadCapacityCard
import com.example.ui.theme.LocalExtendedColors
import kotlin.math.max

/**
 * Deep Dive granular analytical dimensions
 */
enum class DeepDiveSection(val label: String, val icon: ImageVector) {
    RECORDS("Data Explorer", Icons.Default.TableChart),
    TASKS("Tasks & Completion", Icons.Default.CheckCircle),
    GOALS("Goals & Milestones", Icons.Default.Flag),
    SCHEDULE("Schedule & Time Patterns", Icons.Default.Schedule),
    REMINDERS("Reminders & Consistency", Icons.Default.Notifications)
}

/**
 * The Master Life-Analysis & Intelligence System
 */
@Composable
fun AnalyticsScreen(
    tasks: List<Task>,
    habits: List<Habit>,
    habitLogs: List<HabitLog>,
    goals: List<Goal>,
    areas: List<Area>,
    events: List<ScheduleEvent>,
    reminders: List<Reminder>,
    journal: List<JournalEntry>,
    balanceScore: Int = 100,
    areaScoreCalculator: (String) -> Int,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extended = LocalExtendedColors.current

    // State Management for Multi-Dashboard Analytics
    var selectedTab by remember { mutableStateOf(AnalyticsTab.PULSE) }
    var selectedDeepDiveSection by remember { mutableStateOf(DeepDiveSection.RECORDS) }
    var selectedWindow by remember { mutableStateOf(TimeWindow.DAYS_14) }
    var selectedAreaFilter by remember { mutableStateOf("all") }
    var searchQuery by remember { mutableStateOf("") }
    var selectedChartDate by remember { mutableStateOf<String?>(null) }
    var activeDrillDown by remember { mutableStateOf<AnalyticsDrillDown?>(null) }
    var areaDropdownOpen by remember { mutableStateOf(false) }

    // Explorer specific entity filter
    var explorerEntityFilter by remember { mutableStateOf("all") }

    val handleAnalyticsBack: () -> Unit = {
        if (activeDrillDown != null) {
            activeDrillDown = null
        } else if (selectedChartDate != null) {
            selectedChartDate = null
        } else if (selectedTab != AnalyticsTab.PULSE) {
            selectedTab = AnalyticsTab.PULSE
        } else {
            onBack()
        }
    }

    BackHandler(enabled = activeDrillDown != null || selectedChartDate != null || selectedTab != AnalyticsTab.PULSE) {
        handleAnalyticsBack()
    }

    // Reactively compute the complete analytical snapshot
    val snapshot = remember(
        tasks, habits, habitLogs, goals, areas, events, reminders, journal,
        selectedWindow, selectedAreaFilter
    ) {
        AnalyticsEngine.calculateSnapshot(
            tasks = tasks,
            habits = habits,
            habitLogs = habitLogs,
            goals = goals,
            areas = areas,
            events = events,
            reminders = reminders,
            journal = journal,
            window = selectedWindow,
            areaFilter = selectedAreaFilter,
            areaScoreCalculator = areaScoreCalculator
        )
    }

    val selectedAreaName = if (selectedAreaFilter == "all") "All Life Areas" else {
        areas.find { it.id == selectedAreaFilter }?.name ?: "All Life Areas"
    }

    Column(
        modifier = modifier.screenCanvas(960.dp)
    ) {
        // 1. Top Header Bar
        AppTopBar(
            title = "Analytics",
            subtitle = "${selectedTab.label} • ${selectedWindow.label}",
            onBack = handleAnalyticsBack,
            actions = {
                IconButton(
                    onClick = {
                        selectedTab = AnalyticsTab.DEEP_DIVE
                        selectedDeepDiveSection = DeepDiveSection.RECORDS
                    },
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Icon(
                        imageVector = Icons.Default.TableChart,
                        contentDescription = "Data Explorer",
                        tint = if (selectedTab == AnalyticsTab.DEEP_DIVE) MaterialTheme.colorScheme.primary else extended.muted
                    )
                }
            }
        )

        // 2. Multi-Dashboard Selector Row
        DashboardSelectorBar(
            selectedTab = selectedTab,
            onSelectTab = { selectedTab = it }
        )

        // 3. Time Window & Area Filter Toolbar
        AnalyticsFilterToolbar(
            selectedWindow = selectedWindow,
            onSelectWindow = {
                selectedWindow = it
                selectedChartDate = null
            },
            selectedAreaName = selectedAreaName,
            areas = areas,
            areaDropdownOpen = areaDropdownOpen,
            onToggleAreaDropdown = { areaDropdownOpen = it },
            onSelectArea = {
                selectedAreaFilter = it
                areaDropdownOpen = false
            },
            searchQuery = searchQuery,
            onSearchChange = { searchQuery = it }
        )

        // 4. Primary Dashboard Body with Animated Tab Transitions
        AnimatedContent(
            targetState = selectedTab,
            transitionSpec = {
                GlobalScreenTransitions.tabSlideTransitionSpec(isForward = targetState.ordinal > initialState.ordinal)
            },
            label = "analytics_tab_transition",
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) { currentTab ->
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                when (currentTab) {
                    AnalyticsTab.PULSE -> {
                        // 1. Executive Life Pulse Hero Card
                        item {
                            LifePulseHeroCard(
                                score = snapshot.compositeHealthScore,
                                status = snapshot.getPulseStatus(),
                                narrative = snapshot.getPulseNarrative(),
                                windowLabel = selectedWindow.label,
                                onClick = {
                                    activeDrillDown = AnalyticsDrillDown.MetricSlice(
                                        title = "Executive Health Breakdown",
                                        metricKey = "executive_health"
                                    )
                                }
                            )
                        }

                        // 2. The 3 Core Life Pillars
                        item {
                            CorePillarsTriad(
                                outputPercent = snapshot.taskCompletionRate.current.toInt(),
                                outputCount = snapshot.tasksCompletedInWindow,
                                outputDelta = snapshot.taskCompletionRate,
                                habitConsistencyPercent = snapshot.habitConsistencyRate.current.toInt(),
                                habitAvgStreak = snapshot.averageHabitStreak,
                                habitDelta = snapshot.habitConsistencyRate,
                                balanceScore = snapshot.balanceEquilibriumScore,
                                balanceDelta = snapshot.reminderAdherenceRate,
                                onOutputClick = {
                                    selectedTab = AnalyticsTab.EXECUTION
                                },
                                onHabitsClick = {
                                    selectedTab = AnalyticsTab.BEHAVIOR
                                },
                                onBalanceClick = {
                                    selectedTab = AnalyticsTab.ALLOCATION
                                }
                            )
                        }

                        // 3. Workload & Capacity Snapshot
                        item {
                            WorkloadCapacityCard(
                                capacity = snapshot.workloadCapacity,
                                onDrillDown = { key ->
                                    activeDrillDown = AnalyticsDrillDown.MetricSlice(
                                        title = "Workload: ${key.replaceFirstChar { it.uppercase() }}",
                                        metricKey = key
                                    )
                                }
                            )
                        }

                        // 4. Smart Insights & Recommendations
                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "EVIDENCE-BASED INSIGHTS & ACTIONS",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 1.sp,
                                        color = extended.muted
                                    )
                                    Text(
                                        text = "${snapshot.insights.size} signals",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                snapshot.insights.forEach { insight ->
                                    InsightCard(insight = insight)
                                }
                            }
                        }

                        // 5. Cross-System Velocity Trend Chart
                        item {
                            MultiSeriesExecutionChart(
                                dailyPoints = snapshot.dailyPoints,
                                maxVolume = snapshot.maxDailyVolume,
                                selectedDate = selectedChartDate,
                                onSelectDate = { point ->
                                    selectedChartDate = point.date
                                    activeDrillDown = AnalyticsDrillDown.DateSlice(point.date)
                                }
                            )
                        }
                    }

                    AnalyticsTab.GOALS -> {
                        // Goals Overview Header Card
                        item {
                            Card(
                                shape = MaterialTheme.shapes.large,
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = androidx.compose.foundation.BorderStroke(1.dp, extended.line),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text(
                                        text = "Goal Health, ROI & Effort Allocation",
                                        fontWeight = FontWeight.Bold,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "Tracking ${snapshot.goalTrajectories.size} active strategic goals • Avg Progress: ${snapshot.averageGoalProgress}%",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = extended.muted
                                    )

                                    Spacer(modifier = Modifier.height(14.dp))

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        QuickStatBox(label = "Active Goals", value = "${snapshot.goalTrajectories.size}", color = MaterialTheme.colorScheme.tertiary, modifier = Modifier.weight(1f))
                                        QuickStatBox(label = "Avg Progress", value = "${snapshot.averageGoalProgress}%", color = extended.good, modifier = Modifier.weight(1f))
                                        QuickStatBox(label = "Committed", value = "${snapshot.totalCommittedWeeklyHours.toInt()}h/wk", color = MaterialTheme.colorScheme.primary, modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                        }

                        // Neglected Goals Callout if any
                        if (snapshot.neglectedGoalsList.isNotEmpty()) {
                            item {
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = extended.bad.copy(alpha = 0.08f),
                                    border = androidx.compose.foundation.BorderStroke(1.dp, extended.bad.copy(alpha = 0.25f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(14.dp)) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Icon(Icons.Default.Warning, contentDescription = null, tint = extended.bad, modifier = Modifier.size(18.dp))
                                            Text(
                                                text = "${snapshot.neglectedGoalsList.size} Goals with Insufficient Activity",
                                                fontWeight = FontWeight.Bold,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = extended.bad
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = "The following goals have received zero activity in 14+ days: ${snapshot.neglectedGoalsList.joinToString { it.goal.title }}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }

                        // Goal Trajectory Cards List
                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text(
                                    text = "GOAL PROGRESS & TRAJECTORY",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.8.sp,
                                    color = extended.muted
                                )

                                if (snapshot.goalTrajectories.isEmpty()) {
                                    Card(
                                        shape = RoundedCornerShape(14.dp),
                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Box(modifier = Modifier.padding(24.dp), contentAlignment = Alignment.Center) {
                                            Text("No active goals found in this filter.", style = MaterialTheme.typography.bodyMedium, color = extended.muted)
                                        }
                                    }
                                } else {
                                    snapshot.goalTrajectories.forEach { metric ->
                                        GoalTrajectoryCard(
                                            metric = metric,
                                            onClick = {
                                                activeDrillDown = AnalyticsDrillDown.GoalSlice(metric.goal.id)
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    AnalyticsTab.EXECUTION -> {
                        // Full Execution & Capacity Dashboard
                        item {
                            WorkloadCapacityCard(
                                capacity = snapshot.workloadCapacity,
                                onDrillDown = { key ->
                                    activeDrillDown = AnalyticsDrillDown.MetricSlice(
                                        title = "Workload: ${key.replaceFirstChar { it.uppercase() }}",
                                        metricKey = key
                                    )
                                }
                            )
                        }

                        // Priority Breakdown
                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text(
                                    text = "COMPLETED TASKS BY PRIORITY",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.8.sp,
                                    color = extended.muted
                                )

                                listOf("Critical", "High", "Medium", "Low").forEach { priority ->
                                    val pair = snapshot.tasksPriorityBreakdown[priority] ?: Pair(0, 0)
                                    val done = pair.first
                                    val total = pair.second
                                    val rate = if (total > 0) (done.toFloat() / total) * 100f else 0f

                                    Card(
                                        shape = RoundedCornerShape(14.dp),
                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                        border = androidx.compose.foundation.BorderStroke(1.dp, extended.line),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                activeDrillDown = AnalyticsDrillDown.PrioritySlice(priority)
                                            }
                                    ) {
                                        Column(modifier = Modifier.padding(12.dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = "$priority Priority",
                                                    fontWeight = FontWeight.Bold,
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                                Text(
                                                    text = "$done / $total done (${rate.toInt()}%)",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = if (done == total && total > 0) extended.good else MaterialTheme.colorScheme.primary
                                                )
                                            }
                                            Spacer(modifier = Modifier.height(6.dp))
                                            LinearProgressIndicator(
                                                progress = { (rate / 100f).coerceIn(0f, 1f) },
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(6.dp)
                                                    .clip(RoundedCornerShape(3.dp)),
                                                color = when (priority) {
                                                    "Critical" -> extended.bad
                                                    "High" -> extended.warn
                                                    "Medium" -> MaterialTheme.colorScheme.primary
                                                    else -> extended.muted
                                                },
                                                trackColor = MaterialTheme.colorScheme.surfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Day of Week Output Distribution
                        item {
                            Card(
                                shape = MaterialTheme.shapes.large,
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = androidx.compose.foundation.BorderStroke(1.dp, extended.line),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text(
                                        text = "Day-of-Week Output Distribution",
                                        fontWeight = FontWeight.Bold,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "Peak productivity day: ${snapshot.peakTaskDay}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = extended.muted
                                    )
                                    Spacer(modifier = Modifier.height(14.dp))

                                    val maxDow = max(1, snapshot.dayOfWeekTaskThroughput.values.maxOrNull() ?: 1)
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.Bottom
                                    ) {
                                        listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun").forEach { day ->
                                            val count = snapshot.dayOfWeekTaskThroughput[day] ?: 0
                                            val isPeak = day == snapshot.peakTaskDay
                                            val heightFraction = (count.toFloat() / maxDow).coerceIn(0.08f, 1f)

                                            Column(
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Text(
                                                    text = if (count > 0) "$count" else "",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (isPeak) MaterialTheme.colorScheme.primary else extended.muted
                                                )
                                                Spacer(modifier = Modifier.height(4.dp))
                                                Box(
                                                    modifier = Modifier
                                                        .width(18.dp)
                                                        .height((70 * heightFraction).dp)
                                                        .clip(RoundedCornerShape(4.dp))
                                                        .background(
                                                            if (isPeak) MaterialTheme.colorScheme.primary
                                                            else MaterialTheme.colorScheme.surfaceVariant
                                                        )
                                                )
                                                Spacer(modifier = Modifier.height(6.dp))
                                                Text(
                                                    text = day,
                                                    style = MaterialTheme.typography.labelMedium,
                                                    fontWeight = if (isPeak) FontWeight.Bold else FontWeight.Normal,
                                                    color = if (isPeak) MaterialTheme.colorScheme.primary else extended.muted
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    AnalyticsTab.ALLOCATION -> {
                        // Life Area Balance & Effort Allocation
                        item {
                            Card(
                                shape = MaterialTheme.shapes.large,
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = androidx.compose.foundation.BorderStroke(1.dp, extended.line),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column {
                                            Text(
                                                text = "Time & Effort Distribution",
                                                fontWeight = FontWeight.Bold,
                                                style = MaterialTheme.typography.titleMedium,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                text = "Actual effort invested vs intended area priorities",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = extended.muted
                                            )
                                        }
                                        Text(
                                            text = "${snapshot.balanceEquilibriumScore}/100",
                                            fontWeight = FontWeight.Black,
                                            style = MaterialTheme.typography.titleLarge,
                                            color = MaterialTheme.colorScheme.tertiary
                                        )
                                    }
                                }
                            }
                        }

                        // Area Equilibrium Breakdown Cards
                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text(
                                    text = "EFFORT FOOTPRINT BY LIFE DOMAIN",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.8.sp,
                                    color = extended.muted
                                )

                                if (snapshot.areaEquilibriumList.isEmpty()) {
                                    Card(
                                        shape = RoundedCornerShape(14.dp),
                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Box(modifier = Modifier.padding(24.dp), contentAlignment = Alignment.Center) {
                                            Text("No life areas found. Add life areas in Settings to track balance.", style = MaterialTheme.typography.bodyMedium, color = extended.muted)
                                        }
                                    }
                                } else {
                                    snapshot.areaEquilibriumList.forEach { metric ->
                                        AreaEquilibriumCard(
                                            metric = metric,
                                            onClick = {
                                                activeDrillDown = AnalyticsDrillDown.AreaSlice(metric.area.id)
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    AnalyticsTab.BEHAVIOR -> {
                        // Behavioral Diagnostics & Patterns
                        item {
                            BehavioralPatternsCard(patterns = snapshot.behavioralPatterns)
                        }

                        // Habit Consistency Matrix
                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text(
                                    text = "HABIT CONSISTENCY RHYTHM (LAST 14 DAYS)",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.8.sp,
                                    color = extended.muted
                                )

                                if (snapshot.habitMetricsList.isEmpty()) {
                                    Card(
                                        shape = RoundedCornerShape(14.dp),
                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Box(modifier = Modifier.padding(24.dp), contentAlignment = Alignment.Center) {
                                            Text("No active habits configured.", style = MaterialTheme.typography.bodyMedium, color = extended.muted)
                                        }
                                    }
                                } else {
                                    snapshot.habitMetricsList.forEach { metric ->
                                        HabitConsistencyRow(
                                            metric = metric,
                                            onClick = {
                                                activeDrillDown = AnalyticsDrillDown.HabitSlice(metric.habit.id)
                                            }
                                        )
                                    }
                                }
                            }
                        }

                        // Time of Day Breakdown
                        item {
                            Card(
                                shape = MaterialTheme.shapes.large,
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = androidx.compose.foundation.BorderStroke(1.dp, extended.line),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text(
                                        text = "Time-of-Day Activity Breakdown",
                                        fontWeight = FontWeight.Bold,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Spacer(modifier = Modifier.height(12.dp))

                                    val maxTod = max(1, snapshot.timeOfDayDistribution.values.maxOrNull() ?: 1)
                                    listOf(
                                        Triple("Morning", "05:00 - 12:00", snapshot.timeOfDayDistribution["Morning"] ?: 0),
                                        Triple("Afternoon", "12:00 - 17:00", snapshot.timeOfDayDistribution["Afternoon"] ?: 0),
                                        Triple("Evening", "17:00 - 21:00", snapshot.timeOfDayDistribution["Evening"] ?: 0),
                                        Triple("Night", "21:00 - 05:00", snapshot.timeOfDayDistribution["Night"] ?: 0)
                                    ).forEach { (label, range, count) ->
                                        val isPeak = label == snapshot.peakTimeOfDay
                                        val pct = (count.toFloat() / maxTod).coerceIn(0f, 1f)

                                        Column(modifier = Modifier.padding(vertical = 4.dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Text(text = "$label ($range)", style = MaterialTheme.typography.bodySmall, fontWeight = if (isPeak) FontWeight.Bold else FontWeight.Normal)
                                                Text(text = "$count sessions", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = if (isPeak) MaterialTheme.colorScheme.primary else extended.muted)
                                            }
                                            Spacer(modifier = Modifier.height(4.dp))
                                            LinearProgressIndicator(
                                                progress = { pct },
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(6.dp)
                                                    .clip(RoundedCornerShape(3.dp)),
                                                color = if (isPeak) MaterialTheme.colorScheme.primary else extended.muted,
                                                trackColor = MaterialTheme.colorScheme.surfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    AnalyticsTab.DEEP_DIVE -> {
                        // Raw Records Explorer & Deep Dives
                        item {
                            DataExplorerSection(
                                tasks = tasks,
                                habits = habits,
                                habitLogs = habitLogs,
                                goals = goals,
                                events = events,
                                reminders = reminders,
                                journal = journal,
                                areas = areas,
                                selectedAreaId = selectedAreaFilter,
                                searchQuery = searchQuery,
                                selectedEntity = explorerEntityFilter,
                                onSelectEntity = { explorerEntityFilter = it },
                                onDrillDown = { activeDrillDown = it }
                            )
                        }
                    }
                }
            }
        }
    }

    // Active Drill-Down Dialog
    activeDrillDown?.let { drill ->
        AnalyticsDrillDownDialog(
            drillDown = drill,
            tasks = tasks,
            habits = habits,
            habitLogs = habitLogs,
            goals = goals,
            areas = areas,
            events = events,
            reminders = reminders,
            journal = journal,
            onDismiss = { activeDrillDown = null }
        )
    }
}

/**
 * Multi-Dashboard Tab Selector Bar with Animated Transition
 */
@Composable
private fun DashboardSelectorBar(
    selectedTab: AnalyticsTab,
    onSelectTab: (AnalyticsTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val extended = LocalExtendedColors.current
    val scrollState = rememberScrollState()

    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .border(width = 0.5.dp, color = extended.line)
            .horizontalScroll(scrollState)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        AnalyticsTab.values().forEach { tab ->
            val isSelected = tab == selectedTab
            FilterChip(
                selected = isSelected,
                onClick = { onSelectTab(tab) },
                label = {
                    Text(
                        text = tab.label,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        style = MaterialTheme.typography.bodySmall
                    )
                },
                leadingIcon = {
                    val icon = when (tab) {
                        AnalyticsTab.PULSE -> Icons.Default.AutoAwesome
                        AnalyticsTab.GOALS -> Icons.Default.Flag
                        AnalyticsTab.EXECUTION -> Icons.Default.Speed
                        AnalyticsTab.ALLOCATION -> Icons.Default.PieChart
                        AnalyticsTab.BEHAVIOR -> Icons.Default.Psychology
                        AnalyticsTab.DEEP_DIVE -> Icons.Default.TableChart
                    }
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp)
                    )
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    selectedLeadingIconColor = MaterialTheme.colorScheme.primary
                ),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.minimumInteractiveComponentSize()
            )
        }
    }
}

/**
 * Filter Toolbar: Time Window, Area Dropdown & Search Field
 */
@Composable
private fun AnalyticsFilterToolbar(
    selectedWindow: TimeWindow,
    onSelectWindow: (TimeWindow) -> Unit,
    selectedAreaName: String,
    areas: List<Area>,
    areaDropdownOpen: Boolean,
    onToggleAreaDropdown: (Boolean) -> Unit,
    onSelectArea: (String) -> Unit,
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val extended = LocalExtendedColors.current
    val windowScroll = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .border(width = 0.5.dp, color = extended.line)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Time Window Pills
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(windowScroll),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TimeWindow.values().forEach { tw ->
                val isSelected = tw == selectedWindow
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .selectable(isSelected, role = Role.RadioButton) { onSelectWindow(tw) }
                        .minimumInteractiveComponentSize()
                ) {
                    Text(
                        text = tw.label,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(6.dp))

            // Area Dropdown Selector Button
            Box {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    border = androidx.compose.foundation.BorderStroke(0.5.dp, extended.line),
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onToggleAreaDropdown(true) }
                        .minimumInteractiveComponentSize()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = selectedAreaName,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Icon(
                            imageVector = Icons.Default.ArrowDropDown,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = extended.muted
                        )
                    }
                }

                DropdownMenu(
                    expanded = areaDropdownOpen,
                    onDismissRequest = { onToggleAreaDropdown(false) }
                ) {
                    DropdownMenuItem(
                        text = { Text("All Life Areas", fontWeight = FontWeight.Bold) },
                        onClick = { onSelectArea("all") },
                        modifier = Modifier.minimumInteractiveComponentSize()
                    )
                    areas.forEach { a ->
                        DropdownMenuItem(
                            text = { Text(a.name) },
                            onClick = { onSelectArea(a.id) },
                            modifier = Modifier.minimumInteractiveComponentSize()
                        )
                    }
                }
            }
        }

        // Universal Search Input Bar
        AppSearchField(
            value = searchQuery,
            onValueChange = onSearchChange,
            placeholder = "Search metrics, tasks, goals, habits...",
            modifier = Modifier.fillMaxWidth(),
            testTag = "analytics_search_input"
        )
    }
}

@Composable
private fun QuickStatBox(
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    val extended = LocalExtendedColors.current
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = color.copy(alpha = 0.08f),
        border = androidx.compose.foundation.BorderStroke(1.dp, color.copy(alpha = 0.2f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                fontWeight = FontWeight.Black,
                style = MaterialTheme.typography.titleLarge,
                color = color
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = extended.muted
            )
        }
    }
}

/**
 * Full Multi-Dimensional Data Explorer Section
 */
@Composable
private fun DataExplorerSection(
    tasks: List<Task>,
    habits: List<Habit>,
    habitLogs: List<HabitLog>,
    goals: List<Goal>,
    events: List<ScheduleEvent>,
    reminders: List<Reminder>,
    journal: List<JournalEntry>,
    areas: List<Area>,
    selectedAreaId: String,
    searchQuery: String,
    selectedEntity: String,
    onSelectEntity: (String) -> Unit,
    onDrillDown: (AnalyticsDrillDown) -> Unit,
    modifier: Modifier = Modifier
) {
    val extended = LocalExtendedColors.current
    val entityScroll = rememberScrollState()

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Entity Filter Chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(entityScroll),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf(
                Pair("all", "All Entities"),
                Pair("tasks", "Tasks (${tasks.size})"),
                Pair("habits", "Habits (${habits.size})"),
                Pair("goals", "Goals (${goals.size})"),
                Pair("events", "Events (${events.size})"),
                Pair("reminders", "Reminders (${reminders.size})"),
                Pair("journal", "Journal (${journal.size})")
            ).forEach { (id, label) ->
                val isSelected = id == selectedEntity
                FilterChip(
                    selected = isSelected,
                    onClick = { onSelectEntity(id) },
                    label = { Text(label, style = MaterialTheme.typography.labelMedium, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium) },
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.minimumInteractiveComponentSize()
                )
            }
        }

        // Scope by area & search
        val areaFilterApplied = { cat: String -> selectedAreaId == "all" || cat == selectedAreaId }

        val filteredTasks = if (selectedEntity == "all" || selectedEntity == "tasks") {
            tasks.filter {
                areaFilterApplied(it.cat) &&
                        (searchQuery.isBlank() || it.title.contains(searchQuery, ignoreCase = true) || it.notes.contains(searchQuery, ignoreCase = true))
            }
        } else emptyList()

        val filteredHabits = if (selectedEntity == "all" || selectedEntity == "habits") {
            habits.filter {
                areaFilterApplied(it.cat) &&
                        (searchQuery.isBlank() || it.name.contains(searchQuery, ignoreCase = true))
            }
        } else emptyList()

        val filteredGoals = if (selectedEntity == "all" || selectedEntity == "goals") {
            goals.filter {
                areaFilterApplied(it.cat) &&
                        (searchQuery.isBlank() || it.title.contains(searchQuery, ignoreCase = true) || it.notes.contains(searchQuery, ignoreCase = true))
            }
        } else emptyList()

        val filteredEvents = if (selectedEntity == "all" || selectedEntity == "events") {
            events.filter {
                areaFilterApplied(it.cat) &&
                        (searchQuery.isBlank() || it.title.contains(searchQuery, ignoreCase = true) || it.notes.contains(searchQuery, ignoreCase = true))
            }
        } else emptyList()

        val filteredReminders = if (selectedEntity == "all" || selectedEntity == "reminders") {
            reminders.filter {
                areaFilterApplied(it.cat) &&
                        (searchQuery.isBlank() || it.title.contains(searchQuery, ignoreCase = true) || it.notes.contains(searchQuery, ignoreCase = true))
            }
        } else emptyList()

        val totalMatches = filteredTasks.size + filteredHabits.size + filteredGoals.size + filteredEvents.size + filteredReminders.size

        // Results Summary Box
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surface,
            border = androidx.compose.foundation.BorderStroke(1.dp, extended.line),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (totalMatches == 1) "1 result" else "$totalMatches results",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        // Render matching items
        filteredTasks.take(25).forEach { task ->
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = androidx.compose.foundation.BorderStroke(0.5.dp, extended.line),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onDrillDown(AnalyticsDrillDown.PrioritySlice(task.priority)) }
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = if (task.done) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                        contentDescription = null,
                        tint = if (task.done) extended.good else extended.muted,
                        modifier = Modifier.size(16.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(task.title, fontWeight = FontWeight.Medium, style = MaterialTheme.typography.bodyMedium)
                        Text("Task • Due: ${task.date} • Priority: ${task.priority}", style = MaterialTheme.typography.labelMedium, color = extended.muted)
                    }
                }
            }
        }

        filteredGoals.take(15).forEach { goal ->
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = androidx.compose.foundation.BorderStroke(0.5.dp, extended.line),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onDrillDown(AnalyticsDrillDown.GoalSlice(goal.id)) }
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Default.Flag, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary, modifier = Modifier.size(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(goal.title, fontWeight = FontWeight.Medium, style = MaterialTheme.typography.bodyMedium)
                        Text("Goal • Progress: ${goal.progress}% • Importance: ${goal.importance}/5", style = MaterialTheme.typography.labelMedium, color = extended.muted)
                    }
                }
            }
        }

        filteredHabits.take(15).forEach { habit ->
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = androidx.compose.foundation.BorderStroke(0.5.dp, extended.line),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onDrillDown(AnalyticsDrillDown.HabitSlice(habit.id)) }
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Default.FitnessCenter, contentDescription = null, tint = extended.good, modifier = Modifier.size(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(habit.name, fontWeight = FontWeight.Medium, style = MaterialTheme.typography.bodyMedium)
                        Text("Habit • Target: ${habit.target} ${habit.unit}", style = MaterialTheme.typography.labelMedium, color = extended.muted)
                    }
                }
            }
        }
    }
}
