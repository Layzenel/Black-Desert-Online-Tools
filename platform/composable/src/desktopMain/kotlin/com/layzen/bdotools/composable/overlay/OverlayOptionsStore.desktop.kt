package com.layzen.bdotools.composable.overlay

import java.util.prefs.Preferences

/** Настройки оверлея — в `Preferences`, узел `bdo-tools/overlay`; места окон — отдельно ([clearSavedPositions]). */
internal actual object OverlayOptionsStore {
    private val preferences: Preferences = Preferences.userRoot().node("bdo-tools/overlay")

    actual val supported: Boolean = true

    actual fun loadBoolean(key: String, default: Boolean): Boolean = preferences.getBoolean(key, default)

    actual fun loadInt(key: String, default: Int): Int = preferences.getInt(key, default)

    actual fun saveBoolean(key: String, value: Boolean) {
        preferences.putBoolean(key, value)
        preferences.flush()
    }

    actual fun saveInt(key: String, value: Int) {
        preferences.putInt(key, value)
        preferences.flush()
    }

    actual fun clearPositions() = clearSavedPositions()
}
