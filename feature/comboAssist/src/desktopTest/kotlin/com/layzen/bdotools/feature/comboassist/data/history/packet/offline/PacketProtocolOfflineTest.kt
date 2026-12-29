package com.layzen.bdotools.feature.comboassist.data.history.packet.offline

import com.layzen.bdotools.feature.comboassist.data.history.packet.ProtocolProfileFile as ProfileFile
import com.layzen.bdotools.feature.comboassist.data.history.packet.ProtocolProfileFile.Field as FieldFile
import com.layzen.bdotools.feature.comboassist.data.history.packet.ProtocolProfileFile.Frame as FrameFile
import com.layzen.bdotools.feature.comboassist.data.history.packet.ProtocolProfileFile.Rule as RuleFile
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.file.Files
import java.nio.file.Path
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import org.junit.Rule
import org.junit.rules.TemporaryFolder

class PacketProtocolOfflineTest {
    @get:Rule
    val temporary = TemporaryFolder()

    @Test
    fun proposesShiftedFieldsAndVerifiesIndependentCapture() {
        val old = profile("old", 5, 210)
        val current = profile("new", 6, 250)
        val oldCapture = capture(old, "old", 0x12345678, 0x3255768a)
        val training = capture(current, "learn", 0x10203040, 0x14253647)
        val holdout = capture(current, "held", 0x13253749, 0x25143748)
        val seedFile = current.copy(rules = current.rules.map {
            if (it.kind == "ACTION") it.copy(opcode = it.opcode + 5) else it
        })
        val seed = seedFile.toProfile()
        val currentTrace = trace(seed, training, labels("learn", "new"))
        val report = propose(listOf(currentTrace), 6, seed.rules.last())
        assertTrue(report.startsWith("candidate:"), report)
        assertTrue("size=13 opcode=252 actor=u32@6:LE skill=u16@10:LE" in report, report)
        assertEquals(report, propose(listOf(currentTrace), 6, seed.rules.last()))

        val oldProfile = save(old, "old-profile.json")
        val newProfile = save(seedFile, "new-seed.json")
        val oldLabels = save(labels("old", "old"), "old-labels.json")
        val newLabels = save(labels("learn", "new"), "new-labels.json")
        val compared = protocolCommand(listOf(
            "compare", oldProfile, oldCapture.toString(), oldLabels, newProfile, training.toString(), newLabels,
        ))
        assertTrue("framingChanged=true" in compared && "opcode=212" in compared && "opcode=252" in compared, compared)
        val inspected = protocolCommand(listOf("inspect", oldProfile, oldCapture.toString()))
        assertTrue("opcode=212 count=4 rule=ACTION" in inspected, inspected)

        val candidate = current.toProfile()
        val verified = verify(candidate, training, labels("learn", "new"), holdout, labels("held", "new"))
        assertTrue(verified.startsWith("verified"), verified)
        assertTrue("holdout matched=2 missed=0 extra=0" in verified, verified)
        assertTrue(verify(candidate, training, labels("learn", "new"), training, labels("same-data", "new"))
            .startsWith("insufficient evidence"))
        assertTrue(verify(seed, training, labels("learn", "new"), holdout, labels("held", "new"))
            .startsWith("verification failed"))
    }

    @Test
    fun reportsAmbiguityAndMissingControlsAndRejectsAccidentalField() {
        val file = profile("new", 6, 250)
        val seed = file.toProfile()
        val path = capture(file, "sample", 0x10203040, 0x14253647)
        val trace = trace(seed, path, labels("sample", "new"))
        val ambiguous = propose(listOf(trace.copy(confirmedActor = null)), 6, seed.rules.last())
        assertTrue(ambiguous.startsWith("ambiguous"), ambiguous)
        val missing = trace.copy(labels = trace.labels.copy(episodes = trace.labels.episodes.dropLast(1)))
        assertTrue(propose(listOf(missing), 6, seed.rules.last()).startsWith("insufficient evidence"))

        val positiveSamples = trace.samples[0]
        val corrupted = trace.samples.toMutableList()
        corrupted[3] = positiveSamples // ложное совпадение action-кадра в размеченном простое
        val collision = propose(listOf(trace.copy(samples = corrupted)), 6, seed.rules.last())
        assertFalse(collision.startsWith("candidate:"), collision)
    }

    private fun labels(session: String, version: String) = Annotations(
        captureId = "capture-$session",
        sessionId = "session-$session",
        connection = 1,
        region = "test",
        version = version,
        localActor = "controlled-player",
        toleranceMs = 1,
        provenance = "synthetic fixture",
        firstIncomingPayload = 1,
        episodes = listOf(
            Episode(20, 20, EpisodeKind.ACTION, "controlled-player", 0x4731),
            Episode(40, 40, EpisodeKind.ACTION, "controlled-player", 0x285e),
            Episode(60, 60, EpisodeKind.ACTION, "other-player", 0x4731),
            Episode(80, 80, EpisodeKind.IDLE),
        ),
    )

    private fun profile(version: String, header: Int, opcode: Int): ProfileFile {
        val actor = FieldFile(header, 4)
        return ProfileFile(
            id = "test-$version", region = "test", version = version,
            framing = FrameFile(header, FieldFile(0, 2), FieldFile(3, 2), FieldFile(2, 1), if (header == 5) 0 else 17),
            rules = listOf(
                RuleFile("MOVEMENT", header + 4, opcode, actor),
                RuleFile("POSITION", header + 4, opcode + 1, actor),
                RuleFile("ACTION", header + 7, opcode + 2, actor, FieldFile(header + 4, 2), FieldFile(header + 6, 1)),
            ),
        )
    }

    private fun capture(profile: ProfileFile, name: String, local: Int, other: Int): Path {
        val (movement, position, action) = profile.rules
        val frames = listOf(
            frame(profile, movement, local), frame(profile, position, local),
            frame(profile, action, local, 0x4731), frame(profile, action, local, 0x285e),
            frame(profile, action, other, 0x4731), frame(profile, action, local, 0x4731, 0),
        )
        var sequence = 0
        val packets = frames.map { bytes ->
            syntheticTcp(49000, incoming = true, sequence = sequence, payload = bytes)
                .also { sequence += bytes.size }
        }
        val pcap = syntheticPcap(packets, listOf(0, 10, 20, 40, 60, 80))
        return Files.write(temporary.newFile("$name.pcap").toPath(), pcap)
    }

    private fun frame(profile: ProfileFile, rule: RuleFile, actor: Int, skill: Int = 0, flag: Int = 1): ByteArray =
        ByteBuffer.allocate(rule.size).order(ByteOrder.LITTLE_ENDIAN).apply {
            putShort(0, rule.size.toShort())
            put(2, profile.framing.guardValue.toByte())
            putShort(3, rule.opcode.toShort())
            putInt(rule.actor.offset, actor)
            rule.skill?.let { putShort(it.offset, skill.toShort()) }
            rule.flag?.let { put(it.offset, flag.toByte()) }
        }.array()

    private inline fun <reified T> save(data: T, fileName: String): String =
        Files.writeString(temporary.newFile(fileName).toPath(), Json.encodeToString(data)).toString()
}
