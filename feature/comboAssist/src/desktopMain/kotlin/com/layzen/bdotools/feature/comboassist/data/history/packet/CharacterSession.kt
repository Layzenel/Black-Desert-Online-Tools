package com.layzen.bdotools.feature.comboassist.data.history.packet

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/** Номер персонажа нужен только для обнаружения смены. В сетевую часть передаём счётчик без CharacterNo. */
internal class CharacterSession {
    private var current: String? = null
    private val changes = MutableStateFlow(0L)
    val generation: StateFlow<Long> = changes

    fun observe(character: String): Boolean {
        val changed = current != null && current != character
        current = character
        if (changed) {
            changes.value++
        }
        return changed
    }
}
