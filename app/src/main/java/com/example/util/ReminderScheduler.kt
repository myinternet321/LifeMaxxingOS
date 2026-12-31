package com.example.util

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import com.example.data.local.AppDatabase
import com.example.data.model.Reminder
import com.example.data.preferences.PreferencesManager
import com.example.receiver.ReminderReceiver
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Calendar

object ReminderScheduler {

    fun schedule(
        context: Context,
        reminder: Reminder,
        datasetId: String = PreferencesManager(context).currentDatasetId
    ) {
        if (!reminder.enabled || reminder.status.equals("cancelled", ignoreCase = true) || reminder.status.equals("paused", ignoreCase = true) || (reminder.status.equals("completed", ignoreCase = true) && reminder.repeat.equals("once", ignoreCase = true))) {
            cancel(context, reminder.id, datasetId)
            return
        }
        if (datasetId != PreferencesManager(context).currentDatasetId) return

        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return

        val now = System.currentTimeMillis()
        val (triggerAtMillis, scheduledDateStr, scheduledTimeStr) = if (reminder.status.equals("snoozed", ignoreCase = true) && reminder.snoozedUntil > now + 1000L) {
            val sdf = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US)
            val timeSdf = java.text.SimpleDateFormat("HH:mm", java.util.Locale.US)
            Triple(reminder.snoozedUntil, sdf.format(java.util.Date(reminder.snoozedUntil)), timeSdf.format(java.util.Date(reminder.snoozedUntil)))
        } else {
            val nextOcc = ReminderLifecycleManager.getNextFutureOccurrence(reminder, com.example.data.local.DateUtils.today(), now)
            if (nextOcc != null) {
                val occTrigger = ReminderLifecycleManager.calculateTriggerTime(nextOcc.time, nextOcc.date)
                Triple(occTrigger, nextOcc.date, nextOcc.time)
            } else {
                val (fallbackTrigger, fallbackDate) = calculateTriggerTimeAndDate(
                    timeStr = reminder.time,
                    dateStr = reminder.date,
                    repeat = reminder.repeat,
                    customDaysOfWeek = reminder.customDaysOfWeek
                )
                Triple(fallbackTrigger, fallbackDate, reminder.time)
            }
        }

        // CRITICAL: Reminders must NEVER trigger merely when app opens, refreshes, or reschedules!
        // If trigger time is not strictly in the future (or within 1 sec of now), do NOT schedule with AlarmManager.
        if (triggerAtMillis <= now + 1000L) {
            cancel(context, reminder.id, datasetId)
            return
        }

        val intent = Intent(context, ReminderReceiver::class.java).apply {
            action = ReminderReceiver.ACTION_TRIGGER_REMINDER
            data = reminderUri(datasetId, reminder.id)
            putExtra(ReminderReceiver.EXTRA_REMINDER_ID, reminder.id)
            putExtra(ReminderReceiver.EXTRA_DATASET_ID, datasetId)
            putExtra(ReminderReceiver.EXTRA_REMINDER_TITLE, reminder.title)
            putExtra(ReminderReceiver.EXTRA_REMINDER_TIME, scheduledTimeStr)
            putExtra(ReminderReceiver.EXTRA_REMINDER_DATE, scheduledDateStr)
            putExtra(ReminderReceiver.EXTRA_REMINDER_REPEAT, reminder.repeat)
            putExtra(ReminderReceiver.EXTRA_SOUND_URI, reminder.soundUri)
            putExtra(ReminderReceiver.EXTRA_NOTES, reminder.notes)
            putExtra(ReminderReceiver.EXTRA_TASK_ID, reminder.taskId)
            putExtra(ReminderReceiver.EXTRA_GOAL_ID, reminder.goalId)
            putExtra(ReminderReceiver.EXTRA_CAT, reminder.cat)
            putExtra(ReminderReceiver.EXTRA_PRIORITY, reminder.priority)
            putExtra(ReminderReceiver.EXTRA_CUSTOM_DAYS, reminder.customDaysOfWeek)
            putExtra(ReminderReceiver.EXTRA_SCHEDULED_TRIGGER_TIME, triggerAtMillis)
            putExtra(ReminderReceiver.EXTRA_ALERT_LEVEL, reminder.alertLevel)
            putExtra(ReminderReceiver.EXTRA_SOUND_ENABLED, reminder.soundEnabled)
            putExtra(ReminderReceiver.EXTRA_VIBRATION_ENABLED, reminder.vibrationEnabled)
            putExtra(ReminderReceiver.EXTRA_SNOOZE_ENABLED, reminder.snoozeEnabled)
            putExtra(ReminderReceiver.EXTRA_VIBRATION_PATTERN, reminder.vibrationPattern)
            putExtra(ReminderReceiver.EXTRA_SNOOZE_DURATION, reminder.snoozeDurationMinutes)
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (alarmManager.canScheduleExactAlarms()) {
                    alarmManager.setExactAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        triggerAtMillis,
                        pendingIntent
                    )
                } else {
                    alarmManager.setAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        triggerAtMillis,
                        pendingIntent
                    )
                }
            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerAtMillis,
                    pendingIntent
                )
            } else {
                alarmManager.setExact(
                    AlarmManager.RTC_WAKEUP,
                    triggerAtMillis,
                    pendingIntent
                )
            }
        } catch (_: SecurityException) {
            alarmManager.set(
                AlarmManager.RTC_WAKEUP,
                triggerAtMillis,
                pendingIntent
            )
        }
    }

    fun cancel(context: Context, reminderId: String) {
        cancel(context, reminderId, PreferencesManager(context).currentDatasetId)
    }

    fun cancel(context: Context, reminderId: String, datasetId: String) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            action = ReminderReceiver.ACTION_TRIGGER_REMINDER
            data = reminderUri(datasetId, reminderId)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pendingIntent)
    }

    fun cancelAllForList(
        context: Context,
        reminderIds: List<String>,
        datasetId: String = PreferencesManager(context).currentDatasetId
    ) {
        for (id in reminderIds) {
            cancel(context, id, datasetId)
        }
    }

    private fun reminderUri(datasetId: String, reminderId: String): Uri =
        Uri.Builder()
            .scheme("lifemaxxing")
            .authority("reminder")
            .appendPath(datasetId)
            .appendPath(reminderId)
            .build()

    suspend fun rescheduleForDataset(context: Context, datasetId: String) = withContext(Dispatchers.IO) {
        val db = AppDatabase.getDatabase(context)
        val list = db.dao().getRemindersForDatasetSync(datasetId)
        for (entity in list) {
            val domain = entity.toDomain()
            if (domain.enabled && domain.status != "cancelled" && domain.status != "paused" && (domain.repeat != "once" || domain.status != "completed")) {
                schedule(context, domain, datasetId)
            }
        }
    }

    suspend fun rescheduleAll(context: Context) {
        val prefs = PreferencesManager(context)
        rescheduleForDataset(context, prefs.currentDatasetId)
    }

    fun calculateTriggerTime(
        timeStr: String,
        dateStr: String,
        repeat: String,
        customDaysOfWeek: String = ""
    ): Long {
        return calculateTriggerTimeAndDate(timeStr, dateStr, repeat, customDaysOfWeek).first
    }

    fun calculateTriggerTimeAndDate(
        timeStr: String,
        dateStr: String,
        repeat: String,
        customDaysOfWeek: String = ""
    ): Pair<Long, String> {
        val normalized = com.example.data.local.DateUtils.normalizeTime(timeStr)
        val parts = normalized.split(":").mapNotNull { it.trim().toIntOrNull() }
        val hour = if (parts.isNotEmpty()) parts[0] else 19
        val minute = if (parts.size > 1) parts[1] else 0

        val calendar = Calendar.getInstance()

        if (dateStr.isNotBlank() && dateStr.contains("-")) {
            val dateParts = dateStr.split("-").mapNotNull { it.trim().toIntOrNull() }
            if (dateParts.size >= 3) {
                calendar.set(Calendar.YEAR, dateParts[0])
                calendar.set(Calendar.MONTH, dateParts[1] - 1)
                calendar.set(Calendar.DAY_OF_MONTH, dateParts[2])
            }
        }

        calendar.set(Calendar.HOUR_OF_DAY, hour)
        calendar.set(Calendar.MINUTE, minute)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)

        val now = System.currentTimeMillis()

        val originalDayOfMonth = if (dateStr.isNotBlank() && dateStr.contains("-")) {
            val dp = dateStr.split("-").mapNotNull { it.trim().toIntOrNull() }
            if (dp.size >= 3) dp[2] else calendar.get(Calendar.DAY_OF_MONTH)
        } else {
            calendar.get(Calendar.DAY_OF_MONTH)
        }

        val baseDateMillis = calendar.timeInMillis

        when (repeat.lowercase()) {
            "once" -> {
                // Return exact calendar time and date
            }
            "daily" -> {
                while (calendar.timeInMillis <= now) {
                    calendar.add(Calendar.DAY_OF_YEAR, 1)
                }
            }
            "weekdays" -> {
                while (calendar.timeInMillis <= now ||
                    calendar.get(Calendar.DAY_OF_WEEK) == Calendar.SATURDAY ||
                    calendar.get(Calendar.DAY_OF_WEEK) == Calendar.SUNDAY
                ) {
                    calendar.add(Calendar.DAY_OF_YEAR, 1)
                }
            }
            "weekends" -> {
                while (calendar.timeInMillis <= now ||
                    (calendar.get(Calendar.DAY_OF_WEEK) != Calendar.SATURDAY &&
                     calendar.get(Calendar.DAY_OF_WEEK) != Calendar.SUNDAY)
                ) {
                    calendar.add(Calendar.DAY_OF_YEAR, 1)
                }
            }
            "weekly" -> {
                while (calendar.timeInMillis <= now) {
                    calendar.add(Calendar.WEEK_OF_YEAR, 1)
                }
            }
            "biweekly", "every_2_weeks" -> {
                while (calendar.timeInMillis <= now) {
                    calendar.add(Calendar.DAY_OF_YEAR, 14)
                }
            }
            "monthly" -> {
                var monthOffset = 0
                val startYear = calendar.get(Calendar.YEAR)
                val startMonth = calendar.get(Calendar.MONTH)
                while (calendar.timeInMillis <= now) {
                    monthOffset++
                    calendar.set(Calendar.YEAR, startYear)
                    calendar.set(Calendar.MONTH, startMonth + monthOffset)
                    val maxDay = calendar.getActualMaximum(Calendar.DAY_OF_MONTH)
                    calendar.set(Calendar.DAY_OF_MONTH, originalDayOfMonth.coerceAtMost(maxDay))
                }
            }
            "yearly" -> {
                while (calendar.timeInMillis <= now) {
                    calendar.add(Calendar.YEAR, 1)
                }
            }
            "custom" -> {
                val targetDays = ReminderLifecycleManager.parseDaysOfWeek(customDaysOfWeek)
                if (targetDays.isNotEmpty()) {
                    var count = 0
                    while (calendar.timeInMillis <= now || !targetDays.contains(getIsoDayOfWeek(calendar))) {
                        calendar.add(Calendar.DAY_OF_YEAR, 1)
                        count++
                        if (count > 365) break
                    }
                } else {
                    while (calendar.timeInMillis <= now) {
                        calendar.add(Calendar.DAY_OF_YEAR, 1)
                    }
                }
            }
            else -> {
                while (calendar.timeInMillis <= now) {
                    calendar.add(Calendar.DAY_OF_YEAR, 1)
                }
            }
        }

        val sdf = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US)
        val formattedDate = sdf.format(calendar.time)
        return Pair(calendar.timeInMillis, formattedDate)
    }

    private fun getIsoDayOfWeek(cal: Calendar): Int {
        return when (cal.get(Calendar.DAY_OF_WEEK)) {
            Calendar.MONDAY -> 1
            Calendar.TUESDAY -> 2
            Calendar.WEDNESDAY -> 3
            Calendar.THURSDAY -> 4
            Calendar.FRIDAY -> 5
            Calendar.SATURDAY -> 6
            Calendar.SUNDAY -> 7
            else -> 1
        }
    }
}
