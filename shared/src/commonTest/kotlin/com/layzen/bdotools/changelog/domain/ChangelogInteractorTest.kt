package com.layzen.bdotools.changelog.domain

import com.layzen.bdotools.update.domain.AppVersion
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlinx.coroutines.test.runTest

class ChangelogInteractorTest {

    private fun entry(version: String?) = ChangelogEntry(version?.let(AppVersion::parse), "2026-01-01", emptyMap())

    private val history = listOf(entry("1.0.12"), entry("1.0.10"), entry("1.0.9"), entry(null))

    private fun interactor(entries: List<ChangelogEntry>?) =
        ChangelogInteractor(object : ChangelogRepository {
            override suspend fun history() = entries
        })

    @Test
    fun sinceKeepsOnlyNewerVersions() = runTest {
        val newer = interactor(history).since(AppVersion.parse("1.0.9"))
        assertEquals(listOf("1.0.12", "1.0.10"), newer!!.map { it.version.toString() })
    }

    @Test
    fun withoutVersionWholeHistory() = runTest {
        assertEquals(history, interactor(history).since(null))
    }

    @Test
    fun unavailableHistoryIsNull() = runTest {
        assertNull(interactor(null).since(AppVersion.parse("1.0.1")))
    }
}
