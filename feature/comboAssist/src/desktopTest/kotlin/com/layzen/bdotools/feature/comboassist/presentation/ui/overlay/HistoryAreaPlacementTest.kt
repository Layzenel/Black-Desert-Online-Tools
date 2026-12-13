package com.layzen.bdotools.feature.comboassist.presentation.ui.overlay

import com.layzen.bdotools.feature.comboassist.domain.history.HistoryTrackingArea
import com.layzen.bdotools.feature.comboassist.data.history.HistoryGeometry
import java.awt.Point
import java.awt.Rectangle
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Нормализованные координаты не зависят от DPI, а панель не пересекается с областью захвата. */
class HistoryAreaPlacementTest {
    @Test
    fun keepsScreenOriginAndOriginalSizeWhenConfirmingMovement() {
        val area = HistoryTrackingArea(0.1, 0.2, 0.2, 0.05)
        val placement = HistoryAreaPlacement(Rectangle(100, 50, 1000, 800), area)
        assertEquals(Point(200, 210), placement.initialPosition())
        assertEquals(area.copy(left = 0.4, top = 0.5), placement.confirmedAt(Point(500, 450)))
        assertEquals(area.copy(left = 0.8, top = 0.95), placement.confirmedAt(Point(2000, 2000)))
        assertEquals(area.copy(left = 0.0, top = 0.0), placement.confirmedAt(Point(-100, -100)))
    }

    @Test
    fun normalizedConfirmationIsTheSameAtDifferentLogicalScreenSizes() {
        val area = HistoryTrackingArea(0.1, 0.2, 0.2, 0.05)
        val full = HistoryAreaPlacement(Rectangle(0, 0, 2560, 1440), area)
        val scaled = HistoryAreaPlacement(Rectangle(0, 0, 1280, 720), area)
        assertEquals(full.confirmedAt(Point(1024, 720)), scaled.confirmedAt(Point(512, 360)))
    }

    @Test
    fun frameAndCaptureHaveTheSameBoundsAtFractionalDpiAndUiScale() {
        val screen = Rectangle(100, 50, 1000, 800)
        for (dpi in listOf(1.0, 1.25, 1.5, 2.0)) {
            for (scale in listOf(0.8, 0.95, 1.0, 1.1)) {
                val area = HistoryTrackingArea(0.1, 0.2, 242 * scale / (screen.width * dpi), 54 * scale / (screen.height * dpi))
                val placement = HistoryAreaPlacement(screen, area)
                val position = Point(screen.x + 13, screen.y + 17)
                val capture = HistoryGeometry.forArea(placement.confirmedAt(position), screen, dpi).logicalRect
                assertEquals(Rectangle(position.x, position.y, placement.width, placement.height), capture)
            }
        }
    }

    @Test
    fun positionsActionsBelowFrameOrAboveItAtBottomOfScreen() {
        val placement = HistoryAreaPlacement(Rectangle(0, 0, 1000, 800), HistoryTrackingArea(0.1, 0.2, 0.2, 0.05))
        val below = placement.actionsPosition(Point(100, 160), 340, 100, 8)
        assertTrue(below.y >= 160 + placement.height)
        val above = placement.actionsPosition(Point(800, 760), 340, 100, 8)
        assertTrue(above.y + 100 <= 760)
        assertTrue(above.x + 340 <= 1000)
    }
}
