package com.layzen.bdotools.feature.comboassist.presentation.ui.editor

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import com.layzen.bdotools.feature.comboassist.presentation.state.ExtraSkillTarget

/**
 * Перетаскивание умения из списка на холст. Список сообщает, какое умение тянут и где курсор ([move]), холст по этому
 * ищет ячейку-цель ([CellDrop.find]) и, когда умение отпустили ([released]), вставляет его и сбрасывает ([clear]).
 * Координаты — окна, как у границ ячеек холста.
 *
 * @property skillNo умение, которое тянут, или `null`
 * @property pointer где курсор
 * @property released кнопку отпустили: холст должен вставить умение
 */
internal class PaletteDrag {
    private val extraBounds = mutableStateMapOf<ExtraSkillTarget, Rect>()

    /** Ряд опциональных умений или филлеров под курсором. */
    val extraTarget: ExtraSkillTarget?
        get() = extraBounds.entries.firstOrNull { it.value.contains(pointer) }?.key

    /** Границы ряда в координатах холста. */
    fun placeExtra(target: ExtraSkillTarget, bounds: Rect) {
        extraBounds[target] = bounds
    }

    /** Убирает границы ряда после его выхода из композиции. */
    fun removeExtra(target: ExtraSkillTarget) {
        extraBounds.remove(target)
    }

    var skillNo by mutableStateOf<Int?>(null)
        private set
    var pointer by mutableStateOf(Offset.Zero)
        private set
    var released by mutableStateOf(false)
        private set

    /** Умение [skillNo] тянут, курсор в [pointer]. */
    fun move(skillNo: Int, pointer: Offset) {
        this.skillNo = skillNo
        this.pointer = pointer
    }

    /** Кнопку отпустили: холст вставит умение, если курсор над ячейкой. */
    fun release() { if (skillNo != null) released = true }

    /** Сбросить перетаскивание: вставлено или отменено. */
    fun clear() {
        skillNo = null
        released = false
    }
}
