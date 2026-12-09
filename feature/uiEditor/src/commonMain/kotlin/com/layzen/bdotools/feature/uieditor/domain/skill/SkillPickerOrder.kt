package com.layzen.bdotools.feature.uieditor.domain.skill

import com.layzen.bdotools.core.skill.domain.CrowdControl

/** Группировка умений по защите или контролям; внутри группы сохраняется порядок слотов и имён. */
enum class SkillPickerOrder {
    Slots,
    Protection,
    Control,
    ;

    /** Больший ранг идёт первым; умения без выбранных эффектов идут последними. */
    fun rank(effects: SkillEffects?, hidePveControls: Boolean): Int = when (this) {
        Slots -> 0
        Protection -> effects?.defenses.orEmpty().distinctBy { it.effect }
            .sumOf { 1 shl (DefenseEffect.entries.lastIndex - it.effect.ordinal) }
        Control -> effects?.let { if (hidePveControls) it.pvpControls else it.controls }.orEmpty()
            .distinctBy { it.type }.sumOf { 1 shl (CrowdControl.entries.lastIndex - it.type.ordinal) }
    }
}
