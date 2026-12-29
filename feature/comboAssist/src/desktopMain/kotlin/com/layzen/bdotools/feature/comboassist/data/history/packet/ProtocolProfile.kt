package com.layzen.bdotools.feature.comboassist.data.history.packet

import com.layzen.bdotools.core.game.CharacterClass
import java.nio.ByteOrder
import java.nio.file.Path
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Беззнаковое целое поле в заголовке или теле сообщения. */
internal data class WireField(val offset: Int, val width: Int, val order: ByteOrder = ByteOrder.LITTLE_ENDIAN) {
    init {
        require(offset >= 0 && width in listOf(1, 2, 4)) { "Invalid field offset or width" }
    }

    /** Максимум, представимый полем. */
    val maxValue: Long get() = (1L shl (width * 8)) - 1

    /** Читает поле относительно начала кадра. Вызывается после проверки размера. */
    fun read(bytes: ByteArray, start: Int = 0): Long {
        var value = 0L
        repeat(width) { index ->
            val byte = bytes[start + offset + index].toLong() and 0xff
            val shift = if (order == ByteOrder.LITTLE_ENDIAN) index else width - 1 - index
            value = value or (byte shl (shift * 8))
        }
        return value
    }
}

/** Поля наблюдаемого заголовка. Длина включает сам заголовок. */
internal data class FrameFormat(
    val headerSize: Int,
    val length: WireField,
    val opcode: WireField,
    val guard: WireField,
    val guardValue: Long,
    val maxFrameSize: Int = 65535,
) {
    init {
        require(headerSize in 3..64 && maxFrameSize in headerSize..65535)
        require(maxFrameSize.toLong() <= length.maxValue && opcode.width <= 2)
        require(guardValue in 0..guard.maxValue)
        validateFields(listOf(length, opcode, guard), 0, headerSize)
    }
}

/** Точное сочетание длины и кода, используемое для классификации и синхронизации. */
internal data class FrameKey(val size: Int, val opcode: Int)

/** Роль сообщения в наблюдении за локальным персонажем. */
internal enum class MessageKind { MOVEMENT, POSITION, RESOURCE, ACTION }

/** Поля, подтверждённые для одного семейства сообщений. */
internal data class MessageRule(
    val kind: MessageKind,
    val size: Int,
    val opcode: Int,
    val actor: WireField,
    val skill: WireField? = null,
    val flag: WireField? = null,
    val flagValue: Long = 1,
    val pairedMovementOpcodes: Set<Int> = emptySet(),
)

/** Валидированное описание одного варианта протокола с явной версией и регионом. */
internal class ProtocolProfile(
    val id: String,
    val region: String,
    val version: String,
    val framing: FrameFormat,
    rules: List<MessageRule>,
    variableSizeOpcodes: Set<Int> = emptySet(),
) {
    /** Защищённая копия правил, пригодная для сериализации отчёта. */
    val rules: List<MessageRule> = rules.toList()
    /** Коды, у которых подтверждённое правило описывает только один из допустимых размеров. */
    val variableSizeOpcodes: Set<Int> = variableSizeOpcodes.toSet()
    private val byKey = this.rules.associateBy { FrameKey(it.size, it.opcode) }
    private val opcodes = this.rules.mapTo(mutableSetOf()) { it.opcode }

    /** Якоря для поиска границы кадра после подключения или разрыва. */
    val keys: Set<FrameKey> = byKey.keys.toSet()

    init {
        require(listOf(id, region, version).all { it.matches(Regex("[A-Za-z0-9._/-]{1,64}")) })
        require(byKey.size == this.rules.size) { "Conflicting frame keys" }
        require(this.variableSizeOpcodes.all { it in opcodes }) { "Variable size opcode has no frame rule" }
        val kinds = this.rules.map { it.kind }.toSet()
        val movementOpcodes = this.rules.filter { it.kind == MessageKind.MOVEMENT }.mapTo(mutableSetOf()) { it.opcode }
        require(MessageKind.ACTION in kinds && MessageKind.MOVEMENT in kinds)
        require(MessageKind.RESOURCE in kinds || MessageKind.POSITION in kinds)
        for (rule in this.rules) {
            require(rule.size in framing.headerSize..framing.maxFrameSize)
            require(rule.opcode.toLong() in 0..framing.opcode.maxValue)
            if (rule.pairedMovementOpcodes.isNotEmpty()) {
                require(rule.kind == MessageKind.POSITION || rule.kind == MessageKind.RESOURCE)
                require(rule.pairedMovementOpcodes.all { it != rule.opcode && it in movementOpcodes })
            }
            if (rule.kind == MessageKind.ACTION) {
                require(rule.skill != null && rule.flag != null && rule.flagValue in 0..rule.flag.maxValue)
            } else {
                require(rule.skill == null && rule.flag == null)
            }
            validateFields(listOfNotNull(rule.actor, rule.skill, rule.flag), framing.headerSize, rule.size)
        }
    }

    /** Ищет правило только по точному совпадению длины и кода. */
    fun rule(size: Int, opcode: Int): MessageRule? = byKey[FrameKey(size, opcode)]

    /** Считает незнакомый размер ошибкой только для семейств с фиксированными размерами. */
    fun expectsFixedSize(opcode: Int): Boolean = opcode in opcodes && opcode !in variableSizeOpcodes
}

private fun validateFields(fields: List<WireField>, start: Int, end: Int) {
    var previousEnd = start
    for (field in fields.sortedBy { it.offset }) {
        require(field.offset >= previousEnd && field.offset <= end - field.width) {
            "Overlapping or out-of-bounds fields"
        }
        previousEnd = field.offset + field.width
    }
}

/** Встроенные профили и локальный каталог проверенных профилей. */
internal object ProtocolProfiles {
    /** Схема контрольной записи страйкера, без вывода о применимости к другим регионам. */
    val legacy = ProtocolProfile(
        id = "legacy",
        region = "unspecified",
        version = "2026-12-16",
        framing = FrameFormat(5, WireField(0, 2), WireField(3, 2), WireField(2, 1), 0),
        rules = listOf(
            MessageRule(MessageKind.MOVEMENT, 70, 0x1aa4, WireField(50, 4)),
            MessageRule(MessageKind.POSITION, 42, 0x0cc8, WireField(13, 4)),
            MessageRule(MessageKind.RESOURCE, 46, 0x1222, WireField(13, 4)),
            MessageRule(MessageKind.ACTION, 161, 0x163e, WireField(24, 4), WireField(110, 2), WireField(108, 2)),
        ),
    )
    private val builtInProfiles = listOf(
        legacy,
        CurrentProtocolProfiles.movementResource,
        CurrentProtocolProfiles.movementPosition,
        CurrentProtocolProfiles.ruDecember26,
    )

    /** Встроенная схема по ID для явного выбора и офлайн-проверки. */
    fun builtIn(id: String): ProtocolProfile? = builtInProfiles.find { it.id == id }

    /**
     * Профили для нового соединения. Явно заданный каталог имеет приоритет над [defaultCatalog].
     * Явный ID ограничивает выбор одним профилем.
     * Неизвестный ID возвращает один `null`, запрещая декодирование.
     */
    suspend fun forConnection(defaultCatalog: Path?, classKey: String?): List<ProtocolProfile?> = candidates(
        System.getProperty("bdotools.packetProfiles") ?: defaultCatalog?.toString(),
        System.getProperty("bdotools.packetProfile"),
        classKey,
    )

    /** Загружает свежий снимок каталога [catalogPath] или ограничивает выбор профилем [selectedId]. */
    suspend fun candidates(catalogPath: String?, selectedId: String?, classKey: String? = null): List<ProtocolProfile?> {
        selectedId?.let(::builtIn)?.let { return listOf(it) }
        val external = if (catalogPath == null) emptyList() else withContext(Dispatchers.IO) {
            loadProtocolProfiles(catalogPath).filterNot { builtIn(it.id) != null }
        }
        val defaults = when (classKey) {
            CharacterClass.Striker.key, null -> listOf(
                CurrentProtocolProfiles.ruDecember26, CurrentProtocolProfiles.movementResource, legacy,
            )
            else -> listOf(CurrentProtocolProfiles.forClass(classKey) ?: legacy)
        }
        return if (selectedId == null) defaults + external.take(MAX_CANDIDATES - defaults.size)
        else listOf(external.find { it.id == selectedId })
    }

    private const val MAX_CANDIDATES = 8
}
