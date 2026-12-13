package com.layzen.bdotools.feature.uieditor.domain.game

/** Кусок настоящего `gamevariable.xml`: 2560×1440, масштаб 0.8, переводы строк CRLF. */
internal val GAME_VARIABLE_SAMPLE = listOf(
    """<ChattingMacro Index="0" MacroNo="0" ChatType="Public" Message="/Шаффл1"/>""",
    """	<Resolution Width="2560" Height="1440"/>""",
    """	<UiScale Value="0.8"/>""",
    """	<UIData Index="128" IsShow="true" PendingType="LeftBottom" PosX="1061" PosY="425" RelativePosX="0.3393749893" RelativePosY="0.5774569511"/>""",
    """	<UIData Index="129" IsShow="true" PendingType="RightBottom" PosX="1249" PosY="425" RelativePosX="0.4174999893" RelativePosY="0.5774569511"/>""",
    """	<UIData Index="130" IsShow="false" PendingType="LeftBottom" PosX="1236" PosY="375" RelativePosX="0.3940624893" RelativePosY="0.6052193046"/>""",
    """	<UIData Index="100" IsShow="true" PendingType="RightBottom" PosX="1082" PosY="9" RelativePosX="0.4696874917" RelativePosY="0.8126041293" IsPinHold="false"/>""",
    """	<UIData Index="89" IsShow="true" PendingType="RightBottom" PosX="985" PosY="191" RelativePosX="0.5012500286" RelativePosY="0.7101610303"/>""",
    """	<UIData Index="13" IsShow="true" PendingType="RightBottom" PosX="1148" PosY="48" RelativePosX="0.5014062524" RelativePosY="0.7840088606"/>""",
).joinToString("\r\n", postfix = "\r\n")

/** Набор позиций для тестов с разрешением клиента 2560×1440. */
internal fun parseSampleGameVariable(text: String, preset: GamePreset = GamePreset.General): GameVariable =
    parseGameVariable(text, preset, 2560 to 1440)

/** Все наборы позиций для тестов с разрешением клиента 2560×1440. */
internal fun parseSampleGamePresets(text: String): Map<GamePreset, GameVariable> =
    parseGamePresets(text, 2560 to 1440)
