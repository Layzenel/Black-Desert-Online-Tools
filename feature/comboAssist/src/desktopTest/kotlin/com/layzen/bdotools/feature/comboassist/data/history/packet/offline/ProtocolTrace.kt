package com.layzen.bdotools.feature.comboassist.data.history.packet.offline

import com.layzen.bdotools.feature.comboassist.data.history.packet.FrameKey
import com.layzen.bdotools.feature.comboassist.data.history.packet.FramedBatch
import com.layzen.bdotools.feature.comboassist.data.history.packet.MessageKind
import com.layzen.bdotools.feature.comboassist.data.history.packet.PacketFramer
import com.layzen.bdotools.feature.comboassist.data.history.packet.PacketSkillDecoder
import com.layzen.bdotools.feature.comboassist.data.history.packet.PlayerActorLock
import com.layzen.bdotools.feature.comboassist.data.history.packet.ProtocolProfile
import java.nio.file.Path
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.TestTimeSource

/** Обезличенные распределения валидных кадров, отдельно по направлению и TCP-сеансу. */
internal fun inspect(profile: ProtocolProfile, pcap: Path, serverPort: Int = 8889): String {
    val streams = sortedMapOf<Pair<Int, Boolean>, Inspection>(compareBy({ it.first }, { it.second }))
    val summary = readPcap(pcap, serverPort) { payload ->
        val stats = streams.getOrPut(payload.session to payload.incoming) {
            Inspection(PacketFramer(profile.framing, profile.keys))
        }
        stats.read(payload)
    }
    return buildString {
        appendLine("profile=${profile.id} version=${profile.version} records=${summary.records} " +
            "connections=${summary.sessions} truncatedPackets=${summary.truncatedPackets}")
        for ((key, stats) in streams) {
            val (session, incoming) = key
            appendLine("connection=$session direction=${if (incoming) "incoming" else "outgoing"} ${stats.summary()}")
            for ((family, count) in stats.families) {
                val kind = profile.rule(family.size, family.opcode)?.kind ?: "unknown"
                appendLine("  size=${family.size} opcode=${family.opcode} count=$count rule=$kind")
            }
        }
        append("Only frames after a known alignment anchor are counted. Ground truth is unavailable.")
    }
}

private class Inspection(private val framer: PacketFramer) {
    val families = sortedMapOf<FrameKey, Int>(compareBy(FrameKey::size, FrameKey::opcode))
    private var batches = 0
    private var gaps = 0
    private var discarded = 0L
    private var resyncs = 0
    private var invalid = 0

    fun read(payload: PcapPayload) {
        val batch = framer.feed(payload.sequence, payload.bytes)
        batches++
        gaps += batch.gaps
        discarded += batch.discardedBytes
        resyncs += batch.resyncs
        invalid += batch.invalidHeaders
        for (frame in batch.frames) {
            val key = FrameKey(frame.bytes.size, frame.opcode)
            families.merge(key, 1, Int::plus)
        }
    }

    fun summary() = "payloads=$batches gaps=$gaps resyncs=$resyncs invalidHeaders=$invalid discardedBytes=$discarded"
}

/** Кадр, завершившийся в контролируемом эпизоде. Сырые байты доступны только локальному анализатору. */
internal data class Sample(val key: FrameKey, val bytes: ByteArray)

/** Эпизоды в порядке разметки с завершившимися в них кадрами. */
internal data class ProtocolTrace(
    val labels: Annotations,
    val samples: List<List<Sample>>,
    val incomplete: Boolean,
    val confirmedActor: Long? = null,
)

/** Использует общий framer с явно размеченной границей старта, независимо от известных opcodes. */
internal fun trace(profile: ProtocolProfile, path: Path, labels: Annotations): ProtocolTrace {
    val framer = PacketFramer(profile.framing, profile.keys, startsAligned = true)
    val clock = TestTimeSource()
    val player = PlayerActorLock(clock = clock)
    val intervals = EpisodeIndex(labels)
    val observed = labels.episodes.map { mutableListOf<Sample>() }
    var ordinal = 0
    var capturedBytes = 0L
    var incomplete = false
    var now = 0L
    var startedAt = Long.MIN_VALUE
    val summary = readPcap(path, labels.serverPort) { payload ->
        if (!payload.incoming || payload.session != labels.connection) return@readPcap
        if (++ordinal < labels.firstIncomingPayload) return@readPcap
        if (ordinal == labels.firstIncomingPayload) startedAt = payload.elapsedMs
        if (payload.elapsedMs < now) incomplete = true
        clock += (payload.elapsedMs - now).milliseconds
        now = payload.elapsedMs
        val batch = framer.feed(payload.sequence, payload.bytes)
        if (batch.lossOfAlignment()) incomplete = true
        val episode = intervals.at(payload.elapsedMs)
        for (frame in batch.frames) {
            val rule = profile.rule(frame.bytes.size, frame.opcode)
            if (rule != null && rule.kind != MessageKind.ACTION) {
                player.observe(rule.actor.read(frame.bytes).toInt(), rule.kind.name.lowercase())
            }
            if (episode < 0) continue
            capturedBytes += frame.bytes.size
            require(capturedBytes <= 32L * 1024 * 1024) { "Too much annotated frame data" }
            observed[episode] += Sample(FrameKey(frame.bytes.size, frame.opcode), frame.bytes)
        }
    }
    return ProtocolTrace(
        labels, observed, incomplete || summary.truncatedPackets > 0 || !intervals.coveredBy(startedAt, summary.durationMs),
        player.id?.toUInt()?.toLong(),
    )
}

private fun FramedBatch.lossOfAlignment() = gaps != 0 || invalidHeaders != 0 || discardedBytes != 0

/** Результат с независимой записью, прогнанной через тот же decoder, что работает в PktMon. */
internal data class VerificationReplay(
    val capture: PcapSummary,
    val skills: List<List<Int>>,
    val incomplete: Boolean,
    val unscored: Int,
)

/** Воспроизводит решение live-декодера, связывая таймер подтверждения actor со временем записи. */
internal fun verifyReplay(profile: ProtocolProfile, path: Path, labels: Annotations): VerificationReplay {
    var now = 0L
    val clock = TestTimeSource()
    val decoder = PacketSkillDecoder(PlayerActorLock(clock = clock), profile)
    val framer = PacketFramer(profile.framing, profile.keys, startsAligned = true)
    val intervals = EpisodeIndex(labels)
    val skills = labels.episodes.map { mutableListOf<Int>() }
    var ordinal = 0
    var incomplete = false
    var unscored = 0
    var startedAt = Long.MIN_VALUE
    val summary = readPcap(path, labels.serverPort) { payload ->
        if (!payload.incoming || payload.session != labels.connection) return@readPcap
        if (payload.elapsedMs < now) incomplete = true
        clock += (payload.elapsedMs - now).milliseconds
        now = payload.elapsedMs
        if (++ordinal == labels.firstIncomingPayload) startedAt = payload.elapsedMs
        if (ordinal >= labels.firstIncomingPayload) {
            if (framer.feed(payload.sequence, payload.bytes).lossOfAlignment()) incomplete = true
        }
        val events = decoder.feed(payload.sequence, payload.bytes)
        val index = intervals.at(now)
        if (index >= 0) skills[index] += events else unscored += events.size
    }
    return VerificationReplay(summary, skills,
        incomplete || summary.truncatedPackets > 0 || !intervals.coveredBy(startedAt, summary.durationMs), unscored)
}

/** Непересекающиеся интервалы ищутся по времени без сканирования всей разметки на каждом кадре. */
private class EpisodeIndex(private val labels: Annotations) {
    private val ordered = labels.episodes.withIndex().sortedBy { it.value.startMs }

    fun at(time: Long): Int {
        val found = ordered.binarySearch { episode ->
            when {
                labels.contains(episode.value, time) -> 0
                episode.value.startMs < time -> -1
                else -> 1
            }
        }
        return ordered.getOrNull(found)?.index ?: -1
    }

    fun coveredBy(start: Long, end: Long) = start != Long.MIN_VALUE &&
        (ordered.isEmpty() || start <= ordered.first().value.startMs && ordered.last().value.endMs <= end)
}
