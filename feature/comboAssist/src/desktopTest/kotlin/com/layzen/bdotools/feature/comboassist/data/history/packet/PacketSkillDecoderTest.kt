package com.layzen.bdotools.feature.comboassist.data.history.packet

import com.layzen.bdotools.feature.comboassist.data.history.WatchLog
import java.nio.ByteBuffer
import java.nio.file.Files
import java.nio.ByteOrder
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.TestTimeSource

class PacketSkillDecoderTest {
    private val decoder = PacketSkillDecoder()
    private val identity = frame(70, 0x1aa4, 50, 42) + frame(42, 0xcc8, 13, 42)
    private val action = frame(161, 0x163e, 24, 42)

    @Test
    fun requiresTwoMatchingActorSignalsAndRejectsOtherPlayers() {
        val other = frame(161, 0x163e, 24, 12)
        val conflict = frame(46, 0x1222, 13, 12)
        val stream = action + identity + other + action + conflict + action
        assertEquals(listOf(5348, 5348), decoder.feed(0, stream))
    }

    @Test
    fun splitHeaderOverlapAndRetransmissionAcrossSequenceWrap() {
        val stream = byteArrayOf(7, 9, 1) + identity + action + action
        val start = 0xfffffff0L
        val result = stream.indices.flatMap { index ->
            val bytes = stream.copyOfRange(index, minOf(index + 3, stream.size))
            val seq = (start + index) and 0xffffffffL
            decoder.feed(seq, bytes) + decoder.feed(seq, bytes)
        }
        assertEquals(listOf(5348, 5348), result)
    }

    @Test
    fun gapDropsPartialMessageButKeepsLockedActor() {
        decoder.feed(0, identity + action.take(60).toByteArray())
        assertEquals(listOf(5348, 5348), decoder.feed(500, action + identity + action))
    }

    @Test
    fun otherPlayersCannotReplaceLockedActorEvenWithBothSignals() {
        val messages = mutableListOf<String>()
        val reader = PacketSkillDecoder(PlayerActorLock(report = messages::add))
        val neighbor = frame(70, 0x1aa4, 50, 12) + frame(46, 0x1222, 13, 12)
        val otherAction = frame(161, 0x163e, 24, 12)
        val stream = action + identity + neighbor + otherAction + action
        assertEquals(listOf(5348), reader.feed(0, stream))
        assertTrue(messages.any { "actor=0x0000002A rejected: awaiting" in it })
        assertTrue(messages.any { "actor=0x0000000C rejected: different actor, locked=0x0000002A" in it })
        assertEquals(1, messages.count { "actor locked=" in it })
        val reconnected = PacketSkillDecoder()
        assertEquals(listOf(5348), reconnected.feed(0, action + neighbor + otherAction))
    }

    @Test
    fun partialConfirmationDoesNotSurviveGap() {
        decoder.feed(0, frame(70, 0x1aa4, 50, 42))
        assertEquals(emptyList(), decoder.feed(500, frame(46, 0x1222, 13, 42) + action))
    }

    @Test
    fun allReservedActorIdsAreRejectedEvenWithBothSignals() {
        for (actor in listOf(0, -1, -1024)) {
            val lock = PlayerActorLock()
            val decoder = PacketSkillDecoder(lock)
            assertEquals(emptyList(), decoder.feed(0, ProtocolProfiles.legacy.syntheticStream(actor)))
            assertEquals(null, lock.id)
        }
    }

    @Test
    fun catalogSkillAloneDoesNotValidateAnAction() {
        val wrongFlag = action.copyOf()
        val unknownOpcode = action.copyOf()
        ByteBuffer.wrap(wrongFlag).order(ByteOrder.LITTLE_ENDIAN).putShort(108, 0)
        ByteBuffer.wrap(unknownOpcode).order(ByteOrder.LITTLE_ENDIAN).putShort(3, 0x7f5a)
        assertEquals(listOf(5348), decoder.feed(0, identity + wrongFlag + unknownOpcode + action))
    }

    @Test
    fun staleOrInvalidEvidenceCannotLock() {
        val clock = TestTimeSource()
        val lock = PlayerActorLock(clock)
        lock.observe(-1, "position")
        lock.observe(-1, "movement")
        lock.observe(42, "movement")
        clock += 1500.milliseconds
        lock.observe(12, "resource")
        clock += 1500.milliseconds
        lock.observe(42, "resource")
        assertEquals(null, lock.id)
        lock.observe(42, "movement")
        assertEquals(42, lock.id)
        assertFalse(lock.accept(42, 5348, 0))
    }

    @Test
    fun characterChangeStartsNewGenerationOnlyWhenNumberChanges() {
        val session = CharacterSession()
        assertFalse(session.observe("100"))
        assertFalse(session.observe("100"))
        assertTrue(session.observe("200"))
        assertEquals(1L, session.generation.value)
    }

    @Test
    fun pktMonDispatchesOnlyPlayerSkillsAndLogsDecisions() {
        val dir = Files.createTempDirectory("actor-watch")
        val file = dir.resolve("watch.log")
        try {
            val log = WatchLog(file)
            val stream = identity + action + frame(161, 0x163e, 24, 12)
            val now = System.currentTimeMillis()
            val sent = mutableListOf<Int>()
            PacketSkillReader(log) { true }.read(0, stream, now) { sent.add(it); "sent: actor matches" }
            assertEquals(listOf(5348), sent)
            val lines = Files.readAllLines(file)
            assertTrue(lines.any { "PktMon: skill 5348 sent: actor matches, actor=0x0000002A" in it })
            assertEquals(1, lines.count { "skill 5348 actor=0x0000000C rejected: different actor" in it })
        } finally {
            Files.deleteIfExists(file)
            Files.deleteIfExists(dir)
        }
    }

    private fun frame(size: Int, opcode: Int, field: Int, actor: Int): ByteArray =
        ByteBuffer.allocate(size).order(ByteOrder.LITTLE_ENDIAN).apply {
            putShort(0, size.toShort())
            putShort(3, opcode.toShort())
            putInt(field, actor)
            if (size == 161) {
                putShort(108, 1)
                putShort(110, 5348)
            }
        }.array()
}
