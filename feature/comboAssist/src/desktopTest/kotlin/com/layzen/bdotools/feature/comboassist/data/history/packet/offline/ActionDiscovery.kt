package com.layzen.bdotools.feature.comboassist.data.history.packet.offline

import com.layzen.bdotools.feature.comboassist.data.history.packet.FrameKey
import com.layzen.bdotools.feature.comboassist.data.history.packet.PacketFramer
import com.layzen.bdotools.feature.comboassist.data.history.packet.ProtocolProfiles
import com.layzen.bdotools.feature.comboassist.data.history.packet.WireField
import java.nio.file.Path

private const val PREFIX_SIZE = 6
private const val MAX_ACTION_SIZE = 4096
private const val MAX_CAPTURE_BYTES = 128L * 1024 * 1024

/** Ищет формат действий по началу известной комбинации. Остальные шаги служат для проверки. */
internal fun discoverActions(path: Path, reference: List<Int>): String {
    require(reference.size in PREFIX_SIZE..256 && reference.all { it in 1..65535 })
    val prefix = reference.take(PREFIX_SIZE)
    require(prefix.distinct().size >= 5)
    val sessions = linkedMapOf<Int, DiscoverySession>()
    var totalBytes = 0L
    val summary = readPcap(path) { packet ->
        if (!packet.incoming) return@readPcap
        totalBytes += packet.bytes.size
        require(totalBytes <= MAX_CAPTURE_BYTES)
        sessions.getOrPut(packet.session, ::DiscoverySession).read(packet)
    }
    if (summary.truncatedPackets > 0 || sessions.isEmpty()) return "incomplete capture"
    return sessions.entries.joinToString("\n") { (id, session) ->
        "connection=$id " + session.report(prefix, reference)
    }
}

/** Для поиска без известных кодов нужна непрерывная цепочка с корректной первой границей. */
private class DiscoverySession {
    private val framer = PacketFramer(ProtocolProfiles.legacy.framing, emptySet(), startsAligned = true)
    private val families = linkedMapOf<FrameKey, MutableList<ByteArray>>()
    private var complete = true
    private var frames = 0

    fun read(packet: PcapPayload) {
        if (!complete) return
        val batch = framer.feed(packet.sequence, packet.bytes)
        complete = batch.gaps == 0 && batch.invalidHeaders == 0 && batch.discardedBytes == 0
        frames += batch.frames.size
        for (frame in batch.frames) {
            if (frame.bytes.size > MAX_ACTION_SIZE) continue
            val key = FrameKey(frame.bytes.size, frame.opcode)
            families.getOrPut(key, ::mutableListOf).add(frame.bytes)
        }
    }

    fun report(prefix: List<Int>, reference: List<Int>): String {
        if (!complete || framer.bufferedBytes != 0) return "incomplete framing"
        val matches = mutableListOf<ActionLayout>()
        for ((key, messages) in families) {
            if (messages.size <= PREFIX_SIZE) continue
            for (offset in 7..key.size - 2) {
                val layout = findLayout(key, messages, offset, prefix) ?: continue
                matches += layout
            }
        }
        val layout = matches.singleOrNull() ?: return "frames=$frames candidates=${matches.size} undecided"
        val sequence = layout.skills
        val starts = sequence.indices.filter { sequence.matchesAt(it, reference) }
        return "frames=$frames candidates=1 size=${layout.key.size} opcode=0x${layout.key.opcode.toString(16)} " +
            "flag=${layout.offset - 2} skill=${layout.offset} actions=${sequence.size} " +
            "loops=${starts.size} starts=$starts skills=$sequence"
    }
}

private data class ActionLayout(val key: FrameKey, val offset: Int, val skills: List<Int>)

private fun findLayout(key: FrameKey, frames: List<ByteArray>, offset: Int, prefix: List<Int>): ActionLayout? {
    val flag = WireField(offset - 2, 2)
    val id = WireField(offset, 2)
    val skills = mutableListOf<Int>()
    for (frame in frames) {
        val skill = id.read(frame).toInt()
        if (flag.read(frame) != (if (skill == 0) 0L else 1L)) return null
        if (skill != 0) skills.add(skill)
    }
    if (skills.size == frames.size || skills.indices.none { skills.matchesAt(it, prefix) }) return null
    return ActionLayout(key, offset, skills)
}

/** Допускает одно постороннее действие между шагами, сохраняя порядок и повторы. */
private fun List<Int>.matchesAt(start: Int, expected: List<Int>): Boolean {
    if (this[start] != expected.first()) return false
    var index = start
    var skipped = false
    for (skill in expected) {
        if (getOrNull(index) != skill) {
            if (skipped || getOrNull(index + 1) != skill) return false
            skipped = true
            index++
        }
        index++
    }
    return true
}
