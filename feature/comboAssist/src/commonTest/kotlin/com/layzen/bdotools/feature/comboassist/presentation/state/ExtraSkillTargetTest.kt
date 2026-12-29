package com.layzen.bdotools.feature.comboassist.presentation.state

import com.layzen.bdotools.core.skill.domain.Skill
import com.layzen.bdotools.feature.comboassist.domain.combo.Combo
import com.layzen.bdotools.feature.comboassist.domain.combo.ComboCell
import com.layzen.bdotools.feature.comboassist.domain.combo.ComboColumn
import kotlin.test.Test
import kotlin.test.assertEquals

class ExtraSkillTargetTest {
    private val skills = listOf(
        skill(1),
        skill(2),
        skill(3, cooldownMs = 0),
        skill(4, onlyAfter = true),
        skill(5),
    ).associateBy { it.skillNo }

    private val combo = Combo(
        id = "combo",
        name = "Комбо",
        classKey = "striker",
        columns = listOf(ComboColumn.Single(ComboCell(1))),
        fillers = listOf(2),
        pool = listOf(5),
    )

    @Test
    fun optionalCandidatesExcludeOnlySkillsAlreadyInPool() {
        val state = ComboState(combo = combo, skills = skills)
        assertEquals(setOf(1, 2, 3, 4), ExtraSkillTarget.Optional.candidates(state).map { it.skillNo }.toSet())
    }

    @Test
    fun fillerCandidatesMayIncludePoolSkills() {
        val state = ComboState(combo = combo, skills = skills)
        assertEquals(listOf(5), ExtraSkillTarget.Filler.candidates(state).map { it.skillNo })
    }

    private fun skill(id: Int, cooldownMs: Long = 1_000, onlyAfter: Boolean = false): SkillItem =
        SkillItem(id, Skill(setOf("striker"), emptyMap(), "", cooldownMs = cooldownMs, onlyAfter = onlyAfter))
}
