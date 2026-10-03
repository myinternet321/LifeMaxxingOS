package com.example.data.repository

import android.content.Context
import com.example.data.io.DataIOManager
import com.example.data.local.AppDatabase
import com.example.data.local.AreaEntity
import com.example.data.local.DateUtils
import com.example.data.local.DatasetEntity
import com.example.data.local.DefaultData
import com.example.data.local.DemoPayload
import com.example.data.local.EventEntity
import com.example.data.local.GoalEntity
import com.example.data.local.HabitEntity
import com.example.data.local.HabitLogEntity
import com.example.data.local.JournalEntity
import com.example.data.local.ReminderEntity
import com.example.data.local.TaskEntity
import com.example.data.model.Area
import com.example.data.model.Dataset
import com.example.data.model.Goal
import com.example.data.model.Habit
import com.example.data.model.HabitLog
import com.example.data.model.ImportValidationReport
import com.example.data.model.JournalEntry
import com.example.data.model.Reminder
import com.example.data.model.ScheduleEvent
import com.example.data.model.Task
import com.example.util.ReminderScheduler
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.util.UUID

enum class ImportMode {
    NEW_DATASET,
    MERGE_CURRENT,
    REPLACE_CURRENT
}

@OptIn(ExperimentalCoroutinesApi::class)
class LifeMaxxingRepository(
    private val database: AppDatabase,
    private val context: Context,
    initialDatasetId: String = "default"
) {
    private val dao = database.dao()

    val currentDatasetId = MutableStateFlow(initialDatasetId)

    val datasets: Flow<List<Dataset>> = dao.getAllDatasets().map { list ->
        if (list.isEmpty()) {
            listOf(
                Dataset(
                    id = "default",
                    name = "My Life (Default)",
                    createdAt = System.currentTimeMillis(),
                    isDefault = true,
                    description = "Primary active workspace"
                )
            )
        } else {
            list.map { it.toDomain() }
        }
    }

    val areas: Flow<List<Area>> = currentDatasetId.flatMapLatest { id ->
        dao.getAllAreas(id).map { list -> list.map { it.toDomain() } }
    }

    val tasks: Flow<List<Task>> = currentDatasetId.flatMapLatest { id ->
        dao.getAllTasks(id).map { list -> list.map { it.toDomain() } }
    }

    val habits: Flow<List<Habit>> = currentDatasetId.flatMapLatest { id ->
        dao.getAllHabits(id).map { list -> list.map { it.toDomain() } }
    }

    val habitLogs: Flow<List<HabitLog>> = currentDatasetId.flatMapLatest { id ->
        dao.getAllHabitLogs(id).map { list -> list.map { it.toDomain() } }
    }

    val goals: Flow<List<Goal>> = currentDatasetId.flatMapLatest { id ->
        dao.getAllGoals(id).map { list -> list.map { it.toDomain() } }
    }

    val events: Flow<List<ScheduleEvent>> = currentDatasetId.flatMapLatest { id ->
        dao.getAllEvents(id).map { list -> list.map { it.toDomain() } }
    }

    val reminders: Flow<List<Reminder>> = currentDatasetId.flatMapLatest { id ->
        dao.getAllReminders(id).map { list -> list.map { it.toDomain() } }
    }

    val journal: Flow<List<JournalEntry>> = currentDatasetId.flatMapLatest { id ->
        dao.getAllJournal(id).map { list -> list.map { it.toDomain() } }
    }

    suspend fun initializeIfEmpty() = withContext(Dispatchers.IO) {
        val existingDatasets = dao.getAllDatasets().first()
        if (existingDatasets.isEmpty()) {
            val defaultDataset = DatasetEntity(
                id = "default",
                name = "My Life (Default)",
                createdAt = System.currentTimeMillis(),
                isDefault = true,
                description = "Primary active workspace"
            )
            dao.insertDataset(defaultDataset)
            loadDemoData()
        }
    }

    suspend fun switchDataset(datasetId: String) = withContext(Dispatchers.IO) {
        val oldDatasetId = currentDatasetId.value
        if (oldDatasetId != datasetId) {
            // Cancel reminders for previously active dataset
            val oldReminders = dao.getRemindersForDatasetSync(oldDatasetId)
            ReminderScheduler.cancelAllForList(context, oldReminders.map { it.id })
        }

        currentDatasetId.value = datasetId
        com.example.data.preferences.PreferencesManager(context).currentDatasetId = datasetId

        // Reschedule reminders for newly active dataset
        val activeReminders = dao.getRemindersForDatasetSync(datasetId)
        activeReminders.forEach { entity ->
            val domain = entity.toDomain()
            if (domain.enabled) {
                ReminderScheduler.schedule(context, domain)
            }
        }
    }

    suspend fun createDataset(
        name: String,
        description: String = "",
        payload: DemoPayload? = null,
        switchToNew: Boolean = true
    ): String = withContext(Dispatchers.IO) {
        val newId = "ds_" + UUID.randomUUID().toString().take(8)
        val now = System.currentTimeMillis()
        val entity = DatasetEntity(
            id = newId,
            name = name.ifBlank { "Dataset ${newId.takeLast(4)}" },
            createdAt = now,
            isDefault = false,
            description = description,
            lastModified = now
        )
        dao.insertDataset(entity)

        val dataToInsert = payload ?: DemoPayload(
            areas = emptyList(),
            habits = emptyList(),
            habitLogs = emptyList(),
            goals = emptyList(),
            tasks = emptyList(),
            events = emptyList(),
            reminders = emptyList(),
            journal = emptyList()
        )
        insertPayloadForDataset(newId, dataToInsert)

        if (switchToNew) {
            switchDataset(newId)
        }
        newId
    }

    suspend fun renameDataset(id: String, newName: String, newDesc: String = "") = withContext(Dispatchers.IO) {
        dao.updateDatasetMetadata(id, newName.trim(), newDesc.trim(), System.currentTimeMillis())
    }

    suspend fun duplicateDataset(sourceId: String, newName: String): String = withContext(Dispatchers.IO) {
        val newId = "ds_" + UUID.randomUUID().toString().take(8)
        val now = System.currentTimeMillis()
        val sourceDataset = dao.getDataset(sourceId)
        val entity = DatasetEntity(
            id = newId,
            name = newName.ifBlank { "${sourceDataset?.name ?: "Dataset"} (Copy)" },
            createdAt = now,
            isDefault = false,
            description = "Cloned from ${sourceDataset?.name ?: sourceId}",
            lastModified = now
        )
        dao.insertDataset(entity)

        val areas = dao.getAreasForDatasetSync(sourceId)
        val tasks = dao.getTasksForDatasetSync(sourceId)
        val habits = dao.getHabitsForDatasetSync(sourceId)
        val habitLogs = dao.getHabitLogsForDatasetSync(sourceId)
        val goals = dao.getGoalsForDatasetSync(sourceId)
        val events = dao.getEventsForDatasetSync(sourceId)
        val reminders = dao.getRemindersForDatasetSync(sourceId)
        val journal = dao.getJournalForDatasetSync(sourceId)

        val habitIdMap = mutableMapOf<String, String>()
        val newHabits = habits.map { h ->
            val mappedId = "h_" + UUID.randomUUID().toString().take(8)
            habitIdMap[h.id] = mappedId
            h.copy(id = mappedId, datasetId = newId)
        }
        val newHabitLogs = habitLogs.map { l ->
            l.copy(
                id = "hl_" + UUID.randomUUID().toString().take(8),
                habitId = habitIdMap[l.habitId] ?: l.habitId,
                datasetId = newId
            )
        }
        val newAreas = areas.map { it.copy(datasetId = newId) }
        val newTasks = tasks.map { it.copy(id = "t_" + UUID.randomUUID().toString().take(8), datasetId = newId) }
        val newGoals = goals.map { it.copy(id = "g_" + UUID.randomUUID().toString().take(8), datasetId = newId) }
        val newEvents = events.map { it.copy(id = "e_" + UUID.randomUUID().toString().take(8), datasetId = newId) }
        val newReminders = reminders.map { it.copy(id = "r_" + UUID.randomUUID().toString().take(8), datasetId = newId) }
        val newJournal = journal.map { it.copy(id = "j_" + UUID.randomUUID().toString().take(8), datasetId = newId) }

        dao.insertAreas(newAreas)
        dao.insertHabits(newHabits)
        dao.insertHabitLogs(newHabitLogs)
        dao.insertGoals(newGoals)
        dao.insertTasks(newTasks)
        dao.insertEvents(newEvents)
        dao.insertReminders(newReminders)
        dao.insertJournalEntries(newJournal)

        newId
    }

    suspend fun deleteDataset(id: String) = withContext(Dispatchers.IO) {
        if (id == "default") return@withContext
        // Cancel alarms for deleted dataset
        val oldReminders = dao.getRemindersForDatasetSync(id)
        ReminderScheduler.cancelAllForList(context, oldReminders.map { it.id })

        dao.deleteDataset(id)
        dao.clearDataset(id)
        if (currentDatasetId.value == id) {
            switchDataset("default")
        }
    }

    suspend fun getDatasetSummary(dataset: Dataset): com.example.data.model.DatasetSummary = withContext(Dispatchers.IO) {
        val t = dao.getTaskCount(dataset.id)
        val h = dao.getHabitCount(dataset.id)
        val g = dao.getGoalCount(dataset.id)
        val e = dao.getEventCount(dataset.id)
        val r = dao.getReminderCount(dataset.id)
        val j = dao.getJournalCount(dataset.id)
        val a = dao.getAreaCount(dataset.id)
        com.example.data.model.DatasetSummary(
            dataset = dataset,
            tasksCount = t,
            habitsCount = h,
            goalsCount = g,
            eventsCount = e,
            remindersCount = r,
            journalCount = j,
            areasCount = a
        )
    }

    suspend fun getDatasetSummaries(): List<com.example.data.model.DatasetSummary> = withContext(Dispatchers.IO) {
        val all = dao.getAllDatasets().first().map { it.toDomain() }
        all.map { getDatasetSummary(it) }
    }

    suspend fun loadSixMonthRealisticPlan(asNewDataset: Boolean = true): String = withContext(Dispatchers.IO) {
        val sixMonthData = DefaultData.getSixMonthRealisticData()
        if (asNewDataset) {
            createDataset(
                name = "6-Month Realistic Life Plan",
                description = "180 days of realistic history, goals, habits, and trade-off patterns",
                payload = sixMonthData,
                switchToNew = true
            )
        } else {
            val targetDatasetId = currentDatasetId.value
            dao.clearDataset(targetDatasetId)
            insertPayloadForDataset(targetDatasetId, sixMonthData)
            targetDatasetId
        }
    }

    private suspend fun insertPayloadForDataset(datasetId: String, payload: DemoPayload) {
        dao.insertAreas(payload.areas.map { AreaEntity.fromDomain(it, datasetId) })
        dao.insertHabits(payload.habits.map { HabitEntity.fromDomain(it, datasetId) })
        dao.insertHabitLogs(payload.habitLogs.map { HabitLogEntity.fromDomain(it, datasetId) })
        dao.insertGoals(payload.goals.map { GoalEntity.fromDomain(it, datasetId) })
        dao.insertTasks(payload.tasks.map { TaskEntity.fromDomain(it, datasetId) })
        dao.insertEvents(payload.events.map { EventEntity.fromDomain(it, datasetId) })
        dao.insertReminders(payload.reminders.map { ReminderEntity.fromDomain(it, datasetId) })
        dao.insertJournalEntries(payload.journal.map { JournalEntity.fromDomain(it, datasetId) })

        // Schedule all enabled reminders
        payload.reminders.forEach { reminder ->
            if (reminder.enabled) {
                ReminderScheduler.schedule(context, reminder)
            }
        }
    }

    suspend fun saveArea(area: Area) = withContext(Dispatchers.IO) {
        dao.insertArea(AreaEntity.fromDomain(area, currentDatasetId.value))
    }

    suspend fun deleteArea(id: String) = withContext(Dispatchers.IO) {
        dao.deleteArea(id, currentDatasetId.value)
    }

    suspend fun saveTask(task: Task) = withContext(Dispatchers.IO) {
        val existing = tasks.first().find { it.id == task.id }
        val finalTask = if (existing != null) {
            task.copy(createdAt = existing.createdAt)
        } else if (task.createdAt <= 0L) {
            task.copy(createdAt = System.currentTimeMillis())
        } else {
            task
        }
        dao.insertTask(TaskEntity.fromDomain(finalTask, currentDatasetId.value))
    }

    suspend fun toggleTask(id: String) = withContext(Dispatchers.IO) {
        val current = tasks.first().find { it.id == id } ?: return@withContext
        val updated = current.copy(done = !current.done)
        dao.insertTask(TaskEntity.fromDomain(updated, currentDatasetId.value))
    }

    suspend fun deleteTask(id: String) = withContext(Dispatchers.IO) {
        dao.deleteTask(id, currentDatasetId.value)
        // Clean up any linked reminders to prevent ghost references
        val datasetReminders = dao.getRemindersForDatasetSync(currentDatasetId.value)
        for (r in datasetReminders) {
            if (r.taskId == id) {
                val updated = r.copy(
                    taskId = "",
                    source = if (r.source.equals("Task-linked", ignoreCase = true)) "Direct" else r.source
                )
                dao.insertReminder(updated)
            }
        }
    }

    suspend fun saveHabit(habit: Habit) = withContext(Dispatchers.IO) {
        val existing = habits.first().find { it.id == habit.id }
        val finalHabit = if (existing != null) {
            habit.copy(createdAt = existing.createdAt)
        } else if (habit.createdAt <= 0L) {
            habit.copy(createdAt = System.currentTimeMillis())
        } else {
            habit
        }
        dao.insertHabit(HabitEntity.fromDomain(finalHabit, currentDatasetId.value))
    }

    suspend fun deleteHabit(id: String) = withContext(Dispatchers.IO) {
        dao.deleteHabit(id, currentDatasetId.value)
        dao.deleteHabitLogsForHabit(id, currentDatasetId.value)
    }

    suspend fun toggleHabitLog(habitId: String, date: String) = withContext(Dispatchers.IO) {
        val existing = habitLogs.first().find { it.habitId == habitId && it.date == date }
        if (existing != null) {
            dao.deleteHabitLog(existing.id, currentDatasetId.value)
        } else {
            val newId = "l_" + System.currentTimeMillis().toString(36)
            dao.insertHabitLog(HabitLogEntity(newId, habitId, date, currentDatasetId.value))
        }
    }

    suspend fun saveGoal(goal: Goal) = withContext(Dispatchers.IO) {
        val existing = goals.first().find { it.id == goal.id }
        val finalGoal = if (existing != null) {
            goal.copy(createdAt = existing.createdAt)
        } else if (goal.createdAt <= 0L) {
            goal.copy(createdAt = System.currentTimeMillis())
        } else {
            goal
        }
        dao.insertGoal(GoalEntity.fromDomain(finalGoal, currentDatasetId.value))
    }

    suspend fun deleteGoal(id: String) = withContext(Dispatchers.IO) {
        dao.deleteGoal(id, currentDatasetId.value)
    }

    suspend fun saveEvent(event: ScheduleEvent) = withContext(Dispatchers.IO) {
        val existing = events.first().find { it.id == event.id }
        val finalEvent = if (existing != null) {
            event.copy(createdAt = existing.createdAt)
        } else if (event.createdAt <= 0L) {
            event.copy(createdAt = System.currentTimeMillis())
        } else {
            event
        }
        dao.insertEvent(EventEntity.fromDomain(finalEvent, currentDatasetId.value))
    }

    suspend fun deleteEvent(id: String) = withContext(Dispatchers.IO) {
        dao.deleteEvent(id, currentDatasetId.value)
    }

    suspend fun saveReminder(reminder: Reminder) = withContext(Dispatchers.IO) {
        val existing = dao.getReminderById(reminder.id, currentDatasetId.value)
        val historyJson = if (existing == null && reminder.historyJson == "[]") {
            com.example.util.ReminderLifecycleManager.appendHistory(
                "[]",
                action = "Created",
                source = reminder.source.ifBlank { "App" },
                details = "Reminder created"
            )
        } else if (existing != null) {
            com.example.util.ReminderLifecycleManager.appendHistory(
                existing.historyJson,
                action = "Updated",
                source = "App",
                details = "Reminder details updated"
            )
        } else {
            reminder.historyJson
        }

        val enriched = reminder.copy(historyJson = historyJson)
        dao.insertReminder(ReminderEntity.fromDomain(enriched, currentDatasetId.value))
        if (enriched.enabled && enriched.status != "cancelled" && enriched.status != "paused" && (enriched.repeat != "once" || enriched.status != "completed")) {
            ReminderScheduler.schedule(context, enriched)
        } else {
            ReminderScheduler.cancel(context, enriched.id)
        }
    }

    suspend fun completeReminder(
        id: String,
        dateStr: String = DateUtils.today(),
        source: String = "App",
        andCompleteTask: Boolean = false
    ) = withContext(Dispatchers.IO) {
        val entity = dao.getReminderById(id, currentDatasetId.value) ?: return@withContext
        val domain = entity.toDomain()
        val targetDate = if (dateStr.isNotBlank()) dateStr else DateUtils.today()
        val updatedDomain = com.example.util.ReminderLifecycleManager.recordOccurrenceAction(
            reminder = domain,
            dateStr = targetDate,
            action = "Completed",
            source = source,
            details = "Completed occurrence for $targetDate"
        )
        val updated = ReminderEntity.fromDomain(updatedDomain, entity.datasetId)
        dao.insertReminder(updated)

        if (domain.repeat.equals("once", ignoreCase = true)) {
            ReminderScheduler.cancel(context, id)
        } else {
            ReminderScheduler.schedule(context, updatedDomain)
        }

        if (andCompleteTask && entity.taskId.isNotBlank()) {
            val task = dao.getTaskById(entity.taskId, currentDatasetId.value)
            if (task != null && !task.done) {
                dao.insertTask(task.copy(done = true))
            }
        }
    }

    suspend fun undoReminderCompletion(
        id: String,
        dateStr: String = DateUtils.today(),
        source: String = "App"
    ) = withContext(Dispatchers.IO) {
        val entity = dao.getReminderById(id, currentDatasetId.value) ?: return@withContext
        val domain = entity.toDomain()
        val targetDate = if (dateStr.isNotBlank()) dateStr else DateUtils.today()
        val updatedDomain = com.example.util.ReminderLifecycleManager.recordOccurrenceAction(
            reminder = domain,
            dateStr = targetDate,
            action = "Undo",
            source = source,
            details = "Marked as incomplete for $targetDate"
        )
        val updated = ReminderEntity.fromDomain(updatedDomain, entity.datasetId)
        dao.insertReminder(updated)
        ReminderScheduler.schedule(context, updatedDomain)
    }

    suspend fun snoozeReminder(
        id: String,
        dateStr: String = DateUtils.today(),
        minutes: Int = 5,
        source: String = "App"
    ) = withContext(Dispatchers.IO) {
        val entity = dao.getReminderById(id, currentDatasetId.value) ?: return@withContext
        val domain = entity.toDomain()
        val targetDate = if (dateStr.isNotBlank()) dateStr else DateUtils.today()
        val snoozedUntil = System.currentTimeMillis() + (minutes * 60 * 1000L)
        val updatedDomain = com.example.util.ReminderLifecycleManager.recordOccurrenceAction(
            reminder = domain,
            dateStr = targetDate,
            action = "Snoozed",
            source = source,
            details = "Snoozed for $minutes minutes",
            snoozedUntil = snoozedUntil
        )
        val updated = ReminderEntity.fromDomain(updatedDomain, entity.datasetId)
        dao.insertReminder(updated)
        ReminderScheduler.schedule(context, updatedDomain.copy(snoozedUntil = snoozedUntil))
    }

    suspend fun rescheduleReminder(
        id: String,
        newDate: String,
        newTime: String,
        targetDate: String = DateUtils.today(),
        source: String = "App"
    ) = withContext(Dispatchers.IO) {
        val entity = dao.getReminderById(id, currentDatasetId.value) ?: return@withContext
        val isRecurring = !entity.repeat.equals("once", ignoreCase = true)

        val updatedDomain = if (!isRecurring) {
            val updatedHistory = com.example.util.ReminderLifecycleManager.appendHistory(
                entity.historyJson,
                action = "Postponed",
                source = source,
                details = "Postponed to $newDate $newTime"
            )
            val domain = entity.toDomain().copy(
                date = newDate,
                time = newTime,
                status = "rescheduled",
                rescheduledAt = System.currentTimeMillis(),
                snoozedUntil = 0L,
                historyJson = updatedHistory
            )
            com.example.util.ReminderLifecycleManager.recordOccurrenceAction(
                reminder = domain,
                dateStr = if (targetDate.isNotBlank()) targetDate else entity.date,
                action = "postponed",
                source = source,
                details = "Postponed to $newDate $newTime",
                rescheduledDate = newDate,
                rescheduledTime = newTime
            )
        } else {
            // For recurring reminders, keep recurring series intact while recording occurrence postponement
            com.example.util.ReminderLifecycleManager.recordOccurrenceAction(
                reminder = entity.toDomain(),
                dateStr = if (targetDate.isNotBlank()) targetDate else DateUtils.today(),
                action = "postponed",
                source = source,
                details = "Postponed occurrence from $targetDate to $newDate $newTime",
                rescheduledDate = newDate,
                rescheduledTime = newTime
            )
        }

        val updatedEntity = ReminderEntity.fromDomain(updatedDomain, currentDatasetId.value)
        dao.insertReminder(updatedEntity)
        ReminderScheduler.schedule(context, updatedDomain)
    }

    suspend fun cancelReminder(
        id: String,
        source: String = "App"
    ) = withContext(Dispatchers.IO) {
        val entity = dao.getReminderById(id, currentDatasetId.value) ?: return@withContext
        val updatedHistory = com.example.util.ReminderLifecycleManager.appendHistory(
            entity.historyJson,
            action = "Cancelled",
            source = source,
            details = "Cancelled reminder"
        )
        val updated = entity.copy(
            status = "cancelled",
            enabled = false,
            historyJson = updatedHistory
        )
        dao.insertReminder(updated)
        ReminderScheduler.cancel(context, id)
    }

    suspend fun skipOccurrence(
        id: String,
        dateStr: String = DateUtils.today(),
        source: String = "App"
    ) = withContext(Dispatchers.IO) {
        val entity = dao.getReminderById(id, currentDatasetId.value) ?: return@withContext
        val domain = entity.toDomain()
        val targetDate = if (dateStr.isNotBlank()) dateStr else DateUtils.today()
        val updatedDomain = com.example.util.ReminderLifecycleManager.recordOccurrenceAction(
            reminder = domain,
            dateStr = targetDate,
            action = "Skipped",
            source = source,
            details = "Skipped occurrence for $targetDate"
        )
        val updated = ReminderEntity.fromDomain(updatedDomain, entity.datasetId)
        dao.insertReminder(updated)
        ReminderScheduler.schedule(context, updatedDomain)
    }

    suspend fun addCommentToReminder(
        id: String,
        commentText: String
    ): Reminder? = withContext(Dispatchers.IO) {
        val entity = dao.getReminderById(id, currentDatasetId.value) ?: return@withContext null
        val updatedComments = com.example.util.ReminderLifecycleManager.appendComment(entity.commentsJson, commentText)
        val updatedHistory = com.example.util.ReminderLifecycleManager.appendHistory(
            entity.historyJson,
            action = "Comment",
            source = "App",
            details = "Added note/comment: $commentText"
        )
        val updatedEntity = entity.copy(commentsJson = updatedComments, historyJson = updatedHistory)
        dao.insertReminder(updatedEntity)
        updatedEntity.toDomain()
    }

    suspend fun editCommentOnReminder(
        id: String,
        commentId: String,
        newText: String
    ): Reminder? = withContext(Dispatchers.IO) {
        val entity = dao.getReminderById(id, currentDatasetId.value) ?: return@withContext null
        val updatedComments = com.example.util.ReminderLifecycleManager.editComment(entity.commentsJson, commentId, newText)
        val updatedHistory = com.example.util.ReminderLifecycleManager.appendHistory(
            entity.historyJson,
            action = "Edit Comment",
            source = "App",
            details = "Edited note/comment"
        )
        val updatedEntity = entity.copy(commentsJson = updatedComments, historyJson = updatedHistory)
        dao.insertReminder(updatedEntity)
        updatedEntity.toDomain()
    }

    suspend fun deleteCommentOnReminder(
        id: String,
        commentId: String
    ): Reminder? = withContext(Dispatchers.IO) {
        val entity = dao.getReminderById(id, currentDatasetId.value) ?: return@withContext null
        val updatedComments = com.example.util.ReminderLifecycleManager.deleteComment(entity.commentsJson, commentId)
        val updatedHistory = com.example.util.ReminderLifecycleManager.appendHistory(
            entity.historyJson,
            action = "Delete Comment",
            source = "App",
            details = "Deleted note/comment"
        )
        val updatedEntity = entity.copy(commentsJson = updatedComments, historyJson = updatedHistory)
        dao.insertReminder(updatedEntity)
        updatedEntity.toDomain()
    }

    suspend fun toggleReminder(id: String) = withContext(Dispatchers.IO) {
        val current = reminders.first().find { it.id == id } ?: return@withContext
        val newEnabled = !current.enabled
        val newStatus = if (newEnabled) "scheduled" else "paused"
        val updatedHistory = com.example.util.ReminderLifecycleManager.appendHistory(
            current.historyJson,
            action = if (newEnabled) "Resumed" else "Paused",
            source = "App",
            details = "Toggled enabled = $newEnabled"
        )
        val updated = current.copy(
            enabled = newEnabled,
            status = newStatus,
            snoozedUntil = if (newEnabled) 0L else current.snoozedUntil,
            historyJson = updatedHistory
        )
        dao.insertReminder(ReminderEntity.fromDomain(updated, currentDatasetId.value))
        if (updated.enabled) {
            ReminderScheduler.schedule(context, updated)
        } else {
            ReminderScheduler.cancel(context, updated.id)
        }
    }

    suspend fun deleteReminder(id: String) = withContext(Dispatchers.IO) {
        ReminderScheduler.cancel(context, id)
        dao.deleteReminder(id, currentDatasetId.value)
    }

    suspend fun saveJournal(entry: JournalEntry) = withContext(Dispatchers.IO) {
        val existing = journal.first().find { it.id == entry.id }
        val now = System.currentTimeMillis()
        val finalEntry = if (existing != null) {
            entry.copy(
                createdAt = if (existing.createdAt > 0L) existing.createdAt else now,
                updatedAt = now
            )
        } else {
            entry.copy(
                createdAt = if (entry.createdAt > 0L) entry.createdAt else now,
                updatedAt = now
            )
        }
        dao.insertJournal(JournalEntity.fromDomain(finalEntry, currentDatasetId.value))
    }

    suspend fun deleteJournal(id: String) = withContext(Dispatchers.IO) {
        dao.deleteJournal(id, currentDatasetId.value)
    }

    suspend fun loadDemoData() = withContext(Dispatchers.IO) {
        val targetDatasetId = currentDatasetId.value
        dao.clearDataset(targetDatasetId)
        val demo = DefaultData.getDemoData()
        insertPayloadForDataset(targetDatasetId, demo)
    }

    suspend fun resetAllData() = withContext(Dispatchers.IO) {
        val targetDatasetId = currentDatasetId.value
        dao.clearDataset(targetDatasetId)
        dao.insertAreas(DefaultData.defaultAreas.map { AreaEntity.fromDomain(it, targetDatasetId) })
    }

    suspend fun getExportPayload(): DemoPayload = withContext(Dispatchers.IO) {
        DemoPayload(
            areas = areas.first(),
            habits = habits.first(),
            habitLogs = habitLogs.first(),
            goals = goals.first(),
            tasks = tasks.first(),
            events = events.first(),
            reminders = reminders.first(),
            journal = journal.first()
        )
    }

    suspend fun exportJson(): String = withContext(Dispatchers.IO) {
        val payload = getExportPayload()
        DataIOManager.exportJson(payload)
    }

    suspend fun exportCsvBundle(): String = withContext(Dispatchers.IO) {
        val payload = getExportPayload()
        DataIOManager.exportCsvBundle(payload)
    }

    suspend fun exportExecutiveReport(balanceScore: Int): String = withContext(Dispatchers.IO) {
        val payload = getExportPayload()
        DataIOManager.exportExecutiveMarkdownSummary(payload, balanceScore)
    }

    suspend fun getExportPayloadForDataset(datasetId: String): DemoPayload = withContext(Dispatchers.IO) {
        DemoPayload(
            areas = dao.getAreasForDatasetSync(datasetId).map { it.toDomain() },
            habits = dao.getHabitsForDatasetSync(datasetId).map { it.toDomain() },
            habitLogs = dao.getHabitLogsForDatasetSync(datasetId).map { it.toDomain() },
            goals = dao.getGoalsForDatasetSync(datasetId).map { it.toDomain() },
            tasks = dao.getTasksForDatasetSync(datasetId).map { it.toDomain() },
            events = dao.getEventsForDatasetSync(datasetId).map { it.toDomain() },
            reminders = dao.getRemindersForDatasetSync(datasetId).map { it.toDomain() },
            journal = dao.getJournalForDatasetSync(datasetId).map { it.toDomain() }
        )
    }

    suspend fun exportDatasetJson(datasetId: String): String = withContext(Dispatchers.IO) {
        val payload = getExportPayloadForDataset(datasetId)
        DataIOManager.exportJson(payload)
    }

    suspend fun exportDatasetCsv(datasetId: String): String = withContext(Dispatchers.IO) {
        val payload = getExportPayloadForDataset(datasetId)
        DataIOManager.exportCsvBundle(payload)
    }

    suspend fun exportDatasetRemindersJson(datasetId: String): String = withContext(Dispatchers.IO) {
        val reminders = dao.getRemindersForDatasetSync(datasetId).map { it.toDomain() }
        DataIOManager.exportRemindersJson(reminders)
    }

    suspend fun exportDatasetRemindersCsv(datasetId: String): String = withContext(Dispatchers.IO) {
        val reminders = dao.getRemindersForDatasetSync(datasetId).map { it.toDomain() }
        DataIOManager.exportRemindersCsv(reminders)
    }

    suspend fun importPayload(
        payload: DemoPayload,
        mode: ImportMode,
        newDatasetName: String? = null
    ): Boolean = withContext(Dispatchers.IO) {
        try {
            when (mode) {
                ImportMode.NEW_DATASET -> {
                    val dsName = newDatasetName?.ifBlank { "Imported Plan" } ?: "Imported Plan"
                    createDataset(
                        name = dsName,
                        description = "Imported on ${com.example.data.local.DateUtils.today()}",
                        payload = payload,
                        switchToNew = true
                    )
                }
                ImportMode.REPLACE_CURRENT -> {
                    val activeId = currentDatasetId.value
                    dao.clearDataset(activeId)
                    insertPayloadForDataset(activeId, payload)
                }
                ImportMode.MERGE_CURRENT -> {
                    val activeId = currentDatasetId.value
                    // Insert items into current dataset without clearing existing items
                    insertPayloadForDataset(activeId, payload)
                }
            }
            true
        } catch (e: Exception) {
            false
        }
    }

    // ==========================================
    // BULK OPERATIONS
    // ==========================================

    suspend fun bulkDeleteTasks(ids: Set<String>) = withContext(Dispatchers.IO) {
        if (ids.isEmpty()) return@withContext
        val datasetId = currentDatasetId.value
        val list = ids.toList()
        dao.deleteTasks(list, datasetId)
    }

    suspend fun bulkToggleTasks(ids: Set<String>, done: Boolean) = withContext(Dispatchers.IO) {
        if (ids.isEmpty()) return@withContext
        val datasetId = currentDatasetId.value
        val tasksList = dao.getTasksForDatasetSync(datasetId)
        val updated = tasksList.filter { it.id in ids }.map {
            it.copy(done = done)
        }
        dao.insertTasks(updated)
    }

    suspend fun bulkChangeTaskPriority(ids: Set<String>, priority: String) = withContext(Dispatchers.IO) {
        if (ids.isEmpty()) return@withContext
        val datasetId = currentDatasetId.value
        val tasksList = dao.getTasksForDatasetSync(datasetId)
        val updated = tasksList.filter { it.id in ids }.map {
            it.copy(priority = priority)
        }
        dao.insertTasks(updated)
    }

    suspend fun bulkChangeTaskArea(ids: Set<String>, areaId: String) = withContext(Dispatchers.IO) {
        if (ids.isEmpty()) return@withContext
        val datasetId = currentDatasetId.value
        val tasksList = dao.getTasksForDatasetSync(datasetId)
        val updated = tasksList.filter { it.id in ids }.map {
            it.copy(cat = areaId)
        }
        dao.insertTasks(updated)
    }

    suspend fun bulkDeleteGoals(ids: Set<String>) = withContext(Dispatchers.IO) {
        if (ids.isEmpty()) return@withContext
        val datasetId = currentDatasetId.value
        dao.deleteGoals(ids.toList(), datasetId)
    }

    suspend fun bulkChangeGoalStatus(ids: Set<String>, status: String) = withContext(Dispatchers.IO) {
        if (ids.isEmpty()) return@withContext
        val datasetId = currentDatasetId.value
        val list = dao.getGoalsForDatasetSync(datasetId)
        val updated = list.filter { it.id in ids }.map {
            it.copy(status = status)
        }
        dao.insertGoals(updated)
    }

    suspend fun bulkChangeGoalArea(ids: Set<String>, areaId: String) = withContext(Dispatchers.IO) {
        if (ids.isEmpty()) return@withContext
        val datasetId = currentDatasetId.value
        val list = dao.getGoalsForDatasetSync(datasetId)
        val updated = list.filter { it.id in ids }.map {
            it.copy(cat = areaId)
        }
        dao.insertGoals(updated)
    }

    suspend fun bulkDeleteHabits(ids: Set<String>) = withContext(Dispatchers.IO) {
        if (ids.isEmpty()) return@withContext
        val datasetId = currentDatasetId.value
        val list = ids.toList()
        dao.deleteHabits(list, datasetId)
        list.forEach { habitId ->
            dao.deleteHabitLogsForHabit(habitId, datasetId)
        }
    }

    suspend fun bulkToggleHabitsToday(ids: Set<String>) = withContext(Dispatchers.IO) {
        if (ids.isEmpty()) return@withContext
        val today = DateUtils.today()
        ids.forEach { habitId ->
            toggleHabitLog(habitId, today)
        }
    }

    suspend fun bulkChangeHabitArea(ids: Set<String>, areaId: String) = withContext(Dispatchers.IO) {
        if (ids.isEmpty()) return@withContext
        val datasetId = currentDatasetId.value
        val list = dao.getHabitsForDatasetSync(datasetId)
        val updated = list.filter { it.id in ids }.map {
            it.copy(cat = areaId)
        }
        dao.insertHabits(updated)
    }

    suspend fun bulkDeleteEvents(ids: Set<String>) = withContext(Dispatchers.IO) {
        if (ids.isEmpty()) return@withContext
        val datasetId = currentDatasetId.value
        dao.deleteEvents(ids.toList(), datasetId)
    }

    suspend fun bulkChangeEventArea(ids: Set<String>, areaId: String) = withContext(Dispatchers.IO) {
        if (ids.isEmpty()) return@withContext
        val datasetId = currentDatasetId.value
        val list = dao.getEventsForDatasetSync(datasetId)
        val updated = list.filter { it.id in ids }.map {
            it.copy(cat = areaId)
        }
        dao.insertEvents(updated)
    }

    suspend fun bulkDeleteReminders(ids: Set<String>) = withContext(Dispatchers.IO) {
        if (ids.isEmpty()) return@withContext
        val datasetId = currentDatasetId.value
        val list = ids.toList()
        ReminderScheduler.cancelAllForList(context, list)
        dao.deleteReminders(list, datasetId)
    }

    suspend fun bulkCompleteReminders(ids: Set<String>, dateStr: String = DateUtils.today()) = withContext(Dispatchers.IO) {
        if (ids.isEmpty()) return@withContext
        ids.forEach { reminderId ->
            completeReminder(reminderId, dateStr = dateStr, source = "App", andCompleteTask = false)
        }
    }

    suspend fun bulkToggleReminders(ids: Set<String>, enable: Boolean) = withContext(Dispatchers.IO) {
        if (ids.isEmpty()) return@withContext
        val datasetId = currentDatasetId.value
        val remindersList = dao.getRemindersForDatasetSync(datasetId)
        val updated = remindersList.filter { it.id in ids }.map { entity ->
            val domain = entity.toDomain()
            val newStatus = if (enable) "scheduled" else "paused"
            val updatedDomain = domain.copy(
                enabled = enable,
                status = newStatus
            )
            ReminderEntity.fromDomain(updatedDomain, datasetId)
        }
        dao.insertReminders(updated)
        updated.forEach { entity ->
            val domain = entity.toDomain()
            if (domain.enabled) {
                ReminderScheduler.schedule(context, domain)
            } else {
                ReminderScheduler.cancel(context, domain.id)
            }
        }
    }

    suspend fun bulkSnoozeReminders(ids: Set<String>, minutes: Int = 15, dateStr: String = DateUtils.today()) = withContext(Dispatchers.IO) {
        if (ids.isEmpty()) return@withContext
        ids.forEach { reminderId ->
            snoozeReminder(id = reminderId, dateStr = dateStr, minutes = minutes, source = "App")
        }
    }

    suspend fun bulkDeleteAreas(ids: Set<String>) = withContext(Dispatchers.IO) {
        if (ids.isEmpty()) return@withContext
        val datasetId = currentDatasetId.value
        dao.deleteAreas(ids.toList(), datasetId)
    }

    suspend fun bulkToggleAreasActive(ids: Set<String>, active: Boolean) = withContext(Dispatchers.IO) {
        if (ids.isEmpty()) return@withContext
        val datasetId = currentDatasetId.value
        val list = dao.getAreasForDatasetSync(datasetId)
        val updated = list.filter { it.id in ids }.map {
            it.copy(active = active)
        }
        dao.insertAreas(updated)
    }

    suspend fun bulkDeleteJournal(ids: Set<String>) = withContext(Dispatchers.IO) {
        if (ids.isEmpty()) return@withContext
        val datasetId = currentDatasetId.value
        dao.deleteJournalEntries(ids.toList(), datasetId)
    }
}
