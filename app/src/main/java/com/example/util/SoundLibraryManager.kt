package com.example.util

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.net.Uri
import android.os.Handler
import android.os.Looper
import com.example.data.preferences.PreferencesManager
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream

data class CustomSound(
    val id: String,
    val name: String,
    val filePath: String,
    val dateAdded: Long
)

enum class AudioPlaybackState {
    STOPPED,
    PLAYING,
    PAUSED
}

object VibrationHelper {
    fun vibratePattern(context: Context, patternName: String) {
        try {
            val pattern = when (patternName.lowercase()) {
                "short" -> longArrayOf(0, 180)
                "long" -> longArrayOf(0, 600)
                "heartbeat" -> longArrayOf(0, 140, 120, 140, 350)
                "tick-tock", "ticktock" -> longArrayOf(0, 80, 120, 80, 120, 80)
                "double" -> longArrayOf(0, 220, 120, 220)
                else -> longArrayOf(0, 180)
            }
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
                val vibratorManager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? android.os.VibratorManager
                vibratorManager?.defaultVibrator?.vibrate(android.os.VibrationEffect.createWaveform(pattern, -1))
            } else {
                @Suppress("DEPRECATION")
                val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as? android.os.Vibrator
                @Suppress("DEPRECATION")
                vibrator?.vibrate(pattern, -1)
            }
        } catch (_: Exception) {}
    }

    fun cancelVibration(context: Context) {
        try {
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
                val vibratorManager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? android.os.VibratorManager
                vibratorManager?.defaultVibrator?.cancel()
            } else {
                @Suppress("DEPRECATION")
                val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as? android.os.Vibrator
                @Suppress("DEPRECATION")
                vibrator?.cancel()
            }
        } catch (_: Exception) {}
    }
}

object SoundLibraryManager {
    private var activePlayer: MediaPlayer? = null
    private val mainHandler = Handler(Looper.getMainLooper())
    private var autoStopRunnable: Runnable? = null
    private var onPlayingStateListener: ((Boolean) -> Unit)? = null
    private var onPlaybackStateListener: ((AudioPlaybackState, String?) -> Unit)? = null
    private var currentPlayingUri: String? = null
    private var isPausedState: Boolean = false

    fun setPlayingListener(listener: ((Boolean) -> Unit)?) {
        onPlayingStateListener = listener
    }

    fun setPlaybackStateListener(listener: ((AudioPlaybackState, String?) -> Unit)?) {
        onPlaybackStateListener = listener
    }

    fun isPlaying(): Boolean {
        return try {
            activePlayer?.isPlaying == true
        } catch (_: Exception) {
            false
        }
    }

    fun isPaused(): Boolean = isPausedState

    fun getCurrentUri(): String? = currentPlayingUri

    fun getCustomSounds(context: Context): List<CustomSound> {
        val prefs = PreferencesManager(context)
        val jsonStr = prefs.customSoundsJson
        val list = mutableListOf<CustomSound>()
        try {
            val arr = JSONArray(jsonStr)
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                val filePath = obj.optString("filePath", "")
                // Verify file still exists on disk
                if (filePath.isNotBlank() && File(filePath).exists()) {
                    list.add(
                        CustomSound(
                            id = obj.optString("id", ""),
                            name = obj.optString("name", "Custom Audio"),
                            filePath = filePath,
                            dateAdded = obj.optLong("dateAdded", System.currentTimeMillis())
                        )
                    )
                }
            }
        } catch (_: Exception) {}
        return list
    }

    fun saveCustomSound(context: Context, uri: Uri, originalName: String): CustomSound? {
        return try {
            val soundsDir = File(context.filesDir, "custom_sounds").apply {
                if (!exists()) mkdirs()
            }
            val cleanName = originalName.replace(Regex("[^a-zA-Z0-9._-]"), "_")
            val fileName = "sound_${System.currentTimeMillis()}_$cleanName"
            val targetFile = File(soundsDir, fileName)

            context.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(targetFile).use { output ->
                    input.copyTo(output)
                }
            }

            if (!targetFile.exists() || targetFile.length() == 0L) {
                return null
            }

            val friendlyName = originalName.substringBeforeLast(".")
                .replace("_", " ")
                .replace("-", " ")
                .trim()
                .ifBlank { "Custom Sound" }

            val newSound = CustomSound(
                id = "snd_" + System.currentTimeMillis().toString(36),
                name = friendlyName,
                filePath = targetFile.absolutePath,
                dateAdded = System.currentTimeMillis()
            )

            val currentSounds = getCustomSounds(context).toMutableList()
            currentSounds.add(0, newSound)
            saveSoundsToPrefs(context, currentSounds)

            newSound
        } catch (_: Exception) {
            null
        }
    }

    fun deleteCustomSound(context: Context, soundId: String) {
        val currentSounds = getCustomSounds(context).toMutableList()
        val toRemove = currentSounds.find { it.id == soundId }
        if (toRemove != null) {
            try {
                val file = File(toRemove.filePath)
                if (file.exists()) file.delete()
            } catch (_: Exception) {}
            currentSounds.removeAll { it.id == soundId }
            saveSoundsToPrefs(context, currentSounds)
        }
    }

    private fun saveSoundsToPrefs(context: Context, sounds: List<CustomSound>) {
        val prefs = PreferencesManager(context)
        val arr = JSONArray()
        for (s in sounds) {
            val obj = JSONObject().apply {
                put("id", s.id)
                put("name", s.name)
                put("filePath", s.filePath)
                put("dateAdded", s.dateAdded)
            }
            arr.put(obj)
        }
        prefs.customSoundsJson = arr.toString()
    }

    /**
     * Preview playback that reliably supports STOP, auto-stop after 8 seconds,
     * and accurate state notification.
     */
    fun playPreview(
        context: Context,
        soundUriOrPath: String,
        onFinished: (() -> Unit)? = null
    ) {
        stopPreview()

        try {
            val player = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .setUsage(AudioAttributes.USAGE_NOTIFICATION_RINGTONE)
                        .build()
                )
                if (soundUriOrPath.startsWith("/")) {
                    setDataSource(soundUriOrPath)
                } else if (soundUriOrPath == "alarm") {
                    val uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                        ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
                    setDataSource(context, uri)
                } else if (soundUriOrPath == "ringtone") {
                    val uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
                        ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
                    setDataSource(context, uri)
                } else if (soundUriOrPath.isNotBlank()) {
                    setDataSource(context, Uri.parse(soundUriOrPath))
                } else {
                    val defaultUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
                    setDataSource(context, defaultUri)
                }
                setVolume(0.0f, 0.0f)
                prepare()
                start()
            }

            val prefs = PreferencesManager(context)
            val maxVolume = if (prefs.volumeMode == "custom") {
                (prefs.customVolume / 100f).coerceIn(0.01f, 1.0f)
            } else {
                1.0f
            }

            // Smooth volume fade in over 1.5 seconds
            val fadeHandler = Handler(Looper.getMainLooper())
            var step = 0f
            val fadeRunnable = object : Runnable {
                override fun run() {
                    try {
                        if (activePlayer == player && player.isPlaying) {
                            step += 0.1f * maxVolume
                            val vol = minOf(maxVolume, step)
                            player.setVolume(vol, vol)
                            if (vol < maxVolume) {
                                fadeHandler.postDelayed(this, 150)
                            }
                        }
                    } catch (_: Exception) {}
                }
            }
            fadeHandler.postDelayed(fadeRunnable, 150)

            activePlayer = player
            currentPlayingUri = soundUriOrPath
            isPausedState = false
            onPlayingStateListener?.invoke(true)
            onPlaybackStateListener?.invoke(AudioPlaybackState.PLAYING, soundUriOrPath)

            player.setOnCompletionListener {
                stopPreview()
                onFinished?.invoke()
            }

            // Safety timeout: Auto-stop after 12 seconds so it NEVER loops indefinitely
            autoStopRunnable = Runnable {
                stopPreview()
                onFinished?.invoke()
            }
            mainHandler.postDelayed(autoStopRunnable!!, 12000L)

        } catch (e: Exception) {
            stopPreview()
            onFinished?.invoke()
        }
    }

    fun pausePreview() {
        try {
            activePlayer?.let {
                if (it.isPlaying) {
                    it.pause()
                    isPausedState = true
                    autoStopRunnable?.let { r -> mainHandler.removeCallbacks(r) }
                    onPlayingStateListener?.invoke(false)
                    onPlaybackStateListener?.invoke(AudioPlaybackState.PAUSED, currentPlayingUri)
                }
            }
        } catch (_: Exception) {}
    }

    fun resumePreview() {
        try {
            activePlayer?.let {
                if (isPausedState) {
                    it.start()
                    isPausedState = false
                    onPlayingStateListener?.invoke(true)
                    onPlaybackStateListener?.invoke(AudioPlaybackState.PLAYING, currentPlayingUri)

                    autoStopRunnable?.let { r -> mainHandler.removeCallbacks(r) }
                    autoStopRunnable = Runnable {
                        stopPreview()
                    }
                    mainHandler.postDelayed(autoStopRunnable!!, 12000L)
                }
            }
        } catch (_: Exception) {}
    }

    fun stopPreview() {
        autoStopRunnable?.let { mainHandler.removeCallbacks(it) }
        autoStopRunnable = null

        try {
            activePlayer?.let {
                if (it.isPlaying) {
                    it.stop()
                }
                it.release()
            }
        } catch (_: Exception) {}
        activePlayer = null
        currentPlayingUri = null
        isPausedState = false
        onPlayingStateListener?.invoke(false)
        onPlaybackStateListener?.invoke(AudioPlaybackState.STOPPED, null)
    }
}
