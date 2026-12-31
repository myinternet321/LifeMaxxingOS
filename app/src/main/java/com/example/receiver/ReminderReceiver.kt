package com.example.receiver

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.MediaPlayer
import android.media.Ringtone
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.widget.Toast
import android.database.ContentObserver
import androidx.room.withTransaction
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.example.R
import com.example.MainActivity
import com.example.data.local.AppDatabase
import com.example.data.local.DateUtils
import com.example.data.local.ReminderEntity
import com.example.data.model.ReminderAlertLevel
import com.example.data.preferences.PreferencesManager
import com.example.util.ReminderLifecycleManager
import com.example.util.ReminderScheduler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Calendar

class ReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action

        val reminderId = intent.getStringExtra(EXTRA_REMINDER_ID) ?: return
        val datasetId = intent.getStringExtra(EXTRA_DATASET_ID).orEmpty()
        val title = intent.getStringExtra(EXTRA_REMINDER_TITLE) ?: "LifeMaxxing Reminder"
        val time = intent.getStringExtra(EXTRA_REMINDER_TIME) ?: ""
        val date = intent.getStringExtra(EXTRA_REMINDER_DATE) ?: ""
        val repeat = intent.getStringExtra(EXTRA_REMINDER_REPEAT) ?: "daily"
        val soundUri = intent.getStringExtra(EXTRA_SOUND_URI) ?: ""
        val notes = intent.getStringExtra(EXTRA_NOTES) ?: ""
        val taskId = intent.getStringExtra(EXTRA_TASK_ID) ?: ""
        val goalId = intent.getStringExtra(EXTRA_GOAL_ID) ?: ""
        val cat = intent.getStringExtra(EXTRA_CAT) ?: "mindset"
        val priority = intent.getStringExtra(EXTRA_PRIORITY) ?: "Medium"
        val customDays = intent.getStringExtra(EXTRA_CUSTOM_DAYS) ?: ""
        val scheduledTriggerTime = intent.getLongExtra(EXTRA_SCHEDULED_TRIGGER_TIME, 0L)

        // Instant test notification handler (no DB persistence required)
        if (action == ACTION_TEST_NOTIFICATION || (reminderId == "test_instant" && action != ACTION_DISMISS && action != ACTION_COMPLETE && action != ACTION_SNOOZE)) {
            val prefs = PreferencesManager(context)
            val testTime = if (time.isNotBlank() && time != "NOW") time else DateUtils.nowTime()
            val effectiveSound = if (soundUri.isNotBlank()) soundUri else prefs.customSoundUri
            showNotification(
                context = context,
                reminderId = "test_instant",
                datasetId = PreferencesManager(context).currentDatasetId,
                title = if (title.isNotBlank()) title else "LifeMaxxing Sound & Alarm Test",
                time = testTime,
                targetDate = DateUtils.today(),
                reminderSoundUri = effectiveSound,
                notes = if (notes.isNotBlank()) notes else "Instant test of alert notifications, custom audio, and vibration.",
                taskId = "",
                repeat = "once",
                priority = "Urgent",
                alertLevel = ReminderAlertLevel.NORMAL,
                soundEnabled = true,
                vibrationEnabled = true,
                snoozeEnabled = true,
                vibrationPattern = "Short",
                snoozeDurationMinutes = 5,
                isStale = false
            )
            return
        }

        // Clean up test notifications on user dismiss/complete/snooze without touching DB
        if (reminderId == "test_instant") {
            stopAlarmAudio()
            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.cancel(notificationId(PreferencesManager(context).currentDatasetId, reminderId))
            return
        }
        if (datasetId.isBlank()) return
        if (action == ACTION_TRIGGER_REMINDER &&
            datasetId != PreferencesManager(context).currentDatasetId
        ) return

        when (action) {
            ACTION_DISMISS -> {
                stopAlarmAudio()
                val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                notificationManager.cancel(notificationId(datasetId, reminderId))

                val pendingResult = goAsync()
                CoroutineScope(Dispatchers.IO).launch {
                    try {
                        val db = AppDatabase.getDatabase(context)
                        val result = db.withTransaction {
                            val entity = db.dao().getReminderById(reminderId, datasetId)
                                ?: return@withTransaction null
                            val targetDate = if (date.isNotBlank()) date else DateUtils.today()
                            val domain = entity.toDomain()
                            val updatedDomain = ReminderLifecycleManager.recordOccurrenceAction(
                                reminder = domain,
                                dateStr = targetDate,
                                action = "Dismissed",
                                source = "Notification",
                                details = "Dismissed occurrence for $targetDate from notification"
                            )
                            val updatedEntity = ReminderEntity.fromDomain(updatedDomain, entity.datasetId)
                            db.dao().insertReminder(updatedEntity)
                        }
                    } catch (_: Exception) {} finally {
                        pendingResult.finish()
                    }
                }
            }

            ACTION_UNDO -> {
                stopAlarmAudio()
                val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                notificationManager.cancel(notificationId(datasetId, reminderId))

                val pendingResult = goAsync()
                CoroutineScope(Dispatchers.IO).launch {
                    try {
                        val db = AppDatabase.getDatabase(context)
                        val result = db.withTransaction {
                            val entity = db.dao().getReminderById(reminderId, datasetId)
                                ?: return@withTransaction null
                            val targetDate = if (date.isNotBlank()) date else DateUtils.today()
                            val domain = entity.toDomain()
                            val updatedDomain = ReminderLifecycleManager.recordOccurrenceAction(
                                reminder = domain,
                                dateStr = targetDate,
                                action = "Undo",
                                source = "Notification",
                                details = "Undid occurrence action for $targetDate"
                            )
                            val updatedEntity = ReminderEntity.fromDomain(updatedDomain, entity.datasetId)
                            db.dao().insertReminder(updatedEntity)

                            if (entity.taskId.isNotBlank()) {
                                val task = db.dao().getTaskById(entity.taskId, entity.datasetId)
                                if (task != null && task.done) {
                                    db.dao().insertTask(task.copy(done = false))
                                }
                            }
                            entity to updatedDomain
                        }
                        result?.let { (entity, updatedDomain) ->
                            ReminderScheduler.schedule(context, updatedDomain, entity.datasetId)
                        }

                        withContext(Dispatchers.Main) {
                            Toast.makeText(context, "↩ Undone reminder action for \"$title\"", Toast.LENGTH_SHORT).show()
                        }
                    } catch (_: Exception) {} finally {
                        pendingResult.finish()
                    }
                }
            }

            ACTION_COMPLETE -> {
                stopAlarmAudio()
                val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                notificationManager.cancel(notificationId(datasetId, reminderId))

                val pendingResult = goAsync()
                CoroutineScope(Dispatchers.IO).launch {
                    try {
                        val db = AppDatabase.getDatabase(context)
                        val result = db.withTransaction {
                            val entity = db.dao().getReminderById(reminderId, datasetId)
                                ?: return@withTransaction null
                            val targetDate = if (date.isNotBlank()) date else DateUtils.today()
                            val domain = entity.toDomain()
                            val updatedDomain = ReminderLifecycleManager.recordOccurrenceAction(
                                reminder = domain,
                                dateStr = targetDate,
                                action = "Completed",
                                source = "Notification",
                                details = "Completed occurrence for $targetDate from notification"
                            )
                            val updatedEntity = ReminderEntity.fromDomain(updatedDomain, entity.datasetId)
                            db.dao().insertReminder(updatedEntity)

                            if (domain.repeat.equals("once", ignoreCase = true)) {
                                ReminderScheduler.cancel(context, reminderId, entity.datasetId)
                            } else {
                                ReminderScheduler.schedule(context, updatedDomain, entity.datasetId)
                            }
                        }

                        withContext(Dispatchers.Main) {
                            Toast.makeText(context, "Reminder \"$title\" marked completed!", Toast.LENGTH_SHORT).show()
                        }
                    } catch (_: Exception) {} finally {
                        pendingResult.finish()
                    }
                }
            }

            ACTION_COMPLETE_WITH_TASK -> {
                stopAlarmAudio()
                val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                notificationManager.cancel(notificationId(datasetId, reminderId))

                val pendingResult = goAsync()
                CoroutineScope(Dispatchers.IO).launch {
                    try {
                        val db = AppDatabase.getDatabase(context)
                        val result = db.withTransaction {
                            val entity = db.dao().getReminderById(reminderId, datasetId)
                                ?: return@withTransaction null
                            val targetDate = if (date.isNotBlank()) date else DateUtils.today()
                            val domain = entity.toDomain()
                            val updatedDomain = ReminderLifecycleManager.recordOccurrenceAction(
                                reminder = domain,
                                dateStr = targetDate,
                                action = "Completed",
                                source = "Notification",
                                details = "Completed reminder and linked task from notification for $targetDate"
                            )
                            val updatedEntity = ReminderEntity.fromDomain(updatedDomain, entity.datasetId)
                            db.dao().insertReminder(updatedEntity)

                            if (entity.taskId.isNotBlank()) {
                                val task = db.dao().getTaskById(entity.taskId, entity.datasetId)
                                if (task != null && !task.done) {
                                    db.dao().insertTask(task.copy(done = true))
                                }
                            }
                            entity to (domain to updatedDomain)
                        }
                        result?.let { (entity, reminderUpdate) ->
                            val (domain, updatedDomain) = reminderUpdate
                            if (domain.repeat.equals("once", ignoreCase = true)) {
                                ReminderScheduler.cancel(context, reminderId, entity.datasetId)
                            } else {
                                ReminderScheduler.schedule(context, updatedDomain, entity.datasetId)
                            }
                        }

                        withContext(Dispatchers.Main) {
                            Toast.makeText(context, "Reminder and linked task marked completed!", Toast.LENGTH_SHORT).show()
                        }
                    } catch (_: Exception) {} finally {
                        pendingResult.finish()
                    }
                }
            }

            ACTION_SNOOZE -> {
                stopAlarmAudio()
                val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                notificationManager.cancel(notificationId(datasetId, reminderId))

                val pendingResult = goAsync()
                CoroutineScope(Dispatchers.IO).launch {
                    try {
                        val db = AppDatabase.getDatabase(context)
                        val entity = db.dao().getReminderById(reminderId, datasetId)
                        var snoozeDurationMinutes = 5
                        if (entity != null) {
                            val targetDate = if (date.isNotBlank()) date else DateUtils.today()
                            snoozeDurationMinutes = entity.snoozeDurationMinutes.coerceAtLeast(1)
                            val snoozeDurationMs = snoozeDurationMinutes * 60 * 1000L
                            val snoozedUntil = System.currentTimeMillis() + snoozeDurationMs
                            val updatedDomain = ReminderLifecycleManager.recordOccurrenceAction(
                                reminder = entity.toDomain(),
                                dateStr = targetDate,
                                action = "Snoozed",
                                source = "Notification",
                                details = "Snoozed for $snoozeDurationMinutes minutes",
                                snoozedUntil = snoozedUntil
                            )
                            val updated = ReminderEntity.fromDomain(updatedDomain, entity.datasetId)
                            db.dao().insertReminder(updated)
                            ReminderScheduler.schedule(context, updatedDomain.copy(snoozedUntil = snoozedUntil), entity.datasetId)
                        }

                        withContext(Dispatchers.Main) {
                            Toast.makeText(context, "Snoozed \"$title\" for $snoozeDurationMinutes minutes", Toast.LENGTH_SHORT).show()
                        }
                    } catch (_: Exception) {} finally {
                        pendingResult.finish()
                    }
                }
            }

            ACTION_POSTPONE -> {
                stopAlarmAudio()
                val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                notificationManager.cancel(notificationId(datasetId, reminderId))

                val pendingResult = goAsync()
                CoroutineScope(Dispatchers.IO).launch {
                    try {
                        val db = AppDatabase.getDatabase(context)
                        val entity = db.dao().getReminderById(reminderId, datasetId)
                        if (entity != null) {
                            val cal = Calendar.getInstance()
                            cal.timeInMillis = ReminderLifecycleManager.calculateTriggerTime(entity.time, entity.date)
                            cal.add(Calendar.HOUR_OF_DAY, 1)

                            val newTime = String.format("%02d:%02d", cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE))
                            val newDate = String.format("%04d-%02d-%02d", cal.get(Calendar.YEAR), cal.get(Calendar.MONTH) + 1, cal.get(Calendar.DAY_OF_MONTH))

                            val updatedHistory = ReminderLifecycleManager.appendHistory(
                                entity.historyJson,
                                action = "Rescheduled",
                                source = "Notification",
                                details = "Postponed by 1 hour to $newDate $newTime"
                            )
                            val updated = entity.copy(
                                date = newDate,
                                time = newTime,
                                status = "rescheduled",
                                rescheduledAt = System.currentTimeMillis(),
                                snoozedUntil = 0L,
                                historyJson = updatedHistory
                            )
                            db.dao().insertReminder(updated)
                            ReminderScheduler.schedule(context, updated.toDomain(), entity.datasetId)
                        }

                        withContext(Dispatchers.Main) {
                            Toast.makeText(context, "Postponed \"$title\" by 1 hour", Toast.LENGTH_SHORT).show()
                        }
                    } catch (_: Exception) {} finally {
                        pendingResult.finish()
                    }
                }
            }

            ACTION_SKIP_OCCURRENCE -> {
                stopAlarmAudio()
                val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                notificationManager.cancel(notificationId(datasetId, reminderId))

                val pendingResult = goAsync()
                CoroutineScope(Dispatchers.IO).launch {
                    try {
                        val db = AppDatabase.getDatabase(context)
                        val entity = db.dao().getReminderById(reminderId, datasetId)
                        if (entity != null && !entity.repeat.equals("once", ignoreCase = true)) {
                            val (nextDate, nextTime) = ReminderLifecycleManager.computeNextOccurrence(
                                entity.date,
                                entity.time,
                                entity.repeat,
                                entity.customDaysOfWeek
                            )
                            val updatedHistory = ReminderLifecycleManager.appendHistory(
                                entity.historyJson,
                                action = "Skipped",
                                source = "Notification",
                                details = "Skipped occurrence. Next: $nextDate $nextTime"
                            )
                            val updated = entity.copy(
                                date = nextDate,
                                time = nextTime,
                                status = "scheduled",
                                snoozedUntil = 0L,
                                historyJson = updatedHistory
                            )
                            db.dao().insertReminder(updated)
                            ReminderScheduler.schedule(context, updated.toDomain(), entity.datasetId)

                            withContext(Dispatchers.Main) {
                                Toast.makeText(context, "Skipped occurrence. Next: $nextDate $nextTime", Toast.LENGTH_SHORT).show()
                            }
                        }
                    } catch (_: Exception) {} finally {
                        pendingResult.finish()
                    }
                }
            }

            ACTION_CANCEL -> {
                stopAlarmAudio()
                val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                notificationManager.cancel(notificationId(datasetId, reminderId))

                val pendingResult = goAsync()
                CoroutineScope(Dispatchers.IO).launch {
                    try {
                        val db = AppDatabase.getDatabase(context)
                        val entity = db.dao().getReminderById(reminderId, datasetId)
                        if (entity != null) {
                            val updatedHistory = ReminderLifecycleManager.appendHistory(
                                entity.historyJson,
                                action = "Cancelled",
                                source = "Notification",
                                details = "Cancelled reminder from notification shade"
                            )
                            val updated = entity.copy(
                                status = "cancelled",
                                enabled = false,
                                historyJson = updatedHistory
                            )
                            db.dao().insertReminder(updated)
                            ReminderScheduler.cancel(context, reminderId, entity.datasetId)
                        }

                        withContext(Dispatchers.Main) {
                            Toast.makeText(context, "Reminder \"$title\" cancelled", Toast.LENGTH_SHORT).show()
                        }
                    } catch (_: Exception) {} finally {
                        pendingResult.finish()
                    }
                }
            }

            else -> {
                // Trigger reminder: verify active dataset before firing
                val pendingResult = goAsync()
                CoroutineScope(Dispatchers.IO).launch {
                    try {
                        val db = AppDatabase.getDatabase(context)
                        val entity = db.dao().getReminderById(reminderId, datasetId)
                        val activeDatasetId = PreferencesManager(context).currentDatasetId

                        // Check existence and dataset isolation
                        if (entity != null && entity.datasetId == activeDatasetId && entity.enabled && entity.status != "cancelled") {
                            val today = DateUtils.today()
                            val targetDate = if (date.isNotBlank()) date else today
                            val occurrences = ReminderLifecycleManager.parseOccurrences(entity.occurrencesJson)
                            val occ = occurrences[targetDate]

                            // Prevent duplicate notification:
                            // If occurrence is already completed or dismissed
                            val isAlreadyHandled = occ != null && (occ.status == "completed" || occ.status == "dismissed")
                            // Or if notified very recently (within 60s)
                            val isRecentDuplicate = occ != null && occ.status == "notified" && (System.currentTimeMillis() - occ.updatedAt < 60_000L)

                            if (!isAlreadyHandled && !isRecentDuplicate) {
                                // If once-off and already marked completed, do not trigger
                                if (!entity.repeat.equals("once", ignoreCase = true) || entity.status != "completed") {
                                    // Mark occurrence as notified with timestamp to prevent duplicate notifications
                                    val domain = entity.toDomain()
                                    val updatedDomain = ReminderLifecycleManager.recordOccurrenceAction(
                                        reminder = domain,
                                        dateStr = targetDate,
                                        action = "Notified",
                                        source = "System",
                                        details = "Triggered notification for $targetDate at ${entity.time}"
                                    )
                                    val updatedEntity = ReminderEntity.fromDomain(updatedDomain, entity.datasetId)
                                    db.dao().insertReminder(updatedEntity)

                                    val isStale = scheduledTriggerTime > 0L && (System.currentTimeMillis() - scheduledTriggerTime > 120_000L)

                                    withContext(Dispatchers.Main) {
                                        showNotification(
                                            context = context,
                                            reminderId = reminderId,
                                            datasetId = entity.datasetId,
                                            title = entity.title,
                                            time = entity.time,
                                            targetDate = targetDate,
                                            reminderSoundUri = entity.soundUri,
                                            notes = entity.notes,
                                            taskId = entity.taskId,
                                            repeat = entity.repeat,
                                            priority = entity.priority,
                                            alertLevel = entity.alertLevel,
                                            soundEnabled = entity.soundEnabled,
                                            vibrationEnabled = entity.vibrationEnabled,
                                            snoozeEnabled = entity.snoozeEnabled,
                                            vibrationPattern = entity.vibrationPattern,
                                            snoozeDurationMinutes = entity.snoozeDurationMinutes,
                                            isStale = isStale
                                        )
                                    }

                                    // For recurring reminders, proactively schedule the next future occurrence
                                    if (!entity.repeat.equals("once", ignoreCase = true)) {
                                        ReminderScheduler.schedule(context, updatedDomain, entity.datasetId)
                                    }
                                }
                            }
                        }
                    } catch (_: Exception) {} finally {
                        pendingResult.finish()
                    }
                }
            }
        }
    }

    private fun showNotification(
        context: Context,
        reminderId: String,
        datasetId: String = PreferencesManager(context).currentDatasetId,
        title: String,
        time: String,
        targetDate: String = DateUtils.today(),
        reminderSoundUri: String,
        notes: String,
        taskId: String,
        repeat: String,
        priority: String,
        alertLevel: String = ReminderAlertLevel.NORMAL,
        soundEnabled: Boolean = true,
        vibrationEnabled: Boolean = true,
        snoozeEnabled: Boolean = true,
        vibrationPattern: String = "Short",
        snoozeDurationMinutes: Int = 5,
        isStale: Boolean = false
    ) {
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val prefs = PreferencesManager(context)

        val effectiveSoundUriStr = when {
            reminderSoundUri.isNotBlank() -> reminderSoundUri
            prefs.customSoundUri.isNotBlank() -> prefs.customSoundUri
            else -> ""
        }

        val soundUri: Uri = when {
            effectiveSoundUriStr.isNotBlank() -> {
                if (effectiveSoundUriStr.startsWith("/")) {
                    Uri.parse("file://$effectiveSoundUriStr")
                } else {
                    Uri.parse(effectiveSoundUriStr)
                }
            }
            prefs.reminderSound == "alarm" -> RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
            prefs.reminderSound == "ringtone" -> RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
            else -> RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
        }

        val isHighAlert = alertLevel.equals(ReminderAlertLevel.HIGH_ALERT, ignoreCase = true)
        val channelId = if (isHighAlert) "lifemaxxing_high_alert_reminders_v1" else "lifemaxxing_reminders_clean_v4"
        val channelName = if (isHighAlert) "High Alert Reminders" else "LifeMaxxing Reminders"

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                channelName,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Actionable LifeMaxxing Reminders"
                val shouldVib = vibrationEnabled && prefs.vibrationEnabled
                enableVibration(shouldVib)
                if (shouldVib) {
                    this.vibrationPattern = longArrayOf(0, 350, 150, 350)
                }
                // CRITICAL: Silent notification channel so Android OS NEVER plays default or duplicate chime!
                setSound(null, null)
            }
            notificationManager.createNotificationChannel(channel)
        }

        val notifId = notificationId(datasetId, reminderId)

        // 1. Content tap intent: open app & navigate to reminders
        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra("navigate_to", "reminders")
            putExtra("reminder_id", reminderId)
            putExtra(EXTRA_DATASET_ID, datasetId)
            putExtra(EXTRA_REMINDER_DATE, targetDate)
            if (taskId.isNotBlank()) {
                putExtra("task_id", taskId)
            }
        }
        val openAppPendingIntent = PendingIntent.getActivity(
            context,
            notifId,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // 2. Action: Complete Reminder
        val completeIntent = Intent(context, ReminderReceiver::class.java).apply {
            action = ACTION_COMPLETE
            putExtra(EXTRA_REMINDER_ID, reminderId)
            putExtra(EXTRA_DATASET_ID, datasetId)
            putExtra(EXTRA_REMINDER_TITLE, title)
            putExtra(EXTRA_REMINDER_DATE, targetDate)
        }
        val completePendingIntent = PendingIntent.getBroadcast(
            context,
            actionRequestCode(datasetId, reminderId, "done"),
            completeIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // 3. Action: Snooze
        val snoozePendingIntent = if (snoozeEnabled) {
            val snoozeIntent = Intent(context, ReminderReceiver::class.java).apply {
                action = ACTION_SNOOZE
                putExtra(EXTRA_REMINDER_ID, reminderId)
                putExtra(EXTRA_DATASET_ID, datasetId)
                putExtra(EXTRA_REMINDER_TITLE, title)
                putExtra(EXTRA_REMINDER_DATE, targetDate)
                putExtra(EXTRA_SNOOZE_DURATION, snoozeDurationMinutes)
            }
            PendingIntent.getBroadcast(
                context,
                actionRequestCode(datasetId, reminderId, "snooze"),
                snoozeIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
        } else null

        // 4. Action: Dismiss
        val dismissIntent = Intent(context, ReminderReceiver::class.java).apply {
            action = ACTION_DISMISS
            putExtra(EXTRA_REMINDER_ID, reminderId)
            putExtra(EXTRA_DATASET_ID, datasetId)
            putExtra(EXTRA_REMINDER_DATE, targetDate)
        }
        val dismissPendingIntent = PendingIntent.getBroadcast(
            context,
            actionRequestCode(datasetId, reminderId, "dismiss"),
            dismissIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val priorityPrefix = if (priority.equals("Urgent", ignoreCase = true)) "[Urgent] " else ""
        val titleText = "$priorityPrefix$title"
        val contentText = if (notes.isNotBlank()) notes else ""
        val bodyText = if (notes.isNotBlank()) {
            if (taskId.isNotBlank()) "$notes\n[Linked to Task]" else notes
        } else {
            if (taskId.isNotBlank()) "[Linked to Task]" else ""
        }

        val builder = createBrandedNotification(
            context = context,
            channelId = channelId,
            title = titleText,
            contentText = contentText,
            bodyText = bodyText,
            openAppPendingIntent = openAppPendingIntent,
            dismissPendingIntent = dismissPendingIntent,
            completePendingIntent = completePendingIntent,
            snoozePendingIntent = snoozePendingIntent,
            snoozeDurationMinutes = snoozeDurationMinutes,
            soundUri = soundUri
        )

        // If High Alert, configure Full Screen Intent
        if (isHighAlert) {
            val fullScreenIntent = Intent(context, com.example.ui.screens.FullScreenReminderActivity::class.java).apply {
                putExtra(EXTRA_REMINDER_ID, reminderId)
                putExtra(EXTRA_DATASET_ID, datasetId)
                putExtra(EXTRA_REMINDER_TITLE, title)
                putExtra(EXTRA_REMINDER_TIME, time)
                putExtra(EXTRA_REMINDER_DATE, targetDate)
                putExtra(EXTRA_NOTES, notes)
                putExtra(EXTRA_TASK_ID, taskId)
                putExtra("notification_id", notifId)
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val fullScreenPendingIntent = PendingIntent.getActivity(
                context,
                actionRequestCode(datasetId, reminderId, "fullscreen"),
                fullScreenIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            builder.setFullScreenIntent(fullScreenPendingIntent, true)
            builder.setPriority(NotificationCompat.PRIORITY_MAX)
            builder.setCategory(NotificationCompat.CATEGORY_ALARM)

            if (!isStale) {
                try {
                    context.startActivity(fullScreenIntent)
                } catch (_: Exception) {}
            }
        }

        // If linked to a task, also provide "Done + Task" action
        if (taskId.isNotBlank()) {
            val doneTaskIntent = Intent(context, ReminderReceiver::class.java).apply {
                action = ACTION_COMPLETE_WITH_TASK
                putExtra(EXTRA_REMINDER_ID, reminderId)
                putExtra(EXTRA_DATASET_ID, datasetId)
                putExtra(EXTRA_REMINDER_TITLE, title)
                putExtra(EXTRA_REMINDER_DATE, targetDate)
                putExtra(EXTRA_TASK_ID, taskId)
            }
            val doneTaskPendingIntent = PendingIntent.getBroadcast(
                context,
                actionRequestCode(datasetId, reminderId, "done_task"),
                doneTaskIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            builder.addAction(android.R.drawable.checkbox_on_background, "Complete + Task", doneTaskPendingIntent)
        } else if (!repeat.equals("once", ignoreCase = true)) {
            // Recurring reminder: add Skip Occurrence action
            val skipIntent = Intent(context, ReminderReceiver::class.java).apply {
                action = ACTION_SKIP_OCCURRENCE
                putExtra(EXTRA_REMINDER_ID, reminderId)
                putExtra(EXTRA_DATASET_ID, datasetId)
                putExtra(EXTRA_REMINDER_TITLE, title)
                putExtra(EXTRA_REMINDER_DATE, targetDate)
            }
            val skipPendingIntent = PendingIntent.getBroadcast(
                context,
                actionRequestCode(datasetId, reminderId, "skip"),
                skipIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            builder.addAction(android.R.drawable.ic_media_next, "Skip Occurrence", skipPendingIntent)
        }

        if (!isStale) {
            val shouldPlaySound = soundEnabled
            val shouldVibrate = vibrationEnabled && prefs.vibrationEnabled

            if (shouldVibrate) {
                com.example.util.VibrationHelper.vibratePattern(context, vibrationPattern)
            }
            if (shouldPlaySound) {
                playAlarmAudio(context, soundUri)
            }
        } else {
            val formattedTime = if (prefs.is24HourFormat) time else DateUtils.formatTime12Hour(time)
            builder.setContentText(if (notes.isNotBlank()) notes else "Missed commitment from $formattedTime")
        }

        notificationManager.notify(notifId, builder.build())
    }

    private fun playAlarmAudio(context: Context, soundUri: Uri) {
        synchronized(audioLock) {
            stopAlarmAudio()
            try {
                val appContext = context.applicationContext
                val prefs = PreferencesManager(appContext)
                val durationMs = when (prefs.soundDuration) {
                    "10s" -> 10_000L
                    "30s" -> 30_000L
                    "1m" -> 60_000L
                    "5m" -> 300_000L
                    "loop" -> -1L
                    else -> 30_000L
                }

                val maxVolume = if (prefs.volumeMode == "custom") {
                    (prefs.customVolume / 100f).coerceIn(0.01f, 1.0f)
                } else {
                    1.0f
                }

                // Register system button receiver and volume observer while audio is active
                isAudioPlaying = true
                playbackStartTime = System.currentTimeMillis()
                registerButtonMuteReceiver(appContext)

                val audioManager = appContext.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
                val audioFocusChangeListener = AudioManager.OnAudioFocusChangeListener { focusChange ->
                    if (focusChange == AudioManager.AUDIOFOCUS_LOSS ||
                        focusChange == AudioManager.AUDIOFOCUS_LOSS_TRANSIENT) {
                        stopAlarmAudio()
                    }
                }
                activeAudioFocusChangeListener = audioFocusChangeListener

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && audioManager != null) {
                    val playbackAttributes = AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ALARM)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                    val focusRequest = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT)
                        .setAudioAttributes(playbackAttributes)
                        .setAcceptsDelayedFocusGain(false)
                        .setOnAudioFocusChangeListener(audioFocusChangeListener)
                        .build()
                    activeFocusRequest = focusRequest
                    audioManager.requestAudioFocus(focusRequest)
                } else {
                    @Suppress("DEPRECATION")
                    audioManager?.requestAudioFocus(
                        audioFocusChangeListener,
                        AudioManager.STREAM_ALARM,
                        AudioManager.AUDIOFOCUS_GAIN_TRANSIENT
                    )
                }

                if (soundUri.scheme == "file" || soundUri.path?.startsWith("/") == true || soundUri.toString().startsWith("content://")) {
                    val mp = MediaPlayer().apply {
                        setAudioAttributes(
                            AudioAttributes.Builder()
                                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                                .setUsage(AudioAttributes.USAGE_ALARM)
                                .build()
                        )
                        setDataSource(appContext, soundUri)
                        if (durationMs == -1L) {
                            isLooping = true
                        }
                        setOnCompletionListener {
                            stopAlarmAudio()
                        }
                        setOnErrorListener { _, _, _ ->
                            stopAlarmAudio()
                            true
                        }
                        setVolume(0.0f, 0.0f)
                        prepare()
                        start()
                    }
                    activePlayer = mp
                    val fadeHandler = Handler(Looper.getMainLooper())
                    var step = 0f
                    val fadeRunnable = object : Runnable {
                        override fun run() {
                            try {
                                if (activePlayer == mp && mp.isPlaying) {
                                    step += 0.1f * maxVolume
                                    val vol = minOf(maxVolume, step)
                                    mp.setVolume(vol, vol)
                                    if (vol < maxVolume) {
                                        fadeHandler.postDelayed(this, 150)
                                    }
                                }
                            } catch (_: Exception) {}
                        }
                    }
                    fadeHandler.postDelayed(fadeRunnable, 150)
                } else {
                    val ringtone = RingtoneManager.getRingtone(appContext, soundUri)
                    if (ringtone != null) {
                        ringtone.audioAttributes = AudioAttributes.Builder()
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .setUsage(AudioAttributes.USAGE_ALARM)
                            .build()
                        activeRingtone = ringtone
                        ringtone.play()
                    }
                }

                if (durationMs > 0L) {
                    autoStopRunnable = Runnable { stopAlarmAudio() }
                    mainHandler.postDelayed(autoStopRunnable!!, durationMs)
                }
            } catch (_: Exception) {
                stopAlarmAudio()
            }
        }
    }

    private fun triggerVibration(context: Context) {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vibratorManager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                vibratorManager?.defaultVibrator?.vibrate(
                    VibrationEffect.createWaveform(longArrayOf(0, 350, 150, 350), -1)
                )
            } else {
                @Suppress("DEPRECATION")
                val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
                @Suppress("DEPRECATION")
                vibrator?.vibrate(longArrayOf(0, 350, 150, 350), -1)
            }
        } catch (_: Exception) {}
    }

    companion object {
        const val ACTION_TEST_NOTIFICATION = "com.example.ACTION_TEST_NOTIFICATION"
        const val ACTION_TRIGGER_REMINDER = "com.example.ACTION_TRIGGER_REMINDER"
        const val ACTION_COMPLETE = "com.example.ACTION_REMINDER_COMPLETE"
        const val ACTION_COMPLETE_WITH_TASK = "com.example.ACTION_REMINDER_COMPLETE_WITH_TASK"
        const val ACTION_SNOOZE = "com.example.ACTION_REMINDER_SNOOZE"
        const val ACTION_POSTPONE = "com.example.ACTION_REMINDER_POSTPONE"
        const val ACTION_SKIP_OCCURRENCE = "com.example.ACTION_REMINDER_SKIP_OCCURRENCE"
        const val ACTION_CANCEL = "com.example.ACTION_REMINDER_CANCEL"
        const val ACTION_DISMISS = "com.example.ACTION_REMINDER_DISMISS"
        const val ACTION_UNDO = "com.example.ACTION_REMINDER_UNDO"

        const val EXTRA_REMINDER_ID = "reminder_id"
        const val EXTRA_DATASET_ID = "dataset_id"
        const val EXTRA_REMINDER_TITLE = "reminder_title"
        const val EXTRA_REMINDER_TIME = "reminder_time"
        const val EXTRA_REMINDER_DATE = "reminder_date"
        const val EXTRA_REMINDER_REPEAT = "reminder_repeat"
        const val EXTRA_SOUND_URI = "reminder_sound_uri"
        const val EXTRA_NOTES = "reminder_notes"
        const val EXTRA_TASK_ID = "reminder_task_id"
        const val EXTRA_GOAL_ID = "reminder_goal_id"
        const val EXTRA_CAT = "reminder_cat"
        const val EXTRA_PRIORITY = "reminder_priority"
        const val EXTRA_CUSTOM_DAYS = "reminder_custom_days"
        const val EXTRA_SCHEDULED_TRIGGER_TIME = "reminder_scheduled_trigger_time"
        const val EXTRA_ALERT_LEVEL = "reminder_alert_level"
        const val EXTRA_SOUND_ENABLED = "reminder_sound_enabled"
        const val EXTRA_VIBRATION_ENABLED = "reminder_vibration_enabled"
        const val EXTRA_SNOOZE_ENABLED = "reminder_snooze_enabled"
        const val EXTRA_VIBRATION_PATTERN = "reminder_vibration_pattern"
        const val EXTRA_SNOOZE_DURATION = "reminder_snooze_duration"

        private val audioLock = Any()
        private var activeRingtone: Ringtone? = null
        private var activePlayer: MediaPlayer? = null
        private val mainHandler = Handler(Looper.getMainLooper())
        private var autoStopRunnable: Runnable? = null
        private var buttonMuteReceiver: BroadcastReceiver? = null
        private var volumeObserver: ContentObserver? = null
        private var registeredContext: Context? = null
        private var activeAudioFocusChangeListener: AudioManager.OnAudioFocusChangeListener? = null
        private var activeFocusRequest: Any? = null
        @Volatile
        private var isAudioPlaying = false
        @Volatile
        private var playbackStartTime = 0L

        private fun notificationId(datasetId: String, reminderId: String): Int =
            "$datasetId:$reminderId".hashCode()

        private fun actionRequestCode(datasetId: String, reminderId: String, action: String): Int =
            "$datasetId:$reminderId:$action".hashCode()

        fun cancelNotification(context: Context, datasetId: String, reminderId: String) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.cancel(notificationId(datasetId, reminderId))
        }

        fun isAlarmPlaying(): Boolean {
            synchronized(audioLock) {
                return isAudioPlaying ||
                        (try { activePlayer?.isPlaying == true } catch (_: Exception) { false }) ||
                        (try { activeRingtone?.isPlaying == true } catch (_: Exception) { false })
            }
        }

        private fun registerButtonMuteReceiver(context: Context) {
            try {
                registeredContext = context.applicationContext
                if (buttonMuteReceiver == null) {
                    val receiver = object : BroadcastReceiver() {
                        override fun onReceive(c: Context?, intent: Intent?) {
                            when (intent?.action) {
                                "android.media.VOLUME_CHANGED_ACTION",
                                "android.media.EXTRA_VOLUME_STREAM_TYPE",
                                Intent.ACTION_SCREEN_OFF,
                                Intent.ACTION_CLOSE_SYSTEM_DIALOGS,
                                Intent.ACTION_USER_PRESENT,
                                AudioManager.ACTION_AUDIO_BECOMING_NOISY -> {
                                    stopAlarmAudio()
                                }
                                Intent.ACTION_SCREEN_ON -> {
                                    // Power button pressed to wake dark device while ringing (debounced 600ms)
                                    if (System.currentTimeMillis() - playbackStartTime > 600L) {
                                        stopAlarmAudio()
                                    }
                                }
                            }
                        }
                    }
                    val filter = IntentFilter().apply {
                        addAction("android.media.VOLUME_CHANGED_ACTION")
                        addAction("android.media.EXTRA_VOLUME_STREAM_TYPE")
                        addAction(Intent.ACTION_SCREEN_OFF)
                        addAction(Intent.ACTION_SCREEN_ON)
                        addAction(Intent.ACTION_CLOSE_SYSTEM_DIALOGS)
                        addAction(Intent.ACTION_USER_PRESENT)
                        addAction(AudioManager.ACTION_AUDIO_BECOMING_NOISY)
                    }
                    try {
                        ContextCompat.registerReceiver(
                            context.applicationContext,
                            receiver,
                            filter,
                            ContextCompat.RECEIVER_EXPORTED
                        )
                    } catch (_: Exception) {
                        try {
                            context.applicationContext.registerReceiver(receiver, filter)
                        } catch (_: Exception) {}
                    }
                    buttonMuteReceiver = receiver
                }

                // Register real-time ContentObserver on system volume settings to detect hardware volume buttons
                if (volumeObserver == null) {
                    val observer = object : ContentObserver(mainHandler) {
                        override fun onChange(selfChange: Boolean, uri: Uri?) {
                            super.onChange(selfChange, uri)
                            if (isAlarmPlaying()) {
                                stopAlarmAudio()
                            }
                        }
                    }
                    context.applicationContext.contentResolver.registerContentObserver(
                        android.provider.Settings.System.CONTENT_URI,
                        true,
                        observer
                    )
                    volumeObserver = observer
                }
            } catch (_: Exception) {}
        }

        fun createBrandedNotification(
            context: Context,
            channelId: String,
            title: String,
            contentText: String,
            bodyText: String,
            openAppPendingIntent: PendingIntent,
            dismissPendingIntent: PendingIntent,
            completePendingIntent: PendingIntent,
            snoozePendingIntent: PendingIntent?,
            snoozeDurationMinutes: Int = 5,
            soundUri: Uri?
        ): NotificationCompat.Builder {
            val builder = NotificationCompat.Builder(context, channelId)
                .setSmallIcon(R.drawable.ic_app_logo)
                .setColor(context.getColor(R.color.workspace_accent))
                .setContentTitle(title)
                .setPriority(NotificationCompat.PRIORITY_MAX)
                .setCategory(NotificationCompat.CATEGORY_ALARM)
                .setAutoCancel(true)
                .setOnlyAlertOnce(true)
                .setContentIntent(openAppPendingIntent)
                .setDeleteIntent(dismissPendingIntent)
                .setSound(null) // Controlled exclusively by app's playAlarmAudio
                .addAction(android.R.drawable.checkbox_on_background, "Complete", completePendingIntent)

            if (snoozePendingIntent != null) {
                builder.addAction(android.R.drawable.ic_popup_sync, "Snooze ${snoozeDurationMinutes}m", snoozePendingIntent)
            }

            builder.addAction(android.R.drawable.ic_menu_close_clear_cancel, "Dismiss", dismissPendingIntent)

            val finalBody = if (bodyText.isNotBlank()) bodyText else contentText
            if (finalBody.isNotBlank()) {
                builder.setContentText(finalBody)
                builder.setStyle(
                    NotificationCompat.BigTextStyle()
                        .bigText(finalBody)
                )
            }

            return builder
        }

        fun stopAlarmAudio() {
            synchronized(audioLock) {
                isAudioPlaying = false
                autoStopRunnable?.let { mainHandler.removeCallbacks(it) }
                autoStopRunnable = null

                try {
                    activeRingtone?.let {
                        if (it.isPlaying) it.stop()
                    }
                } catch (_: Exception) {}
                activeRingtone = null

                try {
                    activePlayer?.let {
                        if (it.isPlaying) it.stop()
                        it.release()
                    }
                } catch (_: Exception) {}
                activePlayer = null

                // Cancel ongoing vibration
                try {
                    registeredContext?.let { ctx ->
                        com.example.util.VibrationHelper.cancelVibration(ctx)
                    }
                } catch (_: Exception) {}

                // Unregister volume observer
                try {
                    volumeObserver?.let {
                        registeredContext?.contentResolver?.unregisterContentObserver(it)
                    }
                } catch (_: Exception) {}
                volumeObserver = null

                // Unregister mute receiver
                try {
                    buttonMuteReceiver?.let {
                        registeredContext?.unregisterReceiver(it)
                    }
                } catch (_: Exception) {}
                buttonMuteReceiver = null

                // Abandon audio focus
                try {
                    registeredContext?.let { ctx ->
                        val audioManager = ctx.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && activeFocusRequest is AudioFocusRequest) {
                            audioManager?.abandonAudioFocusRequest(activeFocusRequest as AudioFocusRequest)
                        } else if (activeAudioFocusChangeListener != null) {
                            @Suppress("DEPRECATION")
                            audioManager?.abandonAudioFocus(activeAudioFocusChangeListener)
                        }
                    }
                } catch (_: Exception) {}
                activeFocusRequest = null
                activeAudioFocusChangeListener = null
                registeredContext = null
            }
        }
    }
}
