package com.linkvault.app.utils

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

enum class ThemeMode {
    SYSTEM, LIGHT, DARK;

    companion object {
        fun fromName(name: String?): ThemeMode =
            entries.firstOrNull { it.name == name } ?: SYSTEM
    }
}

/** Tiny SharedPreferences-backed store for app preferences. */
class SettingsStore(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences("linkvault_settings", Context.MODE_PRIVATE)

    private val _themeMode = MutableStateFlow(ThemeMode.fromName(prefs.getString(KEY_THEME, null)))
    val themeMode: StateFlow<ThemeMode> = _themeMode

    private val _detectionEnabled = MutableStateFlow(prefs.getBoolean(KEY_DETECTION, true))
    val detectionEnabled: StateFlow<Boolean> = _detectionEnabled

    fun setThemeMode(mode: ThemeMode) {
        prefs.edit().putString(KEY_THEME, mode.name).apply()
        _themeMode.value = mode
    }

    fun setDetectionEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_DETECTION, enabled).apply()
        _detectionEnabled.value = enabled
    }

    /** Hash of the last clipboard text we looked at, so we do not re-process it on every launch. */
    var lastClipHash: Int?
        get() = if (prefs.contains(KEY_LAST_CLIP)) prefs.getInt(KEY_LAST_CLIP, 0) else null
        set(value) {
            if (value == null) prefs.edit().remove(KEY_LAST_CLIP).apply()
            else prefs.edit().putInt(KEY_LAST_CLIP, value).apply()
        }

    private companion object {
        const val KEY_THEME = "theme_mode"
        const val KEY_DETECTION = "clipboard_detection"
        const val KEY_LAST_CLIP = "last_clip_hash"
    }
}
