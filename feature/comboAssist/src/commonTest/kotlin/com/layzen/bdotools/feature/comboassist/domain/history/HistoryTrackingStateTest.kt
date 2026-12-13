package com.layzen.bdotools.feature.comboassist.domain.history

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class HistoryTrackingStateTest {
    private val area = HistoryTrackingArea(0.1, 0.2, 0.2, 0.1)

    @Test
    fun hiddenOrUnknownHistoryNeedsManualArea() {
        assertFalse(HistoryTrackingState().enabled)
        assertFalse(HistoryTrackingState(configuredVisible = false).enabled)
        assertTrue(HistoryTrackingState(configuredVisible = true).enabled)
        assertTrue(HistoryTrackingState(configuredVisible = false, manualArea = area).enabled)
        assertTrue(HistoryTrackingState(manualArea = area).enabled)
    }

    @Test
    fun selectionPausesBothSources() {
        assertFalse(HistoryTrackingState(configuredVisible = true, selectionArea = area).enabled)
        assertFalse(HistoryTrackingState(manualArea = area, selectionArea = area).enabled)
    }

    @Test
    fun keepsValidSizeInsideScreenAndRejectsInvalidCoordinates() {
        assertEquals(area.copy(left = 0.0, top = 0.9), area.copy(left = -1.0, top = 2.0).bounded())
        assertNull(area.copy(left = Double.NaN).bounded())
        assertNull(area.copy(height = 0.0).bounded())
        assertNull(area.copy(width = 1.1).bounded())
    }
}
