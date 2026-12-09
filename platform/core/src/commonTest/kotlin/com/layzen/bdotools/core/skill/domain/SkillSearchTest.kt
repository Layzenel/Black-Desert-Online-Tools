package com.layzen.bdotools.core.skill.domain

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class SkillSearchTest {
    private val labels = mapOf("Dash" to "Shift", "Attack1" to "ЛКМ", "Attack2" to "ПКМ")
    private val variants = listOf(setOf("Dash", "Attack1"), setOf("Attack2"))

    @Test
    fun matchesNamesAliasesAndPrefixesWithinOneVariant() {
        fun search(query: String) = SkillSearch(query, keyLabel = { labels.getValue(it) }, aliases = "shift=шифт;лкм=lmb")
        assertTrue(search("КУЛАК").matches("Взрывной кулак", variants))
        assertTrue(search("шиф + lmb").matches("Взрывной кулак", variants))
        assertFalse(search("shift пкм").matches("Взрывной кулак", variants))
    }

    @Test
    fun recordedKeysMatchWholeVariantOnly() {
        fun search(actions: Set<String>) = SkillSearch("", actions, { labels.getValue(it) })
        assertTrue(search(setOf("Attack1", "Dash")).matches("", variants))
        assertFalse(search(setOf("Attack1")).matches("", variants))
        assertFalse(search(setOf("Attack1", "Dash", "Attack2")).matches("", variants))
    }

    @Test
    fun trimsAliasesAndAcceptsBlankQueryWithoutSkillDetails() {
        val search = SkillSearch("шифтом lmb", keyLabel = { labels.getValue(it) }, aliases = " ЛКМ = lmb ; Shift = шифт, шифтом ")
        assertTrue(search.matches("", variants))
        assertTrue(SkillSearch("  ", keyLabel = { labels.getValue(it) }).matches("", emptyList()))
        assertFalse(SkillSearch("shift", keyLabel = { labels.getValue(it) }).matches("", emptyList()))
    }
}
