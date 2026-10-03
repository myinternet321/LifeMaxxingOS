package com.example.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.data.model.Area
import com.example.data.model.Dataset
import com.example.data.model.Goal
import com.example.data.model.Habit
import com.example.data.model.HabitLog
import com.example.data.model.JournalEntry
import com.example.data.model.Reminder
import com.example.data.model.ScheduleEvent
import com.example.data.model.Task
import com.example.util.HashtagUtils

@Entity(tableName = "datasets")
data class DatasetEntity(
    @PrimaryKey val id: String,
    val name: String,
    val createdAt: Long,
    val isDefault: Boolean = false,
    val description: String = "",
    @ColumnInfo(defaultValue = "0")
    val lastModified: Long = 0
) {
    fun toDomain() = Dataset(
        id = id,
        name = name,
        createdAt = createdAt,
        isDefault = isDefault,
        description = description,
        lastModified = if (lastModified > 0) lastModified else createdAt
    )
    companion object {
        fun fromDomain(d: Dataset) = DatasetEntity(
            id = d.id,
            name = d.name,
            createdAt = d.createdAt,
            isDefault = d.isDefault,
            description = d.description,
            lastModified = d.lastModified
        )
    }
}

@Entity(tableName = "areas", primaryKeys = ["id", "datasetId"])
data class AreaEntity(
    val id: String,
    val name: String,
    val icon: String,
    val weight: Int,
    val active: Boolean,
    @ColumnInfo(defaultValue = "'default'")
    val datasetId: String = "default"
) {
    fun toDomain() = Area(id, name, icon, weight, active)
    companion object {
        fun fromDomain(a: Area, datasetId: String = "default") = AreaEntity(a.id, a.name, a.icon, a.weight, a.active, datasetId)
    }
}

@Entity(tableName = "tasks", primaryKeys = ["id", "datasetId"])
data class TaskEntity(
    val id: String,
    val title: String,
    val cat: String,
    val date: String,
    val time: String,
    val priority: String,
    val done: Boolean,
    val notes: String,
    @ColumnInfo(defaultValue = "'default'")
    val datasetId: String = "default",
    @ColumnInfo(defaultValue = "0")
    val createdAt: Long = 0L,
    @ColumnInfo(defaultValue = "''")
    val hashtags: String = ""
) {
    fun toDomain() = Task(
        id = id,
        title = title,
        cat = cat,
        date = date,
        time = time,
        priority = priority,
        done = done,
        notes = notes,
        createdAt = com.example.ui.components.GlobalSortEngine.getEffectiveCreatedAt(id, createdAt),
        hashtags = HashtagUtils.parse(hashtags)
    )
    companion object {
        fun fromDomain(t: Task, datasetId: String = "default") = TaskEntity(
            id = t.id,
            title = t.title,
            cat = t.cat,
            date = t.date,
            time = t.time,
            priority = t.priority,
            done = t.done,
            notes = t.notes,
            datasetId = datasetId,
            createdAt = if (t.createdAt > 0L) t.createdAt else com.example.ui.components.GlobalSortEngine.getEffectiveCreatedAt(t.id, 0L),
            hashtags = HashtagUtils.serialize(t.hashtags)
        )
    }
}

@Entity(tableName = "habits", primaryKeys = ["id", "datasetId"])
data class HabitEntity(
    val id: String,
    val name: String,
    val cat: String,
    val target: Int,
    val unit: String,
    val active: Boolean,
    @ColumnInfo(defaultValue = "'default'")
    val datasetId: String = "default",
    @ColumnInfo(defaultValue = "0")
    val createdAt: Long = 0L,
    @ColumnInfo(defaultValue = "''")
    val hashtags: String = ""
) {
    fun toDomain() = Habit(
        id = id,
        name = name,
        cat = cat,
        target = target,
        unit = unit,
        active = active,
        createdAt = com.example.ui.components.GlobalSortEngine.getEffectiveCreatedAt(id, createdAt),
        hashtags = HashtagUtils.parse(hashtags)
    )
    companion object {
        fun fromDomain(h: Habit, datasetId: String = "default") = HabitEntity(
            id = h.id,
            name = h.name,
            cat = h.cat,
            target = h.target,
            unit = h.unit,
            active = h.active,
            datasetId = datasetId,
            createdAt = if (h.createdAt > 0L) h.createdAt else com.example.ui.components.GlobalSortEngine.getEffectiveCreatedAt(h.id, 0L),
            hashtags = HashtagUtils.serialize(h.hashtags)
        )
    }
}

@Entity(tableName = "habit_logs", primaryKeys = ["id", "datasetId"])
data class HabitLogEntity(
    val id: String,
    val habitId: String,
    val date: String,
    @ColumnInfo(defaultValue = "'default'")
    val datasetId: String = "default"
) {
    fun toDomain() = HabitLog(id, habitId, date)
    companion object {
        fun fromDomain(l: HabitLog, datasetId: String = "default") = HabitLogEntity(l.id, l.habitId, l.date, datasetId)
    }
}

@Entity(tableName = "goals", primaryKeys = ["id", "datasetId"])
data class GoalEntity(
    val id: String,
    val title: String,
    val cat: String,
    val progress: Int,
    val importance: Int,
    val weeklyHours: Double,
    val deadline: String,
    val status: String,
    val notes: String,
    @ColumnInfo(defaultValue = "'default'")
    val datasetId: String = "default",
    @ColumnInfo(defaultValue = "0")
    val createdAt: Long = 0L,
    @ColumnInfo(defaultValue = "''")
    val hashtags: String = ""
) {
    fun toDomain() = Goal(
        id = id,
        title = title,
        cat = cat,
        progress = progress,
        importance = importance,
        weeklyHours = weeklyHours,
        deadline = deadline,
        status = status,
        notes = notes,
        createdAt = com.example.ui.components.GlobalSortEngine.getEffectiveCreatedAt(id, createdAt),
        hashtags = HashtagUtils.parse(hashtags)
    )
    companion object {
        fun fromDomain(g: Goal, datasetId: String = "default") = GoalEntity(
            id = g.id,
            title = g.title,
            cat = g.cat,
            progress = g.progress,
            importance = g.importance,
            weeklyHours = g.weeklyHours,
            deadline = g.deadline,
            status = g.status,
            notes = g.notes,
            datasetId = datasetId,
            createdAt = if (g.createdAt > 0L) g.createdAt else com.example.ui.components.GlobalSortEngine.getEffectiveCreatedAt(g.id, 0L),
            hashtags = HashtagUtils.serialize(g.hashtags)
        )
    }
}

@Entity(tableName = "events", primaryKeys = ["id", "datasetId"])
data class EventEntity(
    val id: String,
    val title: String,
    val cat: String,
    val date: String,
    val start: String,
    val end: String,
    val notes: String,
    @ColumnInfo(defaultValue = "'default'")
    val datasetId: String = "default",
    @ColumnInfo(defaultValue = "0")
    val createdAt: Long = 0L,
    @ColumnInfo(defaultValue = "''")
    val hashtags: String = ""
) {
    fun toDomain() = ScheduleEvent(
        id = id,
        title = title,
        cat = cat,
        date = date,
        start = start,
        end = end,
        notes = notes,
        createdAt = com.example.ui.components.GlobalSortEngine.getEffectiveCreatedAt(id, createdAt),
        hashtags = HashtagUtils.parse(hashtags)
    )
    companion object {
        fun fromDomain(e: ScheduleEvent, datasetId: String = "default") = EventEntity(
            id = e.id,
            title = e.title,
            cat = e.cat,
            date = e.date,
            start = e.start,
            end = e.end,
            notes = e.notes,
            datasetId = datasetId,
            createdAt = if (e.createdAt > 0L) e.createdAt else com.example.ui.components.GlobalSortEngine.getEffectiveCreatedAt(e.id, 0L),
            hashtags = HashtagUtils.serialize(e.hashtags)
        )
    }
}

@Entity(tableName = "reminders", primaryKeys = ["id", "datasetId"])
data class ReminderEntity(
    val id: String,
    val title: String,
    val time: String,
    val date: String,
    val repeat: String,
    val enabled: Boolean,
    @ColumnInfo(defaultValue = "''")
    val soundUri: String = "",
    @ColumnInfo(defaultValue = "''")
    val soundName: String = "",
    @ColumnInfo(defaultValue = "''")
    val notes: String = "",
    @ColumnInfo(defaultValue = "'default'")
    val datasetId: String = "default",
    @ColumnInfo(defaultValue = "'scheduled'")
    val status: String = "scheduled",
    @ColumnInfo(defaultValue = "'Medium'")
    val priority: String = "Medium",
    @ColumnInfo(defaultValue = "'mindset'")
    val cat: String = "mindset",
    @ColumnInfo(defaultValue = "''")
    val taskId: String = "",
    @ColumnInfo(defaultValue = "''")
    val goalId: String = "",
    @ColumnInfo(defaultValue = "''")
    val projectId: String = "",
    @ColumnInfo(defaultValue = "'Direct'")
    val source: String = "Direct",
    @ColumnInfo(defaultValue = "0")
    val createdAt: Long = 0L,
    @ColumnInfo(defaultValue = "0")
    val completedAt: Long = 0L,
    @ColumnInfo(defaultValue = "0")
    val missedAt: Long = 0L,
    @ColumnInfo(defaultValue = "0")
    val snoozedUntil: Long = 0L,
    @ColumnInfo(defaultValue = "0")
    val rescheduledAt: Long = 0L,
    @ColumnInfo(defaultValue = "'[]'")
    val commentsJson: String = "[]",
    @ColumnInfo(defaultValue = "'[]'")
    val historyJson: String = "[]",
    @ColumnInfo(defaultValue = "''")
    val customDaysOfWeek: String = "",
    @ColumnInfo(defaultValue = "'[]'")
    val occurrencesJson: String = "[]",
    @ColumnInfo(defaultValue = "'normal'")
    val alertLevel: String = "normal",
    @ColumnInfo(defaultValue = "1")
    val soundEnabled: Boolean = true,
    @ColumnInfo(defaultValue = "1")
    val vibrationEnabled: Boolean = true,
    @ColumnInfo(defaultValue = "1")
    val snoozeEnabled: Boolean = true,
    @ColumnInfo(defaultValue = "'Short'")
    val vibrationPattern: String = "Short",
    @ColumnInfo(defaultValue = "5")
    val snoozeDurationMinutes: Int = 5,
    @ColumnInfo(defaultValue = "''")
    val hashtags: String = ""
) {
    fun toDomain() = Reminder(
        id = id,
        title = title,
        time = time,
        date = date,
        repeat = repeat,
        enabled = enabled,
        soundUri = soundUri,
        soundName = soundName,
        notes = notes,
        status = status,
        priority = priority,
        cat = cat,
        taskId = taskId,
        goalId = goalId,
        projectId = projectId,
        source = source,
        createdAt = com.example.ui.components.GlobalSortEngine.getEffectiveCreatedAt(id, createdAt),
        completedAt = completedAt,
        missedAt = missedAt,
        snoozedUntil = snoozedUntil,
        rescheduledAt = rescheduledAt,
        commentsJson = commentsJson,
        historyJson = historyJson,
        customDaysOfWeek = customDaysOfWeek,
        occurrencesJson = occurrencesJson,
        alertLevel = alertLevel,
        soundEnabled = soundEnabled,
        vibrationEnabled = vibrationEnabled,
        snoozeEnabled = snoozeEnabled,
        vibrationPattern = vibrationPattern,
        snoozeDurationMinutes = snoozeDurationMinutes,
        hashtags = HashtagUtils.parse(hashtags)
    )

    companion object {
        fun fromDomain(r: Reminder, datasetId: String = "default") = ReminderEntity(
            id = r.id,
            title = r.title,
            time = r.time,
            date = r.date,
            repeat = r.repeat,
            enabled = r.enabled,
            soundUri = r.soundUri,
            soundName = r.soundName,
            notes = r.notes,
            datasetId = datasetId,
            status = r.status,
            priority = r.priority,
            cat = r.cat,
            taskId = r.taskId,
            goalId = r.goalId,
            projectId = r.projectId,
            source = r.source,
            createdAt = if (r.createdAt > 0L) r.createdAt else com.example.ui.components.GlobalSortEngine.getEffectiveCreatedAt(r.id, 0L),
            completedAt = r.completedAt,
            missedAt = r.missedAt,
            snoozedUntil = r.snoozedUntil,
            rescheduledAt = r.rescheduledAt,
            commentsJson = r.commentsJson,
            historyJson = r.historyJson,
            customDaysOfWeek = r.customDaysOfWeek,
            occurrencesJson = r.occurrencesJson,
            alertLevel = r.alertLevel,
            soundEnabled = r.soundEnabled,
            vibrationEnabled = r.vibrationEnabled,
            snoozeEnabled = r.snoozeEnabled,
            vibrationPattern = r.vibrationPattern,
            snoozeDurationMinutes = r.snoozeDurationMinutes,
            hashtags = HashtagUtils.serialize(r.hashtags)
        )
    }
}

@Entity(tableName = "journal", primaryKeys = ["id", "datasetId"])
data class JournalEntity(
    val id: String,
    val date: String,
    val text: String,
    val createdAt: Long = 0L,
    @ColumnInfo(defaultValue = "'default'")
    val datasetId: String = "default",
    @ColumnInfo(defaultValue = "''")
    val hashtags: String = "",
    @ColumnInfo(defaultValue = "''")
    val title: String = "",
    @ColumnInfo(defaultValue = "0")
    val updatedAt: Long = 0L
) {
    fun toDomain(): JournalEntry {
        val effectiveCreated = if (createdAt > 0L) createdAt else {
            val suffix = id.substringAfterLast("_")
            val parsed = suffix.toLongOrNull(36) ?: suffix.toLongOrNull()
            if (parsed != null && parsed > 1000000000L) parsed
            else 1700000000000L + (id.hashCode().toLong() and 0x7FFFFFFFL)
        }
        return JournalEntry(
            id = id,
            date = date,
            text = text,
            createdAt = effectiveCreated,
            hashtags = HashtagUtils.parse(hashtags),
            title = title,
            updatedAt = if (updatedAt > 0L) updatedAt else effectiveCreated
        )
    }
    companion object {
        fun fromDomain(j: JournalEntry, datasetId: String = "default") = JournalEntity(
            id = j.id,
            date = j.date,
            text = j.text,
            createdAt = if (j.createdAt > 0L) j.createdAt else com.example.ui.components.GlobalSortEngine.getEffectiveCreatedAt(j.id, 0L),
            datasetId = datasetId,
            hashtags = HashtagUtils.serialize(j.hashtags),
            title = j.title,
            updatedAt = if (j.updatedAt > 0L) j.updatedAt else System.currentTimeMillis()
        )
    }
}
