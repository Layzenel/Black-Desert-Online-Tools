package com.layzen.bdotools.feature.comboassist.domain.combo

import kotlin.test.Test
import kotlin.test.assertEquals

class ComboGroupsTest {
    private val combos = listOf(Combo("a1", "", "a"), Combo("b1", "", "b"), Combo("a2", "", "a"), Combo("c1", "", "c"))

    @Test
    fun groupsByFirstAppearance() {
        assertEquals(listOf("a1", "a2", "b1", "c1"), combos.groupedByClass().map { it.id })
    }

    @Test
    fun movesWholeClassWithItsCombos() {
        assertEquals(listOf("c1", "a1", "a2", "b1"), combos.withClassGroupMoved(2, 0).map { it.id })
        assertEquals(listOf("b1", "a1", "a2", "c1"), combos.withClassGroupMoved(0, 1).map { it.id })
        assertEquals(combos, combos.withClassGroupMoved(0, 5))
    }
}
