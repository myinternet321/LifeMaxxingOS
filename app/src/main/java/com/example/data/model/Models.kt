package com.example.data.model

data class Area(
    val id: String,
    val name: String,
    val icon: String = "spark",
    val weight: Int = 1,
    val active: Boolean = true
)

data class Task(
    val id: String,
    val title: String,
    val cat: String,
    val date: String,
    val time: String = "",
    val priority: String = "Medium",
    val done: Boolean = false,
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val hashtags: List<String> = emptyList()
)

data class Habit(
    val id: String,
    val name: String,
    val cat: String,
    val target: Int = 5,
    val unit: String = "sessions/week",
    val active: Boolean = true,
    val createdAt: Long = System.currentTimeMillis(),
    val hashtags: List<String> = emptyList()
)

data class HabitLog(
    val id: String,
    val habitId: String,
    val date: String
)

data class Goal(
    val id: String,
    val title: String,
    val cat: String,
    val progress: Int = 0,
    val importance: Int = 3,
    val weeklyHours: Double = 2.0,
    val deadline: String = "",
    val status: String = "active", // "active", "paused", "completed"
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val hashtags: List<String> = emptyList()
)

data class ScheduleEvent(
    val id: String,
    val title: String,
    val cat: String,
    val date: String,
    val start: String = "",
    val end: String = "",
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val hashtags: List<String> = emptyList()
)

data class Reminder(
    val id: String,
    val title: String,
    val time: String = "19:00",
    val date: String = "",
    val repeat: String = "daily", // "once", "daily", "weekdays", "weekly", "monthly", "yearly", "custom"
    val enabled: Boolean = true,
    val soundUri: String = "",
    val soundName: String = "",
    val notes: String = "",
    val status: String = "scheduled", // "scheduled", "upcoming", "due", "overdue", "completed", "missed", "snoozed", "rescheduled", "cancelled"
    val priority: String = "Medium", // "Low", "Medium", "High", "Urgent"
    val cat: String = "mindset", // Life Area
    val taskId: String = "", // Linked Task ID
    val goalId: String = "", // Linked Goal ID
    val projectId: String = "", // Linked Project / Subsystem
    val source: String = "Direct", // "Direct", "Task-linked", "Imported", "AI-generated"
    val createdAt: Long = System.currentTimeMillis(),
    val completedAt: Long = 0L,
    val missedAt: Long = 0L,
    val snoozedUntil: Long = 0L,
    val rescheduledAt: Long = 0L,
    val commentsJson: String = "[]",
    val historyJson: String = "[]",
    val customDaysOfWeek: String = "", // e.g. "1,3,5" for Mon, Wed, Fri
    val occurrencesJson: String = "[]", // JSON array of date-specific OccurrenceRecord
    val alertLevel: String = "normal", // "normal", "high_alert"
    val soundEnabled: Boolean = true,
    val vibrationEnabled: Boolean = true,
    val snoozeEnabled: Boolean = true,
    val vibrationPattern: String = "Short",
    val snoozeDurationMinutes: Int = 5,
    val hashtags: List<String> = emptyList()
)

object ReminderAlertLevel {
    const val NORMAL = "normal"
    const val HIGH_ALERT = "high_alert"

    fun label(level: String): String = when (level.lowercase()) {
        HIGH_ALERT -> "High Alert (Full Screen)"
        else -> "Standard Alert"
    }
}

data class OccurrenceRecord(
    val date: String, // "YYYY-MM-DD"
    val status: String, // "completed", "active", "missed", "overdue", "snoozed", "postponed", "skipped", "cancelled"
    val completedAt: Long = 0L,
    val snoozedUntil: Long = 0L,
    val rescheduledDate: String = "",
    val rescheduledTime: String = "",
    val note: String = "",
    val updatedAt: Long = System.currentTimeMillis()
)

data class ReminderOccurrence(
    val id: String, // "${reminder.id}_${date}"
    val reminderId: String,
    val reminder: Reminder,
    val date: String,
    val time: String,
    val status: String, // "scheduled", "active", "due", "completed", "missed", "overdue", "snoozed", "postponed", "skipped", "cancelled"
    val completedAt: Long = 0L,
    val snoozedUntil: Long = 0L,
    val isRecurring: Boolean = false,
    val recurrencePattern: String = "once",
    val note: String = ""
)

data class ReminderComment(
    val id: String,
    val text: String,
    val timestamp: Long = System.currentTimeMillis()
)

data class ReminderHistoryEntry(
    val id: String,
    val action: String, // "Created", "Scheduled", "Due", "Completed", "Snoozed", "Rescheduled", "Cancelled", "Skipped", "Missed", "Comment"
    val timestamp: Long,
    val source: String = "App", // "App", "Notification", "Auto", "Import"
    val details: String = ""
)

data class ReminderAnalyticsSummary(
    val totalScheduled: Int = 0,
    val totalCompleted: Int = 0,
    val totalMissed: Int = 0,
    val totalOverdue: Int = 0,
    val totalSnoozed: Int = 0,
    val totalRescheduled: Int = 0,
    val totalCancelled: Int = 0,
    val completionRate: Float = 0f,
    val missedRate: Float = 0f,
    val overdueRate: Float = 0f,
    val snoozeFrequency: Int = 0,
    val rescheduleFrequency: Int = 0,
    val cancellationRate: Float = 0f,
    val byArea: Map<String, Int> = emptyMap(),
    val byGoal: Map<String, Int> = emptyMap(),
    val byWeekday: Map<String, Int> = emptyMap(),
    val byTimeOfDay: Map<String, Int> = emptyMap(),
    val recurringConsistencyRate: Float = 0f,
    val frequentlyMissed: List<Reminder> = emptyList()
)

data class JournalEntry(
    val id: String,
    val date: String,
    val text: String,
    val createdAt: Long = System.currentTimeMillis(),
    val hashtags: List<String> = emptyList(),
    val title: String = "",
    val updatedAt: Long = createdAt
)

data class InsightItem(
    val type: String, // "good", "warn", "bad"
    val title: String,
    val text: String
)

data class NextBestAction(
    val text: String,
    val task: Task? = null
)

data class Dataset(
    val id: String,
    val name: String,
    val createdAt: Long,
    val isDefault: Boolean = false,
    val description: String = "",
    val lastModified: Long = createdAt
)

data class DatasetSummary(
    val dataset: Dataset,
    val tasksCount: Int = 0,
    val habitsCount: Int = 0,
    val goalsCount: Int = 0,
    val eventsCount: Int = 0,
    val remindersCount: Int = 0,
    val journalCount: Int = 0,
    val areasCount: Int = 0
)

data class ImportValidationReport(
    val isValid: Boolean,
    val summary: String,
    val areasCount: Int = 0,
    val tasksCount: Int = 0,
    val habitsCount: Int = 0,
    val goalsCount: Int = 0,
    val eventsCount: Int = 0,
    val remindersCount: Int = 0,
    val journalCount: Int = 0,
    val warnings: List<String> = emptyList(),
    val errors: List<String> = emptyList()
)
