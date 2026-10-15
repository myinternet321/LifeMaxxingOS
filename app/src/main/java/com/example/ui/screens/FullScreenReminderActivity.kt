package com.example.ui.screens

import android.app.KeyguardManager
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Snooze
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.AppDatabase
import com.example.data.local.DateUtils
import com.example.data.local.ReminderEntity
import com.example.receiver.ReminderReceiver
import com.example.ui.theme.LifeMaxxingTheme
import com.example.ui.theme.LocalExtendedColors
import com.example.util.ReminderLifecycleManager
import com.example.util.ReminderScheduler
import kotlinx.coroutines.CoroutineScope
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
        val title = intent.getStringExtra(ReminderReceiver.EXTRA_REMINDER_TITLE) ?: "High Alert Reminder"
        val time = intent.getStringExtra(ReminderReceiver.EXTRA_REMINDER_TIME) ?: ""
        val date = intent.getStringExtra(ReminderReceiver.EXTRA_REMINDER_DATE) ?: DateUtils.today()
        val notes = intent.getStringExtra(ReminderReceiver.EXTRA_NOTES) ?: ""
        val taskId = intent.getStringExtra(ReminderReceiver.EXTRA_TASK_ID) ?: ""
        val notifId = intent.getIntExtra("notification_id", reminderId.hashCode())

        setContent {
            LifeMaxxingTheme(darkTheme = true) {
                FullScreenReminderContent(
                    title = title,
                    time = time,
                    date = date,
                    notes = notes,
                    taskId = taskId,
                    onDone = {
                        handleDone(reminderId, date, taskId, notifId)
                    },
                    onSnooze = {
                        handleSnooze(reminderId, date, notifId)
                    },
                    onDismiss = {
                        handleDismiss(reminderId, date, notifId)
                    }
                )
            }
        }
    }

    private fun handleDone(reminderId: String, date: String, taskId: String, notifId: Int) {
        ReminderReceiver.stopAlarmAudio()
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.cancel(notifId)

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val db = AppDatabase.getDatabase(applicationContext)
                val entity = db.dao().getReminderById(reminderId)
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

                    if (taskId.isNotBlank()) {
                        val task = db.dao().getTaskById(taskId, entity.datasetId) ?: db.dao().getTaskById(taskId)
                        if (task != null) {
                            db.dao().insertTask(task.copy(done = true))
                        }
                    }
                }
            } catch (_: Exception) {}
        }
        finish()
    }

    private fun handleSnooze(reminderId: String, date: String, notifId: Int) {
        ReminderReceiver.stopAlarmAudio()
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.cancel(notifId)

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val db = AppDatabase.getDatabase(applicationContext)
                val entity = db.dao().getReminderById(reminderId)
                if (entity != null) {
                    val targetDate = if (date.isNotBlank()) date else DateUtils.today()
                    val snoozeDurationMs = 5 * 60 * 1000L
                    val snoozedUntil = System.currentTimeMillis() + snoozeDurationMs
                    val updatedDomain = ReminderLifecycleManager.recordOccurrenceAction(
                        reminder = entity.toDomain(),
                        dateStr = targetDate,
                        action = "Snoozed",
                        source = "FullScreenAlert",
                        details = "Snoozed for 5 minutes from High Alert Screen",
                        snoozedUntil = snoozedUntil
                    )
                    db.dao().insertReminder(ReminderEntity.fromDomain(updatedDomain, entity.datasetId))
                    ReminderScheduler.schedule(applicationContext, updatedDomain.copy(snoozedUntil = snoozedUntil))
                }
            } catch (_: Exception) {}
        }
        finish()
    }

    private fun handleDismiss(reminderId: String, date: String, notifId: Int) {
        ReminderReceiver.stopAlarmAudio()
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.cancel(notifId)

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val db = AppDatabase.getDatabase(applicationContext)
                val entity = db.dao().getReminderById(reminderId)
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
            } catch (_: Exception) {}
        }
        finish()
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
    onDone: () -> Unit,
    onSnooze: () -> Unit,
    onDismiss: () -> Unit
) {
    val extended = LocalExtendedColors.current
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(800),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )

    Surface(
        modifier = Modifier
            .fillMaxSize()
            .testTag("fullscreen_reminder_container"),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Section: High Alert Badge
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(top = 32.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(88.dp)
                        .scale(pulseScale)
                        .clip(CircleShape)
                        .background(extended.bad.copy(alpha = 0.16f))
                        .border(2.dp, extended.bad.copy(alpha = 0.6f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.NotificationsActive,
                        contentDescription = "Alert",
                        tint = extended.bad,
                        modifier = Modifier.size(44.dp)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Surface(
                    shape = RoundedCornerShape(99.dp),
                    color = extended.bad.copy(alpha = 0.18f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(extended.bad))
                        Text(
                            text = "HIGH ALERT REMINDER",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = extended.bad,
                            letterSpacing = 1.2.sp
                        )
                    }
                }
            }

            // Middle Section: Content Card
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = androidx.compose.foundation.BorderStroke(1.dp, extended.line),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface
                        ),
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Alarm,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = if (time.isNotBlank()) "$time · ${DateUtils.formatDate(date)}" else DateUtils.formatDate(date),
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        )
                    }

                    if (notes.isNotBlank()) {
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = notes,
                            style = MaterialTheme.typography.bodyMedium.copy(color = extended.muted),
                            textAlign = TextAlign.Center
                        )
                    }

                    if (taskId.isNotBlank()) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Text(
                                text = "Linked Task Pending",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }

            // Bottom Section: Action Response Buttons
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = onDone,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = extended.good,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("fullscreen_done_button")
                ) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Done (Complete)", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onSnooze,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("fullscreen_snooze_button")
                    ) {
                        Icon(Icons.Default.Snooze, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Snooze 5m", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                    }

                    OutlinedButton(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = extended.muted),
                        border = androidx.compose.foundation.BorderStroke(1.dp, extended.line),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("fullscreen_dismiss_button")
                    ) {
                        Icon(Icons.Default.Close, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Dismiss", fontWeight = FontWeight.Normal, fontSize = 14.sp)
                    }
                }
            }
        }
    }
}
