package com.layzen.bdotools.composable.game

import com.layzen.bdotools.core.account.parseCharacterNames
import java.nio.file.Path
import kotlin.io.path.getLastModifiedTime
import kotlin.io.path.isDirectory
import kotlin.io.path.isRegularFile
import kotlin.io.path.listDirectoryEntries
import kotlin.io.path.name
import kotlin.io.path.readBytes

/** Имена только запрошенных персонажей из числовых региональных папок [cache]; свежая запись имеет приоритет. */
internal fun readCachedCharacterNames(cache: Path?, characterIds: Collection<String>): Map<String, String> {
    if (cache == null || characterIds.isEmpty()) return emptyMap()
    val regions = runCatching {
        cache.listDirectoryEntries().filter { it.isDirectory() && it.name.matches(Regex("[0-9]+")) }
    }.getOrDefault(emptyList())
    val files = regions.map { it.resolve("Character_PcBasic.bcf") }.filter { it.isRegularFile() }
        .sortedByDescending { runCatching { it.getLastModifiedTime().toMillis() }.getOrDefault(0L) }
    return buildMap {
        for (file in files) {
            val missing = characterIds.filterNot { containsKey(it) }
            if (missing.isEmpty()) break
            // Игра может заменить кэш во время чтения: остальные регионы остаются доступны.
            putAll(runCatching { parseCharacterNames(file.readBytes(), missing) }.getOrDefault(emptyMap()))
        }
    }
}
