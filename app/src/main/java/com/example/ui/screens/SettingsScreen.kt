package com.example.ui.screens

import android.content.Intent
import android.media.RingtoneManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Audiotrack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.ColorLens
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material.icons.filled.VolumeUp
import com.example.ui.components.AppIcons
import com.example.ui.components.AppCardDeleteButton
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.PaddingValues
import com.example.ui.components.AppTopBar
import com.example.ui.theme.LocalExtendedColors

import com.example.util.CustomSound
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Pause

@Composable
fun SettingsScreen(
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
    themeMode: String = "system",
    onSetThemeMode: (String) -> Unit = {},
    is24HourFormat: Boolean = false,
    onToggle24HourFormat: (Boolean) -> Unit = {},
    selectedSound: String,
    onSelectSound: (String) -> Unit,
    customSoundUri: String,
    customSoundName: String,
    soundDuration: String = "30s",
    onSetSoundDuration: (String) -> Unit = {},
    onSetCustomSound: (Uri, String) -> Unit,
    onClearCustomSound: () -> Unit,
    vibrationEnabled: Boolean,
    onToggleVibration: (Boolean) -> Unit,
    notificationVolume: Int,
    onVolumeChange: (Int) -> Unit,
    volumeMode: String = "system",
    onSetVolumeMode: (String) -> Unit = {},
    customVolume: Int = 80,
    onSetCustomVolume: (Int) -> Unit = {},
    onTestSelectedSound: () -> Unit,
    onNavigate: (String) -> Unit,
    onTestNotificationNow: () -> Unit,
    isPlayingSound: Boolean = false,
    onStopSound: () -> Unit = {},
    audioPlaybackState: com.example.util.AudioPlaybackState = com.example.util.AudioPlaybackState.STOPPED,
    audioPlaybackUri: String? = null,
    customSounds: List<CustomSound> = emptyList(),
    onSelectCustomSound: (CustomSound) -> Unit = {},
    onDeleteCustomSound: (String) -> Unit = {},
    onTestSoundPath: (String) -> Unit = {},
    onBack: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val extended = LocalExtendedColors.current
    val context = LocalContext.current

    // Audio file picker launcher (OpenDocument to persist permission safely)
    val audioPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            try {
                // Take persistable URI permission if possible
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: Exception) {}

            var fileName = uri.lastPathSegment ?: "Custom Audio"
            if (fileName.contains("/")) {
                fileName = fileName.substringAfterLast("/")
            }
            onSetCustomSound(uri, fileName)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Sticky Header
        AppTopBar(
            title = "Settings",
            onBack = onBack
        )

        // Scrollable List
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Section 2: Appearance & Theme & Time Format
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = androidx.compose.foundation.BorderStroke(1.dp, extended.line),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.ColorLens,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "Appearance & Interface",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = "APP THEME MODE",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = extended.muted,
                            letterSpacing = 1.sp
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(
                                "system" to "System Default",
                                "light" to "Light Clean",
                                "dark" to "Dark OLED"
                            ).forEach { (mode, label) ->
                                val isSelected = themeMode == mode
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(
                                            if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                                            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                                        )
                                        .border(
                                            1.dp,
                                            if (isSelected) MaterialTheme.colorScheme.primary else extended.line,
                                            RoundedCornerShape(10.dp)
                                        )
                                        .minimumInteractiveComponentSize().clickable { onSetThemeMode(mode) }
                                        .padding(vertical = 10.dp, horizontal = 4.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = label,
                                        fontSize = 12.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                        Divider(color = extended.line, thickness = 1.dp)
                        Spacer(modifier = Modifier.height(16.dp))

                        // Time Format Setting
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "24-Hour Time Format",
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 15.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = if (is24HourFormat) "Using 24-hour notation (e.g., 14:30)" else "Using 12-hour notation (e.g., 2:30 PM)",
                                    fontSize = 12.sp,
                                    color = extended.muted
                                )
                            }
                            Switch(
                                checked = is24HourFormat,
                                onCheckedChange = onToggle24HourFormat,
                                modifier = Modifier.testTag("settings_24hr_switch")
                            )
                        }
                    }
                }
            }

            // Section 3: Custom Notification Sound & Alerts
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = androidx.compose.foundation.BorderStroke(1.dp, extended.line),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Audiotrack,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "Reminder Audio & Sounds",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = "ALARM & REMINDER VOLUME",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = extended.muted,
                            letterSpacing = 1.sp
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(
                                "system" to "System Volume (Default)",
                                "custom" to "Custom App Volume"
                            ).forEach { (mode, label) ->
                                val isSelected = volumeMode == mode
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(
                                            if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                                            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                                        )
                                        .border(
                                            1.dp,
                                            if (isSelected) MaterialTheme.colorScheme.primary else extended.line,
                                            RoundedCornerShape(10.dp)
                                        )
                                        .minimumInteractiveComponentSize()
                                        .clickable { onSetVolumeMode(mode) }
                                        .padding(vertical = 10.dp, horizontal = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = label,
                                        fontSize = 12.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                    )
                                }
                            }
                        }

                        if (volumeMode == "custom") {
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.VolumeUp, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Custom Volume Level", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                }
                                Text("$customVolume%", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            }
                            Slider(
                                value = customVolume.toFloat(),
                                onValueChange = { onSetCustomVolume(it.toInt()) },
                                valueRange = 5f..100f,
                                modifier = Modifier.fillMaxWidth().testTag("custom_volume_slider")
                            )
                        } else {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Audio follows device alarm & notification system volume level.",
                                fontSize = 11.sp,
                                color = extended.muted
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = "STANDARD SOUND PROFILES",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = extended.muted,
                            letterSpacing = 1.sp
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        val soundProfiles = listOf(
                            Triple("default", "Standard Notification Chime", "Default system notification tone"),
                            Triple("alarm", "High Urgency Alarm", "High priority alert melody for critical reminders"),
                            Triple("ringtone", "Musical Ringtone", "Standard ringtone melody")
                        )

                        soundProfiles.forEach { (id, title, desc) ->
                            val isSelected = selectedSound == id && customSoundUri.isBlank()
                            val isThisSoundPlaying = (audioPlaybackUri == id || (id == "default" && audioPlaybackUri == null && isPlayingSound)) &&
                                audioPlaybackState == com.example.util.AudioPlaybackState.PLAYING

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.10f)
                                        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                                    )
                                    .border(
                                        1.dp,
                                        if (isSelected) MaterialTheme.colorScheme.primary else extended.line,
                                        RoundedCornerShape(12.dp)
                                    )
                                    .padding(start = 12.dp, top = 8.dp, bottom = 8.dp, end = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable {
                                            onClearCustomSound()
                                            onSelectSound(id)
                                        },
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = if (isSelected) Icons.Default.Check else Icons.Default.MusicNote,
                                        contentDescription = null,
                                        tint = if (isSelected) MaterialTheme.colorScheme.primary else extended.muted,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(
                                            text = title,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                            fontSize = 14.sp,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(text = desc, fontSize = 11.sp, color = extended.muted)
                                    }
                                }

                                // Dedicated Preview Button
                                IconButton(
                                    onClick = { onTestSoundPath(id) },
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Icon(
                                        imageVector = if (isThisSoundPlaying) Icons.Default.Stop else Icons.Default.PlayArrow,
                                        contentDescription = "Preview $title",
                                        tint = if (isThisSoundPlaying) Color(0xFFEF4444) else MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                        }

                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "SAVED CUSTOM SOUNDS (OFFLINE LIBRARY)",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = extended.muted,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    if (customSounds.isEmpty()) {
                        Text(
                            text = "No custom audio files uploaded yet. Upload MP3, WAV, or OGG ringtones below to assign different sounds to specific reminders.",
                            fontSize = 12.sp,
                            color = extended.muted,
                            modifier = Modifier.padding(vertical = 4.dp)
                        )
                    } else {
                        customSounds.forEach { cs ->
                            val isActive = customSoundUri == cs.filePath
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        if (isActive) extended.good.copy(alpha = 0.12f)
                                        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                                    )
                                    .border(
                                        1.dp,
                                        if (isActive) extended.good else extended.line,
                                        RoundedCornerShape(12.dp)
                                    )
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.MusicNote,
                                    contentDescription = null,
                                    tint = if (isActive) extended.good else MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = cs.name,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = if (isActive) "Active default alert sound" else "Saved locally",
                                        fontSize = 11.sp,
                                        color = if (isActive) extended.good else extended.muted
                                    )
                                }

                                // Play preview button
                                val isThisSoundPlaying = audioPlaybackUri == cs.filePath && audioPlaybackState == com.example.util.AudioPlaybackState.PLAYING
                                val isThisSoundPaused = audioPlaybackUri == cs.filePath && audioPlaybackState == com.example.util.AudioPlaybackState.PAUSED
                                IconButton(
                                    onClick = { onTestSoundPath(cs.filePath) },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(
                                        imageVector = if (isThisSoundPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                        contentDescription = "Test",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }

                                // Select as default
                                if (!isActive) {
                                    IconButton(
                                        onClick = { onSelectCustomSound(cs) },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = "Use as default",
                                            tint = extended.muted,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }

                                // Delete sound
                                AppCardDeleteButton(
                                    onClick = { onDeleteCustomSound(cs.id) },
                                    contentDescription = "Delete custom sound"
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    // Upload new sound button
                    Button(
                        onClick = {
                            audioPickerLauncher.launch(arrayOf("audio/*"))
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = MaterialTheme.colorScheme.onSurface
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().testTag("upload_sound_button")
                    ) {
                        Icon(Icons.Default.CloudUpload, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("+ Upload Custom Audio File", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Sound Duration setting
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Audio Playback Duration", fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurface)
                            Text("How long alarms should ring", fontSize = 11.sp, color = extended.muted)
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(
                            "10s" to "10s",
                            "30s" to "30s",
                            "1m" to "1m",
                            "5m" to "5m",
                            "loop" to "Loop"
                        ).forEach { (value, label) ->
                            val isSelected = soundDuration == value
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(
                                        if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                                        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                                    )
                                    .border(
                                        1.dp,
                                        if (isSelected) MaterialTheme.colorScheme.primary else extended.line,
                                        RoundedCornerShape(8.dp)
                                    )
                                    .minimumInteractiveComponentSize().clickable { onSetSoundDuration(value) }
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    fontSize = 12.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Vibration Toggle
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Vibration, contentDescription = null, tint = extended.muted, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text("Haptic Vibration", fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurface)
                                Text("Vibrate when alert triggers", fontSize = 11.sp, color = extended.muted)
                            }
                        }
                        Switch(
                            checked = vibrationEnabled,
                            onCheckedChange = onToggleVibration,
                            modifier = Modifier.testTag("settings_vibration_switch")
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Test Immediate System Notification
                    OutlinedButton(
                        onClick = onTestNotificationNow,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().testTag("test_instant_notification_button")
                    ) {
                        Icon(Icons.Default.NotificationsActive, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Send Instant Test Notification Now", fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(60.dp))
        }
    }
}
}

