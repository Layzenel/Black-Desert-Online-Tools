package com.layzen.bdotools.feature.comboassist.presentation.state

import com.layzen.bdotools.feature.comboassist.domain.combo.cells
import com.layzen.bdotools.feature.comboassist.presentation.event.ComboEvent

/** Ряд для дополнительных умений и общие ограничения добавления из редактора. */
internal enum class ExtraSkillTarget {
    Optional,
    Filler;

    /** Событие добавления умения в этот ряд. */
    fun add(skillNo: Int): ComboEvent = when (this) {
        Optional -> ComboEvent.AddPool(skillNo)
        Filler -> ComboEvent.AddFiller(skillNo)
    }

    /** Умения класса, доступные для добавления в этот ряд. */
    fun candidates(state: ComboState): List<SkillItem> {
        val combo = state.edited ?: return emptyList()
        if (this == Optional) {
            val added = combo.pool.toSet()
            return state.skills.values.filter { it.skillNo !in added }
        }
        val used = combo.cells().mapNotNull { it.second.skillNo }.toSet() + combo.fillers
        return state.skills.values.filter {
            it.skillNo !in used && !it.skill.onlyAfter && it.skill.cooldownMs > 0 && it.damage != false
        }
    }
}
