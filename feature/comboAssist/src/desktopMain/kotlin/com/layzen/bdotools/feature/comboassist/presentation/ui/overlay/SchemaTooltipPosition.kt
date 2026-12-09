package com.layzen.bdotools.feature.comboassist.presentation.ui.overlay

import java.awt.Dimension
import java.awt.Point
import java.awt.Rectangle

/** Ставит карточку сбоку от иконки [anchor] и удерживает её в границах рабочего экрана [screen]. */
internal fun schemaTooltipPosition(anchor: Rectangle, size: Dimension, screen: Rectangle, gap: Int): Point {
    val right = anchor.x + anchor.width + gap
    val left = anchor.x - gap - size.width
    val x = if (right + size.width <= screen.x + screen.width) right else left
    return Point(
        x.coerceIn(screen.x, maxOf(screen.x, screen.x + screen.width - size.width)),
        anchor.y.coerceIn(screen.y, maxOf(screen.y, screen.y + screen.height - size.height)),
    )
}
