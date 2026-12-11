package com.layzen.bdotools.composable.game

import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.attribute.FileTime
import kotlin.io.path.createDirectories
import kotlin.io.path.div
import kotlin.io.path.setLastModifiedTime
import kotlin.io.path.writeBytes
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals

/** Чтение имён из разных регионов не раскрывает чужих персонажей и предпочитает свежий кэш. */
class CachedCharacterNamesTest {
    private val cache = Files.createTempDirectory("bdo-character-names-test")

    @AfterTest
    fun cleanUp() {
        cache.toFile().deleteRecursively()
    }

    @Test
    fun readsRequestedNamesAcrossRegions() {
        names("11", 101, "Ая")
        names("400", 102, "Mira")
        names("98765", 103, "Nova")
        names("backup", 104, "Ignored")

        assertEquals(
            mapOf("101" to "Ая", "102" to "Mira", "103" to "Nova"),
            readCachedCharacterNames(cache, listOf("101", "102", "103", "104")),
        )
        assertEquals(mapOf("102" to "Mira"), readCachedCharacterNames(cache, listOf("102")))
    }

    @Test
    fun prefersNewestNameWhenRegionsContainSameCharacter() {
        names("11", 101, "Old").setLastModifiedTime(FileTime.fromMillis(1000))
        names("400", 101, "New").setLastModifiedTime(FileTime.fromMillis(2000))

        assertEquals(mapOf("101" to "New"), readCachedCharacterNames(cache, listOf("101")))
    }

    @Test
    fun skipsEmptyCacheAndRegionsWithoutCharacterFile() {
        names("400", 101, "Mira")
        (cache / "11").createDirectories()
        (cache / "98765").writeBytes(byteArrayOf())

        assertEquals(mapOf("101" to "Mira"), readCachedCharacterNames(cache, listOf("101", "999")))
        assertEquals(emptyMap(), readCachedCharacterNames(cache / "missing", listOf("101")))
        assertEquals(emptyMap(), readCachedCharacterNames(null, listOf("101")))
    }

    @Test
    fun fallsBackWhenNewerCacheDoesNotContainName() {
        names("11", 101, "Mira").setLastModifiedTime(FileTime.fromMillis(1000))
        names("400", 101, "").setLastModifiedTime(FileTime.fromMillis(2000))

        assertEquals(mapOf("101" to "Mira"), readCachedCharacterNames(cache, listOf("101")))
    }

    private fun names(region: String, id: Long, name: String): Path {
        val record = ByteBuffer.allocate(80).order(ByteOrder.LITTLE_ENDIAN)
            .putLong(id).putInt(0).put(name.toByteArray(Charsets.UTF_16LE)).array()
        return ((cache / region).createDirectories() / "Character_PcBasic.bcf").also { it.writeBytes(record) }
    }
}
