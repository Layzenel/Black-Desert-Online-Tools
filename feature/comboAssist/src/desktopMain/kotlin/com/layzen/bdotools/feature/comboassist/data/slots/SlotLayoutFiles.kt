package com.layzen.bdotools.feature.comboassist.data.slots

import com.layzen.bdotools.core.game.parseGameOptionsResolution
import com.layzen.bdotools.core.skill.domain.parseKeyBindings
import java.io.IOException
import java.nio.charset.StandardCharsets
import java.nio.file.Files
import java.nio.file.Path
import kotlin.io.path.getLastModifiedTime
import kotlin.io.path.isDirectory
import kotlin.io.path.listDirectoryEntries
import kotlin.io.path.name

/**
 * Читает слоты перезарядок всех персонажей выбранного аккаунта из файлов игры. Какой персонаж сейчас в игре,
 * эти файлы не говорят: его находит [PlayedLayout].
 * Файлы игры смешанной кодировки читаются как Latin-1: нужны только числа.
 */
internal object SlotLayoutFiles {
    private const val USER_CACHE = "UserCache"

    /**
     * Папка аккаунта [account] в папке игры [folder]. Если сохранённого аккаунта там нет (его не выбирали или он
     * устарел), берётся аккаунт с самым свежим `gamevariable.xml` — в нём сейчас и играют.
     */
    fun accountDir(folder: Path, account: String?): Path? {
        val cache = folder.resolve(USER_CACHE).takeIf { it.isDirectory() } ?: return null
        account?.let { cache.resolve(it) }?.takeIf { gameFile(it) != null }?.let { return it }
        return try {
            cache.listDirectoryEntries().filter { it.isDirectory() }
                .mapNotNull { dir -> gameFile(dir)?.let(::modified)?.let { dir to it } }
                .maxByOrNull { it.second }?.first
        } catch (e: IOException) {
            null
        }
    }

    /**
     * Слоты всех персонажей аккаунта [accountDir] по `CharacterNo`. Если в файле аккаунта нет высоты экрана,
     * читает её из общих настроек клиента в [folder]. У персонажа со скрытыми или пустыми слотами раскладка без слотов.
     */
    fun readAll(folder: Path, accountDir: Path): Map<String, SlotLayout> = characters(folder, accountDir)

    /** Текст файла аккаунта [accountDir] (как Latin-1) или `null`, если его не прочитать. */
    fun accountText(accountDir: Path): String? = try {
        readGameFile(accountDir)
    } catch (e: IOException) {
        null
    }

    /** Персонажи аккаунта: `CharacterNo` → слоты. Пусто, если файлы не прочитать. */
    private fun characters(folder: Path, accountDir: Path): Map<String, SlotLayout> = try {
        val accountText = readGameFile(accountDir)
        val height = accountText?.let { parseResolutionHeight(it)?.takeIf { height -> height > 0 } ?: gameOptionsHeight(folder) }
        if (accountText == null || height == null) {
            emptyMap()
        } else {
            val centers = parseSlotCenters(accountText)
            val hotbarCenters = parseHotbarCenters(accountText)
            val scale = parseUiScale(accountText) ?: 1.0
            val visibility = visibilityText(accountDir, accountText)
            val hiddenSlots = parseHiddenSlots(visibility)
            val hiddenHotbar = parseHiddenHotbar(visibility)
            val historyShown = parseHistoryShown(visibility)
            characterFiles(accountDir).mapValues { (_, text) ->
                val slots = visibleSlots(parseSlotSkills(text), hiddenSlots, centers)
                val hotbar = visibleSlots(parseHotbarSkills(text), hiddenHotbar, hotbarCenters)
                SlotLayout(slots, scale, height, parseKeyBindings(text), historyShown, hotbar)
            }
        }
    } catch (e: IOException) {
        emptyMap()
    }

    /** Высота разрешения из общих настроек клиента, если файл существует и содержит разрешение. */
    private fun gameOptionsHeight(folder: Path): Int? =
        folder.resolve("GameOption.txt").takeIf { Files.isRegularFile(it) }
            ?.let { parseGameOptionsResolution(Files.readAllBytes(it).decodeToString())?.second }

    /**
     * Откуда брать видимость элементов: пресет, выбранный в игре после последней записи файла аккаунта
     * ([UiPresetLog]), иначе верхний уровень файла аккаунта — игра пишет его при смене персонажа.
     */
    private fun visibilityText(accountDir: Path, accountText: String): String {
        val written = gameFile(accountDir)?.getLastModifiedTime()?.toMillis() ?: return accountText
        return UiPresetLog.selectedAfter(written)?.let { presetVisibility(accountText, it) } ?: accountText
    }

    /** Слоты с умениями [skills] (номер слота → умение), кроме скрытых [hidden], на местах [centers]. */
    private fun visibleSlots(skills: Map<Int, Int>, hidden: Set<Int>, centers: Map<Int, Pair<Double, Double>>): List<CooldownSlot> =
        skills.filterKeys { it !in hidden }.mapNotNull { (slot, skillNo) -> centers[slot]?.let { (x, y) -> CooldownSlot(skillNo, x, y) } }

    /** Тексты файлов персонажей по `CharacterNo` (имя папки персонажа). */
    private fun characterFiles(accountDir: Path): Map<String, String> {
        return entries(accountDir)
            .filter { it.isDirectory() && it.name.isNotEmpty() && it.name.all { digit -> digit in '0'..'9' } }
            .flatMap { region -> entries(region).filter { it.isDirectory() }.mapNotNull(::gameFile) }
            .mapNotNull { file -> modified(file)?.let { file to it } }
            .sortedByDescending { it.second }
            .mapNotNull { (file, _) ->
                try {
                    file.parent.name to Files.readString(file, StandardCharsets.ISO_8859_1)
                } catch (e: IOException) {
                    null
                }
            }
            .distinctBy { it.first }
            .toMap()
    }

    private fun readGameFile(dir: Path): String? = gameFile(dir)?.let { Files.readString(it, StandardCharsets.ISO_8859_1) }

    /** `gamevariable.xml` в папке [dir]: регистр имени у игры бывает разный. */
    private fun gameFile(dir: Path): Path? =
        entries(dir).firstOrNull { Files.isRegularFile(it) && it.name.equals("gamevariable.xml", ignoreCase = true) }

    private fun entries(dir: Path): List<Path> = try {
        dir.listDirectoryEntries()
    } catch (e: IOException) {
        emptyList()
    }

    private fun modified(file: Path): Long? = try {
        file.getLastModifiedTime().toMillis()
    } catch (e: IOException) {
        null
    }
}
