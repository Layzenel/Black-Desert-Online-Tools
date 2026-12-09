package com.layzen.bdotools.uikit.components

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/** Визуальная перестановка вкладок с разной шириной: соседние вкладки освобождают место вставки. */
internal class TabReorderState {
    /** Фактическая ширина каждой вкладки в пикселях. */
    val widths = mutableStateMapOf<Int, Int>()
    /** Расстояние между вкладками в пикселях. */
    var gap = 0f
    /** Применение нового порядка после отпускания мыши. */
    var onMove: (Int, Int) -> Unit = { _, _ -> }
    /** Индекс вкладки под курсором во время переноса. */
    var dragged by mutableStateOf<Int?>(null)
        private set
    /** Сдвиг переносимой вкладки относительно исходного места. */
    var offset by mutableFloatStateOf(0f)
        private set

    /** Начинает перенос вкладки. */
    fun start(index: Int) { dragged = index; offset = 0f }

    /** Двигает вкладку, ограничивая перенос краями ряда. */
    fun drag(delta: Float) {
        val from = dragged ?: return
        val min = -(0 until from).sumOf { widths.getValue(it).toDouble() + gap }.toFloat()
        val max = (from + 1 until widths.size).sumOf { widths.getValue(it).toDouble() + gap }.toFloat()
        offset = (offset + delta).coerceIn(min, max)
    }

    /** Индекс, на который встанет вкладка при отпускании. */
    fun target(): Int {
        var index = dragged ?: return 0
        var remaining = offset
        if (offset > 0) {
            while (remaining > 0 && widths.containsKey(index + 1)) {
                val step = widths.getValue(index + 1) + gap
                if (remaining < step / 2) break
                remaining -= step
                index++
            }
        } else {
            while (remaining < 0 && widths.containsKey(index - 1)) {
                val step = widths.getValue(index - 1) + gap
                if (-remaining < step / 2) break
                remaining += step
                index--
            }
        }
        return index
    }

    /** Сдвиг соседа, освобождающего место для переносимой вкладки. */
    fun shiftOf(index: Int): Float {
        val from = dragged ?: return 0f
        val to = target()
        val step = (widths[from] ?: 0) + gap
        return when {
            index in from + 1..to -> -step
            index in to until from -> step
            else -> 0f
        }
    }

    /** Координата подсвеченного места вставки. */
    fun insertionStart(): Float {
        val from = dragged ?: return 0f
        val to = target()
        val start = (0 until minOf(from, to)).sumOf { widths.getValue(it).toDouble() + gap }.toFloat()
        return if (to <= from) start else start + (from + 1..to).sumOf { widths.getValue(it).toDouble() + gap }.toFloat()
    }

    /** Заканчивает перенос и передаёт новый порядок владельцу вкладок. */
    fun end() {
        val from = dragged ?: return
        val to = target()
        cancel()
        if (from != to) onMove(from, to)
    }

    /** Отменяет жест, сохраняя исходный порядок. */
    fun cancel() { dragged = null; offset = 0f }
}
