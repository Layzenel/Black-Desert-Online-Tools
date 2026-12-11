package com.layzen.bdotools.feature.comboassist.data.slots

import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.attribute.FileTime
import kotlin.io.path.createDirectories
import kotlin.io.path.setLastModifiedTime
import kotlin.io.path.writeText
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

/** Определение персонажа по валидным журналам во всех числовых региональных папках. */
class CharacterJournalTest {

    @Test
    fun characterNoComesFromJournalFileName() {
        assertEquals("40000000005715195", CharacterJournal.characterNo("40000000005715195_202611.bcf"))
    }

    @Test
    fun otherFilesAreNotJournals() {
        assertNull(CharacterJournal.characterNo("WarehouseHistory_3537922.bcf"))
        assertNull(CharacterJournal.characterNo("40000000005715195_202611.bcf.tmp"))
    }

    @Test
    fun newestJournalAcrossRegionsDeterminesCharacterAndStamp() {
        val folder = Files.createTempDirectory("bdo-regional-journals")
        try {
            journal(folder, "11", "101_202612.bcf", 1000)
            journal(folder, "400", "202_202612.bcf", 2000)
            journal(folder, "backup", "303_202612.bcf", 9000)
            journal(folder, "98765", "not-a-character.bcf", 9000)
            folder.resolve("Cache/500").createDirectories().resolve("MyJournal").writeText("")
            folder.resolve("Cache/400/MyJournal/404_202612.bcf").createDirectories()

            assertEquals("202", CharacterJournal.current(folder))
            assertEquals("202_202612.bcf 2000", CharacterJournal.stamp(folder))

            journal(folder, "98765", "505_202612.bcf", 3000)
            assertEquals("505", CharacterJournal.current(folder))
            assertEquals("505_202612.bcf 3000", CharacterJournal.stamp(folder))
        } finally {
            folder.toFile().deleteRecursively()
        }
    }

    @Test
    fun missingJournalDoesNotGuessCharacter() {
        val folder = Files.createTempDirectory("bdo-missing-journals")
        try {
            folder.resolve("Cache/400").createDirectories()
            assertNull(CharacterJournal.current(folder))
            assertNull(CharacterJournal.stamp(folder))
            assertNull(CharacterJournal.current(null))
            assertNull(CharacterJournal.stamp(null))
        } finally {
            folder.toFile().deleteRecursively()
        }
    }

    private fun journal(folder: Path, region: String, name: String, millis: Long) {
        folder.resolve("Cache/$region/MyJournal").createDirectories().resolve(name).apply {
            writeText("")
            setLastModifiedTime(FileTime.fromMillis(millis))
        }
    }
}
