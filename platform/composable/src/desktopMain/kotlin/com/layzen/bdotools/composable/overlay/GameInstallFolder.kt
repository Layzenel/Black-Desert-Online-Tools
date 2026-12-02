package com.layzen.bdotools.composable.overlay

import java.io.File
import java.nio.file.Path
import java.util.prefs.Preferences
import kotlin.io.path.Path
import kotlin.io.path.isDirectory

/** Узел `Preferences`, где помнится папка установки игры. */
private val preferences: Preferences = Preferences.userRoot().node("bdo-tools/game-install")
private const val FOLDER_KEY = "folder"

/** Где обычно ставят игру, от корня диска: клиент 4Game, Steam, Pearl Abyss. */
private val TYPICAL_FOLDERS = listOf(
    "Games/Black Desert Online",
    "Black Desert Online",
    "Program Files (x86)/Steam/steamapps/common/Black Desert Online",
    "Program Files/Steam/steamapps/common/Black Desert Online",
    "SteamLibrary/steamapps/common/Black Desert Online",
    "Pearlabyss/BlackDesert",
    "Program Files (x86)/Black Desert Online",
)

/**
 * Папка установки игры (`Cache`, `Log`, `bin64`). Её видно только по процессу игры на переднем плане, поэтому найденная
 * запоминается между запусками: журнал, лог и кэш клиента нужны и при закрытой игре. Пока игру не видели — ищется
 * в обычных местах установки на всех дисках.
 */
object GameInstallFolder {
    @Volatile private var folder: Path? = null

    /** Сохранённое место и обычные места уже проверены: диски не перебираются при каждом вызове. */
    @Volatile private var searched = false

    /** Папка установки игры или `null`, если её не нашли. */
    fun find(): Path? {
        foregroundGameFolder()?.let { remember(it); return it }
        if (searched) return folder
        val found = preferences.get(FOLDER_KEY, null)?.let(::Path)?.takeIf { it.isDirectory() } ?: guess()
        folder = found
        searched = true
        return found
    }

    private fun remember(found: Path) {
        if (found == folder) return
        folder = found
        searched = true
        preferences.put(FOLDER_KEY, found.toString())
        preferences.flush()
    }

    private fun guess(): Path? = File.listRoots().asSequence()
        .flatMap { root -> TYPICAL_FOLDERS.asSequence().map { root.toPath().resolve(it) } }
        .firstOrNull { it.resolve("bin64").isDirectory() }
}
