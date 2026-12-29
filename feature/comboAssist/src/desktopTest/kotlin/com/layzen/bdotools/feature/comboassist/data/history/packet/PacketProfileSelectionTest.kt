package com.layzen.bdotools.feature.comboassist.data.history.packet

import com.layzen.bdotools.core.game.CharacterClass
import com.layzen.bdotools.feature.comboassist.data.history.WatchLog
import com.layzen.bdotools.feature.comboassist.domain.history.HistoryTrackingState
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class PacketProfileSelectionTest {
    private val legacy = ProtocolProfiles.legacy

    @Test
    fun december26UsesTheConfirmedFieldAt53InsteadOfTheUnrelatedValueAt64() {
        fun message(size: Int, opcode: Int, actorAt: Int, actor: Int): ByteBuffer =
            ByteBuffer.allocate(size).order(ByteOrder.LITTLE_ENDIAN)
                .putShort(0, size.toShort()).putShort(3, opcode.toShort()).putInt(actorAt, actor)
        val motion = message(74, 0x0c12, 29, 42).array()
        val position = message(41, 0x13a9, 11, 42).array()
        val action = message(169, 0x0d09, 53, 42)
            .putInt(64, 17).putShort(105, 1).putShort(107, 5348)
        val decoder = PacketSkillDecoder(profile = CurrentProtocolProfiles.ruDecember26)
        val foreign = action.array().copyOf()
        ByteBuffer.wrap(foreign).order(ByteOrder.LITTLE_ENDIAN).putInt(53, 17).putInt(64, 42)
        assertEquals(listOf(5348), decoder.feed(0, motion + position + foreign + action.array()))
    }

    @Test
    fun deliversFirstConfirmedSkillForEveryBuiltInStrikerProfile() = runTest {
        for (classKey in listOf(CharacterClass.Striker.key, null)) {
            val profiles = ProtocolProfiles.candidates(null, null, classKey).filterNotNull()
            for (profile in profiles) {
                val session = Session(*profiles.toTypedArray())
                val movement = profile.rules.first { it.kind == MessageKind.MOVEMENT }
                val confirmation = profile.rules.firstOrNull { it.kind == MessageKind.RESOURCE }
                    ?: profile.rules.first { it.kind == MessageKind.POSITION }
                val motion = frame(movement, 42)
                val signal = frame(confirmation, 42)
                val identity = motion + signal
                val confirmed = profile.syntheticFrame(MessageKind.ACTION, actor = 42)
                val foreign = profile.syntheticFrame(MessageKind.ACTION, actor = 17)
                repeat(2) { session.feed(ByteArray(identity.size * 16) { identity[it % identity.size] }) }
                session.feed(foreign + confirmed)
                assertEquals(HistoryTrackingState.Ready, session.state)
                assertEquals(listOf(5348), session.skills, profile.id)
            }
        }
    }

    @Test
    fun holdsFirstBuiltInActionOnlyUntilCleanWindowsWithoutReplayingAcrossGap() {
        val profile = CurrentProtocolProfiles.ruDecember26
        val movement = profile.syntheticFrame(MessageKind.MOVEMENT, actor = 42)
        val signal = profile.syntheticFrame(MessageKind.POSITION, actor = 42)
        val identity = movement + signal
        val clean = ByteArray(identity.size * 16) { identity[it % identity.size] }
        for (gap in listOf(false, true)) {
            val session = Session(profile, legacy)
            session.feed(profile.syntheticStream())
            assertEquals(emptyList(), session.skills)
            if (gap) session.gap()
            repeat(3) { session.feed(clean) }
            assertEquals(HistoryTrackingState.Ready, session.state)
            assertEquals(if (gap) emptyList() else listOf(5348), session.skills)
        }
    }

    @Test
    fun aBuiltInProfileCannotDispatchTheSelectionActionWhenAnotherProfileAlsoMatches() {
        val profile = CurrentProtocolProfiles.ruDecember26
        val extra = profile.rules.first().let { it.copy(opcode = it.opcode + 512) }
        val overlap = profile("overlap", profile.rules + extra)
        val session = Session(profile, overlap)
        val identity = profile.syntheticFrame(MessageKind.MOVEMENT, 42) + profile.syntheticFrame(MessageKind.POSITION, 42)
        repeat(2) { session.feed(ByteArray(identity.size * 16) { identity[it % identity.size] }) }
        session.feed(profile.syntheticFrame(MessageKind.ACTION, 42))
        assertEquals(HistoryTrackingState.Unavailable, session.state)
        assertEquals(emptyList(), session.skills)
    }

    private fun frame(rule: MessageRule, actor: Int): ByteArray =
        ByteBuffer.allocate(rule.size).order(ByteOrder.LITTLE_ENDIAN).apply {
            putShort(0, rule.size.toShort())
            putShort(3, rule.opcode.toShort())
            putInt(rule.actor.offset, actor)
        }.array()

    @Test
    fun usesTheOnlyCompatibleProfileAfterTwoCleanWindowsWithoutReplayingOldSkills() {
        val updated = profile("updated", legacy.rules.map {
            if (it.kind == MessageKind.ACTION) it.copy(opcode = it.opcode + 512) else it
        })
        val session = Session(legacy, updated)

        session.feed(window(updated))
        assertEquals(HistoryTrackingState.Initializing, session.state)
        assertEquals(emptyList(), session.skills)

        session.feed(window(updated))
        assertEquals(HistoryTrackingState.Ready, session.state)
        assertEquals(emptyList(), session.skills)

        session.feed(updated.syntheticFrame(MessageKind.ACTION, actor = 42))
        assertEquals(listOf(5348), session.skills)
    }

    @Test
    fun pausesIfTwoDifferentProfilesCanBothConfirmTheSameStream() {
        val extra = legacy.rules.first { it.kind == MessageKind.MOVEMENT }.let { it.copy(opcode = it.opcode + 512) }
        val overlapping = profile("overlapping", legacy.rules + extra)
        val session = Session(legacy, overlapping)

        repeat(2) { session.feed(window(legacy)) }
        session.feed(legacy.syntheticFrame(MessageKind.ACTION, actor = 42))

        assertEquals(HistoryTrackingState.Unavailable, session.state)
        assertEquals(emptyList(), session.skills)
    }

    private fun profile(id: String, rules: List<MessageRule>) =
        ProtocolProfile(id, legacy.region, legacy.version, legacy.framing, rules)

    private fun window(profile: ProtocolProfile): ByteArray {
        val stream = profile.syntheticStream()
        return ByteArray(stream.size * 11) { stream[it % stream.size] }
    }

    private class Session(vararg profiles: ProtocolProfile) {
        private val reader = PacketSkillReader(WatchLog(null), profiles.toList()) { true }
        private var sequence = 0L
        val skills = mutableListOf<Int>()
        var state = HistoryTrackingState.Inactive
            private set

        fun gap() {
            sequence++
        }

        fun feed(bytes: ByteArray) {
            reader.read(sequence, bytes, System.currentTimeMillis(), { state = it }) {
                skills += it
                "sent"
            }
            sequence += bytes.size
        }
    }
}
