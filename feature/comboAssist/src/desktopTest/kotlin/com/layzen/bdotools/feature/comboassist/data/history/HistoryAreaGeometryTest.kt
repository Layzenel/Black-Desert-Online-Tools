package com.layzen.bdotools.feature.comboassist.data.history

import com.layzen.bdotools.feature.comboassist.domain.history.HistoryTrackingArea
import java.awt.Rectangle
import java.awt.image.BufferedImage
import java.awt.Color
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class HistoryAreaGeometryTest {
    @Test
    fun manualGeometryKeepsFrameAndPrimaryScreenOffsetAtScaledDpi() {
        val bounds = Rectangle(100, 200, 2048, 1152)
        val area = HistoryTrackingArea(13.0 / bounds.width, 500.0 / bounds.height, 242.0 / 2560, 54.0 / 1440)
        val geometry = HistoryGeometry.forArea(area, bounds, 1.25)
        assertEquals(Rectangle(113, 700, 194, 43), geometry.logicalRect)
        assertEquals(242, geometry.width)
        assertEquals(54, geometry.height)
    }

    @Test
    fun disabledHistoryNeverCapturesAndReenableBuildsFreshGeometry() {
        var captures = 0
        var geometries = 0
        val bounds = Rectangle(0, 0, 2560, 1440)
        val automatic = HistoryGeometry.forBounds(null, bounds, 1.0).area()
        val reader = HistoryFrameReader(
            { IconMatch(null, Double.MAX_VALUE, Double.MAX_VALUE) }, WatchLog(null),
            { geometry -> captures++; BufferedImage(geometry.width, geometry.height, BufferedImage.TYPE_INT_RGB) },
            { area -> geometries++; HistoryGeometry.forArea(area, bounds, 1.0) },
        )
        assertNull(reader.read(null, 0))
        assertEquals(0, captures)
        reader.read(automatic, 33)
        reader.read(null, 66)
        reader.read(null, 99)
        assertEquals(1, captures)
        reader.read(automatic, 132)
        assertEquals(2, captures)
        assertEquals(2, geometries)
    }

    @Test
    fun movingAreaDoesNotEmitExistingRecognizableHistoryLine() {
        val bounds = Rectangle(0, 0, 2560, 1440)
        val original = HistoryGeometry.forBounds(null, bounds, 1.0).area()
        val icon = BufferedImage(30, 30, BufferedImage.TYPE_INT_RGB)
        icon.createGraphics().apply { color = Color.WHITE; fillRect(0, 0, 30, 30); dispose() }
        val frame = BufferedImage(242, 54, BufferedImage.TYPE_INT_RGB)
        frame.createGraphics().apply {
            drawImage(icon, 1, 22, null)
            color = Color.WHITE
            fillRect(40, 28, 100, 14)
            dispose()
        }
        var currentFrame = frame
        val reader = HistoryFrameReader(
            { image ->
                if (image.getRGB(15, 15) == Color.WHITE.rgb) IconMatch(7, 0.0, 100.0)
                else IconMatch(null, Double.MAX_VALUE, Double.MAX_VALUE)
            },
            WatchLog(null), { currentFrame },
            { HistoryGeometry.forArea(it, bounds, 1.0) },
        )
        assertNull(reader.read(original, 0))
        assertNull(reader.read(original, 33))
        assertNull(reader.read(null, 66))
        val moved = original.copy(left = 0.4)
        assertNull(reader.read(moved, 99))
        assertNull(reader.read(moved, 132))
        assertNull(reader.read(moved, 165))
        currentFrame = BufferedImage(242, 54, BufferedImage.TYPE_INT_RGB)
        assertNull(reader.read(moved, 198))
        currentFrame = frame
        assertEquals(7, reader.read(moved, 231))
        assertNull(reader.read(moved, 264))
    }
}
