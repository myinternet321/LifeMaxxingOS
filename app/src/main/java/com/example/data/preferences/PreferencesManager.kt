package com.example.data.preferences

import android.content.Context
import android.content.SharedPreferences

class PreferencesManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("lifemaxxing_prefs", Context.MODE_PRIVATE)

    var isDarkTheme: Boolean
        get() = prefs.getBoolean(KEY_DARK_THEME, false)
        set(value) = prefs.edit().putBoolean(KEY_DARK_THEME, value).apply()

    var themeMode: String
        get() = prefs.getString(KEY_THEME_MODE, "system") ?: "system"
        set(value) = prefs.edit().putString(KEY_THEME_MODE, value).apply()

    var reminderSound: String
        get() = prefs.getString(KEY_REMINDER_SOUND, "default") ?: "default"
        set(value) = prefs.edit().putString(KEY_REMINDER_SOUND, value).apply()

    var customSoundUri: String
        get() = prefs.getString(KEY_CUSTOM_SOUND_URI, "") ?: ""
        set(value) = prefs.edit().putString(KEY_CUSTOM_SOUND_URI, value).apply()

    var customSoundName: String
        get() = prefs.getString(KEY_CUSTOM_SOUND_NAME, "") ?: ""
        set(value) = prefs.edit().putString(KEY_CUSTOM_SOUND_NAME, value).apply()

    var customSoundsJson: String
        get() = prefs.getString(KEY_CUSTOM_SOUNDS_JSON, "[]") ?: "[]"
        set(value) = prefs.edit().putString(KEY_CUSTOM_SOUNDS_JSON, value).apply()

    var vibrationEnabled: Boolean
        get() = prefs.getBoolean(KEY_VIBRATION, true)
        set(value) = prefs.edit().putBoolean(KEY_VIBRATION, value).apply()

    var notificationVolume: Int
        get() = prefs.getInt(KEY_VOLUME, 80)
        set(value) = prefs.edit().putInt(KEY_VOLUME, value).apply()

    var volumeMode: String
        get() = prefs.getString(KEY_VOLUME_MODE, "system") ?: "system"
        set(value) = prefs.edit().putString(KEY_VOLUME_MODE, value).apply()

    var customVolume: Int
        get() = prefs.getInt(KEY_CUSTOM_VOLUME, 80)
        set(value) = prefs.edit().putInt(KEY_CUSTOM_VOLUME, value).apply()

    var currentDatasetId: String
        get() = prefs.getString(KEY_CURRENT_DATASET, "default") ?: "default"
        set(value) = prefs.edit().putString(KEY_CURRENT_DATASET, value).apply()

    var is24HourFormat: Boolean
        get() = prefs.getBoolean(KEY_24_HOUR_FORMAT, false)
        set(value) = prefs.edit().putBoolean(KEY_24_HOUR_FORMAT, value).apply()

    var soundDuration: String
        get() = prefs.getString(KEY_SOUND_DURATION, "30s") ?: "30s"
        set(value) = prefs.edit().putString(KEY_SOUND_DURATION, value).apply()

    companion object {
        private const val KEY_DARK_THEME = "key_dark_theme"
        private const val KEY_THEME_MODE = "key_theme_mode"
        private const val KEY_REMINDER_SOUND = "key_reminder_sound"
        private const val KEY_CUSTOM_SOUND_URI = "key_custom_sound_uri"
        private const val KEY_CUSTOM_SOUND_NAME = "key_custom_sound_name"
        private const val KEY_CUSTOM_SOUNDS_JSON = "key_custom_sounds_json"
        private const val KEY_VIBRATION = "key_vibration"
        private const val KEY_VOLUME = "key_volume"
        private const val KEY_VOLUME_MODE = "key_volume_mode"
        private const val KEY_CUSTOM_VOLUME = "key_custom_volume"
        private const val KEY_CURRENT_DATASET = "key_current_dataset"
        private const val KEY_24_HOUR_FORMAT = "key_24_hour_format"
        private const val KEY_SOUND_DURATION = "key_sound_duration"
    }
}
