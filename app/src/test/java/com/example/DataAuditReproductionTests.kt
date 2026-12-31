package com.example

import android.app.AlarmManager
import android.app.Application
import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.io.DataIOManager
import com.example.data.local.AppDatabase
import com.example.data.local.AreaEntity
import com.example.data.local.DatasetEntity
import com.example.data.local.DateUtils
import com.example.data.local.DemoPayload
import com.example.data.local.GoalEntity
import com.example.data.local.HabitEntity
import com.example.data.local.ReminderEntity
import com.example.data.local.TaskEntity
import com.example.data.model.Area
import com.example.data.model.Goal
import com.example.data.model.Habit
import com.example.data.model.HabitLog
import com.example.data.model.JournalEntry
import com.example.data.model.Reminder
import com.example.data.model.ScheduleEvent
import com.example.data.model.Task
import com.example.data.preferences.PreferencesManager
import com.example.data.repository.ImportMode
import com.example.data.repository.LifeMaxxingRepository
import com.example.ui.viewmodel.LifeMaxxingViewModel
import com.example.util.ReminderScheduler
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.io.File

/**
 * Phase 1 Data Management Audit — Isolated Defect Reproduction Suite.
 *
 * All tests use synthetic data and temporary/in-memory databases. These
 * assertions describe the required behavior after Phase 2 remediation.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class DataAuditReproductionTests {

    private lateinit var context: Context
    private lateinit var db: AppDatabase
    private lateinit var repository: LifeMaxxingRepository

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        PreferencesManager(context).currentDatasetId = "default"
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = LifeMaxxingRepository(db, context, initialDatasetId = "default")
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun p0_scopedReminderLookupsKeepCollidingIdsIsolated() = runTest {
        db.dao().insertDataset(DatasetEntity("default", "Default", 1000L, true))
        db.dao().insertDataset(DatasetEntity("ds_work", "Work", 2000L, false))

        db.dao().insertReminder(
            ReminderEntity(
                id = "r1",
                title = "Default Reminder",
                time = "09:00",
                date = "2027-01-10",
                repeat = "once",
                enabled = true,
                datasetId = "default"
            )
        )
        db.dao().insertReminder(
            ReminderEntity(
                id = "r1",
                title = "Work Reminder",
                time = "10:00",
                date = "2027-01-10",
                repeat = "once",
                enabled = true,
                datasetId = "ds_work"
            )
        )

        PreferencesManager(context).currentDatasetId = "ds_work"
        val defaultReminder = db.dao().getReminderById("r1", "default")
        val workReminder = db.dao().getReminderById("r1", "ds_work")

        assertEquals("Default Reminder", defaultReminder?.title)
        assertEquals("Work Reminder", workReminder?.title)
    }

    @Test
    fun p0_datasetSwitchDeleteAndExportStayWithinA_B_C() = runTest {
        listOf("dataset_a", "dataset_b", "dataset_c").forEachIndexed { index, id ->
            db.dao().insertDataset(DatasetEntity(id, "Dataset ${id.last()}", 1000L + index, false))
            db.dao().insertTask(
                TaskEntity("shared_task", "Private task ${id.last()}", "work", "2027-01-10", "09:00", "High", false, "", id)
            )
        }

        repository.switchDataset("dataset_a")
        assertEquals("Private task a", repository.tasks.first().single().title)
        val exportA = DataIOManager.validateAndParseJson(repository.exportDatasetJson("dataset_a")).second
        assertEquals(listOf("Private task a"), exportA?.tasks?.map { it.title })

        repository.deleteTask("shared_task")
        assertEquals(null, db.dao().getTaskById("shared_task", "dataset_a"))
        assertEquals("Private task b", db.dao().getTaskById("shared_task", "dataset_b")?.title)
        assertEquals("Private task c", db.dao().getTaskById("shared_task", "dataset_c")?.title)

        repository.switchDataset("dataset_b")
        assertEquals("Private task b", repository.tasks.first().single().title)
        repository.deleteDataset("dataset_b")
        assertEquals(null, db.dao().getTaskById("shared_task", "dataset_b"))
        assertEquals("Private task c", db.dao().getTaskById("shared_task", "dataset_c")?.title)
    }

    @Test
    fun p1_migration15To16_preservesRecordsAndAddsDatasetCompositeKeys() = runTest {
        val tempDbName = "audit_temp_v15_${System.currentTimeMillis()}.db"
        val dbFile = context.getDatabasePath(tempDbName)
        dbFile.parentFile?.mkdirs()

        try {
            val rawDb = android.database.sqlite.SQLiteDatabase.openOrCreateDatabase(dbFile, null)
            rawDb.execSQL(
                "CREATE TABLE datasets (id TEXT NOT NULL PRIMARY KEY, name TEXT NOT NULL, createdAt INTEGER NOT NULL, isDefault INTEGER NOT NULL, description TEXT NOT NULL DEFAULT '', lastModified INTEGER NOT NULL DEFAULT 0)"
            )
            rawDb.execSQL(
                "CREATE TABLE areas (id TEXT NOT NULL PRIMARY KEY, name TEXT NOT NULL, icon TEXT NOT NULL, weight INTEGER NOT NULL, active INTEGER NOT NULL, datasetId TEXT NOT NULL DEFAULT 'default')"
            )
            rawDb.execSQL(
                "CREATE TABLE tasks (id TEXT NOT NULL PRIMARY KEY, title TEXT NOT NULL, cat TEXT NOT NULL, date TEXT NOT NULL, time TEXT NOT NULL, priority TEXT NOT NULL, done INTEGER NOT NULL, notes TEXT NOT NULL, datasetId TEXT NOT NULL DEFAULT 'default', createdAt INTEGER NOT NULL DEFAULT 0, hashtags TEXT NOT NULL DEFAULT '')"
            )
            rawDb.execSQL(
                "CREATE TABLE habits (id TEXT NOT NULL PRIMARY KEY, name TEXT NOT NULL, cat TEXT NOT NULL, target INTEGER NOT NULL, unit TEXT NOT NULL, active INTEGER NOT NULL, datasetId TEXT NOT NULL DEFAULT 'default', createdAt INTEGER NOT NULL DEFAULT 0, hashtags TEXT NOT NULL DEFAULT '')"
            )
            rawDb.execSQL(
                "CREATE TABLE habit_logs (id TEXT NOT NULL PRIMARY KEY, habitId TEXT NOT NULL, date TEXT NOT NULL, datasetId TEXT NOT NULL DEFAULT 'default')"
            )
            rawDb.execSQL(
                "CREATE TABLE goals (id TEXT NOT NULL PRIMARY KEY, title TEXT NOT NULL, cat TEXT NOT NULL, progress INTEGER NOT NULL, importance INTEGER NOT NULL, weeklyHours REAL NOT NULL, deadline TEXT NOT NULL, status TEXT NOT NULL, notes TEXT NOT NULL, datasetId TEXT NOT NULL DEFAULT 'default', createdAt INTEGER NOT NULL DEFAULT 0, hashtags TEXT NOT NULL DEFAULT '')"
            )
            rawDb.execSQL(
                "CREATE TABLE events (id TEXT NOT NULL PRIMARY KEY, title TEXT NOT NULL, cat TEXT NOT NULL, date TEXT NOT NULL, start TEXT NOT NULL, end TEXT NOT NULL, notes TEXT NOT NULL, datasetId TEXT NOT NULL DEFAULT 'default', createdAt INTEGER NOT NULL DEFAULT 0, hashtags TEXT NOT NULL DEFAULT '')"
            )
            rawDb.execSQL(
                "CREATE TABLE reminders (id TEXT NOT NULL PRIMARY KEY, title TEXT NOT NULL, time TEXT NOT NULL, date TEXT NOT NULL, `repeat` TEXT NOT NULL, enabled INTEGER NOT NULL, soundUri TEXT NOT NULL DEFAULT '', soundName TEXT NOT NULL DEFAULT '', notes TEXT NOT NULL DEFAULT '', datasetId TEXT NOT NULL DEFAULT 'default', status TEXT NOT NULL DEFAULT 'scheduled', priority TEXT NOT NULL DEFAULT 'Medium', cat TEXT NOT NULL DEFAULT 'mindset', taskId TEXT NOT NULL DEFAULT '', goalId TEXT NOT NULL DEFAULT '', projectId TEXT NOT NULL DEFAULT '', source TEXT NOT NULL DEFAULT 'Direct', createdAt INTEGER NOT NULL DEFAULT 0, completedAt INTEGER NOT NULL DEFAULT 0, missedAt INTEGER NOT NULL DEFAULT 0, snoozedUntil INTEGER NOT NULL DEFAULT 0, rescheduledAt INTEGER NOT NULL DEFAULT 0, commentsJson TEXT NOT NULL DEFAULT '[]', historyJson TEXT NOT NULL DEFAULT '[]', customDaysOfWeek TEXT NOT NULL DEFAULT '', occurrencesJson TEXT NOT NULL DEFAULT '[]', alertLevel TEXT NOT NULL DEFAULT 'normal', soundEnabled INTEGER NOT NULL DEFAULT 1, vibrationEnabled INTEGER NOT NULL DEFAULT 1, snoozeEnabled INTEGER NOT NULL DEFAULT 1, vibrationPattern TEXT NOT NULL DEFAULT 'Short', snoozeDurationMinutes INTEGER NOT NULL DEFAULT 5, hashtags TEXT NOT NULL DEFAULT '')"
            )
            rawDb.execSQL(
                "CREATE TABLE journal (id TEXT NOT NULL PRIMARY KEY, date TEXT NOT NULL, text TEXT NOT NULL, createdAt INTEGER NOT NULL, datasetId TEXT NOT NULL DEFAULT 'default', hashtags TEXT NOT NULL DEFAULT '', title TEXT NOT NULL DEFAULT '', updatedAt INTEGER NOT NULL DEFAULT 0)"
            )
            rawDb.execSQL("INSERT INTO datasets VALUES ('default', 'My Life', 1000, 1, '', 1000)")
            rawDb.execSQL("INSERT INTO tasks VALUES ('t_user_1', 'Important User Task', 'work', '2027-01-01', '09:00', 'High', 0, 'Do not lose', 'default', 1234, 'tag')")
            rawDb.execSQL("INSERT INTO reminders (id, title, time, date, `repeat`, enabled, datasetId, taskId) VALUES ('r_user_1', 'Important Reminder', '09:00', '2027-01-01', 'once', 1, 'default', 't_user_1')")
            rawDb.version = 15
            rawDb.close()

            val upgradedDb = Room.databaseBuilder(context, AppDatabase::class.java, tempDbName)
                .addMigrations(AppDatabase.MIGRATION_15_16)
                .allowMainThreadQueries()
                .build()

            try {
                val preservedTask = upgradedDb.dao().getTaskById("t_user_1", "default")
                val preservedReminder = upgradedDb.dao().getReminderById("r_user_1", "default")
                assertEquals("Important User Task", preservedTask?.title)
                assertEquals(1234L, preservedTask?.createdAt)
                assertEquals("t_user_1", preservedReminder?.taskId)

                upgradedDb.dao().insertTask(
                    TaskEntity("t_user_1", "Same ID in another dataset", "work", "2027-01-02", "10:00", "Low", false, "", "dataset_b")
                )
                assertEquals("Important User Task", upgradedDb.dao().getTaskById("t_user_1", "default")?.title)
                assertEquals("Same ID in another dataset", upgradedDb.dao().getTaskById("t_user_1", "dataset_b")?.title)
            } finally {
                upgradedDb.close()
            }
        } finally {
            context.deleteDatabase(tempDbName)
        }
    }

    @Test
    fun p1_migration5To16_preservesLegacyRecordsAcrossEveryRegisteredMigration() = runTest {
        val tempDbName = "audit_temp_v5_${System.currentTimeMillis()}.db"
        val dbFile = context.getDatabasePath(tempDbName)
        dbFile.parentFile?.mkdirs()

        try {
            val rawDb = android.database.sqlite.SQLiteDatabase.openOrCreateDatabase(dbFile, null)
            rawDb.execSQL(
                "CREATE TABLE datasets (id TEXT NOT NULL PRIMARY KEY, name TEXT NOT NULL, createdAt INTEGER NOT NULL, isDefault INTEGER NOT NULL, description TEXT NOT NULL DEFAULT '', lastModified INTEGER NOT NULL DEFAULT 0)"
            )
            rawDb.execSQL("CREATE TABLE areas (id TEXT NOT NULL PRIMARY KEY, name TEXT NOT NULL, icon TEXT NOT NULL, weight INTEGER NOT NULL, active INTEGER NOT NULL, datasetId TEXT NOT NULL DEFAULT 'default')")
            rawDb.execSQL("CREATE TABLE tasks (id TEXT NOT NULL PRIMARY KEY, title TEXT NOT NULL, cat TEXT NOT NULL, date TEXT NOT NULL, time TEXT NOT NULL, priority TEXT NOT NULL, done INTEGER NOT NULL, notes TEXT NOT NULL, datasetId TEXT NOT NULL DEFAULT 'default')")
            rawDb.execSQL("CREATE TABLE habits (id TEXT NOT NULL PRIMARY KEY, name TEXT NOT NULL, cat TEXT NOT NULL, target INTEGER NOT NULL, unit TEXT NOT NULL, active INTEGER NOT NULL, datasetId TEXT NOT NULL DEFAULT 'default')")
            rawDb.execSQL("CREATE TABLE habit_logs (id TEXT NOT NULL PRIMARY KEY, habitId TEXT NOT NULL, date TEXT NOT NULL, datasetId TEXT NOT NULL DEFAULT 'default')")
            rawDb.execSQL("CREATE TABLE goals (id TEXT NOT NULL PRIMARY KEY, title TEXT NOT NULL, cat TEXT NOT NULL, progress INTEGER NOT NULL, importance INTEGER NOT NULL, weeklyHours REAL NOT NULL, deadline TEXT NOT NULL, status TEXT NOT NULL, notes TEXT NOT NULL, datasetId TEXT NOT NULL DEFAULT 'default')")
            rawDb.execSQL("CREATE TABLE events (id TEXT NOT NULL PRIMARY KEY, title TEXT NOT NULL, cat TEXT NOT NULL, date TEXT NOT NULL, start TEXT NOT NULL, end TEXT NOT NULL, notes TEXT NOT NULL, datasetId TEXT NOT NULL DEFAULT 'default')")
            rawDb.execSQL(
                "CREATE TABLE reminders (id TEXT NOT NULL PRIMARY KEY, title TEXT NOT NULL, time TEXT NOT NULL, date TEXT NOT NULL, `repeat` TEXT NOT NULL, enabled INTEGER NOT NULL, soundUri TEXT NOT NULL DEFAULT '', soundName TEXT NOT NULL DEFAULT '', notes TEXT NOT NULL DEFAULT '', datasetId TEXT NOT NULL DEFAULT 'default', status TEXT NOT NULL DEFAULT 'scheduled', priority TEXT NOT NULL DEFAULT 'Medium', cat TEXT NOT NULL DEFAULT 'mindset', taskId TEXT NOT NULL DEFAULT '', goalId TEXT NOT NULL DEFAULT '', projectId TEXT NOT NULL DEFAULT '', source TEXT NOT NULL DEFAULT 'Direct', createdAt INTEGER NOT NULL DEFAULT 0, completedAt INTEGER NOT NULL DEFAULT 0, missedAt INTEGER NOT NULL DEFAULT 0, snoozedUntil INTEGER NOT NULL DEFAULT 0, rescheduledAt INTEGER NOT NULL DEFAULT 0, commentsJson TEXT NOT NULL DEFAULT '[]', historyJson TEXT NOT NULL DEFAULT '[]', customDaysOfWeek TEXT NOT NULL DEFAULT '')"
            )
            rawDb.execSQL("CREATE TABLE journal (id TEXT NOT NULL PRIMARY KEY, date TEXT NOT NULL, text TEXT NOT NULL, datasetId TEXT NOT NULL DEFAULT 'default')")
            rawDb.execSQL("INSERT INTO datasets VALUES ('default', 'My Life', 1000, 1, '', 1000)")
            rawDb.execSQL("INSERT INTO tasks VALUES ('legacy_task', 'Keep this task', 'work', '2027-01-01', '09:00', 'High', 0, 'Legacy notes', 'default')")
            rawDb.execSQL("INSERT INTO reminders (id, title, time, date, `repeat`, enabled, datasetId, taskId) VALUES ('legacy_reminder', 'Keep this reminder', '09:00', '2027-01-01', 'once', 1, 'default', 'legacy_task')")
            rawDb.version = 5
            rawDb.close()

            val upgradedDb = Room.databaseBuilder(context, AppDatabase::class.java, tempDbName)
                .addMigrations(
                    AppDatabase.MIGRATION_1_2,
                    AppDatabase.MIGRATION_2_3,
                    AppDatabase.MIGRATION_3_4,
                    AppDatabase.MIGRATION_4_5,
                    AppDatabase.MIGRATION_5_6,
                    AppDatabase.MIGRATION_6_7,
                    AppDatabase.MIGRATION_7_8,
                    AppDatabase.MIGRATION_8_9,
                    AppDatabase.MIGRATION_9_10,
                    AppDatabase.MIGRATION_10_11,
                    AppDatabase.MIGRATION_11_12,
                    AppDatabase.MIGRATION_12_13,
                    AppDatabase.MIGRATION_13_14,
                    AppDatabase.MIGRATION_14_15,
                    AppDatabase.MIGRATION_15_16
                )
                .allowMainThreadQueries()
                .build()

            try {
                assertEquals("Keep this task", upgradedDb.dao().getTaskById("legacy_task", "default")?.title)
                assertEquals("Legacy notes", upgradedDb.dao().getTaskById("legacy_task", "default")?.notes)
                assertEquals(
                    "legacy_task",
                    upgradedDb.dao().getReminderById("legacy_reminder", "default")?.taskId
                )
            } finally {
                upgradedDb.close()
            }
        } finally {
            context.deleteDatabase(tempDbName)
        }
    }

    @Test
    fun p1_reminderSchedulerCancel_onlyCancelsRequestedDatasetAlarm() {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val shadowAlarmManager = shadowOf(alarmManager)
        shadowAlarmManager.scheduledAlarms.clear()
        PreferencesManager(context).currentDatasetId = "dataset_a"

        val futureDate = DateUtils.offsetDate(5)
        val reminder = Reminder(
            id = "rem_cancel_bug",
            title = "Future Reminder",
            time = "14:00",
            date = futureDate,
            repeat = "once",
            enabled = true
        )

        ReminderScheduler.schedule(context, reminder, "dataset_a")
        assertEquals(1, shadowAlarmManager.scheduledAlarms.size)

        ReminderScheduler.cancel(context, reminder.id, "dataset_b")
        assertEquals(1, shadowAlarmManager.scheduledAlarms.size)

        ReminderScheduler.cancel(context, reminder.id, "dataset_a")

        assertEquals(0, shadowAlarmManager.scheduledAlarms.size)
    }

    @Test
    fun p1_duplicateDataset_breaksReminderTaskIdAndGoalIdReferences() = runTest {
        db.dao().insertDataset(DatasetEntity("default", "Default", 1000L, true))
        db.dao().insertTask(
            TaskEntity("t_orig", "Linked Task", "work", "2027-01-10", "09:00", "High", false, "", "default")
        )
        db.dao().insertGoal(
            GoalEntity("g_orig", "Linked Goal", "work", 20, 4, 3.0, "2027-06-01", "active", "", "default")
        )
        db.dao().insertReminder(
            ReminderEntity(
                id = "r_orig",
                title = "Task & Goal Reminder",
                time = "09:00",
                date = "2027-01-10",
                repeat = "once",
                enabled = false,
                datasetId = "default",
                taskId = "t_orig",
                goalId = "g_orig",
                source = "Task-linked"
            )
        )

        val clonedDatasetId = repository.duplicateDataset("default", "Cloned Dataset")
        val clonedTasks = db.dao().getTasksForDatasetSync(clonedDatasetId)
        val clonedGoals = db.dao().getGoalsForDatasetSync(clonedDatasetId)
        val clonedReminders = db.dao().getRemindersForDatasetSync(clonedDatasetId)

        assertEquals(1, clonedTasks.size)
        assertEquals(1, clonedGoals.size)
        assertEquals(1, clonedReminders.size)

        val clonedReminder = clonedReminders.first()
        assertNotEquals("t_orig", clonedReminder.taskId)
        assertNotEquals("g_orig", clonedReminder.goalId)
        assertTrue(clonedTasks.any { it.id == clonedReminder.taskId })
        assertTrue(clonedGoals.any { it.id == clonedReminder.goalId })
    }

    @Test
    fun p1_bulkDeleteTasks_clearsLinkedReminderTaskIds() = runTest {
        db.dao().insertDataset(DatasetEntity("default", "Default", 1000L, true))
        db.dao().insertTask(
            TaskEntity("t_bulk_1", "Task To Bulk Delete", "work", "2027-01-10", "09:00", "High", false, "", "default")
        )
        db.dao().insertReminder(
            ReminderEntity(
                id = "r_bulk_1",
                title = "Linked Reminder",
                time = "09:00",
                date = "2027-01-10",
                repeat = "once",
                enabled = false,
                datasetId = "default",
                taskId = "t_bulk_1",
                source = "Task-linked"
            )
        )

        repository.bulkDeleteTasks(setOf("t_bulk_1"))

        val remainingTask = db.dao().getTaskById("t_bulk_1", "default")
        val linkedReminder = db.dao().getReminderById("r_bulk_1", "default")

        assertEquals(null, remainingTask)
        assertNotNull(linkedReminder)
        assertEquals("", linkedReminder!!.taskId)
    }

    @Test
    fun p1_bulkDeleteGoals_clearsOnlySameDatasetReminderReferences() = runTest {
        db.dao().insertDataset(DatasetEntity("dataset_a", "A", 1000L, false))
        db.dao().insertDataset(DatasetEntity("dataset_b", "B", 2000L, false))
        db.dao().insertGoal(GoalEntity("shared_goal", "A goal", "work", 10, 3, 2.0, "", "active", "", "dataset_a"))
        db.dao().insertGoal(GoalEntity("shared_goal", "B goal", "work", 10, 3, 2.0, "", "active", "", "dataset_b"))
        db.dao().insertReminder(
            ReminderEntity("reminder_a", "A reminder", "09:00", "2027-01-10", "once", false, datasetId = "dataset_a", goalId = "shared_goal")
        )
        db.dao().insertReminder(
            ReminderEntity("reminder_b", "B reminder", "09:00", "2027-01-10", "once", false, datasetId = "dataset_b", goalId = "shared_goal")
        )

        repository.switchDataset("dataset_b")
        repository.bulkDeleteGoals(setOf("shared_goal"))

        assertTrue(db.dao().getGoalsForDatasetSync("dataset_a").any { it.id == "shared_goal" })
        assertEquals("shared_goal", db.dao().getReminderById("reminder_a", "dataset_a")?.goalId)
        assertEquals("", db.dao().getReminderById("reminder_b", "dataset_b")?.goalId)
    }

    @Test
    fun p1_areaDeletionGuards_preserveAreasUsedByReminders() = runTest {
        db.dao().insertDataset(DatasetEntity("default", "Default", 1000L, true))
        db.dao().insertArea(AreaEntity("work", "Work", "briefcase", 3, true, "default"))
        db.dao().insertArea(AreaEntity("health", "Health", "heart", 3, true, "default"))
        db.dao().insertReminder(
            ReminderEntity(
                id = "work_reminder",
                title = "Work reminder",
                time = "09:00",
                date = "2027-01-10",
                repeat = "once",
                enabled = true,
                cat = "work",
                datasetId = "default"
            )
        )

        assertFalse(repository.deleteArea("work"))
        assertFalse(repository.bulkDeleteAreas(setOf("work", "health")))
        assertEquals(setOf("work", "health"), repository.areas.first().map { it.id }.toSet())
    }

    @Test
    fun p1_concurrentToggleHabitLog_preservesEveryHabitLog() = runTest {
        db.dao().insertDataset(DatasetEntity("default", "Default", 1000L, true))
        val habitIds = (1..25).map { "h_collide_$it" }
        habitIds.forEach { id ->
            db.dao().insertHabit(HabitEntity(id, "Habit $id", "health", 5, "sessions/week", true, "default"))
        }

        val today = DateUtils.today()
        coroutineScope {
            habitIds.map { id ->
                async { repository.toggleHabitLog(id, today) }
            }.forEach { it.await() }
        }

        val logs = db.dao().getHabitLogsForDatasetSync("default")
        assertEquals(25, logs.size)
        assertEquals(25, logs.map { it.id }.distinct().size)
    }

    @Test
    fun p1_concurrentToggleSameHabitDate_doesNotCreateDuplicateLogs() = runTest {
        db.dao().insertDataset(DatasetEntity("default", "Default", 1000L, true))
        db.dao().insertHabit(HabitEntity("habit_one", "Read", "health", 5, "sessions/week", true, "default"))

        coroutineScope {
            (1..10).map {
                async { repository.toggleHabitLog("habit_one", "2027-01-10") }
            }.forEach { it.await() }
        }

        assertTrue(db.dao().getHabitLogsForDatasetSync("default").isEmpty())
    }

    @Test
    fun p1_repositoryDuplicateDataset_switchesOnlyWhenRequested() = runTest {
        db.dao().insertDataset(DatasetEntity("default", "Default", 1000L, true))
        assertEquals("default", repository.currentDatasetId.value)

        val newId = repository.duplicateDataset("default", "Duplicated")
        assertNotEquals("default", newId)
        assertEquals("default", repository.currentDatasetId.value)
        repository.switchDataset(newId)
        assertEquals(newId, repository.currentDatasetId.value)
    }

    @Test
    fun p1_jsonRoundTrip_preservesOccurrencesTimestampsAndTitleOnlyJournal() {
        val samplePayload = DemoPayload(
            areas = listOf(Area("work", "Work", "spark", 4, true)),
            habits = emptyList(),
            habitLogs = emptyList(),
            goals = emptyList(),
            tasks = listOf(
                Task(
                    id = "t_rt_1",
                    title = "Roundtrip Task",
                    cat = "work",
                    date = "2027-01-10",
                    createdAt = 1700000000000L,
                    hashtags = listOf("focus")
                )
            ),
            events = emptyList(),
            reminders = listOf(
                Reminder(
                    id = "r_rt_1",
                    title = "Daily Standup",
                    time = "09:30",
                    date = "2027-01-10",
                    repeat = "daily",
                    occurrencesJson = """[{"date":"2027-01-10","status":"completed","completedAt":1700000005000}]"""
                )
            ),
            journal = listOf(
                JournalEntry(
                    id = "j_title_only",
                    date = "2027-01-10",
                    title = "Title-only entry",
                    text = "",
                    createdAt = 1700000000000L,
                    updatedAt = 1700000001000L
                )
            )
        )

        val exportedJson = DataIOManager.exportJson(samplePayload)
        val (report, parsed) = DataIOManager.validateAndParseJson(exportedJson)

        assertTrue(report.isValid)
        assertNotNull(parsed)
        assertEquals(samplePayload.reminders.first().occurrencesJson, parsed!!.reminders.first().occurrencesJson)
        assertEquals(1700000000000L, parsed.tasks.first().createdAt)
        assertEquals(1, parsed.journal.size)
        assertEquals("Title-only entry", parsed.journal.first().title)
    }

    @Test
    fun p1_dedicatedReminderExportsPreserveReminderMetadata() {
        val reminder = Reminder(
            id = "r_export",
            title = "Full reminder",
            date = "2027-01-10",
            repeat = "custom",
            customDaysOfWeek = "1,3,5",
            soundUri = "content://sound",
            taskId = "task_1",
            goalId = "goal_1",
            projectId = "project_1",
            cat = "health",
            priority = "Urgent",
            source = "Task-linked",
            createdAt = 1700000000000L,
            missedAt = 1700000001000L,
            rescheduledAt = 1700000002000L,
            occurrencesJson = """[{"date":"2027-01-10","status":"skipped"}]""",
            snoozeDurationMinutes = 12,
            hashtags = listOf("focus")
        )

        val parsedJson = DataIOManager.validateAndParseJson(
            DataIOManager.exportRemindersJson(listOf(reminder))
        ).second
        val parsedCsv = DataIOManager.validateAndParseCsv(
            DataIOManager.exportRemindersCsv(listOf(reminder))
        ).second

        assertEquals(reminder, parsedJson?.reminders?.single())
        assertEquals(reminder, parsedCsv?.reminders?.single())
    }

    @Test
    fun p2_importGeneratesNonBlankIdsForEmptyJsonAndCsvIds() {
        val payload = DemoPayload(
            areas = emptyList(),
            habits = emptyList(),
            habitLogs = emptyList(),
            goals = emptyList(),
            tasks = listOf(
                Task(id = "", title = "Blank ID", cat = "work", date = "2027-01-10"),
                Task(id = "  ", title = "Whitespace ID", cat = "work", date = "2027-01-10")
            ),
            events = emptyList(),
            reminders = emptyList(),
            journal = emptyList()
        )

        val parsedJson = DataIOManager.validateAndParseJson(DataIOManager.exportJson(payload)).second
        val parsedCsv = DataIOManager.validateAndParseCsv(DataIOManager.exportCsvBundle(payload)).second
        val parsedReminderCsv = DataIOManager.validateAndParseCsv(
            DataIOManager.exportRemindersCsv(listOf(Reminder(id = "", title = "Blank ID reminder")))
        ).second

        listOf(
            parsedJson!!.tasks.map { it.id },
            parsedCsv!!.tasks.map { it.id },
            parsedReminderCsv!!.reminders.map { it.id }
        ).forEach { ids ->
            assertTrue(ids.isNotEmpty())
            assertTrue(ids.all { it.isNotBlank() })
            assertEquals(ids.size, ids.distinct().size)
        }
    }

    @Test
    fun p1_csvRoundTrip_preservesHabitLogsTagsJournalTitleAndMultilineNotes() {
        val samplePayload = DemoPayload(
            areas = listOf(Area("work", "Work", "spark", 4, true)),
            habits = listOf(Habit("h1", "Read", "work", 5, "sessions/week", true, hashtags = listOf("books"))),
            habitLogs = listOf(HabitLog("hl1", "h1", "2027-01-10")),
            goals = emptyList(),
            tasks = listOf(
                Task(
                    id = "t_csv_1",
                    title = "Multiline Task",
                    cat = "work",
                    date = "2027-01-10",
                    notes = "First line\nSecond line",
                    hashtags = listOf("urgent")
                )
            ),
            events = emptyList(),
            reminders = emptyList(),
            journal = listOf(
                JournalEntry(
                    id = "j_csv_1",
                    date = "2027-01-10",
                    title = "My Journal Title",
                    text = "Reflection body",
                    hashtags = listOf("gratitude")
                )
            )
        )

        val exportedCsv = DataIOManager.exportCsvBundle(samplePayload)
        val (report, parsed) = DataIOManager.validateAndParseCsv(exportedCsv)

        assertTrue(report.isValid)
        assertNotNull(parsed)
        assertEquals(samplePayload.habitLogs, parsed!!.habitLogs)
        assertEquals(listOf("urgent"), parsed.tasks.first().hashtags)
        assertEquals(listOf("books"), parsed.habits.first().hashtags)
        assertEquals("My Journal Title", parsed.journal.first().title)
        assertEquals("First line\nSecond line", parsed.tasks.first().notes)
    }

    @Test
    fun p3_csvExportNeutralizesFormulaCellsAndRoundTripsOriginalText() {
        val task = Task(
            id = "formula_task",
            title = "=HYPERLINK(\"https://example.invalid\",\"open\")",
            cat = "work",
            date = "2027-01-10",
            notes = "'=1+1"
        )
        val payload = DemoPayload(
            areas = emptyList(),
            habits = emptyList(),
            habitLogs = emptyList(),
            goals = emptyList(),
            tasks = listOf(task),
            events = emptyList(),
            reminders = emptyList(),
            journal = emptyList()
        )

        val exportedCsv = DataIOManager.exportCsvBundle(payload)
        val parsed = DataIOManager.validateAndParseCsv(exportedCsv).second

        assertTrue(exportedCsv.contains("\"'=HYPERLINK"))
        assertEquals(task.title, parsed?.tasks?.single()?.title)
        assertEquals(task.notes, parsed?.tasks?.single()?.notes)
    }

    @Test
    fun p1_importMergeCurrent_rejectsCollidingIdsWithoutOverwritingExistingRecords() = runTest {
        db.dao().insertDataset(DatasetEntity("default", "Default", 1000L, true))
        db.dao().insertTask(
            TaskEntity("t1", "Original User Task", "work", "2027-01-10", "09:00", "High", false, "My notes", "default")
        )

        val importedPayload = DemoPayload(
            areas = emptyList(),
            habits = emptyList(),
            habitLogs = emptyList(),
            goals = emptyList(),
            tasks = listOf(
                Task("t1", "Imported Overwriting Task", "work", "2027-01-11", "10:00", "Low", true, "Overwritten")
            ),
            events = emptyList(),
            reminders = emptyList(),
            journal = emptyList()
        )

        val imported = repository.importPayload(importedPayload, ImportMode.MERGE_CURRENT)

        val taskAfterMerge = db.dao().getTaskById("t1", "default")
        assertFalse(imported)
        assertNotNull(taskAfterMerge)
        assertEquals("Original User Task", taskAfterMerge!!.title)
        assertEquals(1, db.dao().getTasksForDatasetSync("default").size)
    }

    @Test
    fun p1_importReplace_invalidRelationshipDoesNotPartiallyClearDataset() = runTest {
        db.dao().insertDataset(DatasetEntity("default", "Default", 1000L, true))
        db.dao().insertTask(
            TaskEntity("existing_task", "Keep existing task", "work", "2027-01-10", "09:00", "High", false, "", "default")
        )
        val invalidPayload = DemoPayload(
            areas = emptyList(),
            habits = emptyList(),
            habitLogs = emptyList(),
            goals = emptyList(),
            tasks = listOf(Task("replacement_task", "Would replace", "work", "2027-01-11")),
            events = emptyList(),
            reminders = listOf(
                Reminder(
                    id = "invalid_linked_reminder",
                    title = "Invalid reference",
                    taskId = "missing_task"
                )
            ),
            journal = emptyList()
        )

        assertFalse(repository.importPayload(invalidPayload, ImportMode.REPLACE_CURRENT))
        assertEquals("Keep existing task", db.dao().getTaskById("existing_task", "default")?.title)
        assertEquals(null, db.dao().getTaskById("replacement_task", "default"))
    }

    @Test
    fun p1_resetAllData_cancelsScheduledAlarms() = runTest {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val shadowAlarmManager = shadowOf(alarmManager)
        shadowAlarmManager.scheduledAlarms.clear()

        db.dao().insertDataset(DatasetEntity("default", "Default", 1000L, true))
        val futureReminder = Reminder(
            id = "rem_orphan_after_reset",
            title = "Reminder Before Reset",
            time = "15:00",
            date = DateUtils.offsetDate(3),
            repeat = "once",
            enabled = true
        )
        repository.saveReminder(futureReminder)
        assertEquals(1, shadowAlarmManager.scheduledAlarms.size)

        repository.resetAllData()

        assertEquals(0, db.dao().getRemindersForDatasetSync("default").size)
        assertEquals(0, shadowAlarmManager.scheduledAlarms.size)
    }

    @Test
    fun p1_viewModelRenameTag_keepsColorDatasetScoped() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val dsId = "default"
        PreferencesManager(app).currentDatasetId = dsId

        // Seed dataset-scoped tag color
        val dsColorPrefs = app.getSharedPreferences("tag_colors_$dsId", Context.MODE_PRIVATE)
        dsColorPrefs.edit().clear().putLong("focus", 0xFF123456L).commit()
        val globalColorPrefs = app.getSharedPreferences("tag_colors", Context.MODE_PRIVATE)
        globalColorPrefs.edit().clear().commit()

        val vm = LifeMaxxingViewModel(app)
        vm.renameTag("focus", "deepwork")

        assertFalse(dsColorPrefs.contains("focus"))
        assertEquals(0xFF123456L, dsColorPrefs.getLong("deepwork", 0L))
        assertFalse(globalColorPrefs.contains("deepwork"))

        // Cleanup synthetic prefs
        dsColorPrefs.edit().clear().commit()
        globalColorPrefs.edit().clear().commit()
    }

    @Test
    fun p1_deleteCustomSound_clearsActiveCustomSoundUri() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val prefs = PreferencesManager(app)
        val soundsDir = File(app.filesDir, "custom_sounds").apply { mkdirs() }
        val dummyFile = File(soundsDir, "sound_1700000000000_beep.mp3").apply {
            writeBytes(byteArrayOf(1, 2, 3, 4))
        }
        val soundId = "snd_abc123"
        prefs.customSoundsJson = """[{"id":"$soundId","name":"Beep","filePath":"${dummyFile.absolutePath.replace("\\", "\\\\")}","dateAdded":1700000000000}]"""
        prefs.customSoundUri = dummyFile.absolutePath
        prefs.customSoundName = "Beep"

        val vm = LifeMaxxingViewModel(app)
        vm.deleteCustomSound(soundId)

        assertFalse(dummyFile.exists())
        assertEquals("", prefs.customSoundUri)

        // Cleanup synthetic prefs
        prefs.customSoundUri = ""
        prefs.customSoundName = ""
        prefs.customSoundsJson = "[]"
    }
}
