package com.layzen.bdotools.feature.gameinfo.domain.time

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Instant

class GameDayCycleTest {
    @Test
    fun switchesAtMoscowBoundariesEvenAcrossMidnight() {
        assertEquals(GameDayCycle(false, 9_600), cycleAt("2026-12-07T21:00:00Z"))
        assertEquals(GameDayCycle(false, 1), cycleAt("2026-12-07T23:39:59Z"))
        assertEquals(GameDayCycle(true, 2_400), cycleAt("2026-12-07T23:40:00Z"))
        assertEquals(GameDayCycle(true, 2_399), cycleAt("2026-12-07T23:40:01Z"))
        assertEquals(GameDayCycle(true, 1), cycleAt("2026-12-08T00:19:59Z"))
        assertEquals(GameDayCycle(false, 12_000), cycleAt("2026-12-08T00:20:00Z"))
        assertEquals(GameDayCycle(true, 2_400), cycleAt("2026-12-08T03:40:00Z"))
    }

    private fun cycleAt(isoTime: String) = GameDayCycle.at(Instant.parse(isoTime))
}
