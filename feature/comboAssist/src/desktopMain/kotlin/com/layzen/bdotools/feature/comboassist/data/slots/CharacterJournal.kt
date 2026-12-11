package com.layzen.bdotools.feature.comboassist.data.slots

import java.io.IOException
import java.nio.file.Path
import kotlin.io.path.getLastModifiedTime
import kotlin.io.path.isDirectory
import kotlin.io.path.isRegularFile
import kotlin.io.path.listDirectoryEntries
import kotlin.io.path.name

/** Файл журнала персонажа: `<CharacterNo>_<ггггмм>.bcf`. */
private val JOURNAL_FILE = Regex("""(\d+)_\d{6}\.bcf""")

/**
 * Персонаж, которым сейчас играют, по журналу игры: `<папка установки>\Cache\<регион>\MyJournal\<CharacterNo>_<ггггмм>.bcf`.
 * Игра пишет файл персонажа через ≈10 с после его входа в мир — и при первом входе после запуска, и при смене персонажа,
 * а по ходу игры дописывает журнал текущего персонажа, поэтому самый свежий файл — тот, кем играют.
 * Папка установки — [GameInstall].
 */
internal object CharacterJournal {
    /** Номер (`CharacterNo`) персонажа, которым сейчас играют, или `null`, если журнала нет. */
    fun current(folder: Path? = GameInstall.folder()): String? = newest(folder)?.let { characterNo(it.first.name) }

    /**
     * Отметка журнала — имя и время изменения самого свежего файла — или `null`, если журнала нет. Меняется, когда
     * персонаж вошёл в мир (к этому моменту игра уже переписала файл персонажа, с которого ушли) и когда журнал
     * дописан по ходу игры.
     */
    fun stamp(folder: Path? = GameInstall.folder()): String? = newest(folder)?.let { "${it.first.name} ${it.second}" }

    /** Номер персонажа из имени файла журнала [fileName] или `null`, если это не файл журнала. */
    fun characterNo(fileName: String): String? = JOURNAL_FILE.matchEntire(fileName)?.groupValues?.get(1)

    /** Самый свежий файл журнала или `null`. */
    private fun newest(folder: Path?): Pair<Path, Long>? {
        val cache = folder?.resolve("Cache")?.takeIf { it.isDirectory() } ?: return null
        return entries(cache)
            .filter { it.isDirectory() && it.name.isNotEmpty() && it.name.all { digit -> digit in '0'..'9' } }
            .flatMap { entries(it.resolve("MyJournal")) }
            .filter { it.isRegularFile() && characterNo(it.name) != null }
            .mapNotNull { file ->
                try {
                    file to file.getLastModifiedTime().toMillis()
                } catch (e: IOException) {
                    null
                }
            }
            .maxByOrNull { it.second }
    }

    private fun entries(dir: Path): List<Path> = try {
        dir.listDirectoryEntries()
    } catch (e: IOException) {
        emptyList()
    }
}
