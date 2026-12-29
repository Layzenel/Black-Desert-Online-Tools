package com.layzen.bdotools.feature.comboassist.data.history.packet

import com.layzen.bdotools.core.game.CharacterClass
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertSame
import org.junit.Rule
import org.junit.rules.TemporaryFolder

class ProtocolProfileCatalogTest {
    @get:Rule
    val temporary = TemporaryFolder()

    @Test
    fun selectsBuiltInProfilesForTheCurrentClass() = runTest {
        val classes = listOf(CharacterClass.Dosa, CharacterClass.Agent, CharacterClass.Seraph, CharacterClass.Dosa)
        val profiles = classes.map { ProtocolProfiles.candidates(null, null, classKey = it.key).single() }

        assertEquals(listOf(
            CurrentProtocolProfiles.movementPosition,
            CurrentProtocolProfiles.movementResource, CurrentProtocolProfiles.movementResource,
            CurrentProtocolProfiles.movementPosition,
        ), profiles)
        val striker = listOf(CurrentProtocolProfiles.ruDecember26, CurrentProtocolProfiles.movementResource, ProtocolProfiles.legacy)
        assertEquals(striker, ProtocolProfiles.candidates(null, null, CharacterClass.Striker.key))
        assertEquals(striker, ProtocolProfiles.candidates(null, null))
        assertEquals(
            listOf(ProtocolProfiles.legacy),
            ProtocolProfiles.candidates(null, "legacy", classKey = CharacterClass.Dosa.key),
        )
    }

    @Test
    fun keepsOnlyVerifiedValidUniqueProfilesAndReservesLegacy() = runTest {
        val catalog = temporary.newFile()
        catalog.writeText(catalogJson(
            entry("verified"),
            entry("unverified", verified = false),
            entry("duplicate"),
            entry("duplicate"),
            entry("legacy"),
            entry(CurrentProtocolProfiles.movementPosition.id),
            """{"verified":true,"profile":{"id":"invalid"}}""",
        ))

        assertEquals(
            listOf("ru-2026-12-26", "current-movement-resource", "legacy", "verified"),
            ProtocolProfiles.candidates(catalog.path, null).map { it?.id },
        )
        assertSame(ProtocolProfiles.legacy, ProtocolProfiles.candidates(catalog.path, "legacy").single())
        assertEquals(listOf(null), ProtocolProfiles.candidates(catalog.path, "unverified"))
        assertEquals(listOf(null), ProtocolProfiles.candidates(catalog.path, "duplicate"))
    }

    @Test
    fun boundsAutomaticCandidatesAndPrefersExplicitId() = runTest {
        val catalog = temporary.newFile()
        catalog.writeText(catalogJson(*(1..10).map { entry("profile-$it") }.toTypedArray()))

        assertEquals(
            listOf("ru-2026-12-26", "current-movement-resource", "legacy") + (1..5).map { "profile-$it" },
            ProtocolProfiles.candidates(catalog.path, null).map { it?.id },
        )
        assertEquals("profile-10", ProtocolProfiles.candidates(catalog.path, "profile-10").single()?.id)
        assertEquals(listOf(null), ProtocolProfiles.candidates(catalog.path, "unknown"))
    }

    @Test
    fun reloadsCatalogAndFallsBackForInvalidSchema() = runTest {
        val catalog = temporary.newFile()
        catalog.writeText(catalogJson(entry("old")))
        assertEquals("old", ProtocolProfiles.candidates(catalog.path, "old").single()?.id)
        catalog.writeText(catalogJson(entry("new")))
        assertEquals("new", ProtocolProfiles.candidates(catalog.path, "new").single()?.id)
        catalog.writeText("""{"schemaVersion":2,"profiles":[${entry("new")}]}""")
        val defaults = ProtocolProfiles.candidates(null, null)
        assertEquals(defaults, ProtocolProfiles.candidates(catalog.path, null))
        assertEquals(listOf(null), ProtocolProfiles.candidates(catalog.path, "new"))
        assertEquals(defaults, ProtocolProfiles.candidates(temporary.root.path, null))
    }

    private fun catalogJson(vararg entries: String) = """{"schemaVersion":1,"profiles":[${entries.joinToString(",")}]}"""

    private fun entry(id: String, verified: Boolean = true): String {
        val field = ProtocolProfileFile.Field(5, 4)
        val profile = ProtocolProfileFile(
            id, "fixture", "1",
            framing = ProtocolProfileFile.Frame(
                5, ProtocolProfileFile.Field(0, 2), ProtocolProfileFile.Field(3, 2), ProtocolProfileFile.Field(2, 1), 0,
            ),
            rules = listOf(
                ProtocolProfileFile.Rule("MOVEMENT", 9, 1, field),
                ProtocolProfileFile.Rule("POSITION", 9, 2, field),
                ProtocolProfileFile.Rule("ACTION", 12, 3, field, ProtocolProfileFile.Field(9, 2), ProtocolProfileFile.Field(11, 1)),
            ),
        )
        return """{"verified":$verified,"profile":${Json.encodeToString(ProtocolProfileFile.serializer(), profile)}}"""
    }
}
