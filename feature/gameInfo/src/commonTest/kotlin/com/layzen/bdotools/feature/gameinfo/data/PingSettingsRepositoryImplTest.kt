package com.layzen.bdotools.feature.gameinfo.data

import com.layzen.bdotools.feature.gameinfo.domain.grid.GridStep
import com.layzen.bdotools.feature.gameinfo.domain.ping.InfoMetric
import com.layzen.bdotools.feature.gameinfo.domain.ping.PingSettings
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class PingSettingsRepositoryImplTest {
    /** Хранилище в памяти. */
    private class MemoryStorage(var text: String? = null) : PingSettingsStorage {
        override fun read(): String? = text
        override suspend fun write(text: String) { this.text = text }
    }

    @Test
    fun savedSettingsReadBack() = runTest {
        val repository = PingSettingsRepositoryImpl(MemoryStorage())
        val settings = PingSettings(
            shown = true, scale = 150, opacity = 70, fpsShown = true,
            gridShown = true, gridStep = GridStep.Game, timeShown = true, gameTimeShown = true,
            separate = setOf(InfoMetric.Ping, InfoMetric.GameTime), vertical = true,
        )
        repository.save(settings)
        assertEquals(settings, repository.settings())
    }

    @Test
    fun settingsSavedBeforeFpsReadWithFpsOff() = runTest {
        assertEquals(PingSettings(true, 80, 60, fpsShown = false), PingSettingsRepositoryImpl(MemoryStorage("true,80,60")).settings())
    }

    @Test
    fun legacyFpsStyleDoesNotShiftSettings() = runTest {
        val storage = MemoryStorage("true,150,70,true,Detailed,true,Game,85,true")
        assertEquals(
            PingSettings(true, 150, 70, true, true, GridStep.Game, 85, timeShown = true),
            PingSettingsRepositoryImpl(storage).settings(),
        )
    }

    @Test
    fun brokenTextIsDefault() = runTest {
        assertEquals(PingSettings(), PingSettingsRepositoryImpl(MemoryStorage("yes,big")).settings())
    }

    @Test
    fun unknownSeparateMetricsAreIgnored() = runTest {
        val storage = MemoryStorage("true,100,100,false,,false,Medium,100,false,false,Ping;Future,true")
        val settings = PingSettingsRepositoryImpl(storage).settings()
        assertEquals(setOf(InfoMetric.Ping), settings.separate)
        assertEquals(true, settings.vertical)
    }
}
