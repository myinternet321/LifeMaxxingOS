package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.components.GlobalScreenTransitions
import com.example.ui.components.library.atomic.PrimaryButton
import com.example.ui.components.library.atomic.Slider
import com.example.ui.components.library.composite.SettingsActionIconButton
import com.example.ui.components.library.composite.SettingsDivider
import com.example.ui.components.library.composite.SettingsNavigationRow
import com.example.ui.components.library.composite.SettingsRadioRow
import com.example.ui.components.library.composite.SettingsSectionHeader
import com.example.ui.components.library.composite.SettingsSegmentedControl
import com.example.ui.components.library.composite.SettingsSwitchRow
import com.example.ui.components.library.composite.SettingsTopBar
import com.example.ui.components.library.composite.SettingsTypography
import com.example.ui.theme.AppThemeTokens
import com.example.util.AudioPlaybackState
import com.example.util.CustomSound

private enum class SettingsSubPage {
    MAIN,
    VOLUME,
    CUSTOM_SOUNDS,
    ALARM_DURATION
}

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
    audioPlaybackState: AudioPlaybackState = AudioPlaybackState.STOPPED,
    audioPlaybackUri: String? = null,
    customSounds: List<CustomSound> = emptyList(),
    onSelectCustomSound: (CustomSound) -> Unit = {},
    onDeleteCustomSound: (String) -> Unit = {},
    onTestSoundPath: (String) -> Unit = {},
    onBack: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val s = AppThemeTokens.semantic
    val context = LocalContext.current

    var activeSubPage by remember { mutableStateOf(SettingsSubPage.MAIN) }

    BackHandler(enabled = activeSubPage != SettingsSubPage.MAIN) {
        activeSubPage = SettingsSubPage.MAIN
    }

    val audioPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            try {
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

    val themeOptions = remember {
        listOf(
            "system" to "System",
            "light" to "Light",
            "dark" to "Dark"
        )
    }

    val soundProfiles = remember {
        listOf(
            "default" to "Standard chime",
            "alarm" to "Alarm melody",
            "ringtone" to "Musical Ringtone"
        )
    }

    val durationOptions = remember {
        listOf(
            "10s" to "10 seconds",
            "30s" to "30 seconds",
            "1m" to "1 minute",
            "5m" to "5 minutes",
            "loop" to "Loop"
        )
    }

    val volumeSummary = if (volumeMode == "custom") {
        "Custom ($customVolume%)"
    } else {
        "System volume"
    }

    val activeCustomSound = customSounds.firstOrNull { it.filePath == customSoundUri }
    val customSoundsSummary = when {
        customSounds.isEmpty() -> "None saved"
        activeCustomSound != null -> activeCustomSound.name
        else -> "${customSounds.size} saved"
    }

    val durationSummary = durationOptions.firstOrNull { it.first == soundDuration }?.second ?: soundDuration

    AnimatedContent(
        targetState = activeSubPage,
        transitionSpec = {
            GlobalScreenTransitions.subScreenTransitionSpec(
                isForward = targetState != SettingsSubPage.MAIN
            )
        },
        label = "settings_sub_page",
        modifier = modifier
            .fillMaxSize()
            .background(s.bg)
    ) { page ->
        when (page) {
            SettingsSubPage.MAIN -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(s.bg)
                ) {
                    SettingsTopBar(
                        title = "Settings",
                        onBack = onBack
                    )

                    LazyColumn(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentPadding = PaddingValues(
                            start = AppThemeTokens.Spacing.SpaceLG,
                            end = AppThemeTokens.Spacing.SpaceLG,
                            top = AppThemeTokens.Spacing.SpaceMD,
                            bottom = AppThemeTokens.Grid.DockClearance
                        )
                    ) {
                        // Section 1: Appearance
                        item {
                            SettingsSectionHeader(
                                icon = Icons.Default.Palette,
                                title = "Appearance"
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            Text(
                                text = "App theme",
                                style = SettingsTypography.settingTitle,
                                color = s.ink
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            SettingsSegmentedControl(
                                options = themeOptions,
                                selected = themeOptions.firstOrNull { it.first == themeMode } ?: themeOptions.first(),
                                optionLabel = { it.second },
                                onSelect = { onSetThemeMode(it.first) },
                                modifier = Modifier.testTag("settings_theme_segmented")
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            SettingsDivider()
                            SettingsSwitchRow(
                                title = "24-hour time",
                                subtitle = if (is24HourFormat) "Preview: 14:30" else "Preview: 2:30 PM",
                                checked = is24HourFormat,
                                onCheckedChange = onToggle24HourFormat,
                                modifier = Modifier.testTag("settings_24hr_switch")
                            )
                        }

                        // Section 2: Audio & sounds
                        item {
                            Spacer(modifier = Modifier.height(AppThemeTokens.Spacing.SpaceXL))
                            SettingsSectionHeader(
                                icon = Icons.Default.MusicNote,
                                title = "Audio & sounds"
                            )
                            Spacer(modifier = Modifier.height(8.dp))

                            SettingsNavigationRow(
                                title = "Volume",
                                subtitle = volumeSummary,
                                onClick = { activeSubPage = SettingsSubPage.VOLUME },
                                modifier = Modifier.testTag("settings_volume_row")
                            )

                            SettingsDivider()
                            Spacer(modifier = Modifier.height(14.dp))

                            Text(
                                text = "Sound profile",
                                style = SettingsTypography.settingTitle,
                                color = s.ink
                            )
                            Spacer(modifier = Modifier.height(4.dp))

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .selectableGroup()
                            ) {
                                soundProfiles.forEach { (id, title) ->
                                    val isSelected = selectedSound == id && customSoundUri.isBlank()
                                    val isThisSoundPlaying = (audioPlaybackUri == id || (id == "default" && audioPlaybackUri == null && isPlayingSound)) &&
                                        audioPlaybackState == AudioPlaybackState.PLAYING

                                    SettingsRadioRow(
                                        title = title,
                                        selected = isSelected,
                                        onSelect = {
                                            onClearCustomSound()
                                            onSelectSound(id)
                                        },
                                        modifier = Modifier.testTag("settings_sound_profile_$id"),
                                        trailingAction = {
                                            SettingsActionIconButton(
                                                icon = if (isThisSoundPlaying) Icons.Default.Stop else Icons.Outlined.PlayArrow,
                                                contentDescription = if (isThisSoundPlaying) "Stop $title" else "Preview $title",
                                                tint = if (isThisSoundPlaying) s.danger else s.primary,
                                                onClick = { onTestSoundPath(id) },
                                                modifier = Modifier.testTag("settings_sound_preview_$id")
                                            )
                                        }
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(4.dp))
                            SettingsDivider()

                            SettingsNavigationRow(
                                title = "Custom sounds",
                                subtitle = customSoundsSummary,
                                onClick = { activeSubPage = SettingsSubPage.CUSTOM_SOUNDS },
                                modifier = Modifier.testTag("settings_custom_sounds_row")
                            )

                            SettingsDivider()

                            SettingsNavigationRow(
                                title = "Alarm duration",
                                subtitle = durationSummary,
                                onClick = { activeSubPage = SettingsSubPage.ALARM_DURATION },
                                modifier = Modifier.testTag("settings_duration_row")
                            )

                            SettingsDivider()

                            SettingsSwitchRow(
                                title = "Vibration",
                                subtitle = "Vibrate on alerts",
                                checked = vibrationEnabled,
                                onCheckedChange = onToggleVibration,
                                modifier = Modifier.testTag("settings_vibration_switch")
                            )

                            SettingsDivider()

                            SettingsNavigationRow(
                                title = "Test notification",
                                subtitle = "Send a sample alert",
                                onClick = onTestNotificationNow,
                                trailingIcon = Icons.Default.NotificationsActive,
                                trailingTint = s.primary,
                                modifier = Modifier.testTag("test_instant_notification_button")
                            )
                        }
                    }
                }
            }

            SettingsSubPage.VOLUME -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(s.bg)
                ) {
                    SettingsTopBar(
                        title = "Volume",
                        onBack = { activeSubPage = SettingsSubPage.MAIN }
                    )

                    LazyColumn(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentPadding = PaddingValues(
                            start = AppThemeTokens.Spacing.SpaceLG,
                            end = AppThemeTokens.Spacing.SpaceLG,
                            top = AppThemeTokens.Spacing.SpaceSM,
                            bottom = AppThemeTokens.Grid.DockClearance
                        )
                    ) {
                        item {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .selectableGroup()
                            ) {
                                SettingsRadioRow(
                                    title = "System volume",
                                    subtitle = "Follow device volume",
                                    selected = volumeMode == "system",
                                    onSelect = { onSetVolumeMode("system") }
                                )
                                SettingsDivider()
                                SettingsRadioRow(
                                    title = "Custom volume",
                                    subtitle = "Use a fixed alert level",
                                    selected = volumeMode == "custom",
                                    onSelect = { onSetVolumeMode("custom") }
                                )
                            }

                            if (volumeMode == "custom") {
                                SettingsDivider()
                                Spacer(modifier = Modifier.height(16.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Volume level",
                                        style = SettingsTypography.settingTitle,
                                        color = s.ink
                                    )
                                    Text(
                                        text = "$customVolume%",
                                        style = SettingsTypography.settingTitle.copy(fontWeight = FontWeight.SemiBold),
                                        color = s.primary
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Slider(
                                    value = customVolume.toFloat(),
                                    onValueChange = { onSetCustomVolume(it.toInt()) },
                                    valueRange = 5f..100f,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .semantics { contentDescription = "Volume level" }
                                        .testTag("custom_volume_slider")
                                )
                            }
                        }
                    }
                }
            }

            SettingsSubPage.CUSTOM_SOUNDS -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(s.bg)
                ) {
                    SettingsTopBar(
                        title = "Custom sounds",
                        onBack = { activeSubPage = SettingsSubPage.MAIN }
                    )

                    LazyColumn(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentPadding = PaddingValues(
                            start = AppThemeTokens.Spacing.SpaceLG,
                            end = AppThemeTokens.Spacing.SpaceLG,
                            top = AppThemeTokens.Spacing.SpaceSM,
                            bottom = AppThemeTokens.Grid.DockClearance
                        )
                    ) {
                        item {
                            if (customSounds.isEmpty()) {
                                Text(
                                    text = "No custom sounds saved",
                                    style = SettingsTypography.supportingText,
                                    color = s.muted
                                )
                            } else {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .selectableGroup()
                                ) {
                                    customSounds.forEachIndexed { index, cs ->
                                        val isActive = customSoundUri == cs.filePath
                                        val isThisSoundPlaying = audioPlaybackUri == cs.filePath &&
                                            audioPlaybackState == AudioPlaybackState.PLAYING

                                        SettingsRadioRow(
                                            title = cs.name,
                                            subtitle = if (isActive) "Active" else null,
                                            selected = isActive,
                                            onSelect = { onSelectCustomSound(cs) },
                                            trailingAction = {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    SettingsActionIconButton(
                                                        icon = if (isThisSoundPlaying) Icons.Default.Pause else Icons.Outlined.PlayArrow,
                                                        contentDescription = if (isThisSoundPlaying) "Pause ${cs.name}" else "Preview ${cs.name}",
                                                        tint = s.primary,
                                                        onClick = { onTestSoundPath(cs.filePath) }
                                                    )
                                                    SettingsActionIconButton(
                                                        icon = Icons.Default.Delete,
                                                        contentDescription = "Delete ${cs.name}",
                                                        tint = s.danger,
                                                        onClick = { onDeleteCustomSound(cs.id) }
                                                    )
                                                }
                                            }
                                        )
                                        if (index < customSounds.lastIndex) {
                                            SettingsDivider()
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(20.dp))

                            PrimaryButton(
                                text = "Choose audio file",
                                leadingIcon = Icons.Default.CloudUpload,
                                onClick = { audioPickerLauncher.launch(arrayOf("audio/*")) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("upload_sound_button")
                            )
                        }
                    }
                }
            }

            SettingsSubPage.ALARM_DURATION -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(s.bg)
                ) {
                    SettingsTopBar(
                        title = "Alarm duration",
                        onBack = { activeSubPage = SettingsSubPage.MAIN }
                    )

                    LazyColumn(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentPadding = PaddingValues(
                            start = AppThemeTokens.Spacing.SpaceLG,
                            end = AppThemeTokens.Spacing.SpaceLG,
                            top = AppThemeTokens.Spacing.SpaceSM,
                            bottom = AppThemeTokens.Grid.DockClearance
                        )
                    ) {
                        item {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .selectableGroup()
                            ) {
                                durationOptions.forEachIndexed { index, (value, label) ->
                                    SettingsRadioRow(
                                        title = label,
                                        selected = soundDuration == value,
                                        onSelect = { onSetSoundDuration(value) }
                                    )
                                    if (index < durationOptions.lastIndex) {
                                        SettingsDivider()
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}


