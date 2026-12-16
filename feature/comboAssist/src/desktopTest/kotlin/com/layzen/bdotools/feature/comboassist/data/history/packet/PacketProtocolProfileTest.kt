package com.layzen.bdotools.feature.comboassist.data.history.packet

import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class PacketProtocolProfileTest {
    private val legacy = ProtocolProfiles.legacy
    private val action = legacy.rules.single { it.kind == MessageKind.ACTION }

    @Test
    fun profileHandlesCombinedOpcodeLengthAndFieldDrift() {
        val shiftedRules = legacy.rules.map { rule ->
            rule.copy(
                size = rule.size + 8,
                opcode = rule.opcode + 0x100,
                actor = rule.actor.shift(7),
                skill = rule.skill?.shift(7),
                flag = rule.flag?.shift(7),
            )
        }
        assertSyntheticAction(profile(shiftedRules))
    }

    @Test
    fun profileHandlesOpcodeOnlyDrift() {
        assertSyntheticAction(withAction(action.copy(opcode = action.opcode + 0x100)))
    }

    @Test
    fun profileHandlesLengthOnlyDrift() {
        assertSyntheticAction(withAction(action.copy(size = action.size + 8)))
    }

    @Test
    fun profileHandlesOffsetOnlyDrift() {
        assertSyntheticAction(withAction(action.copy(
            actor = action.actor.shift(8),
            skill = action.skill?.shift(8),
            flag = action.flag?.shift(8),
        )))
    }

    @Test
    fun profileCanUseAnotherFramingAndByteOrder() {
        val format = FrameFormat(
            headerSize = 7,
            length = WireField(0, 2, ByteOrder.BIG_ENDIAN),
            opcode = WireField(4, 2, ByteOrder.BIG_ENDIAN),
            guard = WireField(2, 1),
            guardValue = 0xA7,
        )
        val rules = legacy.rules.map {
            it.copy(actor = WireField(it.actor.offset, it.actor.width, ByteOrder.BIG_ENDIAN))
        }
        assertSyntheticAction(profile(rules, format))
    }

    @Test
    fun profileReadsWiderSkillAndExplicitActionCondition() {
        val candidate = withAction(action.copy(
            skill = WireField(114, 4, ByteOrder.BIG_ENDIAN),
            flag = WireField(112, 1),
            flagValue = 7,
        ))
        assertSyntheticAction(candidate)
    }

    @Test
    fun rejectsInvalidFieldBoundariesAndAmbiguousClassifiers() {
        assertFailsWith<IllegalArgumentException> { withAction(action.copy(actor = WireField(action.size - 1, 4))) }
        assertFailsWith<IllegalArgumentException> { profile(legacy.rules + action.copy(kind = MessageKind.MOVEMENT)) }
        assertFailsWith<IllegalArgumentException> { withAction(action.copy(skill = WireField(109, 2))) }
        assertFailsWith<IllegalArgumentException> { withAction(action.copy(flagValue = 0x10000)) }
        assertFailsWith<IllegalArgumentException> {
            profile(legacy.rules, FrameFormat(5, WireField(4, 2), WireField(3, 2), WireField(2, 1), 0))
        }
    }

    private fun assertSyntheticAction(candidate: ProtocolProfile) {
        val stream = candidate.syntheticStream()
        assertEquals(emptyList(), PacketSkillDecoder().feed(0, stream))
        assertEquals(listOf(5348), PacketSkillDecoder(profile = candidate).feed(0, stream))
    }

    private fun withAction(replacement: MessageRule) =
        profile(legacy.rules.map { if (it.kind == MessageKind.ACTION) replacement else it })

    private fun profile(rules: List<MessageRule>, framing: FrameFormat = legacy.framing) =
        ProtocolProfile("synthetic-v1", "fixture", "1", framing, rules)

    private fun WireField.shift(bytes: Int) = WireField(offset + bytes, width, order)
}

internal fun ProtocolProfile.syntheticStream(actor: Int = 42): ByteArray =
    syntheticFrame(MessageKind.MOVEMENT, actor) +
        syntheticFrame(MessageKind.POSITION, actor) +
        syntheticFrame(MessageKind.ACTION, actor)

internal fun ProtocolProfile.syntheticFrame(kind: MessageKind, actor: Int, skill: Int = 5348): ByteArray {
    val rule = rules.single { it.kind == kind }
    val frame = ByteBuffer.allocate(rule.size)
    frame.putField(framing.length, rule.size.toLong())
    frame.putField(framing.opcode, rule.opcode.toLong())
    frame.putField(framing.guard, framing.guardValue)
    frame.putField(rule.actor, actor.toLong())
    rule.skill?.let { frame.putField(it, skill.toLong()) }
    rule.flag?.let { frame.putField(it, rule.flagValue) }
    return frame.array()
}

private fun ByteBuffer.putField(field: WireField, value: Long) {
    order(field.order)
    when (field.width) {
        1 -> put(field.offset, value.toByte())
        2 -> putShort(field.offset, value.toShort())
        4 -> putInt(field.offset, value.toInt())
        else -> error("Unsupported fixture field width")
    }
}
