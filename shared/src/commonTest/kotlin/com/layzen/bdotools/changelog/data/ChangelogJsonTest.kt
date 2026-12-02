package com.layzen.bdotools.changelog.data

import com.layzen.bdotools.update.domain.AppVersion
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class ChangelogJsonTest {

    private val text = """
        {"entries": [
          {"pr": 82, "date": "2026-12-03", "site": "1.0.99", "desktop": "1.0.84", "notes": {"ru": ["Новое."], "en": ["New."]}, "extra": 1},
          {"pr": 3, "date": "2025-01-10", "site": "1.0.4", "desktop": null, "notes": {"ru": ["Старое."]}}
        ]}
    """.trimIndent()

    @Test
    fun takesVersionOfItsPlatform() {
        val site = ChangelogJson.parse(text, ChangelogPlatform.Site)!!
        val desktop = ChangelogJson.parse(text, ChangelogPlatform.Desktop)!!
        assertEquals(listOf(AppVersion.parse("1.0.99"), AppVersion.parse("1.0.4")), site.map { it.version })
        assertEquals(listOf(AppVersion.parse("1.0.84"), null), desktop.map { it.version })
        assertEquals("2026-12-03", site.first().date)
    }

    @Test
    fun notesFallBackToAnyLanguage() {
        val entries = ChangelogJson.parse(text, ChangelogPlatform.Site)!!
        assertEquals(listOf("New."), entries[0].notesIn("en"))
        assertEquals(listOf("Старое."), entries[1].notesIn("en"))
    }

    @Test
    fun brokenTextIsNull() {
        assertNull(ChangelogJson.parse("<html>", ChangelogPlatform.Site))
    }
}
