package com.example.ui.screens.calendar

import com.example.data.local.DateUtils
import com.example.data.model.Area
import com.example.data.model.Goal
import com.example.data.model.Habit
import com.example.data.model.HabitLog
import com.example.data.model.JournalEntry
import com.example.data.model.Reminder
import com.example.data.model.ScheduleEvent
import com.example.data.model.Task
import java.util.Locale

data class AreaTimeStat(
    val areaId: String,
    val areaName: String,
    val hours: Double,
    val percentage: Int
)

data class CalendarAnalysisData(
    val totalPlanned: Int,
    val totalCompleted: Int,
    val totalMissed: Int,
    val completionRate: Int,
    val totalFocusHours: Double,
    val areaStats: List<AreaTimeStat>,
    val weekdayCompletionRate: Int,
    val weekendCompletionRate: Int,
    val mostProductiveDay: String,
    val scheduleAdherenceRate: Int,
    val underattendedGoals: List<Goal>
)

object CalendarCalculator {

    fun buildUnifiedItems(
        tasks: List<Task>,
        events: List<ScheduleEvent>,
        habits: List<Habit>,
        habitLogs: List<HabitLog>,
        goals: List<Goal>,
        reminders: List<Reminder>,
        journal: List<JournalEntry>,
        currentDate: String = DateUtils.today()
    ): List<UnifiedCalendarItem> {
        val list = mutableListOf<UnifiedCalendarItem>()

        // 1. Tasks
        tasks.forEach { t ->
            val dateStr = if (t.date.isNotBlank()) t.date else currentDate
            val isOverdue = !t.done && dateStr < currentDate
            list.add(
                UnifiedCalendarItem(
                    id = t.id,
                    type = ActivityTypeFilter.TASKS,
                    title = t.title,
                    areaId = t.cat,
                    date = dateStr,
                    time = t.time,
                    durationHours = 0.5,
                    isCompleted = t.done,
                    isOverdue = isOverdue,
                    priority = t.priority,
                    notes = t.notes,
                    originalObject = t
                )
            )
        }

        // 2. Schedule Events
        events.forEach { e ->
            val dur = DateUtils.calculateDurationHours(e.start, e.end)
            val isPast = e.date < currentDate || (e.date == currentDate && e.end < DateUtils.nowTime())
            list.add(
                UnifiedCalendarItem(
                    id = e.id,
                    type = ActivityTypeFilter.SCHEDULE,
                    title = e.title,
                    areaId = e.cat,
                    date = e.date,
                    time = e.start,
                    endTime = e.end,
                    durationHours = dur,
                    isCompleted = isPast,
                    isOverdue = false,
                    priority = "High",
                    notes = e.notes,
                    originalObject = e
                )
            )
        }

        // 3. Habit Check-ins (from logs)
        val habitMap = habits.associateBy { it.id }
        habitLogs.forEach { log ->
            val habit = habitMap[log.habitId]
            val habitName = habit?.name ?: "Habit Check-in"
            val area = habit?.cat ?: "mindset"
            list.add(
                UnifiedCalendarItem(
                    id = log.id,
                    type = ActivityTypeFilter.HABITS,
                    title = habitName,
                    areaId = area,
                    date = log.date,
                    time = "All Day",
                    durationHours = 0.25,
                    isCompleted = true,
                    isOverdue = false,
                    priority = "Medium",
                    notes = "Target: ${habit?.target ?: 1} ${habit?.unit ?: "times"}",
                    originalObject = log
                )
            )
        }

        // 4. Goal Milestones / Deadlines
        goals.forEach { g ->
            if (g.deadline.isNotBlank()) {
                val isDone = g.status == "completed" || g.progress >= 100
                val isOverdue = !isDone && g.deadline < currentDate
                list.add(
                    UnifiedCalendarItem(
                        id = g.id,
                        type = ActivityTypeFilter.GOALS,
                        title = "Goal Milestone: ${g.title}",
                        areaId = g.cat,
                        date = g.deadline,
                        time = "Deadline",
                        durationHours = g.weeklyHours,
                        isCompleted = isDone,
                        isOverdue = isOverdue,
                        priority = if (g.importance >= 4) "Critical" else "High",
                        notes = "Progress: ${g.progress}% · Weekly hours: ${g.weeklyHours}h",
                        originalObject = g
                    )
                )
            }
        }

        // 5. Reminders
        val rangeStart = DateUtils.offsetDate(-90, currentDate)
        val rangeEnd = DateUtils.offsetDate(180, currentDate)
        val occurrences = com.example.util.ReminderLifecycleManager.getOccurrencesInRange(
            reminders = reminders,
            startDate = rangeStart,
            endDate = rangeEnd
        )
        occurrences.forEach { occ ->
            val r = occ.reminder
            val isDone = occ.status == "completed"
            val isOverdue = occ.status == "overdue" || occ.status == "missed"
            list.add(
                UnifiedCalendarItem(
                    id = occ.id,
                    type = ActivityTypeFilter.REMINDERS,
                    title = r.title,
                    areaId = r.cat.ifBlank { "mindset" },
                    date = occ.date,
                    time = occ.time,
                    durationHours = 0.1,
                    isCompleted = isDone,
                    isOverdue = isOverdue,
                    priority = r.priority.ifBlank { "Medium" },
                    notes = "Repeat: ${r.repeat} · Status: ${occ.status.replaceFirstChar { it.uppercase() }}",
                    originalObject = occ
                )
            )
        }

        // 6. Journal Entries
        journal.forEach { j ->
            list.add(
                UnifiedCalendarItem(
                    id = j.id,
                    type = ActivityTypeFilter.JOURNAL,
                    title = if (j.title.isNotBlank()) j.title else "Reflection",
                    areaId = "mindset",
                    date = j.date,
                    time = "",
                    durationHours = 0.2,
                    isCompleted = true,
                    isOverdue = false,
                    priority = "Low",
                    notes = com.example.ui.screens.getCleanPreviewText(j.text),
                    originalObject = j
                )
            )
        }

        return list.sortedWith(
            compareByDescending<UnifiedCalendarItem> { it.date }
                .thenBy { it.time }
        )
    }

    fun getDateRangeForPreset(preset: TimeRangePreset, anchorDate: String): Pair<String, String> {
        val today = anchorDate
        return when (preset) {
            TimeRangePreset.TODAY -> Pair(today, today)
            TimeRangePreset.YESTERDAY -> {
                val y = DateUtils.offsetDate(-1)
                Pair(y, y)
            }
            TimeRangePreset.THIS_WEEK -> Pair(DateUtils.startOfWeek(today), DateUtils.endOfWeek(today))
            TimeRangePreset.LAST_7_DAYS -> Pair(DateUtils.offsetDate(-6), today)
            TimeRangePreset.THIS_MONTH -> Pair(DateUtils.startOfMonth(today), DateUtils.endOfMonth(today))
            TimeRangePreset.LAST_30_DAYS -> Pair(DateUtils.offsetDate(-29), today)
            TimeRangePreset.THIS_QUARTER -> Pair(DateUtils.startOfQuarter(today), DateUtils.endOfQuarter(today))
            TimeRangePreset.THIS_YEAR -> Pair(DateUtils.startOfYear(today), DateUtils.endOfYear(today))
            TimeRangePreset.ALL_TIME -> Pair("2000-01-01", "2099-12-31")
        }
    }

    fun filterItems(
        items: List<UnifiedCalendarItem>,
        filter: CalendarFilterState,
        anchorDate: String = DateUtils.today()
    ): List<UnifiedCalendarItem> {
        val (startDate, endDate) = if (!filter.customStartDate.isNullOrBlank() && !filter.customEndDate.isNullOrBlank()) {
            Pair(filter.customStartDate, filter.customEndDate)
        } else {
            getDateRangeForPreset(filter.timeRange, anchorDate)
        }

        val q = filter.searchQuery.trim().lowercase(Locale.getDefault())

        return items.filter { item ->
            // Date bounds
            if (item.date < startDate || item.date > endDate) return@filter false

            // Text search
            if (q.isNotEmpty()) {
                val match = item.title.lowercase().contains(q) ||
                        item.notes.lowercase().contains(q) ||
                        item.areaId.lowercase().contains(q)
                if (!match) return@filter false
            }

            // Area filter
            if (!filter.selectedAreaId.isNullOrBlank() && item.areaId != filter.selectedAreaId) {
                return@filter false
            }

            // Type filter
            if (filter.typeFilter != ActivityTypeFilter.ALL && item.type != filter.typeFilter) {
                return@filter false
            }

            // Status filter
            when (filter.statusFilter) {
                StatusFilter.ALL -> {}
                StatusFilter.COMPLETED -> if (!item.isCompleted) return@filter false
                StatusFilter.PENDING -> if (item.isCompleted || item.isOverdue) return@filter false
                StatusFilter.MISSED -> if (!item.isOverdue) return@filter false
            }

            // Priority filter
            if (!filter.priorityFilter.isNullOrBlank() && !item.priority.equals(filter.priorityFilter, ignoreCase = true)) {
                return@filter false
            }

            true
        }
    }

    fun calculateDaySummary(
        dateStr: String,
        items: List<UnifiedCalendarItem>
    ): DaySummary {
        val dayItems = items.filter { it.date == dateStr }
        val total = dayItems.size
        val completed = dayItems.count { it.isCompleted }
        val overdue = dayItems.count { it.isOverdue }
        val pending = total - completed - overdue
        val hours = dayItems.filter { it.type == ActivityTypeFilter.SCHEDULE }.sumOf { it.durationHours }
        val habitCount = dayItems.count { it.type == ActivityTypeFilter.HABITS }
        val taskCount = dayItems.count { it.type == ActivityTypeFilter.TASKS }

        val score = if (total > 0) {
            val taskRate = if (taskCount > 0) {
                (dayItems.count { it.type == ActivityTypeFilter.TASKS && it.isCompleted } * 100) / taskCount
            } else 100
            val habitBonus = (habitCount * 10).coerceAtMost(30)
            ((taskRate * 0.7) + habitBonus).toInt().coerceIn(0, 100)
        } else 0

        return DaySummary(
            dateStr = dateStr,
            totalItems = total,
            completedCount = completed,
            pendingCount = pending.coerceAtLeast(0),
            overdueCount = overdue,
            focusHours = hours,
            habitCompletions = habitCount,
            productivityScore = score
        )
    }

    fun calculateAnalysisMetrics(
        items: List<UnifiedCalendarItem>,
        areas: List<Area>,
        goals: List<Goal>
    ): CalendarAnalysisData {
        val total = items.size
        val completed = items.count { it.isCompleted }
        val missed = items.count { it.isOverdue }
        val rate = if (total > 0) (completed * 100) / total else 0
        val totalHours = items.sumOf { it.durationHours }

        // Area stats
        val areaMap = areas.associateBy { it.id }
        val areaHoursMap = mutableMapOf<String, Double>()
        items.forEach { item ->
            val curr = areaHoursMap.getOrDefault(item.areaId, 0.0)
            areaHoursMap[item.areaId] = curr + item.durationHours
        }
        val areaStats = areaHoursMap.entries.map { (aid, hrs) ->
            val name = areaMap[aid]?.name ?: aid.replaceFirstChar { it.uppercase() }
            val pct = if (totalHours > 0) ((hrs * 100) / totalHours).toInt() else 0
            AreaTimeStat(aid, name, (hrs * 10).toInt() / 10.0, pct)
        }.sortedByDescending { it.hours }

        // Weekday vs Weekend
        val weekdayItems = items.filter { !DateUtils.isWeekend(it.date) }
        val weekendItems = items.filter { DateUtils.isWeekend(it.date) }

        val weekdayRate = if (weekdayItems.isNotEmpty()) {
            (weekdayItems.count { it.isCompleted } * 100) / weekdayItems.size
        } else 0

        val weekendRate = if (weekendItems.isNotEmpty()) {
            (weekendItems.count { it.isCompleted } * 100) / weekendItems.size
        } else 0

        // Most productive day of the week
        val dayGroups = items.filter { it.isCompleted }.groupBy { DateUtils.getDayOfWeek(it.date, short = false) }
        val topDay = dayGroups.maxByOrNull { it.value.size }?.key ?: "Tuesday"

        // Schedule adherence
        val scheduleBlocks = items.filter { it.type == ActivityTypeFilter.SCHEDULE }
        val adherence = if (scheduleBlocks.isNotEmpty()) {
            (scheduleBlocks.count { it.isCompleted } * 100) / scheduleBlocks.size
        } else 90

        // Underattended goals (goals with weekly target hours > scheduled hours in period)
        val underattended = goals.filter { g ->
            val scheduledForGoal = items.filter { it.areaId == g.cat && it.type == ActivityTypeFilter.SCHEDULE }.sumOf { it.durationHours }
            g.status == "active" && g.weeklyHours > 0 && scheduledForGoal < (g.weeklyHours * 0.5)
        }

        return CalendarAnalysisData(
            totalPlanned = total,
            totalCompleted = completed,
            totalMissed = missed,
            completionRate = rate,
            totalFocusHours = (totalHours * 10).toInt() / 10.0,
            areaStats = areaStats,
            weekdayCompletionRate = weekdayRate,
            weekendCompletionRate = weekendRate,
            mostProductiveDay = topDay,
            scheduleAdherenceRate = adherence,
            underattendedGoals = underattended
        )
    }
}
