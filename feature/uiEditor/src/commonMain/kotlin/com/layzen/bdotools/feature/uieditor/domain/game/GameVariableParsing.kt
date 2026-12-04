package com.layzen.bdotools.feature.uieditor.domain.game

import com.layzen.bdotools.core.xml.attributesOf
import com.layzen.bdotools.feature.uieditor.domain.layout.ChatWindow
import com.layzen.bdotools.feature.uieditor.domain.layout.SlotGroup
import com.layzen.bdotools.feature.uieditor.domain.layout.SlotPosition
import com.layzen.bdotools.feature.uieditor.domain.screen.ScreenSpace
import kotlin.math.roundToInt

private val RESOLUTION = Regex("""<Resolution\s+Width="(\d+)"\s+Height="(\d+)"""")
private val UI_SCALE = Regex("""<UiScale\s+Value="([\d.]+)"""")

/** «Настройка быстрых слотов» — `<Bool Index="1">` в `<UIValue>` файла аккаунта; найдено сравнением файла до и после переключения. */
internal val CUSTOM_QUICK_SLOTS = uiValueBool(1)

/**
 * «Разделение HP» — `<Bool Index="72">` в `<UIValue>`, `true`, когда настройка **выключена** (здоровье, PVP и гнев
 * собраны в одну панель слева вверху). Найдено 2026-11-11 сравнением файла до и после переключения.
 */
internal val COMBINED_HP = uiValueBool(72)

/** Запись `<Bool Index="[index]">` в `<UIValue>`; значение — первая группа. */
internal fun uiValueBool(index: Int) = Regex("""<Bool\s+Index="$index"\s+Value="(true|false)"""")

private val SLOT_INDICES = SlotGroup.entries.flatMap { it.uiIndices }.toSet()

private const val CHAT_INDEX = "32"

/**
 * Читает экран и записи слотов набора [preset] из текста `gamevariable.xml`. Масштаб и разрешение берутся из
 * первого вхождения: это текущие настройки игры. Без них или без записей слотов —
 * [IllegalArgumentException]: значит, это не тот файл или игра ещё ни разу не сохраняла этот набор.
 */
fun parseGameVariable(text: String, preset: GamePreset = GamePreset.General): GameVariable {
    return parseGameVariable(text, preset, parseScreen(text, null))
}

/** Первое сохранённое разрешение из файла аккаунта. */
internal fun parseGameResolution(text: String): Pair<Int, Int>? =
    RESOLUTION.find(text)?.destructured?.let { (width, height) -> positiveResolution(width, height) }

/** Запасное разрешение из общих настроек клиента. */
internal fun parseGameOptionsResolution(text: String): Pair<Int, Int>? {
    val options = text.removePrefix("\uFEFF").lineSequence().mapNotNull { line ->
        val separator = line.indexOf('=')
        if (separator < 0) null else line.take(separator).trim() to line.substring(separator + 1).trim()
    }.toMap()
    return positiveResolution(options["width"], options["height"])
}

private fun positiveResolution(width: String?, height: String?): Pair<Int, Int>? {
    val x = width?.toIntOrNull()?.takeIf { it > 0 } ?: return null
    val y = height?.toIntOrNull()?.takeIf { it > 0 } ?: return null
    return x to y
}

private fun parseScreen(text: String, fallbackResolution: Pair<Int, Int>?): ScreenSpace {
    val (width, height) = requireNotNull(parseGameResolution(text) ?: fallbackResolution) { "Resolution not found" }
    val uiScale = UI_SCALE.find(text)?.groupValues?.get(1)?.toDoubleOrNull() ?: 1.0
    return ScreenSpace(width, height, uiScale)
}

private fun parseGameVariable(text: String, preset: GamePreset, screen: ScreenSpace): GameVariable {
    val entries = Regex("""<${preset.tag}\s[^>]*>""").findAll(text).map { attributesOf(it.value) }.toList()
    val uiData = entries
        .mapNotNull { parseUiData(it) }
        .filter { it.index in SLOT_INDICES }
        .associateBy { it.index }
    require(uiData.isNotEmpty()) { "No slot ${preset.tag} found" }
    val customQuickSlots = CUSTOM_QUICK_SLOTS.find(text)?.groupValues?.get(1)?.toBoolean()
    val splitHp = COMBINED_HP.find(text)?.groupValues?.get(1)?.toBoolean()?.not()
    return GameVariable(screen, uiData, customQuickSlots, parseChats(entries, screen), splitHp)
}

/** Все сохранённые наборы позиций. Если в файле нет разрешения, используется [fallbackResolution]. */
fun parseGamePresets(text: String, fallbackResolution: Pair<Int, Int>? = null): Map<GamePreset, GameVariable> {
    val screen = parseScreen(text, fallbackResolution)
    val general = parseGameVariable(text, GamePreset.General, screen)
    val presets = GamePreset.entries.drop(1).mapNotNull { preset ->
        runCatching { parseGameVariable(text, preset, screen) }.getOrNull()?.let { preset to it }
    }
    return mapOf(GamePreset.General to general) + presets
}

/**
 * Все чаты (`Index="32"`) по `WindowIndex`: главное окно ([ChatWindow.MAIN]), отдельные окна и вкладки главного
 * (`IsCombinedToMainPanel="true"`). `RelativePosX/Y` — центр окна, как у остальных элементов. Видимость — `IsShow`.
 * Блокировку окна игра хранит не в этом файле, поэтому редактор её не читает и не пишет.
 */
private fun parseChats(entries: List<Map<String, String>>, screen: ScreenSpace): Map<Int, ChatWindow> = entries
    .filter { it["Index"] == CHAT_INDEX }
    .mapNotNull { attributes ->
        val window = attributes["WindowIndex"]?.toIntOrNull() ?: return@mapNotNull null
        val centerX = attributes["RelativePosX"]?.toDoubleOrNull() ?: return@mapNotNull null
        val centerY = attributes["RelativePosY"]?.toDoubleOrNull() ?: return@mapNotNull null
        val chat = ChatWindow(
            center = SlotPosition(((centerX - 0.5) * screen.width).roundToInt(), ((centerY - 0.5) * screen.height).roundToInt()),
            width = attributes["SizeX"]?.toIntOrNull() ?: return@mapNotNull null,
            height = attributes["SizeY"]?.toIntOrNull() ?: return@mapNotNull null,
            visible = attributes["IsShow"] == "true",
            combined = window != ChatWindow.MAIN && attributes["IsCombinedToMainPanel"] == "true",
        )
        window to chat
    }
    .sortedBy { it.first }
    .toMap()

private fun parseUiData(attributes: Map<String, String>): UiData? {
    return UiData(
        index = attributes["Index"]?.toIntOrNull() ?: return null,
        isShow = attributes["IsShow"] == "true",
        pendingType = attributes["PendingType"] ?: return null,
        posX = attributes["PosX"]?.toIntOrNull() ?: return null,
        posY = attributes["PosY"]?.toIntOrNull() ?: return null,
        relativeX = attributes["RelativePosX"]?.toDoubleOrNull() ?: return null,
        relativeY = attributes["RelativePosY"]?.toDoubleOrNull() ?: return null,
    )
}
