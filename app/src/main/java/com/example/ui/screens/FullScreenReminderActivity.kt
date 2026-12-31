package com.example.ui.screens

import android.app.KeyguardManager
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import android.os.Bundle
import android.annotation.SuppressLint
import androidx.lifecycle.lifecycleScope
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.room.withTransaction
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Snooze
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.local.AppDatabase
import com.example.data.local.DateUtils
import com.example.data.local.ReminderEntity
import com.example.receiver.ReminderReceiver
import com.example.ui.theme.LifeMaxxingTheme
import com.example.ui.components.AppPrimaryButton
import com.example.ui.components.AppOutlinedButton
import com.example.ui.components.AppSecondaryButton
import com.example.ui.theme.formatTime
import com.example.util.ReminderLifecycleManager
import com.example.util.ReminderScheduler
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class FullScreenReminderActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Wake screen and show over keyguard
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
            val keyguardManager = getSystemService(Context.KEYGUARD_SERVICE) as? KeyguardManager
            keyguardManager?.requestDismissKeyguard(this, null)
        } else {
            @Suppress("DEPRECATION")
            window.addFlags(
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                        WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD or
                        WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON or
                        WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
            )
        }

        val reminderId = intent.getStringExtra(ReminderReceiver.EXTRA_REMINDER_ID) ?: ""
        val datasetId = intent.getStringExtra(ReminderReceiver.EXTRA_DATASET_ID).orEmpty()
        val title = intent.getStringExtra(ReminderReceiver.EXTRA_REMINDER_TITLE) ?: "Reminder"
        val time = intent.getStringExtra(ReminderReceiver.EXTRA_REMINDER_TIME) ?: ""
        val date = intent.getStringExtra(ReminderReceiver.EXTRA_REMINDER_DATE) ?: DateUtils.today()
        val notes = intent.getStringExtra(ReminderReceiver.EXTRA_NOTES) ?: ""
        val taskId = intent.getStringExtra(ReminderReceiver.EXTRA_TASK_ID) ?: ""
        val snoozeDurationMinutes = intent.getIntExtra(ReminderReceiver.EXTRA_SNOOZE_DURATION, 5).coerceAtLeast(1)
        val notifId = intent.getIntExtra("notification_id", reminderId.hashCode())

        setContent {
            LifeMaxxingTheme(darkTheme = true) {
                FullScreenReminderContent(
                    title = title,
                    time = time,
                    date = date,
                    notes = notes,
                    taskId = taskId,
                    snoozeDurationMinutes = snoozeDurationMinutes,
                    onDone = {
                        handleDone(reminderId, datasetId, date, taskId, notifId)
                    },
                    onSnooze = {
                        handleSnooze(reminderId, datasetId, date, snoozeDurationMinutes, notifId)
                    },
                    onDismiss = {
                        handleDismiss(reminderId, datasetId, date, notifId)
                    }
                )
            }
        }
    }

    private fun handleDone(reminderId: String, datasetId: String, date: String, taskId: String, notifId: Int) {
        ReminderReceiver.stopAlarmAudio()
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.cancel(notifId)

        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val db = AppDatabase.getDatabase(applicationContext)
                db.withTransaction {
                    val entity = db.dao().getReminderById(reminderId, datasetId)
                    if (entity != null) {
                    val targetDate = if (date.isNotBlank()) date else DateUtils.today()
                    val updatedDomain = ReminderLifecycleManager.recordOccurrenceAction(
                        reminder = entity.toDomain(),
                        dateStr = targetDate,
                        action = "Completed",
                        source = "FullScreenAlert",
                        details = "Completed from High Alert Screen"
                    )
                    db.dao().insertReminder(ReminderEntity.fromDomain(updatedDomain, entity.datasetId))

                    if (entity.repeat.equals("once", ignoreCase = true)) {
                        ReminderScheduler.cancel(applicationContext, reminderId, entity.datasetId)
                    } else {
                        ReminderScheduler.schedule(applicationContext, updatedDomain, entity.datasetId)
                    }

                    if (taskId.isNotBlank()) {
                        val task = db.dao().getTaskById(taskId, entity.datasetId)
                        if (task != null) {
                            db.dao().insertTask(task.copy(done = true))
                        }
                    }
                }
                }
            } catch (_: Exception) {}
            finish()
        }
    }

    private fun handleSnooze(reminderId: String, datasetId: String, date: String, minutes: Int, notifId: Int) {
        ReminderReceiver.stopAlarmAudio()
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.cancel(notifId)

        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val db = AppDatabase.getDatabase(applicationContext)
                db.withTransaction {
                    val entity = db.dao().getReminderById(reminderId, datasetId)
                    if (entity != null) {
                    val targetDate = if (date.isNotBlank()) date else DateUtils.today()
                    val snoozeDurationMs = minutes.coerceAtLeast(1) * 60 * 1000L
                    val snoozedUntil = System.currentTimeMillis() + snoozeDurationMs
                    val updatedDomain = ReminderLifecycleManager.recordOccurrenceAction(
                        reminder = entity.toDomain(),
                        dateStr = targetDate,
                        action = "Snoozed",
                        source = "FullScreenAlert",
                        details = "Snoozed for $minutes minutes from High Alert Screen",
                        snoozedUntil = snoozedUntil
                    )
                    db.dao().insertReminder(ReminderEntity.fromDomain(updatedDomain, entity.datasetId))
                    ReminderScheduler.schedule(applicationContext, updatedDomain.copy(snoozedUntil = snoozedUntil), entity.datasetId)
                    }
                }
            } catch (_: Exception) {}
            finish()
        }
    }

    private fun handleDismiss(reminderId: String, datasetId: String, date: String, notifId: Int) {
        ReminderReceiver.stopAlarmAudio()
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.cancel(notifId)

        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val db = AppDatabase.getDatabase(applicationContext)
                db.withTransaction {
                    val entity = db.dao().getReminderById(reminderId, datasetId)
                    if (entity != null) {
                    val targetDate = if (date.isNotBlank()) date else DateUtils.today()
                    val updatedDomain = ReminderLifecycleManager.recordOccurrenceAction(
                        reminder = entity.toDomain(),
                        dateStr = targetDate,
                        action = "Dismissed",
                        source = "FullScreenAlert",
                        details = "Dismissed from High Alert Screen"
                    )
                    db.dao().insertReminder(ReminderEntity.fromDomain(updatedDomain, entity.datasetId))
                    }
                }
            } catch (_: Exception) {}
            finish()
        }
    }

    override fun onKeyDown(keyCode: Int, event: android.view.KeyEvent?): Boolean {
        when (keyCode) {
            android.view.KeyEvent.KEYCODE_VOLUME_UP,
            android.view.KeyEvent.KEYCODE_VOLUME_DOWN,
            android.view.KeyEvent.KEYCODE_VOLUME_MUTE,
            android.view.KeyEvent.KEYCODE_POWER,
            android.view.KeyEvent.KEYCODE_HEADSETHOOK -> {
                ReminderReceiver.stopAlarmAudio()
                return true
            }
        }
        return super.onKeyDown(keyCode, event)
    }

    override fun onKeyUp(keyCode: Int, event: android.view.KeyEvent?): Boolean {
        when (keyCode) {
            android.view.KeyEvent.KEYCODE_VOLUME_UP,
            android.view.KeyEvent.KEYCODE_VOLUME_DOWN,
            android.view.KeyEvent.KEYCODE_VOLUME_MUTE,
            android.view.KeyEvent.KEYCODE_POWER,
            android.view.KeyEvent.KEYCODE_HEADSETHOOK -> {
                ReminderReceiver.stopAlarmAudio()
                return true
            }
        }
        return super.onKeyUp(keyCode, event)
    }

    @SuppressLint("RestrictedApi")
    override fun dispatchKeyEvent(event: android.view.KeyEvent): Boolean {
        when (event.keyCode) {
            android.view.KeyEvent.KEYCODE_VOLUME_UP,
            android.view.KeyEvent.KEYCODE_VOLUME_DOWN,
            android.view.KeyEvent.KEYCODE_VOLUME_MUTE,
            android.view.KeyEvent.KEYCODE_POWER,
            android.view.KeyEvent.KEYCODE_HEADSETHOOK -> {
                ReminderReceiver.stopAlarmAudio()
                return true
            }
        }
        return super.dispatchKeyEvent(event)
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (!hasFocus) {
            // Power button pressed, device locked, or system alert shown
            ReminderReceiver.stopAlarmAudio()
        }
    }

    override fun onStop() {
        super.onStop()
        ReminderReceiver.stopAlarmAudio()
    }

    override fun onDestroy() {
        super.onDestroy()
        ReminderReceiver.stopAlarmAudio()
    }
}

@Composable
fun FullScreenReminderContent(
    title: String,
    time: String,
    date: String,
    notes: String,
    taskId: String,
    snoozeDurationMinutes: Int,
    onDone: () -> Unit,
    onSnooze: () -> Unit,
    onDismiss: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxSize()
            .testTag("fullscreen_reminder_container"),
        color = MaterialTheme.colorScheme.background
    ) {
        Box(Modifier.fillMaxSize().safeDrawingPadding(), contentAlignment = Alignment.Center) {
            Column(
                modifier = Modifier.widthIn(max = 480.dp).fillMaxWidth()
                    .verticalScroll(rememberScrollState()).padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.secondaryContainer
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Default.NotificationsActive, null, Modifier.size(18.dp))
                        Text(
                            text = "High alert",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
                Card(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        Modifier.fillMaxWidth().padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            title, Modifier.semantics { heading() }, style = MaterialTheme.typography.headlineSmall,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = if (time.isBlank()) DateUtils.formatDate(date) else "${formatTime(time)} · ${DateUtils.formatDate(date)}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
                AppPrimaryButton(
                    if (taskId.isBlank()) "Complete" else "Complete reminder and task",
                    onDone, Modifier.fillMaxWidth(), icon = Icons.Default.CheckCircle, testTag = "fullscreen_done_button"
                )
                AppSecondaryButton(
                    "Snooze for $snoozeDurationMinutes minutes", onSnooze, Modifier.fillMaxWidth(), icon = Icons.Default.Snooze,
                    testTag = "fullscreen_snooze_button"
                )
                AppOutlinedButton(
                    "Dismiss", onDismiss, Modifier.fillMaxWidth(), icon = Icons.Default.Close, testTag = "fullscreen_dismiss_button"
                )
                if (notes.isNotBlank()) {
                    Text(notes, Modifier.fillMaxWidth(), style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}
