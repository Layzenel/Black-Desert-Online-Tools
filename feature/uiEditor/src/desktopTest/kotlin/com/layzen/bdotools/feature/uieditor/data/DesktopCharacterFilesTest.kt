package com.layzen.bdotools.feature.uieditor.data

import com.layzen.bdotools.core.folder.GameFolderSettings
import java.nio.file.Files
import java.nio.file.Path
import java.util.prefs.Preferences
import kotlin.io.path.createDirectories
import kotlin.io.path.div
import kotlin.io.path.writeText
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.runBlocking

/** Поиск файлов персонажей не зависит от номера серверной папки и не смешивает аккаунты. */
class DesktopCharacterFilesTest {
    private val game = Files.createTempDirectory("bdo-character-files-test")
    private val preferences = Preferences.userRoot().node("com/layzen/bdotools/test/characters/${System.nanoTime()}")
    private val storage = DesktopSlotsStorage(GameFolderSettings(preferences) { null }) { game }

    init {
        (game / "UserCache").createDirectories()
    }

    @AfterTest
    fun cleanUp() {
        preferences.removeNode()
        game.toFile().deleteRecursively()
    }

    @Test
    fun discoversCharactersAcrossNumericServerFolders() = runBlocking {
        characterFile("1", "11", "101", "gameVariable.xml")
        characterFile("1", "400", "102", "gamevariable.xml")
        characterFile("1", "98765", "103", "GAMEVARIABLE.XML")
        characterFile("1", "backup", "104", "gamevariable.xml")
        (game / "UserCache" / "1" / "400" / "105").createDirectories()
        storage.selectFolder()

        assertEquals(
            setOf("11/101/gameVariable.xml", "400/102/gamevariable.xml", "98765/103/GAMEVARIABLE.XML"),
            storage.characterFiles("1").toSet(),
        )
    }

    @Test
    fun readsAndWritesCharacterInNonDefaultServerFolder() = runBlocking {
        val file = characterFile("1", "400", "101", "gameVariable.xml")
        storage.selectFolder()
        val path = storage.characterFiles("1").single()

        assertEquals("<GameVariable/>", storage.readCharacterFile("1", path))
        storage.writeCharacterFile("1", path, "<GameVariable changed=\"true\"/>")

        assertEquals("<GameVariable changed=\"true\"/>", Files.readString(file))
    }

    @Test
    fun keepsCharacterFilesWithinSelectedAccount() = runBlocking {
        characterFile("1", "400", "101", "gamevariable.xml")
        characterFile("2", "11", "202", "gameVariable.xml")
        storage.selectFolder()

        assertEquals(listOf("400/101/gamevariable.xml"), storage.characterFiles("1"))
        assertEquals(listOf("11/202/gameVariable.xml"), storage.characterFiles("2"))
    }

    @Test
    fun returnsEmptyListWhenAccountHasNoServerFolders() = runBlocking {
        val account = (game / "UserCache" / "1").createDirectories()
        (account / "gamevariable.xml").writeText("<GameVariable/>")
        storage.selectFolder()

        assertEquals(emptyList(), storage.characterFiles("1"))
        assertEquals(emptyList(), storage.characterFiles("missing"))
    }

    private fun characterFile(account: String, server: String, character: String, name: String): Path =
        ((game / "UserCache" / account / server / character).createDirectories() / name).also {
            it.writeText("<GameVariable/>")
        }
}
