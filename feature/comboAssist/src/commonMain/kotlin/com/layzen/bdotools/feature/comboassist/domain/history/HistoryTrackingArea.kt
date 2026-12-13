package com.layzen.bdotools.feature.comboassist.domain.history

/**
 * Прямоугольник чтения истории в долях основного экрана.
 *
 * @property left левый край
 * @property top верхний край
 * @property width ширина шаблона распознавания
 * @property height высота шаблона распознавания
 */
data class HistoryTrackingArea(val left: Double, val top: Double, val width: Double, val height: Double) {
    /** Область с тем же размером внутри экрана; некорректный размер или координаты дают `null`. */
    fun bounded(): HistoryTrackingArea? {
        if (!left.isFinite() || !top.isFinite() || !width.isFinite() || !height.isFinite()) return null
        if (width <= 0.0 || height <= 0.0 || width > 1.0 || height > 1.0) return null
        return copy(left = left.coerceIn(0.0, 1.0 - width), top = top.coerceIn(0.0, 1.0 - height))
    }
}
