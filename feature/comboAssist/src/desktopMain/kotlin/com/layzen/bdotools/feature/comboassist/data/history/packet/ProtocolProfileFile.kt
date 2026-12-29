package com.layzen.bdotools.feature.comboassist.data.history.packet

import java.nio.ByteOrder
import kotlinx.serialization.Serializable

/** JSON-описание профиля, общее для локального каталога и офлайн-проверки. */
@Serializable
internal data class ProtocolProfileFile(
    val id: String,
    val region: String,
    val version: String,
    val framing: Frame,
    val rules: List<Rule>,
    val variableSizeOpcodes: Set<Int> = emptySet(),
) {
    /** Преобразует описание в профиль с проверкой полей и правил. */
    fun toProfile() = ProtocolProfile(id, region, version, framing.toFormat(), rules.map(Rule::toRule), variableSizeOpcodes)

    /** Беззнаковое поле в заголовке или правиле. */
    @Serializable
    data class Field(val offset: Int, val width: Int, val endian: String = "LE") {
        /** Создаёт поле с явно проверенным порядком байтов. */
        fun toField() = WireField(offset, width, byteOrder(endian))
    }

    /** Параметры заголовка кадра. */
    @Serializable
    data class Frame(
        val headerSize: Int,
        val length: Field,
        val opcode: Field,
        val guard: Field,
        val guardValue: Long,
        val maxFrameSize: Int = 65535,
    ) {
        /** Создаёт формат с проверкой границ полей заголовка. */
        fun toFormat() = FrameFormat(headerSize, length.toField(), opcode.toField(), guard.toField(), guardValue, maxFrameSize)
    }

    /** Размер, код и поля одного семейства сообщений. */
    @Serializable
    data class Rule(
        val kind: String,
        val size: Int,
        val opcode: Int,
        val actor: Field,
        val skill: Field? = null,
        val flag: Field? = null,
        val flagValue: Long = 1,
        val pairedMovementOpcodes: Set<Int> = emptySet(),
    ) {
        /** Создаёт правило, проверяемое при регистрации профиля. */
        fun toRule() = MessageRule(
            MessageKind.valueOf(kind), size, opcode, actor.toField(), skill?.toField(), flag?.toField(), flagValue,
            pairedMovementOpcodes,
        )
    }
}

private fun byteOrder(endian: String) = when (endian) {
    "LE" -> ByteOrder.LITTLE_ENDIAN
    "BE" -> ByteOrder.BIG_ENDIAN
    else -> throw IllegalArgumentException("Invalid field endian; expected LE or BE")
}
