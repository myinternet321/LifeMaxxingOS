package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface LifeMaxxingDao {

    // Datasets
    @Query("SELECT * FROM datasets ORDER BY createdAt DESC, id DESC")
    fun getAllDatasets(): Flow<List<DatasetEntity>>

    @Query("SELECT * FROM datasets WHERE id = :id LIMIT 1")
    suspend fun getDataset(id: String): DatasetEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDataset(dataset: DatasetEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDatasets(datasets: List<DatasetEntity>)

    @Query("UPDATE datasets SET name = :name, description = :desc, lastModified = :modified WHERE id = :id")
    suspend fun updateDatasetMetadata(id: String, name: String, desc: String, modified: Long)

    @Query("DELETE FROM datasets WHERE id = :id")
    suspend fun deleteDataset(id: String)

    // Areas
    @Query("SELECT * FROM areas WHERE datasetId = :datasetId ORDER BY rowid DESC")
    fun getAllAreas(datasetId: String): Flow<List<AreaEntity>>

    @Query("SELECT * FROM areas ORDER BY rowid DESC")
    fun getAllAreas(): Flow<List<AreaEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertArea(area: AreaEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAreas(areas: List<AreaEntity>)

    @Query("DELETE FROM areas WHERE id = :id AND datasetId = :datasetId")
    suspend fun deleteArea(id: String, datasetId: String)

    @Query("DELETE FROM areas WHERE id IN (:ids) AND datasetId = :datasetId")
    suspend fun deleteAreas(ids: List<String>, datasetId: String)

    @Query("DELETE FROM areas WHERE id = :id")
    suspend fun deleteArea(id: String)

    @Query("DELETE FROM areas WHERE datasetId = :datasetId")
    suspend fun clearAreasForDataset(datasetId: String)

    @Query("DELETE FROM areas")
    suspend fun clearAreas()

    // Tasks
    @Query("SELECT * FROM tasks WHERE datasetId = :datasetId ORDER BY createdAt DESC, id DESC")
    fun getAllTasks(datasetId: String): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks ORDER BY createdAt DESC, id DESC")
    fun getAllTasks(): Flow<List<TaskEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: TaskEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTasks(tasks: List<TaskEntity>)

    @Query("DELETE FROM tasks WHERE id = :id AND datasetId = :datasetId")
    suspend fun deleteTask(id: String, datasetId: String)

    @Query("DELETE FROM tasks WHERE id IN (:ids) AND datasetId = :datasetId")
    suspend fun deleteTasks(ids: List<String>, datasetId: String)

    @Query("DELETE FROM tasks WHERE id = :id")
    suspend fun deleteTask(id: String)

    @Query("DELETE FROM tasks WHERE datasetId = :datasetId")
    suspend fun clearTasksForDataset(datasetId: String)

    @Query("DELETE FROM tasks")
    suspend fun clearTasks()

    // Habits
    @Query("SELECT * FROM habits WHERE datasetId = :datasetId ORDER BY createdAt DESC, id DESC")
    fun getAllHabits(datasetId: String): Flow<List<HabitEntity>>

    @Query("SELECT * FROM habits ORDER BY createdAt DESC, id DESC")
    fun getAllHabits(): Flow<List<HabitEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHabit(habit: HabitEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHabits(habits: List<HabitEntity>)

    @Query("DELETE FROM habits WHERE id = :id AND datasetId = :datasetId")
    suspend fun deleteHabit(id: String, datasetId: String)

    @Query("DELETE FROM habits WHERE id IN (:ids) AND datasetId = :datasetId")
    suspend fun deleteHabits(ids: List<String>, datasetId: String)

    @Query("DELETE FROM habits WHERE id = :id")
    suspend fun deleteHabit(id: String)

    @Query("DELETE FROM habits WHERE datasetId = :datasetId")
    suspend fun clearHabitsForDataset(datasetId: String)

    @Query("DELETE FROM habits")
    suspend fun clearHabits()

    // Habit Logs
    @Query("SELECT * FROM habit_logs WHERE datasetId = :datasetId")
    fun getAllHabitLogs(datasetId: String): Flow<List<HabitLogEntity>>

    @Query("SELECT * FROM habit_logs")
    fun getAllHabitLogs(): Flow<List<HabitLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHabitLog(log: HabitLogEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHabitLogs(logs: List<HabitLogEntity>)

    @Query("DELETE FROM habit_logs WHERE id = :id AND datasetId = :datasetId")
    suspend fun deleteHabitLog(id: String, datasetId: String)

    @Query("DELETE FROM habit_logs WHERE id = :id")
    suspend fun deleteHabitLog(id: String)

    @Query("DELETE FROM habit_logs WHERE habitId = :habitId AND date = :date AND datasetId = :datasetId")
    suspend fun deleteHabitLogForDate(habitId: String, date: String, datasetId: String)

    @Query("SELECT * FROM habit_logs WHERE habitId = :habitId AND date = :date AND datasetId = :datasetId LIMIT 1")
    suspend fun getHabitLogForDate(habitId: String, date: String, datasetId: String): HabitLogEntity?

    @Query("DELETE FROM habit_logs WHERE habitId = :habitId AND date = :date")
    suspend fun deleteHabitLogForDate(habitId: String, date: String)

    @Query("DELETE FROM habit_logs WHERE habitId = :habitId AND datasetId = :datasetId")
    suspend fun deleteHabitLogsForHabit(habitId: String, datasetId: String)

    @Query("DELETE FROM habit_logs WHERE habitId = :habitId")
    suspend fun deleteHabitLogsForHabit(habitId: String)

    @Query("DELETE FROM habit_logs WHERE datasetId = :datasetId")
    suspend fun clearHabitLogsForDataset(datasetId: String)

    @Query("DELETE FROM habit_logs")
    suspend fun clearHabitLogs()

    // Goals
    @Query("SELECT * FROM goals WHERE datasetId = :datasetId ORDER BY createdAt DESC, id DESC")
    fun getAllGoals(datasetId: String): Flow<List<GoalEntity>>

    @Query("SELECT * FROM goals ORDER BY createdAt DESC, id DESC")
    fun getAllGoals(): Flow<List<GoalEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGoal(goal: GoalEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGoals(goals: List<GoalEntity>)

    @Query("DELETE FROM goals WHERE id = :id AND datasetId = :datasetId")
    suspend fun deleteGoal(id: String, datasetId: String)

    @Query("DELETE FROM goals WHERE id IN (:ids) AND datasetId = :datasetId")
    suspend fun deleteGoals(ids: List<String>, datasetId: String)

    @Query("DELETE FROM goals WHERE id = :id")
    suspend fun deleteGoal(id: String)

    @Query("DELETE FROM goals WHERE datasetId = :datasetId")
    suspend fun clearGoalsForDataset(datasetId: String)

    @Query("DELETE FROM goals")
    suspend fun clearGoals()

    // Events
    @Query("SELECT * FROM events WHERE datasetId = :datasetId ORDER BY createdAt DESC, id DESC")
    fun getAllEvents(datasetId: String): Flow<List<EventEntity>>

    @Query("SELECT * FROM events ORDER BY createdAt DESC, id DESC")
    fun getAllEvents(): Flow<List<EventEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEvent(event: EventEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEvents(events: List<EventEntity>)

    @Query("DELETE FROM events WHERE id = :id AND datasetId = :datasetId")
    suspend fun deleteEvent(id: String, datasetId: String)

    @Query("DELETE FROM events WHERE id IN (:ids) AND datasetId = :datasetId")
    suspend fun deleteEvents(ids: List<String>, datasetId: String)

    @Query("DELETE FROM events WHERE id = :id")
    suspend fun deleteEvent(id: String)

    @Query("DELETE FROM events WHERE datasetId = :datasetId")
    suspend fun clearEventsForDataset(datasetId: String)

    @Query("DELETE FROM events")
    suspend fun clearEvents()

    // Reminders
    @Query("SELECT * FROM reminders WHERE datasetId = :datasetId ORDER BY createdAt DESC, id DESC")
    fun getAllReminders(datasetId: String): Flow<List<ReminderEntity>>

    @Query("SELECT * FROM reminders ORDER BY createdAt DESC, id DESC")
    fun getAllReminders(): Flow<List<ReminderEntity>>

    @Query("SELECT * FROM reminders WHERE id = :id AND datasetId = :datasetId LIMIT 1")
    suspend fun getReminderById(id: String, datasetId: String): ReminderEntity?

    @Query("SELECT * FROM reminders WHERE id = :id LIMIT 1")
    suspend fun getReminderById(id: String): ReminderEntity?

    @Query("SELECT * FROM reminders WHERE taskId = :taskId AND datasetId = :datasetId")
    fun getRemindersForTask(taskId: String, datasetId: String): Flow<List<ReminderEntity>>

    @Query("SELECT * FROM reminders WHERE taskId = :taskId AND datasetId = :datasetId")
    suspend fun getRemindersForTaskSync(taskId: String, datasetId: String): List<ReminderEntity>

    @Query("SELECT * FROM tasks WHERE id = :id AND datasetId = :datasetId LIMIT 1")
    suspend fun getTaskById(id: String, datasetId: String): TaskEntity?

    @Query("SELECT * FROM tasks WHERE id = :id LIMIT 1")
    suspend fun getTaskById(id: String): TaskEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReminder(reminder: ReminderEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReminders(reminders: List<ReminderEntity>)

    @Query("DELETE FROM reminders WHERE id = :id AND datasetId = :datasetId")
    suspend fun deleteReminder(id: String, datasetId: String)

    @Query("DELETE FROM reminders WHERE id IN (:ids) AND datasetId = :datasetId")
    suspend fun deleteReminders(ids: List<String>, datasetId: String)

    @Query("DELETE FROM reminders WHERE id = :id")
    suspend fun deleteReminder(id: String)

    @Query("DELETE FROM reminders WHERE datasetId = :datasetId")
    suspend fun clearRemindersForDataset(datasetId: String)

    @Query("DELETE FROM reminders")
    suspend fun clearReminders()

    // Journal
    @Query("SELECT * FROM journal WHERE datasetId = :datasetId ORDER BY CASE WHEN updatedAt > 0 THEN updatedAt ELSE createdAt END DESC, id DESC")
    fun getAllJournal(datasetId: String): Flow<List<JournalEntity>>

    @Query("SELECT * FROM journal ORDER BY CASE WHEN updatedAt > 0 THEN updatedAt ELSE createdAt END DESC, id DESC")
    fun getAllJournal(): Flow<List<JournalEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertJournal(entry: JournalEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertJournalEntries(entries: List<JournalEntity>)

    @Query("DELETE FROM journal WHERE id = :id AND datasetId = :datasetId")
    suspend fun deleteJournal(id: String, datasetId: String)

    @Query("DELETE FROM journal WHERE id IN (:ids) AND datasetId = :datasetId")
    suspend fun deleteJournalEntries(ids: List<String>, datasetId: String)

    @Query("DELETE FROM journal WHERE id = :id")
    suspend fun deleteJournal(id: String)

    @Query("DELETE FROM journal WHERE datasetId = :datasetId")
    suspend fun clearJournalForDataset(datasetId: String)

    @Query("DELETE FROM journal")
    suspend fun clearJournal()

    // Synchronous fetch queries for a specific dataset
    @Query("SELECT * FROM areas WHERE datasetId = :datasetId ORDER BY rowid DESC")
    suspend fun getAreasForDatasetSync(datasetId: String): List<AreaEntity>

    @Query("SELECT * FROM tasks WHERE datasetId = :datasetId ORDER BY createdAt DESC, id DESC")
    suspend fun getTasksForDatasetSync(datasetId: String): List<TaskEntity>

    @Query("SELECT * FROM habits WHERE datasetId = :datasetId ORDER BY createdAt DESC, id DESC")
    suspend fun getHabitsForDatasetSync(datasetId: String): List<HabitEntity>

    @Query("SELECT * FROM habit_logs WHERE datasetId = :datasetId")
    suspend fun getHabitLogsForDatasetSync(datasetId: String): List<HabitLogEntity>

    @Query("SELECT * FROM goals WHERE datasetId = :datasetId ORDER BY createdAt DESC, id DESC")
    suspend fun getGoalsForDatasetSync(datasetId: String): List<GoalEntity>

    @Query("SELECT * FROM events WHERE datasetId = :datasetId ORDER BY createdAt DESC, id DESC")
    suspend fun getEventsForDatasetSync(datasetId: String): List<EventEntity>

    @Query("SELECT * FROM reminders WHERE datasetId = :datasetId ORDER BY createdAt DESC, id DESC")
    suspend fun getRemindersForDatasetSync(datasetId: String): List<ReminderEntity>

    @Query("SELECT * FROM journal WHERE datasetId = :datasetId ORDER BY CASE WHEN updatedAt > 0 THEN updatedAt ELSE createdAt END DESC, id DESC")
    suspend fun getJournalForDatasetSync(datasetId: String): List<JournalEntity>

    // Record Count queries for Dataset summaries
    @Query("SELECT COUNT(*) FROM tasks WHERE datasetId = :datasetId")
    suspend fun getTaskCount(datasetId: String): Int

    @Query("SELECT COUNT(*) FROM habits WHERE datasetId = :datasetId")
    suspend fun getHabitCount(datasetId: String): Int

    @Query("SELECT COUNT(*) FROM goals WHERE datasetId = :datasetId")
    suspend fun getGoalCount(datasetId: String): Int

    @Query("SELECT COUNT(*) FROM events WHERE datasetId = :datasetId")
    suspend fun getEventCount(datasetId: String): Int

    @Query("SELECT COUNT(*) FROM reminders WHERE datasetId = :datasetId")
    suspend fun getReminderCount(datasetId: String): Int

    @Query("SELECT COUNT(*) FROM journal WHERE datasetId = :datasetId")
    suspend fun getJournalCount(datasetId: String): Int

    @Query("SELECT COUNT(*) FROM areas WHERE datasetId = :datasetId")
    suspend fun getAreaCount(datasetId: String): Int

    @Transaction
    suspend fun clearDataset(datasetId: String) {
        clearTasksForDataset(datasetId)
        clearHabitLogsForDataset(datasetId)
        clearHabitsForDataset(datasetId)
        clearGoalsForDataset(datasetId)
        clearEventsForDataset(datasetId)
        clearRemindersForDataset(datasetId)
        clearJournalForDataset(datasetId)
        clearAreasForDataset(datasetId)
    }

    @Transaction
    suspend fun clearAll() {
        clearTasks()
        clearHabitLogs()
        clearHabits()
        clearGoals()
        clearEvents()
        clearReminders()
        clearJournal()
        clearAreas()
    }
}
