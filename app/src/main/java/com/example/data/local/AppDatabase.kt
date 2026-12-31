package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        DatasetEntity::class,
        AreaEntity::class,
        TaskEntity::class,
        HabitEntity::class,
        HabitLogEntity::class,
        GoalEntity::class,
        EventEntity::class,
        ReminderEntity::class,
        JournalEntity::class
    ],
    version = 16,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun dao(): LifeMaxxingDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE reminders ADD COLUMN soundUri TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE reminders ADD COLUMN soundName TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE reminders ADD COLUMN notes TEXT NOT NULL DEFAULT ''")
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS datasets (" +
                            "id TEXT PRIMARY KEY NOT NULL, " +
                            "name TEXT NOT NULL, " +
                            "createdAt INTEGER NOT NULL, " +
                            "isDefault INTEGER NOT NULL, " +
                            "description TEXT NOT NULL DEFAULT ''" +
                            ")"
                )
                db.execSQL("ALTER TABLE areas ADD COLUMN datasetId TEXT NOT NULL DEFAULT 'default'")
                db.execSQL("ALTER TABLE tasks ADD COLUMN datasetId TEXT NOT NULL DEFAULT 'default'")
                db.execSQL("ALTER TABLE habits ADD COLUMN datasetId TEXT NOT NULL DEFAULT 'default'")
                db.execSQL("ALTER TABLE habit_logs ADD COLUMN datasetId TEXT NOT NULL DEFAULT 'default'")
                db.execSQL("ALTER TABLE goals ADD COLUMN datasetId TEXT NOT NULL DEFAULT 'default'")
                db.execSQL("ALTER TABLE events ADD COLUMN datasetId TEXT NOT NULL DEFAULT 'default'")
                db.execSQL("ALTER TABLE reminders ADD COLUMN datasetId TEXT NOT NULL DEFAULT 'default'")
                db.execSQL("ALTER TABLE journal ADD COLUMN datasetId TEXT NOT NULL DEFAULT 'default'")
                db.execSQL("INSERT OR IGNORE INTO datasets (id, name, createdAt, isDefault, description) VALUES ('default', 'My Life (Default)', ${System.currentTimeMillis()}, 1, 'Primary active workspace')")
            }
        }

        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE datasets ADD COLUMN lastModified INTEGER NOT NULL DEFAULT 0")
            }
        }

        val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE reminders ADD COLUMN status TEXT NOT NULL DEFAULT 'scheduled'")
                db.execSQL("ALTER TABLE reminders ADD COLUMN priority TEXT NOT NULL DEFAULT 'Medium'")
                db.execSQL("ALTER TABLE reminders ADD COLUMN cat TEXT NOT NULL DEFAULT 'mindset'")
                db.execSQL("ALTER TABLE reminders ADD COLUMN taskId TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE reminders ADD COLUMN goalId TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE reminders ADD COLUMN projectId TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE reminders ADD COLUMN source TEXT NOT NULL DEFAULT 'Direct'")
                db.execSQL("ALTER TABLE reminders ADD COLUMN createdAt INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE reminders ADD COLUMN completedAt INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE reminders ADD COLUMN missedAt INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE reminders ADD COLUMN snoozedUntil INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE reminders ADD COLUMN rescheduledAt INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE reminders ADD COLUMN commentsJson TEXT NOT NULL DEFAULT '[]'")
                db.execSQL("ALTER TABLE reminders ADD COLUMN historyJson TEXT NOT NULL DEFAULT '[]'")
                db.execSQL("ALTER TABLE reminders ADD COLUMN customDaysOfWeek TEXT NOT NULL DEFAULT ''")
            }
        }

        val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) = Unit
        }

        val MIGRATION_6_7 = object : Migration(6, 7) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE reminders ADD COLUMN occurrencesJson TEXT NOT NULL DEFAULT '[]'")
            }
        }

        val MIGRATION_7_8 = object : Migration(7, 8) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE tasks ADD COLUMN createdAt INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE habits ADD COLUMN createdAt INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE goals ADD COLUMN createdAt INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE events ADD COLUMN createdAt INTEGER NOT NULL DEFAULT 0")
            }
        }

        val MIGRATION_8_9 = object : Migration(8, 9) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE journal ADD COLUMN createdAt INTEGER NOT NULL DEFAULT 0")
            }
        }

        val MIGRATION_9_10 = object : Migration(9, 10) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE reminders ADD COLUMN notificationType TEXT NOT NULL DEFAULT 'sound_and_vibration'")
                db.execSQL("ALTER TABLE reminders ADD COLUMN alertLevel TEXT NOT NULL DEFAULT 'normal'")
            }
        }

        val MIGRATION_10_11 = object : Migration(10, 11) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE reminders ADD COLUMN soundEnabled INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE reminders ADD COLUMN vibrationEnabled INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE reminders ADD COLUMN snoozeEnabled INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE reminders ADD COLUMN vibrationPattern TEXT NOT NULL DEFAULT 'Short'")
                db.execSQL("ALTER TABLE reminders ADD COLUMN snoozeDurationMinutes INTEGER NOT NULL DEFAULT 5")
            }
        }

        val MIGRATION_11_12 = object : Migration(11, 12) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `reminders_new` (" +
                            "`id` TEXT NOT NULL, `title` TEXT NOT NULL, `time` TEXT NOT NULL, `date` TEXT NOT NULL, " +
                            "`repeat` TEXT NOT NULL, `enabled` INTEGER NOT NULL, `soundUri` TEXT NOT NULL DEFAULT '', " +
                            "`soundName` TEXT NOT NULL DEFAULT '', `notes` TEXT NOT NULL DEFAULT '', " +
                            "`datasetId` TEXT NOT NULL DEFAULT 'default', `status` TEXT NOT NULL DEFAULT 'scheduled', " +
                            "`priority` TEXT NOT NULL DEFAULT 'Medium', `cat` TEXT NOT NULL DEFAULT 'mindset', " +
                            "`taskId` TEXT NOT NULL DEFAULT '', `goalId` TEXT NOT NULL DEFAULT '', " +
                            "`projectId` TEXT NOT NULL DEFAULT '', `source` TEXT NOT NULL DEFAULT 'Direct', " +
                            "`createdAt` INTEGER NOT NULL DEFAULT 0, `completedAt` INTEGER NOT NULL DEFAULT 0, " +
                            "`missedAt` INTEGER NOT NULL DEFAULT 0, `snoozedUntil` INTEGER NOT NULL DEFAULT 0, " +
                            "`rescheduledAt` INTEGER NOT NULL DEFAULT 0, `commentsJson` TEXT NOT NULL DEFAULT '[]', " +
                            "`historyJson` TEXT NOT NULL DEFAULT '[]', `customDaysOfWeek` TEXT NOT NULL DEFAULT '', " +
                            "`occurrencesJson` TEXT NOT NULL DEFAULT '[]', `alertLevel` TEXT NOT NULL DEFAULT 'normal', " +
                            "`soundEnabled` INTEGER NOT NULL DEFAULT 1, `vibrationEnabled` INTEGER NOT NULL DEFAULT 1, " +
                            "`snoozeEnabled` INTEGER NOT NULL DEFAULT 1, `vibrationPattern` TEXT NOT NULL DEFAULT 'Short', " +
                            "`snoozeDurationMinutes` INTEGER NOT NULL DEFAULT 5, PRIMARY KEY(`id`, `datasetId`))"
                )
                db.execSQL(
                    "INSERT INTO `reminders_new` (" +
                            "`id`, `title`, `time`, `date`, `repeat`, `enabled`, `soundUri`, `soundName`, `notes`, " +
                            "`datasetId`, `status`, `priority`, `cat`, `taskId`, `goalId`, `projectId`, `source`, " +
                            "`createdAt`, `completedAt`, `missedAt`, `snoozedUntil`, `rescheduledAt`, `commentsJson`, " +
                            "`historyJson`, `customDaysOfWeek`, `occurrencesJson`, `alertLevel`, `soundEnabled`, " +
                            "`vibrationEnabled`, `snoozeEnabled`, `vibrationPattern`, `snoozeDurationMinutes`) " +
                            "SELECT " +
                            "`id`, `title`, `time`, `date`, `repeat`, `enabled`, `soundUri`, `soundName`, `notes`, " +
                            "`datasetId`, `status`, `priority`, `cat`, `taskId`, `goalId`, `projectId`, `source`, " +
                            "`createdAt`, `completedAt`, `missedAt`, `snoozedUntil`, `rescheduledAt`, `commentsJson`, " +
                            "`historyJson`, `customDaysOfWeek`, `occurrencesJson`, `alertLevel`, `soundEnabled`, " +
                            "`vibrationEnabled`, `snoozeEnabled`, `vibrationPattern`, `snoozeDurationMinutes` " +
                            "FROM `reminders`"
                )
                db.execSQL("DROP TABLE `reminders`")
                db.execSQL("ALTER TABLE `reminders_new` RENAME TO `reminders`")
            }
        }

        val MIGRATION_12_13 = object : Migration(12, 13) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE tasks ADD COLUMN hashtags TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE habits ADD COLUMN hashtags TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE goals ADD COLUMN hashtags TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE events ADD COLUMN hashtags TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE reminders ADD COLUMN hashtags TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE journal ADD COLUMN hashtags TEXT NOT NULL DEFAULT ''")
            }
        }

        val MIGRATION_13_14 = object : Migration(13, 14) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE journal ADD COLUMN title TEXT NOT NULL DEFAULT ''")
            }
        }

        val MIGRATION_14_15 = object : Migration(14, 15) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE journal ADD COLUMN updatedAt INTEGER NOT NULL DEFAULT 0")
            }
        }

        val MIGRATION_15_16 = object : Migration(15, 16) {
            override fun migrate(db: SupportSQLiteDatabase) {
                val tables = listOf(
                    Triple(
                        "areas",
                        "id TEXT NOT NULL, name TEXT NOT NULL, icon TEXT NOT NULL, weight INTEGER NOT NULL, active INTEGER NOT NULL, datasetId TEXT NOT NULL DEFAULT 'default'",
                        "id, name, icon, weight, active, datasetId"
                    ),
                    Triple(
                        "tasks",
                        "id TEXT NOT NULL, title TEXT NOT NULL, cat TEXT NOT NULL, date TEXT NOT NULL, time TEXT NOT NULL, priority TEXT NOT NULL, done INTEGER NOT NULL, notes TEXT NOT NULL, datasetId TEXT NOT NULL DEFAULT 'default', createdAt INTEGER NOT NULL DEFAULT 0, hashtags TEXT NOT NULL DEFAULT ''",
                        "id, title, cat, date, time, priority, done, notes, datasetId, createdAt, hashtags"
                    ),
                    Triple(
                        "habits",
                        "id TEXT NOT NULL, name TEXT NOT NULL, cat TEXT NOT NULL, target INTEGER NOT NULL, unit TEXT NOT NULL, active INTEGER NOT NULL, datasetId TEXT NOT NULL DEFAULT 'default', createdAt INTEGER NOT NULL DEFAULT 0, hashtags TEXT NOT NULL DEFAULT ''",
                        "id, name, cat, target, unit, active, datasetId, createdAt, hashtags"
                    ),
                    Triple(
                        "habit_logs",
                        "id TEXT NOT NULL, habitId TEXT NOT NULL, date TEXT NOT NULL, datasetId TEXT NOT NULL DEFAULT 'default'",
                        "id, habitId, date, datasetId"
                    ),
                    Triple(
                        "goals",
                        "id TEXT NOT NULL, title TEXT NOT NULL, cat TEXT NOT NULL, progress INTEGER NOT NULL, importance INTEGER NOT NULL, weeklyHours REAL NOT NULL, deadline TEXT NOT NULL, status TEXT NOT NULL, notes TEXT NOT NULL, datasetId TEXT NOT NULL DEFAULT 'default', createdAt INTEGER NOT NULL DEFAULT 0, hashtags TEXT NOT NULL DEFAULT ''",
                        "id, title, cat, progress, importance, weeklyHours, deadline, status, notes, datasetId, createdAt, hashtags"
                    ),
                    Triple(
                        "events",
                        "id TEXT NOT NULL, title TEXT NOT NULL, cat TEXT NOT NULL, date TEXT NOT NULL, start TEXT NOT NULL, end TEXT NOT NULL, notes TEXT NOT NULL, datasetId TEXT NOT NULL DEFAULT 'default', createdAt INTEGER NOT NULL DEFAULT 0, hashtags TEXT NOT NULL DEFAULT ''",
                        "id, title, cat, date, start, end, notes, datasetId, createdAt, hashtags"
                    ),
                    Triple(
                        "reminders",
                        "id TEXT NOT NULL, title TEXT NOT NULL, time TEXT NOT NULL, date TEXT NOT NULL, `repeat` TEXT NOT NULL, enabled INTEGER NOT NULL, soundUri TEXT NOT NULL DEFAULT '', soundName TEXT NOT NULL DEFAULT '', notes TEXT NOT NULL DEFAULT '', datasetId TEXT NOT NULL DEFAULT 'default', status TEXT NOT NULL DEFAULT 'scheduled', priority TEXT NOT NULL DEFAULT 'Medium', cat TEXT NOT NULL DEFAULT 'mindset', taskId TEXT NOT NULL DEFAULT '', goalId TEXT NOT NULL DEFAULT '', projectId TEXT NOT NULL DEFAULT '', source TEXT NOT NULL DEFAULT 'Direct', createdAt INTEGER NOT NULL DEFAULT 0, completedAt INTEGER NOT NULL DEFAULT 0, missedAt INTEGER NOT NULL DEFAULT 0, snoozedUntil INTEGER NOT NULL DEFAULT 0, rescheduledAt INTEGER NOT NULL DEFAULT 0, commentsJson TEXT NOT NULL DEFAULT '[]', historyJson TEXT NOT NULL DEFAULT '[]', customDaysOfWeek TEXT NOT NULL DEFAULT '', occurrencesJson TEXT NOT NULL DEFAULT '[]', alertLevel TEXT NOT NULL DEFAULT 'normal', soundEnabled INTEGER NOT NULL DEFAULT 1, vibrationEnabled INTEGER NOT NULL DEFAULT 1, snoozeEnabled INTEGER NOT NULL DEFAULT 1, vibrationPattern TEXT NOT NULL DEFAULT 'Short', snoozeDurationMinutes INTEGER NOT NULL DEFAULT 5, hashtags TEXT NOT NULL DEFAULT ''",
                        "id, title, time, date, `repeat`, enabled, soundUri, soundName, notes, datasetId, status, priority, cat, taskId, goalId, projectId, source, createdAt, completedAt, missedAt, snoozedUntil, rescheduledAt, commentsJson, historyJson, customDaysOfWeek, occurrencesJson, alertLevel, soundEnabled, vibrationEnabled, snoozeEnabled, vibrationPattern, snoozeDurationMinutes, hashtags"
                    ),
                    Triple(
                        "journal",
                        "id TEXT NOT NULL, date TEXT NOT NULL, text TEXT NOT NULL, createdAt INTEGER NOT NULL, datasetId TEXT NOT NULL DEFAULT 'default', hashtags TEXT NOT NULL DEFAULT '', title TEXT NOT NULL DEFAULT '', updatedAt INTEGER NOT NULL DEFAULT 0",
                        "id, date, text, createdAt, datasetId, hashtags, title, updatedAt"
                    )
                )
                tables.forEach { (table, columns, selectedColumns) ->
                    val replacement = "${table}_migration_16"
                    db.execSQL(
                        "CREATE TABLE `$replacement` ($columns, PRIMARY KEY(`id`, `datasetId`))"
                    )
                    db.execSQL(
                        "INSERT INTO `$replacement` ($selectedColumns) SELECT $selectedColumns FROM `$table`"
                    )
                    db.execSQL("DROP TABLE `$table`")
                    db.execSQL("ALTER TABLE `$replacement` RENAME TO `$table`")
                }
            }
        }

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "lifemaxxing_database"
                )
                    .addMigrations(
                        MIGRATION_1_2,
                        MIGRATION_2_3,
                        MIGRATION_3_4,
                        MIGRATION_4_5,
                        MIGRATION_5_6,
                        MIGRATION_6_7,
                        MIGRATION_7_8,
                        MIGRATION_8_9,
                        MIGRATION_9_10,
                        MIGRATION_10_11,
                        MIGRATION_11_12,
                        MIGRATION_12_13,
                        MIGRATION_13_14,
                        MIGRATION_14_15,
                        MIGRATION_15_16
                    )
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
