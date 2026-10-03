package com.example.ui.screens.calendar

enum class CalendarViewMode(val label: String) {
    DAY("Day"),
    WEEK("Week"),
    MONTH("Month"),
    AGENDA("Agenda"),
    TIMELINE("Timeline"),
    SCHEDULE("Schedule"),
    ACTIVITY("Activity"),
    GOALS("Goals"),
    YEAR("Year"),
    ANALYSIS("Analysis")
}

enum class TimeRangePreset(val label: String) {
    TODAY("Today"),
    YESTERDAY("Yesterday"),
    THIS_WEEK("This Week"),
    LAST_7_DAYS("Last 7 Days"),
    THIS_MONTH("This Month"),
    LAST_30_DAYS("Last 30 Days"),
    THIS_QUARTER("This Quarter"),
    THIS_YEAR("This Year"),
    ALL_TIME("All Time")
}

enum class ActivityTypeFilter(val label: String) {
    ALL("All Types"),
    TASKS("Tasks"),
    SCHEDULE("Schedule Blocks"),
    HABITS("Habits"),
    REMINDERS("Reminders"),
    GOALS("Goal Milestones"),
    JOURNAL("Journal & Notes")
}

enum class StatusFilter(val label: String) {
    ALL("All Status"),
    COMPLETED("Completed"),
    PENDING("Planned / Pending"),
    MISSED("Missed / Overdue")
}

data class CalendarFilterState(
    val searchQuery: String = "",
    val timeRange: TimeRangePreset = TimeRangePreset.THIS_MONTH,
    val selectedAreaId: String? = null,
    val typeFilter: ActivityTypeFilter = ActivityTypeFilter.ALL,
    val statusFilter: StatusFilter = StatusFilter.ALL,
    val priorityFilter: String? = null, // "Critical", "High", etc.
    val customStartDate: String? = null,
    val customEndDate: String? = null
)

data class UnifiedCalendarItem(
    val id: String,
    val type: ActivityTypeFilter,
    val title: String,
    val areaId: String,
    val date: String,
    val time: String = "",
    val endTime: String = "",
    val durationHours: Double = 0.0,
    val isCompleted: Boolean = false,
    val isOverdue: Boolean = false,
    val priority: String = "Medium",
    val notes: String = "",
    val originalObject: Any
)

data class DaySummary(
    val dateStr: String,
    val totalItems: Int,
    val completedCount: Int,
    val pendingCount: Int,
    val overdueCount: Int,
    val focusHours: Double,
    val habitCompletions: Int,
    val productivityScore: Int
)
