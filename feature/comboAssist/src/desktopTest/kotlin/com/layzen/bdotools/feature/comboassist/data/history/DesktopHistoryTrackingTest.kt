package com.layzen.bdotools.feature.comboassist.data.history

import com.layzen.bdotools.feature.comboassist.domain.history.HistoryTrackingArea
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class DesktopHistoryTrackingTest {
    private val automatic = HistoryTrackingArea(0.0, 0.7, 0.2, 0.1)
    private var configuration = HistoryTrackingConfiguration(false, automatic, "123")
    private var active = true
    private val tracking = DesktopHistoryTracking({ configuration }, { active })

    @Test
    fun manualAreaOverridesHiddenFlagUntilReset() = runTest {
        tracking.refresh()
        assertNull(tracking.captureArea())
        tracking.beginSelection()
        assertEquals(automatic, tracking.current.selectionArea)
        assertNull(tracking.captureArea())
        val manual = automatic.copy(left = 0.4, top = 0.5)
        tracking.confirm(manual.copy(width = 0.9, height = 0.8))
        assertEquals(manual, tracking.captureArea())
        configuration = configuration.copy(visible = true, area = automatic.copy(left = 0.1))
        tracking.refresh()
        assertEquals(manual, tracking.captureArea())
        tracking.reset()
        assertEquals(configuration.area, tracking.captureArea())
    }

    @Test
    fun cancellingSelectionRestoresManualAreaAndRejectsInvalidConfirmation() = runTest {
        tracking.beginSelection()
        tracking.confirm(automatic.copy(left = Double.NaN))
        assertNull(tracking.current.manualArea)
        assertEquals(automatic, tracking.current.selectionArea)
        tracking.confirm(automatic.copy(left = 2.0, top = -1.0))
        val bounded = automatic.copy(left = 0.8, top = 0.0)
        assertEquals(bounded, tracking.captureArea())
        tracking.beginSelection()
        assertNull(tracking.captureArea())
        tracking.cancel()
        assertEquals(bounded, tracking.captureArea())
        tracking.reset()
        assertNull(tracking.captureArea())
    }

    @Test
    fun recognitionDoesNotEnableHiddenHistoryAndCannotSurviveAreaChange() = runTest {
        tracking.refresh()
        tracking.recognized(automatic)
        assertFalse(tracking.current.recognized)
        tracking.beginSelection()
        tracking.confirm(automatic)
        tracking.recognized(automatic)
        assertTrue(tracking.current.recognized)
        tracking.beginSelection()
        tracking.confirm(automatic.copy(left = 0.3))
        tracking.recognized(automatic)
        assertFalse(tracking.current.recognized)
        configuration = configuration.copy(accountKey = "456")
        tracking.refresh()
        assertNull(tracking.current.manualArea)
        assertNull(tracking.captureArea())
    }

    @Test
    fun inactiveGameDoesNotReadConfigurationOrStartSelection() = runTest {
        active = false
        tracking.refresh()
        tracking.beginSelection()
        assertNull(tracking.current.configuredVisible)
        assertNull(tracking.current.selectionArea)
    }
}
