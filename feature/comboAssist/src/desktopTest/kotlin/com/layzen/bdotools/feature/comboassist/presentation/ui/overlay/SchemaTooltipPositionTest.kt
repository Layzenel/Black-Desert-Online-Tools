package com.layzen.bdotools.feature.comboassist.presentation.ui.overlay

import java.awt.Dimension
import java.awt.Point
import java.awt.Rectangle
import kotlin.test.Test
import kotlin.test.assertEquals

class SchemaTooltipPositionTest {
    private val screen = Rectangle(0, 0, 1920, 1080)
    private val card = Dimension(420, 600)

    @Test
    fun usesRightOfSkillWhenThereIsRoom() {
        assertEquals(Point(150, 100), schemaTooltipPosition(Rectangle(100, 100, 44, 44), card, screen, 6))
    }

    @Test
    fun usesLeftAndMovesUpAtBottomRightEdge() {
        assertEquals(Point(1374, 480), schemaTooltipPosition(Rectangle(1800, 1000, 44, 44), card, screen, 6))
    }

    @Test
    fun keepsCoordinatesOnMonitorLeftOfPrimary() {
        assertEquals(Point(-526, 100), schemaTooltipPosition(Rectangle(-100, 100, 44, 44), card, Rectangle(-1920, 0, 1920, 1080), 6))
    }

    @Test
    fun centersPoolCardBelowIconWhenItFits() {
        assertEquals(Point(312, 150), poolTooltipPosition(Rectangle(500, 100, 44, 44), card, screen, 6))
    }

    @Test
    fun flipsPoolCardAboveAndKeepsItOnTheSameMonitor() {
        val monitor = Rectangle(-1920, 0, 1920, 1080)
        assertEquals(Point(-420, 294), poolTooltipPosition(Rectangle(-44, 900, 44, 44), card, monitor, 6))
    }
}
