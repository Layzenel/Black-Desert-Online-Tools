package com.layzen.bdotools.feature.comboassist.presentation.ui.overlay

import com.layzen.bdotools.feature.comboassist.domain.history.HistoryTrackingArea
import java.awt.Point
import java.awt.Rectangle
import kotlin.math.roundToInt

/** Переводит нормализованную область в логические координаты AWT одного экрана, независимо от его DPI. */
internal class HistoryAreaPlacement(private val screen: Rectangle, private val area: HistoryTrackingArea) {
    /** Ширина рамки в логических пикселях AWT. */
    val width: Int = (area.width * screen.width).roundToInt().coerceIn(1, screen.width)

    /** Высота рамки в логических пикселях AWT. */
    val height: Int = (area.height * screen.height).roundToInt().coerceIn(1, screen.height)

    /** Начальное место рамки внутри экрана. */
    fun initialPosition(): Point = clamp(Point(
        screen.x + (area.left * screen.width).roundToInt(),
        screen.y + (area.top * screen.height).roundToInt(),
    ))

    /** Ограничивает перемещение рамки границами того экрана, который захватывает распознаватель. */
    fun clamp(point: Point): Point = Point(
        point.x.coerceIn(screen.x, screen.x + screen.width - width),
        point.y.coerceIn(screen.y, screen.y + screen.height - height),
    )

    /** Подтверждённое положение; размер шаблона сохраняется без повторного округления. */
    fun confirmedAt(point: Point): HistoryTrackingArea {
        val fitted = clamp(point)
        return area.copy(
            left = ((fitted.x - screen.x).toDouble() / screen.width).coerceIn(0.0, 1.0 - area.width),
            top = ((fitted.y - screen.y).toDouble() / screen.height).coerceIn(0.0, 1.0 - area.height),
        )
    }

    /** Положение панели вне области захвата: под рамкой или над ней возле нижнего края экрана. */
    fun actionsPosition(frame: Point, panelWidth: Int, panelHeight: Int, gap: Int): Point {
        val below = frame.y + height + gap
        val y = if (below + panelHeight <= screen.y + screen.height) below else frame.y - panelHeight - gap
        return Point(
            frame.x.coerceIn(screen.x, (screen.x + screen.width - panelWidth).coerceAtLeast(screen.x)),
            y.coerceIn(screen.y, (screen.y + screen.height - panelHeight).coerceAtLeast(screen.y)),
        )
    }
}
