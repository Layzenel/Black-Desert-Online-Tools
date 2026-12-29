package com.layzen.bdotools.feature.comboassist.data.history.packet

import com.layzen.bdotools.feature.comboassist.data.history.WatchLog
import com.layzen.bdotools.feature.comboassist.domain.history.HistoryTrackingState
import java.nio.ByteBuffer
import java.nio.file.Files
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.minutes
import kotlin.time.TestTimeSource

class PacketProtocolDiagnosticsTest {
    private val profile = ProtocolProfiles.legacy

    @Test
    fun distinguishesNoDataFromUnconfirmedActor() {
        val decoder = PacketSkillDecoder()
        val action = profile.syntheticFrame(MessageKind.ACTION, actor = 42)
        assertEquals(ProtocolStatus.AWAITING_DATA, decoder.diagnostics().status)
        assertEquals(emptyList(), decoder.feed(0, byteArrayOf()))
        assertEquals(ProtocolStatus.AWAITING_DATA, decoder.diagnostics().status)
        assertEquals(emptyList(), decoder.feed(0, action))
        assertEquals(ProtocolStatus.AWAITING_ACTOR, decoder.diagnostics().status)
    }

    @Test
    fun readerBecomesReadyAsSoonAsActorIsConfirmedWithoutAnAction() {
        val reader = PacketSkillReader(WatchLog(null)) { true }
        val movement = profile.syntheticFrame(MessageKind.MOVEMENT, actor = 42)
        val resource = profile.syntheticFrame(MessageKind.RESOURCE, actor = 42)
        val now = System.currentTimeMillis()
        val states = mutableListOf<HistoryTrackingState>()
        reader.read(0, movement, now, states::add) { error("Unexpected skill") }
        reader.read(movement.size.toLong(), resource, now, states::add) { error("Unexpected skill") }
        assertEquals(listOf(HistoryTrackingState.Initializing, HistoryTrackingState.Ready), states)

        val action = profile.syntheticFrame(MessageKind.ACTION, actor = 42)
        val sent = mutableListOf<Int>()
        reader.read((movement.size + resource.size).toLong(), action, now, states::add) {
            assertEquals(HistoryTrackingState.Ready, states.last())
            sent.add(it)
            "sent"
        }
        assertEquals(listOf(5348), sent)
    }

    @Test
    fun unlistedSizesInVariableFamiliesDoNotHideKnownMovementAndPosition() {
        val positionRule = profile.rules.first { it.kind == MessageKind.POSITION }
        val mixed = ProtocolProfile("mixed", profile.region, profile.version, profile.framing, profile.rules,
            setOf(positionRule.opcode))
        val alternative = profile.syntheticFrame(MessageKind.POSITION, actor = 13).copyOf(positionRule.size + 1)
        val length = profile.framing.length
        ByteBuffer.wrap(alternative).order(length.order).putShort(length.offset, alternative.size.toShort())
        val decoder = PacketSkillDecoder(profile = mixed, startsAligned = true)
        val identity = profile.syntheticFrame(MessageKind.MOVEMENT, actor = 42) +
            profile.syntheticFrame(MessageKind.POSITION, actor = 42)

        assertEquals(emptyList(), decoder.feed(0, window(alternative) + identity))
        assertEquals(ProtocolStatus.HEALTHY, decoder.status)
        assertTrue(decoder.diagnostics().counters.unknownOpcodes > 0)
        assertEquals(0L, decoder.diagnostics().counters.sizeMismatches)
    }

    @Test
    fun aLongIdleDoesNotCountAsDrift() {
        val time = TestTimeSource()
        val decoder = PacketSkillDecoder(PlayerActorLock(time))
        val stream = profile.syntheticStream()
        val movement = profile.syntheticFrame(MessageKind.MOVEMENT, actor = 42)
        assertEquals(listOf(5348), decoder.feed(0, stream))
        time += 20.minutes
        repeat(96) { index ->
            val sequence = stream.size.toLong() + index * movement.size
            assertEquals(emptyList(), decoder.feed(sequence, movement))
        }
        assertEquals(ProtocolStatus.HEALTHY, decoder.diagnostics().status)
    }

    @Test
    fun unsafeWindowsSuppressEventsAndCannotReplaceActor() {
        val lock = PlayerActorLock()
        val decoder = PacketSkillDecoder(lock)
        val stream = profile.syntheticStream()
        var sequence = stream.size.toLong()
        assertEquals(listOf(5348), decoder.feed(0, stream))
        val malformed = ByteArray(640) { 0x7f }
        val neighbor = profile.syntheticStream(actor = 99)
        assertEquals(emptyList(), decoder.feed(sequence, malformed))
        sequence += malformed.size
        assertEquals(ProtocolStatus.SUSPECTED_DRIFT, decoder.diagnostics().status)
        assertEquals(emptyList(), decoder.feed(sequence, neighbor + stream))
        sequence += neighbor.size + stream.size
        assertEquals(42, lock.id)
        repeat(8) {
            assertEquals(emptyList(), decoder.feed(sequence, malformed))
            sequence += malformed.size
        }
        assertEquals(ProtocolStatus.UNSUPPORTED_PROFILE, decoder.diagnostics().status)
        assertEquals(emptyList(), decoder.feed(sequence, stream))
        assertEquals(42, lock.id)
    }

    @Test
    fun zeroLengthHeaderDoesNotLoopOrPoisonTheFollowingFrames() {
        val decoder = PacketSkillDecoder()
        val stream = profile.syntheticStream()
        val emptyHeader = ByteArray(profile.framing.headerSize)
        assertEquals(listOf(5348, 5348), decoder.feed(0, stream + emptyHeader + stream))
    }

    @Test
    fun recoveryRequiresTwoWindowsWithRecognizedFrames() {
        val decoder = PacketSkillDecoder()
        val stream = profile.syntheticStream()
        val movement = profile.syntheticFrame(MessageKind.MOVEMENT, actor = 42)
        val unknown = movement.copyOf().apply {
            val opcode = profile.framing.opcode
            ByteBuffer.wrap(this).order(opcode.order).putShort(opcode.offset, 0x7f5a)
        }
        val damaged = ByteArray(640) { 0x7f } + movement
        assertEquals(listOf(5348), decoder.feed(0, stream))
        var sequence = stream.size.toLong()
        assertEquals(emptyList(), decoder.feed(sequence, damaged))
        sequence += damaged.size
        assertEquals(ProtocolStatus.SUSPECTED_DRIFT, decoder.diagnostics().status)
        val unknownWindow = window(unknown)
        repeat(2) {
            assertEquals(emptyList(), decoder.feed(sequence, unknownWindow))
            sequence += unknownWindow.size
            assertEquals(ProtocolStatus.SUSPECTED_DRIFT, decoder.diagnostics().status)
        }
        val knownWindow = window(movement)
        assertEquals(emptyList(), decoder.feed(sequence, knownWindow))
        sequence += knownWindow.size
        assertEquals(ProtocolStatus.SUSPECTED_DRIFT, decoder.diagnostics().status)
        assertEquals(emptyList(), decoder.feed(sequence, knownWindow))
        sequence += knownWindow.size
        assertEquals(ProtocolStatus.HEALTHY, decoder.diagnostics().status)
        assertEquals(listOf(5348), decoder.feed(sequence, profile.syntheticFrame(MessageKind.ACTION, actor = 42)))
    }

    @Test
    fun passiveAttachmentKeepsFirstAlignedMovementAndResource() {
        val decoder = PacketSkillDecoder()
        val tail = ByteArray(640) { 0x7f }
        val stream = profile.syntheticStream()

        assertEquals(emptyList(), decoder.feed(0, tail))
        assertEquals(ProtocolStatus.AWAITING_ACTOR, decoder.status)
        assertEquals(listOf(5348), decoder.feed(tail.size.toLong(), stream))
        assertEquals(ProtocolStatus.HEALTHY, decoder.status)
        assertTrue(decoder.diagnostics().counters.discardedBytes >= tail.size)
    }

    @Test
    fun passiveAttachmentAndFirstAlignedFramesCanShareASegment() {
        val decoder = PacketSkillDecoder()
        val stream = profile.syntheticStream()

        assertEquals(listOf(5348), decoder.feed(0, ByteArray(640) { 0x7f } + stream))
        assertEquals(ProtocolStatus.HEALTHY, decoder.status)
    }

    @Test
    fun startupQuarantineRecoversOnlyAfterCleanWindowsAndFreshActorEvidence() {
        val lock = PlayerActorLock()
        val decoder = PacketSkillDecoder(lock)
        val malformed = ByteArray(640) { 0x7f }
        val movement = window(profile.syntheticFrame(MessageKind.MOVEMENT, actor = 42))
        val stream = profile.syntheticStream()
        var sequence = 0L

        fun feed(bytes: ByteArray): List<Int> = decoder.feed(sequence, bytes).also { sequence += bytes.size }

        repeat(4) { assertEquals(emptyList(), feed(malformed)) }
        assertEquals(ProtocolStatus.UNSUPPORTED_PROFILE, decoder.status)
        // Первое окно ещё отбрасывает хвост стартовых данных.
        assertEquals(emptyList(), feed(movement))
        assertEquals(ProtocolStatus.UNSUPPORTED_PROFILE, decoder.status)
        assertEquals(emptyList(), feed(movement))
        assertEquals(ProtocolStatus.UNSUPPORTED_PROFILE, decoder.status)
        assertEquals(emptyList(), feed(movement + stream))
        assertEquals(ProtocolStatus.AWAITING_ACTOR, decoder.status)
        assertEquals(null, lock.id)

        assertEquals(listOf(5348), feed(stream))
        assertEquals(ProtocolStatus.HEALTHY, decoder.status)
    }

    @Test
    fun bogusHeaderAndManyArbitraryBytesRemainBounded() {
        val decoder = PacketSkillDecoder()
        val arbitrary = ByteArray(8192) { if (it % 2 == 0) 0xf3.toByte() else 0x75 }
        repeat(48) {
            assertEquals(emptyList(), decoder.feed(it * arbitrary.size.toLong(), arbitrary))
        }
        assertEquals(ProtocolStatus.UNSUPPORTED_PROFILE, decoder.diagnostics().status)
    }

    @Test
    fun incompleteMaximumLengthFrameCannotGrowTailBeyondProfileBound() {
        val framing = profile.framing
        val parser = PacketFramer(framing, profile.keys, startsAligned = true)
        val header = profile.syntheticFrame(MessageKind.MOVEMENT, actor = 42).copyOf(framing.headerSize)
        ByteBuffer.wrap(header).order(framing.length.order).putShort(framing.length.offset, 0xffff.toShort())
        val tail = ByteArray(framing.maxFrameSize - framing.headerSize - 1)
        assertTrue(parser.feed(0, header).frames.isEmpty())
        assertTrue(parser.feed(header.size.toLong(), tail).frames.isEmpty())
        assertEquals(framing.maxFrameSize - 1, parser.bufferedBytes)
        assertEquals(1, parser.feed((header.size + tail.size).toLong(), byteArrayOf(0)).frames.size)
        assertEquals(0, parser.bufferedBytes)
    }

    @Test
    fun anIsolatedActionSignatureAfterGapDoesNotEmit() {
        val decoder = PacketSkillDecoder()
        val stream = profile.syntheticStream()
        val forgedAction = profile.syntheticFrame(MessageKind.ACTION, actor = 42)
        val malformedHeader = ByteArray(profile.framing.headerSize)
        val segment = forgedAction + malformedHeader
        val offset = stream.size + 10L
        assertEquals(listOf(5348), decoder.feed(0, stream))
        assertEquals(emptyList(), decoder.feed(offset, segment))
        assertEquals(listOf(5348), decoder.feed(offset + segment.size, stream))
    }

    @Test
    fun unsupportedProfileDoesNotCallPktMonFlowDispatch() {
        val directory = Files.createTempDirectory("protocol-watch")
        val file = directory.resolve("watch.log")
        try {
            val reader = PacketSkillReader(WatchLog(file), profile = null) { true }
            val states = mutableListOf<HistoryTrackingState>()
            reader.read(0, profile.syntheticStream(), System.currentTimeMillis(), states::add) {
                error("Unsupported profile reached the Flow dispatch with skill $it")
            }
            assertEquals(listOf(HistoryTrackingState.Unavailable), states)
            assertTrue(Files.readString(file).lowercase().contains("unsupported"))
        } finally {
            Files.deleteIfExists(file)
            Files.deleteIfExists(directory)
        }
    }

    private fun window(frame: ByteArray) = ByteArray(frame.size * 32) { frame[it % frame.size] }
}
