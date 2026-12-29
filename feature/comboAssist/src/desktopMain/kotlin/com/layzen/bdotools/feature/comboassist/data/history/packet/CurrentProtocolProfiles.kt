package com.layzen.bdotools.feature.comboassist.data.history.packet

import com.layzen.bdotools.core.game.CharacterClass

/** Схемы входящего потока после декабрьских обновлений. */
internal object CurrentProtocolProfiles {
    private val framing = FrameFormat(5, WireField(0, 2), WireField(3, 2), WireField(2, 1), 0)
    private val action = MessageRule(MessageKind.ACTION, 168, 0x1bbe, WireField(136, 4), WireField(130, 2), WireField(128, 2))
    private const val VERSION = "2026-12-17-observed"

    /** Движение с подтверждением по ресурсу или позиции для Страйкера, Агента и Серафа. */
    val movementResource = ProtocolProfile(
        id = "current-movement-resource",
        region = "unspecified",
        version = VERSION,
        framing = framing,
        rules = listOf(
            MessageRule(MessageKind.MOVEMENT, 166, 0x1be5, WireField(139, 4)),
            MessageRule(MessageKind.MOVEMENT, 54, 0x1cea, WireField(20, 4)),
            MessageRule(MessageKind.MOVEMENT, 254, 0x0c60, WireField(197, 4)),
            MessageRule(MessageKind.POSITION, 209, 0x0c60, WireField(110, 4), pairedMovementOpcodes = setOf(0x1cea)),
            MessageRule(MessageKind.RESOURCE, 62, 0x131a, WireField(16, 4)),
            action,
        ),
        variableSizeOpcodes = setOf(0x0c60),
    )

    /** Движение и два семейства позиции для Тосы. Ресурс может указывать на другой объект. */
    val movementPosition = ProtocolProfile(
        id = "current-movement-position",
        region = "unspecified",
        version = VERSION,
        framing = framing,
        rules = listOf(
            MessageRule(MessageKind.MOVEMENT, 166, 0x1be5, WireField(5, 4)),
            MessageRule(MessageKind.POSITION, 73, 0x1cba, WireField(35, 4)),
            MessageRule(MessageKind.POSITION, 218, 0x0c60, WireField(106, 4)),
            action,
        ),
        variableSizeOpcodes = setOf(0x0c60),
    )

    /** Схема Страйкера из RU-записи от 26 декабря, проверенная офлайн. */
    val ruDecember26 = ProtocolProfile(
        id = "ru-2026-12-26",
        region = "ru",
        version = "2026-12-26",
        framing = framing,
        rules = listOf(
            MessageRule(MessageKind.MOVEMENT, 74, 0x0c12, WireField(29, 4)),
            MessageRule(MessageKind.POSITION, 41, 0x13a9, WireField(11, 4)),
            MessageRule(MessageKind.ACTION, 169, 0x0d09, WireField(53, 4), WireField(107, 2), WireField(105, 2)),
        ),
    )

    /** Профиль, проверенный для известного класса. */
    fun forClass(classKey: String?): ProtocolProfile? = when (classKey) {
        CharacterClass.Dosa.key -> movementPosition
        CharacterClass.Striker.key -> ruDecember26
        CharacterClass.Agent.key, CharacterClass.Seraph.key -> movementResource
        else -> null
    }
}
