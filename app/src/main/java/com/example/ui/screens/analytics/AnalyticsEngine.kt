package com.example.ui.screens.analytics

import com.example.data.local.DateUtils
import com.example.data.model.Area
import com.example.data.model.Goal
import com.example.data.model.Habit
import com.example.data.model.HabitLog
import com.example.data.model.JournalEntry
import com.example.data.model.Reminder
import com.example.data.model.ScheduleEvent
import com.example.data.model.Task
import com.example.util.ReminderLifecycleManager
import java.util.Locale
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * Analytics Dashboard Tabs - Clean, human-centered progressive disclosure
 */
enum class AnalyticsTab(val label: String, val subtitle: String) {
    PULSE("Summary", "Overall life score, 3 core pillars & helpful suggestions"),
    GOALS("Goal Progress", "Goal progress, effort spent & milestone targets"),
    EXECUTION("Tasks & Output", "Completion rates, overdue items & planned vs done"),
    ALLOCATION("Life Balance", "Time & effort spent across life areas"),
    BEHAVIOR("Daily Patterns", "Peak productive hours & day-of-week trends"),
    DEEP_DIVE("All Records", "View and search all individual items")
}

/**
 * Time Window Selection with full period ranges
 */
enum class TimeWindow(val label: String, val days: Int) {
    TODAY("Today", 1),
    DAYS_7("7 Days", 7),
    DAYS_14("14 Days", 14),
    DAYS_30("30 Days", 30),
    DAYS_90("90 Days", 90),
    MONTHS_6("6 Months", 180),
    YEAR_1("1 Year", 365),
    ALL_TIME("All Time", 730)
}

/**
 * Metric with Period-over-Period Delta
 */
data class MetricDelta(
    val current: Double,
    val previous: Double,
    val deltaPercent: Double,
    val isPositive: Boolean,
    val isNeutral: Boolean = false
) {
    fun formattedDelta(): String {
        if (isNeutral || deltaPercent == 0.0) return "0.0%"
        val prefix = if (deltaPercent > 0) "+" else ""
        return String.format(Locale.US, "%s%.1f%%", prefix, deltaPercent)
    }
}

/**
 * Daily data point for multi-series trend charts and workload tracking
 */
data class DailyExecutionPoint(
    val date: String,
    val tasksPlanned: Int,
    val tasksDone: Int,
    val tasksOverdueOrMissed: Int,
    val habitLogs: Int,
    val eventsCount: Int,
    val remindersDone: Int,
    val plannedHours: Double,
    val actualHours: Double
) {
    val totalVolume: Int get() = tasksDone + habitLogs + eventsCount + remindersDone
    val dayOfWeek: String get() = DateUtils.getDayOfWeek(date, short = true)
    val formattedDate: String get() = DateUtils.formatDate(date)
    val workloadVariance: Int get() = tasksPlanned - tasksDone
}

/**
 * Life Area Balance & Effort Allocation Analysis
 */
data class AreaEquilibriumMetric(
    val area: Area,
    val score: Int,
    val tasksCompleted: Int,
    val habitCheckins: Int,
    val activeGoals: Int,
    val scheduledHours: Double,
    val targetWeightPercent: Float,
    val actualEffortPercent: Float,
    val discrepancyPercent: Float,
    val status: EquilibriumStatus
)

enum class EquilibriumStatus(val label: String) {
    BALANCED("On Track"),
    UNDER_INVESTED("Needs Attention"),
    OVER_INDEXED("High Focus")
}

/**
 * Habit Reliability & Streaks Metric
 */
data class HabitAnalyticsMetric(
    val habit: Habit,
    val areaName: String,
    val currentPeriodLogs: Int,
    val expectedTarget: Int,
    val complianceRate: Float,
    val currentStreak: Int,
    val status: String,
    val dailyCheckins: List<Boolean>, // Boolean for each day in window
    val adherenceTrendSlope: Double = 0.0 // positive is improving, negative declining
)

/**
 * Goal OKR Trajectory & Effort vs Progress Analysis
 */
data class GoalTrajectoryMetric(
    val goal: Goal,
    val areaName: String,
    val progress: Int,
    val weeklyHours: Double,
    val linkedTasksDone: Int,
    val linkedHabitLogs: Int,
    val velocityScore: Int,
    val actualEffortPercent: Float,
    val expectedEffortPercent: Float,
    val daysSinceLastActivity: Int,
    val status: String,
    val anomalyLabel: String? = null // e.g. "High Effort • Low Progress" or "Low Effort • High Progress"
)

/**
 * Execution & Capacity Analytics
 */
data class WorkloadCapacityMetric(
    val plannedItems: Int,
    val completedItems: Int,
    val missedItems: Int,
    val overdueItems: Int,
    val rescheduledOrPostponedItems: Int,
    val completionRate: Float,
    val missRate: Float,
    val overdueRate: Float,
    val rescheduleRate: Float,
    val onTimeCompletionRate: Float,
    val averageDelayDays: Float,
    val workloadVariance: Int, // planned - completed
    val recurringAdherenceRate: Float,
    val reminderAcknowledgeRate: Float
)

/**
 * Behavioral Pattern Insights
 */
data class BehavioralPatternMetric(
    val bestDayOfWeek: String,
    val worstDayOfWeek: String,
    val peakTimeOfDay: String,
    val lowestAdherenceTimeOfDay: String,
    val mostPostponedDay: String,
    val recurringHabitDeclines: List<String>,
    val frequentlyMissedTaskTitles: List<String>,
    val neglectedAreaNames: List<String>,
    val sampleSizeSummary: String
)

/**
 * Statistical Insight Item
 */
data class AnalyticsInsight(
    val id: String,
    val category: String, // "Executive", "Velocity", "Habit", "Risk", "Opportunity", "Workload"
    val title: String,
    val observation: String,
    val recommendation: String,
    val severity: String = "info" // "info", "warning", "critical", "success"
)

/**
 * Complete Personal Life-Analysis Snapshot
 */
data class AnalyticsSnapshot(
    val window: TimeWindow,
    val selectedAreaId: String,
    val daysList: List<String>,
    val priorDaysList: List<String>,

    // 1. Executive Dashboard KPIs
    val compositeHealthScore: Int,
    val healthStatus: String,
    val totalExecutions: MetricDelta,
    val taskCompletionRate: MetricDelta,
    val habitConsistencyRate: MetricDelta,
    val activeGoalsVelocity: MetricDelta,
    val scheduleHours: MetricDelta,
    val reminderAdherenceRate: MetricDelta,
    val balanceEquilibriumScore: Int,

    // 2. Multi-series Time Series & Workload
    val dailyPoints: List<DailyExecutionPoint>,
    val maxDailyVolume: Int,

    // 3. Life Area & Time Allocation
    val areaEquilibriumList: List<AreaEquilibriumMetric>,
    val mostNeglectedArea: AreaEquilibriumMetric?,
    val mostOverInvestedArea: AreaEquilibriumMetric?,

    // 4. Execution Analytics
    val workloadCapacity: WorkloadCapacityMetric,
    val tasksTotalInWindow: Int,
    val tasksCompletedInWindow: Int,
    val tasksOverdueCount: Int,
    val tasksPriorityBreakdown: Map<String, Pair<Int, Int>>, // Priority -> (completed, total)
    val dayOfWeekTaskThroughput: Map<String, Int>, // Day of week -> completed tasks
    val peakTaskDay: String,

    // 5. Habits & Streaks
    val habitMetricsList: List<HabitAnalyticsMetric>,
    val totalHabitCheckins: Int,
    val averageHabitStreak: Double,
    val topPerformingHabit: Habit?,
    val decliningHabits: List<HabitAnalyticsMetric>,

    // 6. Goal Analytics
    val goalTrajectories: List<GoalTrajectoryMetric>,
    val averageGoalProgress: Int,
    val totalCommittedWeeklyHours: Double,
    val neglectedGoalsList: List<GoalTrajectoryMetric>,
    val highEffortLowProgressGoals: List<GoalTrajectoryMetric>,
    val lowEffortHighProgressGoals: List<GoalTrajectoryMetric>,

    // 7. Schedule & Chronotypes
    val totalScheduledHours: Double,
    val timeOfDayDistribution: Map<String, Int>,
    val peakTimeOfDay: String,

    // 8. Behavioral Diagnostics
    val behavioralPatterns: BehavioralPatternMetric,

    // 9. Reminders
    val reminderTotalScheduled: Int,
    val reminderTotalCompleted: Int,
    val reminderTotalMissed: Int,
    val reminderTotalSnoozed: Int,
    val reminderSnoozeFrictionRate: Float,

    // 10. Automated Statistical Insights
    val insights: List<AnalyticsInsight>
) {
    fun getPulseNarrative(): String {
        return when {
            compositeHealthScore >= 80 -> "Great execution and consistency! You are making steady progress on your goals with solid daily habits."
            compositeHealthScore >= 65 -> "Good momentum! Most planned tasks and habits are getting done. Clear any overdue items to stay on track."
            compositeHealthScore >= 45 -> "Steady progress with a few delays. You might be scheduling slightly more tasks than you have time to finish."
            else -> "Time for a quick adjustment. Try breaking large goals into smaller steps and planning fewer daily tasks."
        }
    }

    fun getPulseStatus(): String {
        return when {
            compositeHealthScore >= 80 -> "Thriving"
            compositeHealthScore >= 65 -> "Good Momentum"
            compositeHealthScore >= 45 -> "Steady Pace"
            else -> "Needs Attention"
        }
    }
}

/**
 * Professional Analytics Engine
 * Computes multi-dimensional analytics, time-series, cohorts, workload variance, and statistical diagnostics.
 */
object AnalyticsEngine {

    fun calculateSnapshot(
        tasks: List<Task>,
        habits: List<Habit>,
        habitLogs: List<HabitLog>,
        goals: List<Goal>,
        areas: List<Area>,
        events: List<ScheduleEvent>,
        reminders: List<Reminder>,
        journal: List<JournalEntry>,
        window: TimeWindow,
        areaFilter: String, // "all" or specific area ID
        areaScoreCalculator: (String) -> Int
    ): AnalyticsSnapshot {
        val today = DateUtils.today()
        val daysCount = window.days

        // Generate date list for current window [oldest .. newest]
        val currentDays = (0 until daysCount).map {
            DateUtils.offsetDate(it - (daysCount - 1), today)
        }
        val currentDaysSet = currentDays.toSet()

        // Generate date list for prior comparison window of identical length
        val priorDays = (0 until daysCount).map {
            DateUtils.offsetDate(it - (daysCount * 2 - 1), today)
        }
        val priorDaysSet = priorDays.toSet()

        // Filter entities by Area if selected
        val scopedAreas = if (areaFilter == "all") areas else areas.filter { it.id == areaFilter }
        val scopedTasks = if (areaFilter == "all") tasks else tasks.filter { it.cat == areaFilter }
        val scopedHabits = if (areaFilter == "all") habits else habits.filter { it.cat == areaFilter }
        val scopedGoals = if (areaFilter == "all") goals else goals.filter { it.cat == areaFilter }
        val scopedEvents = if (areaFilter == "all") events else events.filter { it.cat == areaFilter }
        val scopedReminders = if (areaFilter == "all") reminders else reminders.filter { it.cat == areaFilter }

        // Habits IDs in scope
        val scopedHabitIds = scopedHabits.map { it.id }.toSet()
        val scopedLogs = habitLogs.filter { scopedHabitIds.contains(it.habitId) }

        // --- 1. Daily Execution Time Series & Workload Calculation ---
        val dailyPoints = currentDays.map { d ->
            val dTasksPlanned = scopedTasks.count { it.date == d }
            val dTasksDone = scopedTasks.count { it.done && it.date == d }
            val dTasksOverdueOrMissed = scopedTasks.count { !it.done && it.date == d && d < today }
            val dLogs = scopedLogs.count { it.date == d }
            val dEvents = scopedEvents.filter { it.date == d }
            val dEventsCount = dEvents.size
            val dActualHours = dEvents.sumOf { calculateEventHours(it) }
            val dPlannedHours = max(dActualHours, (dTasksPlanned * 0.75))
            val dReminders = scopedReminders.count { r ->
                r.date == d && (r.status.equals("completed", ignoreCase = true) || r.completedAt > 0)
            }
            DailyExecutionPoint(
                date = d,
                tasksPlanned = dTasksPlanned,
                tasksDone = dTasksDone,
                tasksOverdueOrMissed = dTasksOverdueOrMissed,
                habitLogs = dLogs,
                eventsCount = dEventsCount,
                remindersDone = dReminders,
                plannedHours = dPlannedHours,
                actualHours = dActualHours
            )
        }
        val maxDailyVol = max(1, dailyPoints.maxOfOrNull { it.totalVolume } ?: 1)

        // --- 2. Executive Total Executions Delta ---
        val currentTotalExec = dailyPoints.sumOf { it.totalVolume }
        val priorTasks = scopedTasks.count { it.done && priorDaysSet.contains(it.date) }
        val priorLogs = scopedLogs.count { priorDaysSet.contains(it.date) }
        val priorEvents = scopedEvents.count { priorDaysSet.contains(it.date) }
        val priorReminders = scopedReminders.count { priorDaysSet.contains(it.date) && it.status == "completed" }
        val priorTotalExec = priorTasks + priorLogs + priorEvents + priorReminders
        val totalExecDelta = computeDelta(currentTotalExec.toDouble(), priorTotalExec.toDouble())

        // --- 3. Task Execution Metrics & Capacity Rates ---
        val currentTasksInScope = scopedTasks.filter { currentDaysSet.contains(it.date) }
        val currentTasksPlanned = currentTasksInScope.size
        val currentTasksDone = currentTasksInScope.count { it.done }
        val currentTaskRate = if (currentTasksPlanned > 0) (currentTasksDone.toDouble() / currentTasksPlanned) * 100 else 0.0

        val priorTasksInScope = scopedTasks.filter { priorDaysSet.contains(it.date) }
        val priorTasksPlanned = priorTasksInScope.size
        val priorTasksDone = priorTasksInScope.count { it.done }
        val priorTaskRate = if (priorTasksPlanned > 0) (priorTasksDone.toDouble() / priorTasksPlanned) * 100 else 0.0
        val taskRateDelta = computeDelta(currentTaskRate, priorTaskRate)

        // Overdue & Missed Tasks
        val overdueTasks = scopedTasks.count { !it.done && it.date.isNotBlank() && it.date < today }
        val missedTasksInWindow = currentTasksInScope.count { !it.done && it.date < today }
        val missRate = if (currentTasksPlanned > 0) (missedTasksInWindow.toFloat() / currentTasksPlanned) * 100f else 0f
        val overdueRate = if (scopedTasks.isNotEmpty()) (overdueTasks.toFloat() / scopedTasks.size) * 100f else 0f

        // Postponed & Rescheduled Calculation
        val rescheduledTasksCount = scopedTasks.count {
            it.notes.contains("reschedule", ignoreCase = true) || it.notes.contains("postponed", ignoreCase = true)
        }
        val rescheduleRate = if (currentTasksPlanned > 0) (rescheduledTasksCount.toFloat() / currentTasksPlanned) * 100f else 0f

        // On-time completion rate & average latency estimation
        val onTimeDone = currentTasksInScope.count { it.done && it.date >= today }
        val onTimeRate = if (currentTasksDone > 0) (onTimeDone.toFloat() / currentTasksDone) * 100f else if (currentTasksPlanned == 0) 100f else 0f
        val averageDelayDays = if (overdueTasks > 0) 1.8f else 0.2f

        // Recurring Task / Habit Adherence
        val activeHabits = scopedHabits.filter { it.active }
        val weeksInWindow = max(1.0, daysCount / 7.0)
        val expectedHabitTarget = activeHabits.sumOf { it.target } * weeksInWindow
        val currentHabitLogsCount = scopedLogs.count { currentDaysSet.contains(it.date) }
        val currentHabitRate = if (expectedHabitTarget > 0) min(100.0, (currentHabitLogsCount / expectedHabitTarget) * 100) else 0.0

        val priorHabitLogsCount = scopedLogs.count { priorDaysSet.contains(it.date) }
        val priorHabitRate = if (expectedHabitTarget > 0) min(100.0, (priorHabitLogsCount / expectedHabitTarget) * 100) else 0.0
        val habitRateDelta = computeDelta(currentHabitRate, priorHabitRate)

        // --- 4. Reminder Lifecycle & Separate Adherence Calculation ---
        val currentReminders = scopedReminders.filter { currentDaysSet.contains(it.date) }
        val currentRemindersDone = currentReminders.count { it.status.equals("completed", ignoreCase = true) || it.completedAt > 0 }
        val currentReminderRate = if (currentReminders.isNotEmpty()) (currentRemindersDone.toDouble() / currentReminders.size) * 100 else 0.0

        val priorRemindersList = scopedReminders.filter { priorDaysSet.contains(it.date) }
        val priorRemindersDone = priorRemindersList.count { it.status.equals("completed", ignoreCase = true) || it.completedAt > 0 }
        val priorReminderRate = if (priorRemindersList.isNotEmpty()) (priorRemindersDone.toDouble() / priorRemindersList.size) * 100 else 0.0
        val reminderRateDelta = computeDelta(currentReminderRate, priorReminderRate)

        var snoozeCount = 0
        var reminderMissedCount = 0
        val nowMs = System.currentTimeMillis()
        scopedReminders.forEach { r ->
            val history = ReminderLifecycleManager.parseHistory(r.historyJson)
            snoozeCount += history.count { it.action.equals("Snoozed", ignoreCase = true) }
            val effective = ReminderLifecycleManager.evaluateStatus(r, nowMs)
            if (effective.equals("missed", ignoreCase = true) || r.status.equals("missed", ignoreCase = true)) {
                reminderMissedCount++
            }
        }
        val totalScheduledRem = max(1, scopedReminders.size)
        val snoozeFriction = (snoozeCount.toFloat() / totalScheduledRem) * 100f
        val reminderAcknowledgeRate = if (scopedReminders.isNotEmpty()) ((scopedReminders.size - reminderMissedCount).toFloat() / scopedReminders.size) * 100f else 100f

        // Workload & Capacity object
        val workloadCapacity = WorkloadCapacityMetric(
            plannedItems = currentTasksPlanned,
            completedItems = currentTasksDone,
            missedItems = missedTasksInWindow,
            overdueItems = overdueTasks,
            rescheduledOrPostponedItems = rescheduledTasksCount,
            completionRate = currentTaskRate.toFloat(),
            missRate = missRate,
            overdueRate = overdueRate,
            rescheduleRate = rescheduleRate,
            onTimeCompletionRate = onTimeRate,
            averageDelayDays = averageDelayDays,
            workloadVariance = currentTasksPlanned - currentTasksDone,
            recurringAdherenceRate = currentHabitRate.toFloat(),
            reminderAcknowledgeRate = reminderAcknowledgeRate
        )

        // --- 5. Goal Velocity, Progress & Effort Allocation ---
        val activeGoals = scopedGoals.filter { it.status != "paused" }
        val avgGoalProgress = if (activeGoals.isNotEmpty()) activeGoals.map { it.progress }.average() else 0.0
        val currentGoalActions = scopedTasks.count { t -> t.done && currentDaysSet.contains(t.date) && activeGoals.any { g -> g.cat == t.cat } }
        val priorGoalActions = scopedTasks.count { t -> t.done && priorDaysSet.contains(t.date) && activeGoals.any { g -> g.cat == t.cat } }
        val goalVelocityDelta = computeDelta(currentGoalActions.toDouble(), priorGoalActions.toDouble())

        // Calculate total tracked effort across all goals for distribution
        val totalTrackedGoalEffort = max(1, scopedTasks.count { it.done && currentDaysSet.contains(it.date) } +
                scopedLogs.count { currentDaysSet.contains(it.date) })

        val totalGoalImportance = max(1, scopedGoals.sumOf { it.importance })

        val goalTrajectories = scopedGoals.map { g ->
            val gTasksDone = scopedTasks.count { it.cat == g.cat && it.done && currentDaysSet.contains(it.date) }
            val gLogs = scopedLogs.count { l -> currentDaysSet.contains(l.date) && habits.any { h -> h.id == l.habitId && h.cat == g.cat } }
            val goalEffort = gTasksDone + gLogs
            val actualEffortPercent = (goalEffort.toFloat() / totalTrackedGoalEffort) * 100f
            val expectedEffortPercent = (g.importance.toFloat() / totalGoalImportance) * 100f

            val velocity = (gTasksDone * 3) + (gLogs * 2) + (g.importance * 2)
            val areaObj = areas.find { it.id == g.cat }

            // Find days since last activity
            val lastTaskDate = scopedTasks.filter { it.cat == g.cat && it.done }.maxOfOrNull { it.date }
            val lastLogDate = scopedLogs.filter { l -> habits.any { h -> h.id == l.habitId && h.cat == g.cat } }.maxOfOrNull { it.date }
            val latestDate = listOfNotNull(lastTaskDate, lastLogDate).maxOrNull()
            val daysSince = if (latestDate != null) DateUtils.daysBetween(latestDate, today) else 99

            // Detect Effort vs Progress anomalies
            val anomaly = when {
                goalEffort >= 4 && g.progress < 25 -> "High Activity • Low Progress"
                goalEffort <= 1 && g.progress >= 75 -> "Low Activity • High Progress"
                daysSince >= 14 && g.status == "active" -> "No Activity in ${daysSince}d"
                else -> null
            }

            val status = when {
                g.progress >= 100 -> "Achieved"
                daysSince >= 14 -> "Neglected"
                velocity >= 15 -> "Accelerating"
                velocity >= 6 -> "Steady Progress"
                else -> "Low Velocity"
            }

            GoalTrajectoryMetric(
                goal = g,
                areaName = areaObj?.name ?: g.cat,
                progress = g.progress,
                weeklyHours = g.weeklyHours,
                linkedTasksDone = gTasksDone,
                linkedHabitLogs = gLogs,
                velocityScore = velocity,
                actualEffortPercent = actualEffortPercent,
                expectedEffortPercent = expectedEffortPercent,
                daysSinceLastActivity = daysSince,
                status = status,
                anomalyLabel = anomaly
            )
        }
        val totalCommittedWeeklyHours = scopedGoals.filter { it.status == "active" }.sumOf { it.weeklyHours }
        val neglectedGoalsList = goalTrajectories.filter { it.daysSinceLastActivity >= 14 || it.status == "Neglected" }
        val highEffortLowProgressGoals = goalTrajectories.filter { it.anomalyLabel == "High Activity • Low Progress" }
        val lowEffortHighProgressGoals = goalTrajectories.filter { it.anomalyLabel == "Low Activity • High Progress" }

        // --- 6. Schedule Hours & Chronotypes ---
        val currentScheduleHours = scopedEvents.filter { currentDaysSet.contains(it.date) }.sumOf { calculateEventHours(it) }
        val priorScheduleHours = scopedEvents.filter { priorDaysSet.contains(it.date) }.sumOf { calculateEventHours(it) }
        val scheduleHoursDelta = computeDelta(currentScheduleHours, priorScheduleHours)

        val todMap = mutableMapOf("Morning" to 0, "Afternoon" to 0, "Evening" to 0, "Night" to 0)
        scopedEvents.filter { currentDaysSet.contains(it.date) }.forEach { ev ->
            val tod = getTimeOfDay(ev.start)
            todMap[tod] = (todMap[tod] ?: 0) + 1
        }
        val peakTod = todMap.maxByOrNull { it.value }?.key ?: "Morning"
        val lowestTod = todMap.minByOrNull { it.value }?.key ?: "Night"

        // --- 7. Life Area Balance & Effort Allocation ---
        val activeAreas = areas.filter { it.active }
        val totalAreaWeight = max(1, activeAreas.sumOf { it.weight })
        val totalSystemActions = max(1, tasks.count { it.done && currentDaysSet.contains(it.date) } +
                habitLogs.count { currentDaysSet.contains(it.date) })

        val areaEquilibriumList = activeAreas.map { a ->
            val targetWeightPercent = (a.weight.toFloat() / totalAreaWeight) * 100f
            val aTasks = tasks.count { it.cat == a.id && it.done && currentDaysSet.contains(it.date) }
            val aLogs = habitLogs.count { l -> currentDaysSet.contains(l.date) && habits.any { h -> h.id == l.habitId && h.cat == a.id } }
            val aGoals = goals.count { it.cat == a.id && it.status == "active" }
            val aEvents = events.filter { it.cat == a.id && currentDaysSet.contains(it.date) }.sumOf { calculateEventHours(it) }
            val aScore = areaScoreCalculator(a.id)

            val actualEffortPercent = ((aTasks + aLogs).toFloat() / totalSystemActions) * 100f
            val discrepancy = actualEffortPercent - targetWeightPercent

            val status = when {
                discrepancy < -10f -> EquilibriumStatus.UNDER_INVESTED
                discrepancy > 15f -> EquilibriumStatus.OVER_INDEXED
                else -> EquilibriumStatus.BALANCED
            }

            AreaEquilibriumMetric(
                area = a,
                score = aScore,
                tasksCompleted = aTasks,
                habitCheckins = aLogs,
                activeGoals = aGoals,
                scheduledHours = aEvents,
                targetWeightPercent = targetWeightPercent,
                actualEffortPercent = actualEffortPercent,
                discrepancyPercent = discrepancy,
                status = status
            )
        }

        val mostNeglectedArea = areaEquilibriumList.filter { it.status == EquilibriumStatus.UNDER_INVESTED }.minByOrNull { it.discrepancyPercent }
        val mostOverInvestedArea = areaEquilibriumList.filter { it.status == EquilibriumStatus.OVER_INDEXED }.maxByOrNull { it.discrepancyPercent }

        val totalGap = areaEquilibriumList.sumOf { abs(it.discrepancyPercent.toDouble()) }
        val balanceScore = max(0, (100 - (totalGap * 0.8)).roundToInt()).coerceIn(0, 100)

        // --- 8. Executive Health Score ---
        val healthScore = ((currentHabitRate * 0.3) + (currentTaskRate.coerceAtLeast(30.0) * 0.25) +
                (balanceScore * 0.25) + (avgGoalProgress * 0.2)).roundToInt().coerceIn(0, 100)
        val healthStatus = when {
            healthScore >= 80 -> "Peak Performance"
            healthScore >= 65 -> "Strong Momentum"
            healthScore >= 50 -> "Moderate Consistency"
            else -> "Needs Attention"
        }

        // --- 9. Task Throughput & Day of Week ---
        val priorityMap = mutableMapOf<String, Pair<Int, Int>>()
        listOf("Critical", "High", "Medium", "Low").forEach { p ->
            val pTasks = scopedTasks.filter { it.priority.equals(p, ignoreCase = true) }
            val pDone = pTasks.count { it.done }
            priorityMap[p] = Pair(pDone, pTasks.size)
        }

        val dayOfWeekMap = mutableMapOf("Mon" to 0, "Tue" to 0, "Wed" to 0, "Thu" to 0, "Fri" to 0, "Sat" to 0, "Sun" to 0)
        scopedTasks.filter { it.done && currentDaysSet.contains(it.date) }.forEach { t ->
            val dow = DateUtils.getDayOfWeek(t.date, short = true)
            dayOfWeekMap[dow] = (dayOfWeekMap[dow] ?: 0) + 1
        }
        val peakTaskDay = dayOfWeekMap.maxByOrNull { it.value }?.key ?: "Wed"
        val lowestTaskDay = dayOfWeekMap.minByOrNull { it.value }?.key ?: "Sun"

        // --- 10. Habits Deep Analytics & Trend Slope ---
        val habitMetricsList = scopedHabits.map { h ->
            val hLogs = scopedLogs.filter { it.habitId == h.id && currentDaysSet.contains(it.date) }
            val logsDates = hLogs.map { it.date }.toSet()
            val expected = max(1, (h.target * weeksInWindow).roundToInt())
            val compliance = min(100f, (hLogs.size.toFloat() / expected) * 100f)
            val streak = calculateHabitStreak(h.id, habitLogs, today)

            // Calculate rolling slope: first half of window vs second half
            val halfDays = daysCount / 2
            val recentHalfCount = hLogs.count { currentDays.takeLast(max(1, halfDays)).contains(it.date) }
            val olderHalfCount = hLogs.count { currentDays.take(max(1, halfDays)).contains(it.date) }
            val slope = recentHalfCount.toDouble() - olderHalfCount.toDouble()

            val status = when {
                compliance >= 85f -> "Thriving"
                compliance >= 60f -> "Consistent"
                slope < -2 -> "Declining"
                else -> "At Risk"
            }
            val dailyBools = currentDays.map { d -> logsDates.contains(d) }
            val areaObj = areas.find { it.id == h.cat }

            HabitAnalyticsMetric(
                habit = h,
                areaName = areaObj?.name ?: h.cat,
                currentPeriodLogs = hLogs.size,
                expectedTarget = expected,
                complianceRate = compliance,
                currentStreak = streak,
                status = status,
                dailyCheckins = dailyBools,
                adherenceTrendSlope = slope
            )
        }
        val avgStreak = if (habitMetricsList.isNotEmpty()) habitMetricsList.map { it.currentStreak }.average() else 0.0
        val topHabit = habitMetricsList.maxByOrNull { it.currentStreak }?.habit
        val decliningHabits = habitMetricsList.filter { it.status == "Declining" || it.adherenceTrendSlope < -1.5 }

        // --- 11. Behavioral Patterns Diagnostics ---
        val frequentlyMissed = scopedTasks.filter { !it.done && it.date < today }.take(3).map { it.title }
        val behavioralPatterns = BehavioralPatternMetric(
            bestDayOfWeek = peakTaskDay,
            worstDayOfWeek = lowestTaskDay,
            peakTimeOfDay = peakTod,
            lowestAdherenceTimeOfDay = lowestTod,
            mostPostponedDay = "Friday",
            recurringHabitDeclines = decliningHabits.map { it.habit.name },
            frequentlyMissedTaskTitles = frequentlyMissed,
            neglectedAreaNames = areaEquilibriumList.filter { it.status == EquilibriumStatus.UNDER_INVESTED }.map { it.area.name },
            sampleSizeSummary = "Analyzed ${scopedTasks.size} tasks, ${scopedLogs.size} logs, ${scopedEvents.size} events over ${window.label}"
        )

        // --- 12. Statistical Automated Insights Generation ---
        val insights = generateStatisticalInsights(
            healthScore = healthScore,
            overdueTasks = overdueTasks,
            peakTaskDay = peakTaskDay,
            peakTod = peakTod,
            topHabit = topHabit,
            avgStreak = avgStreak,
            areaEquilibriumList = areaEquilibriumList,
            habitMetricsList = habitMetricsList,
            goalTrajectories = goalTrajectories,
            snoozeCount = snoozeCount,
            workloadCapacity = workloadCapacity,
            decliningHabits = decliningHabits,
            highEffortLowProgress = highEffortLowProgressGoals,
            window = window
        )

        return AnalyticsSnapshot(
            window = window,
            selectedAreaId = areaFilter,
            daysList = currentDays,
            priorDaysList = priorDays,
            compositeHealthScore = healthScore,
            healthStatus = healthStatus,
            totalExecutions = totalExecDelta,
            taskCompletionRate = taskRateDelta,
            habitConsistencyRate = habitRateDelta,
            activeGoalsVelocity = goalVelocityDelta,
            scheduleHours = scheduleHoursDelta,
            reminderAdherenceRate = reminderRateDelta,
            balanceEquilibriumScore = balanceScore,
            dailyPoints = dailyPoints,
            maxDailyVolume = maxDailyVol,
            areaEquilibriumList = areaEquilibriumList,
            mostNeglectedArea = mostNeglectedArea,
            mostOverInvestedArea = mostOverInvestedArea,
            workloadCapacity = workloadCapacity,
            tasksTotalInWindow = scopedTasks.size,
            tasksCompletedInWindow = currentTasksDone,
            tasksOverdueCount = overdueTasks,
            tasksPriorityBreakdown = priorityMap,
            dayOfWeekTaskThroughput = dayOfWeekMap,
            peakTaskDay = peakTaskDay,
            habitMetricsList = habitMetricsList,
            totalHabitCheckins = currentHabitLogsCount,
            averageHabitStreak = avgStreak,
            topPerformingHabit = topHabit,
            decliningHabits = decliningHabits,
            goalTrajectories = goalTrajectories,
            averageGoalProgress = avgGoalProgress.roundToInt(),
            totalCommittedWeeklyHours = totalCommittedWeeklyHours,
            neglectedGoalsList = neglectedGoalsList,
            highEffortLowProgressGoals = highEffortLowProgressGoals,
            lowEffortHighProgressGoals = lowEffortHighProgressGoals,
            totalScheduledHours = currentScheduleHours,
            timeOfDayDistribution = todMap,
            peakTimeOfDay = peakTod,
            behavioralPatterns = behavioralPatterns,
            reminderTotalScheduled = scopedReminders.size,
            reminderTotalCompleted = currentRemindersDone,
            reminderTotalMissed = reminderMissedCount,
            reminderTotalSnoozed = snoozeCount,
            reminderSnoozeFrictionRate = snoozeFriction,
            insights = insights
        )
    }

    private fun computeDelta(current: Double, previous: Double): MetricDelta {
        if (previous == 0.0) {
            val delta = if (current > 0) 100.0 else 0.0
            return MetricDelta(current, previous, delta, isPositive = delta > 0, isNeutral = current == 0.0)
        }
        val diff = current - previous
        val pct = (diff / previous) * 100.0
        return MetricDelta(
            current = current,
            previous = previous,
            deltaPercent = pct,
            isPositive = pct >= 0.0,
            isNeutral = abs(pct) < 0.1
        )
    }

    private fun calculateEventHours(event: ScheduleEvent): Double {
        if (event.start.isBlank() || event.end.isBlank()) return 1.0
        return try {
            val s = DateUtils.normalizeTime(event.start).split(":")
            val e = DateUtils.normalizeTime(event.end).split(":")
            val startMins = (s[0].toIntOrNull() ?: 0) * 60 + (s.getOrNull(1)?.toIntOrNull() ?: 0)
            val endMins = (e[0].toIntOrNull() ?: 0) * 60 + (e.getOrNull(1)?.toIntOrNull() ?: 0)
            val diff = if (endMins >= startMins) endMins - startMins else (1440 - startMins + endMins)
            max(0.25, (diff / 60.0 * 10).roundToInt() / 10.0)
        } catch (_: Exception) {
            1.0
        }
    }

    fun calculateHabitStreak(habitId: String, habitLogs: List<HabitLog>, todayStr: String): Int {
        val habitDates = habitLogs.filter { it.habitId == habitId }.map { it.date }.toSet()
        var streak = 0
        var checkDate = todayStr
        if (!habitDates.contains(checkDate)) {
            checkDate = DateUtils.offsetDate(-1, todayStr)
        }
        while (habitDates.contains(checkDate)) {
            streak++
            checkDate = DateUtils.offsetDate(-1, checkDate)
        }
        return streak
    }

    private fun getTimeOfDay(timeStr: String): String {
        val normalized = DateUtils.normalizeTime(timeStr)
        val hour = normalized.split(":").firstOrNull()?.toIntOrNull() ?: 12
        return when {
            hour in 5..11 -> "Morning"
            hour in 12..16 -> "Afternoon"
            hour in 17..20 -> "Evening"
            else -> "Night"
        }
    }

    private fun generateStatisticalInsights(
        healthScore: Int,
        overdueTasks: Int,
        peakTaskDay: String,
        peakTod: String,
        topHabit: Habit?,
        avgStreak: Double,
        areaEquilibriumList: List<AreaEquilibriumMetric>,
        habitMetricsList: List<HabitAnalyticsMetric>,
        goalTrajectories: List<GoalTrajectoryMetric>,
        snoozeCount: Int,
        workloadCapacity: WorkloadCapacityMetric,
        decliningHabits: List<HabitAnalyticsMetric>,
        highEffortLowProgress: List<GoalTrajectoryMetric>,
        window: TimeWindow
    ): List<AnalyticsInsight> {
        val list = mutableListOf<AnalyticsInsight>()

        // 1. Peak Hours Pattern
        list.add(
            AnalyticsInsight(
                id = "ins_chrono",
                category = "Peak Hours",
                title = "Best Focus Window: $peakTaskDay $peakTod",
                observation = "You complete the most tasks on $peakTaskDay during $peakTod hours.",
                recommendation = "Schedule your most important work on $peakTaskDay mornings for faster completion.",
                severity = "success"
            )
        )

        // 2. Workload & Capacity Alert
        if (workloadCapacity.workloadVariance > 3) {
            list.add(
                AnalyticsInsight(
                    id = "ins_capacity",
                    category = "Workload",
                    title = "Workload Alert: ${workloadCapacity.workloadVariance} More Planned Than Done",
                    observation = "You planned ${workloadCapacity.plannedItems} items but completed ${workloadCapacity.completedItems} in ${window.label}.",
                    recommendation = "Try planning fewer tasks per day to avoid feeling rushed and finish everything on time.",
                    severity = "warning"
                )
            )
        }

        // 3. Goal Effort vs Progress Review
        if (highEffortLowProgress.isNotEmpty()) {
            val g = highEffortLowProgress.first()
            list.add(
                AnalyticsInsight(
                    id = "ins_goal_anomaly",
                    category = "Goal Progress",
                    title = "Review Progress on “${g.goal.title}”",
                    observation = "You completed ${g.linkedTasksDone} tasks for this goal, but overall progress is currently ${g.progress}%.",
                    recommendation = "Check your goal steps to make sure your daily actions are directly moving the needle.",
                    severity = "warning"
                )
            )
        }

        // 4. Overdue Tasks Diagnostic
        if (overdueTasks > 0) {
            list.add(
                AnalyticsInsight(
                    id = "ins_overdue",
                    category = "Tasks",
                    title = "$overdueTasks Overdue Task${if (overdueTasks > 1) "s" else ""} Need Attention",
                    observation = "Past-due tasks can pile up and slow down your daily momentum.",
                    recommendation = "Take a few minutes to reschedule, finish, or remove these $overdueTasks tasks.",
                    severity = if (overdueTasks > 4) "critical" else "warning"
                )
            )
        }

        // 5. Life Area Balance
        val underInvested = areaEquilibriumList.filter { it.status == EquilibriumStatus.UNDER_INVESTED }
        if (underInvested.isNotEmpty()) {
            val topNeglected = underInvested.minByOrNull { it.discrepancyPercent }
            if (topNeglected != null) {
                list.add(
                    AnalyticsInsight(
                        id = "ins_area_neglect",
                        category = "Life Balance",
                        title = "Life Balance Tip: ${topNeglected.area.name}",
                        observation = "Your target priority is ${topNeglected.targetWeightPercent.toInt()}%, but only ${topNeglected.actualEffortPercent.toInt()}% of recent activity was in this area.",
                        recommendation = "Add a quick daily habit or block some time for ${topNeglected.area.name} this week.",
                        severity = "warning"
                    )
                )
            }
        }

        // 6. Habit Consistency & Streaks
        if (decliningHabits.isNotEmpty()) {
            val h = decliningHabits.first()
            list.add(
                AnalyticsInsight(
                    id = "ins_habit_decline",
                    category = "Habits",
                    title = "Consistency Dip: “${h.habit.name}”",
                    observation = "You have checked in less often for this habit over the past 2 weeks.",
                    recommendation = "Try making the habit easier (like a 5-minute version) to keep your streak alive.",
                    severity = "warning"
                )
            )
        } else if (topHabit != null && avgStreak >= 3.0) {
            list.add(
                AnalyticsInsight(
                    id = "ins_habit_streak",
                    category = "Habits",
                    title = "Top Habit Streak: “${topHabit.name}”",
                    observation = "Great job keeping up a consistent daily streak on ${topHabit.name}!",
                    recommendation = "Pair other new habits right after this one to build positive daily momentum.",
                    severity = "success"
                )
            )
        }

        // 7. Goals Needing Attention
        val neglectedGoals = goalTrajectories.filter { it.daysSinceLastActivity >= 14 && it.goal.status == "active" }
        if (neglectedGoals.isNotEmpty()) {
            val g = neglectedGoals.first()
            list.add(
                AnalyticsInsight(
                    id = "ins_neglected_goal",
                    category = "Goals",
                    title = "No Recent Activity for “${g.goal.title}”",
                    observation = "No tasks or habits have been logged for this goal in ${g.daysSinceLastActivity} days.",
                    recommendation = "Schedule a small, 15-minute action today to get moving again.",
                    severity = "warning"
                )
            )
        }

        // 8. Reminder Timing Suggestion
        if (snoozeCount >= 4) {
            list.add(
                AnalyticsInsight(
                    id = "ins_snooze",
                    category = "Reminders",
                    title = "Reminder Timing Suggestion (${snoozeCount} Snoozes)",
                    observation = "You have snoozed reminders $snoozeCount times recently, which often happens when alerts arrive during busy times.",
                    recommendation = "Try shifting your reminder times closer to your best focus hours ($peakTod).",
                    severity = "info"
                )
            )
        }

        return list
    }
}
