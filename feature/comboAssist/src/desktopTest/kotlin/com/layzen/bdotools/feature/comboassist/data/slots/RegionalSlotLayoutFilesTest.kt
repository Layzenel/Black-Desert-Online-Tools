package com.layzen.bdotools.feature.comboassist.data.slots

import com.sun.nio.file.ExtendedOpenOption
import java.nio.channels.FileChannel
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardOpenOption
import java.nio.file.attribute.FileTime
import kotlin.io.path.createDirectories
import kotlin.io.path.setLastModifiedTime
import kotlin.io.path.writeText
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Раскладки читаются во всех региональных папках только выбранного аккаунта. */
class RegionalSlotLayoutFilesTest {
    private val folder = Files.createTempDirectory("bdo-regional-layouts")
    private val account = folder.resolve("UserCache/123").createDirectories()

    init {
        folder.resolve("GameOption.txt").writeText("width = 1920\r\nheight = 1080\r\n")
        account.resolve("gamevariable.xml").writeText(
            """<Resolution Width="1920" Height="1080"/>
                <UIData Index="128" IsShow="true" RelativePosX="0.4" RelativePosY="0.6"/>""",
        )
    }

    @AfterTest
    fun cleanUp() {
        folder.toFile().deleteRecursively()
    }

    @Test
    fun readsAllNumericRegionsWithoutMixingAccounts() {
        character("11/456", 5338)
        character("400/789", 855, "gameVariable.xml")
        character("98765/101", 856, "GAMEVARIABLE.XML")
        character("backup/102", 857)
        val other = folder.resolve("UserCache/999/400/202").createDirectories()
        other.resolve("gamevariable.xml").writeText("""<SkillCoolTimeSlot SlotNo="0" SkillNo="858"/>""")
        account.resolve("400/empty").createDirectories()
        account.resolve("400/not-a-file/gamevariable.xml").createDirectories()

        val layouts = SlotLayoutFiles.readAll(folder, account)

        assertEquals(setOf("456", "789", "101"), layouts.keys)
        assertEquals(listOf(CooldownSlot(5338, 0.4, 0.6)), layouts.getValue("456").slots)
        assertEquals(listOf(CooldownSlot(855, 0.4, 0.6)), layouts.getValue("789").slots)
        assertEquals(listOf(CooldownSlot(856, 0.4, 0.6)), layouts.getValue("101").slots)
    }

    @Test
    fun usesNewestFileWhenCharacterAppearsInMultipleRegions() {
        character("11/456", 5338).setLastModifiedTime(FileTime.fromMillis(1000))
        character("400/456", 855).setLastModifiedTime(FileTime.fromMillis(2000))

        val layout = SlotLayoutFiles.readAll(folder, account).getValue("456")

        assertEquals(listOf(CooldownSlot(855, 0.4, 0.6)), layout.slots)
    }

    @Test
    fun lockedCharacterFileDoesNotHideOtherRegionsOrReadableDuplicate() {
        if (!System.getProperty("os.name").startsWith("Windows")) return
        character("11/456", 5338).setLastModifiedTime(FileTime.fromMillis(1000))
        val locked = character("400/456", 855).apply { setLastModifiedTime(FileTime.fromMillis(2000)) }
        character("400/789", 856)

        FileChannel.open(locked, StandardOpenOption.READ, ExtendedOpenOption.NOSHARE_READ).use {
            val layouts = SlotLayoutFiles.readAll(folder, account)

            assertEquals(setOf("456", "789"), layouts.keys)
            assertEquals(listOf(CooldownSlot(5338, 0.4, 0.6)), layouts.getValue("456").slots)
        }
    }

    @Test
    fun returnsEmptyWhenThereAreNoRegionalFolders() {
        assertTrue(SlotLayoutFiles.readAll(folder, account).isEmpty())
    }

    private fun character(relative: String, skill: Int, name: String = "gamevariable.xml"): Path =
        account.resolve(relative).createDirectories().resolve(name).also {
            it.writeText("""<SkillCoolTimeSlot SlotNo="0" SkillNo="$skill"/>""")
        }
}
