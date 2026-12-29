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

/** Ставит карточку под иконкой, если она помещается, иначе над ней или на стороне с большим свободным местом. */
internal fun poolTooltipPosition(anchor: Rectangle, size: Dimension, screen: Rectangle, gap: Int): Point {
    val below = anchor.y + anchor.height + gap
    val above = anchor.y - gap - size.height
    val screenBottom = screen.y + screen.height
    val y = when {
        below + size.height <= screenBottom -> below
        above >= screen.y -> above
        screenBottom - below >= anchor.y - gap - screen.y -> below
        else -> above
    }
    val centeredX = anchor.x + (anchor.width - size.width) / 2
    return Point(
        centeredX.coerceIn(screen.x, maxOf(screen.x, screen.x + screen.width - size.width)),
        y.coerceIn(screen.y, maxOf(screen.y, screenBottom - size.height)),
    )
}
