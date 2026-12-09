package com.layzen.bdotools.feature.gameinfo.data

import com.layzen.bdotools.feature.gameinfo.domain.grid.GridStep
import com.layzen.bdotools.feature.gameinfo.domain.ping.PingSettings
import com.layzen.bdotools.feature.gameinfo.domain.ping.InfoMetric
import com.layzen.bdotools.feature.gameinfo.domain.ping.PingSettingsRepository

/**
 * Читает настройки из строки с разделителями. Поле с индексом 4 зарезервировано для совместимости
 * с сохранениями, в которых там был режим FPS. Новые поля добавляются в конец.
 *
 * @property storage где лежит строка
 */
class PingSettingsRepositoryImpl(private val storage: PingSettingsStorage) : PingSettingsRepository {
    override suspend fun settings(): PingSettings {
        val parts = storage.read()?.split(SEPARATOR) ?: return PingSettings()
        val shown = parts.getOrNull(0)?.toBooleanStrictOrNull() ?: return PingSettings()
        val scale = parts.getOrNull(1)?.toIntOrNull() ?: return PingSettings()
        val opacity = parts.getOrNull(2)?.toIntOrNull() ?: return PingSettings()
        val fpsShown = parts.getOrNull(3)?.toBooleanStrictOrNull() ?: false
        val gridShown = parts.getOrNull(5)?.toBooleanStrictOrNull() ?: false
        val gridStep = GridStep.entries.firstOrNull { it.name == parts.getOrNull(6) } ?: GridStep.Medium
        val gridOpacity = parts.getOrNull(7)?.toIntOrNull() ?: PingSettings().gridOpacity
        val timeShown = parts.getOrNull(8)?.toBooleanStrictOrNull() ?: false
        val gameTimeShown = parts.getOrNull(9)?.toBooleanStrictOrNull() ?: false
        val separate = parts.getOrNull(10)?.split(';').orEmpty().mapNotNull { name -> InfoMetric.entries.find { it.name == name } }.toSet()
        val vertical = parts.getOrNull(11)?.toBooleanStrictOrNull() ?: false
        return PingSettings(shown, scale, opacity, fpsShown, gridShown, gridStep, gridOpacity, timeShown, gameTimeShown, separate, vertical)
    }

    override suspend fun save(settings: PingSettings) = storage.write(
        listOf(
            settings.shown, settings.scale, settings.opacity, settings.fpsShown, "",
            settings.gridShown, settings.gridStep.name, settings.gridOpacity, settings.timeShown, settings.gameTimeShown,
            settings.separate.joinToString(";") { it.name }, settings.vertical,
        ).joinToString(SEPARATOR),
    )

    private companion object {
        const val SEPARATOR = ","
    }
}
