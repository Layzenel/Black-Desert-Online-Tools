package com.layzen.bdotools.feature.uieditor.domain.skill

import com.layzen.bdotools.core.skill.domain.CrowdControl
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class SkillPickerOrderTest {
    @Test
    fun groupsProtectionTypesBeforeUnprotectedSkills() {
        val armor = SkillEffects(listOf(SkillDefense(DefenseEffect.SuperArmor, emptyList())), emptyList())
        val guard = SkillEffects(listOf(SkillDefense(DefenseEffect.ForwardGuard, emptyList())), emptyList())
        assertTrue(SkillPickerOrder.Protection.rank(armor, true) > SkillPickerOrder.Protection.rank(guard, true))
        assertTrue(SkillPickerOrder.Protection.rank(guard, true) > SkillPickerOrder.Protection.rank(null, true))
    }

    @Test
    fun hiddenPveControlsDoNotAffectOrder() {
        val effects = SkillEffects(emptyList(), listOf(SkillControl(CrowdControl.Stun, true, emptyList())))
        assertEquals(0, SkillPickerOrder.Control.rank(effects, true))
        assertTrue(SkillPickerOrder.Control.rank(effects, false) > 0)
    }
}
