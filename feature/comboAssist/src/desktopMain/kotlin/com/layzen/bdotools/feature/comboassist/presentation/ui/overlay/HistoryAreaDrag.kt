package com.layzen.bdotools.feature.comboassist.presentation.ui.overlay

import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import java.awt.MouseInfo
import java.awt.Point
import java.awt.Window

/** Двигает только рамку, оставляя панель действий кликабельной и ограничивая перемещение экраном. */
internal fun Modifier.historyAreaDrag(
    window: Window,
    placement: HistoryAreaPlacement,
    onMove: (Point) -> Unit,
): Modifier = pointerInput(window, placement) {
    var mouseStart = Point()
    var windowStart = Point()
    detectDragGestures(
        onDragStart = {
            mouseStart = MouseInfo.getPointerInfo()?.location ?: Point()
            windowStart = window.location
        },
    ) { change, _ ->
        change.consume()
        val mouse = MouseInfo.getPointerInfo()?.location ?: return@detectDragGestures
        val point = placement.clamp(Point(windowStart.x + mouse.x - mouseStart.x, windowStart.y + mouse.y - mouseStart.y))
        window.setLocation(point)
        onMove(point)
    }
}
