package com.layzen.bdotools.feature.gameinfo.data

import com.layzen.bdotools.core.diagnostics.DesktopDiagnostics
import java.util.prefs.BackingStoreException
import java.util.prefs.Preferences
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Настройки пинга в `Preferences` пользователя: они про программу, а не про аккаунт игры. */
internal class DesktopPingSettingsStorage : PingSettingsStorage {
    private val preferences: Preferences = Preferences.userRoot().node("bdo-tools/game-info")
    // Быстрые изменения должны попасть в реестр в том же порядке, в котором их сделал игрок.
    private val writes = Dispatchers.IO.limitedParallelism(1)

    override fun read(): String? = preferences.get(KEY, null)

    override suspend fun write(text: String) = withContext(writes) {
        try {
            preferences.put(KEY, text)
            preferences.flush()
        } catch (error: BackingStoreException) {
            DesktopDiagnostics.failure("ping_settings_write", error)
        } catch (error: SecurityException) {
            DesktopDiagnostics.failure("ping_settings_write", error)
        }
    }

    private companion object {
        const val KEY = "ping"
    }
}

internal actual fun createPingSettingsStorage(): PingSettingsStorage = DesktopPingSettingsStorage()
