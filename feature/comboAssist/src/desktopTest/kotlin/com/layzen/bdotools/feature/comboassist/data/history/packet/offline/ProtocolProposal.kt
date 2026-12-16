package com.layzen.bdotools.feature.comboassist.data.history.packet.offline

import com.layzen.bdotools.feature.comboassist.data.history.packet.FrameKey
import com.layzen.bdotools.feature.comboassist.data.history.packet.MessageRule
import com.layzen.bdotools.feature.comboassist.data.history.packet.WireField
import java.nio.ByteOrder

/** Ищет поля в каждом семействе под заданной гипотезой заголовка и action-флага. */
internal fun propose(traces: List<ProtocolTrace>, headerSize: Int, action: MessageRule): String {
    if (traces.any { it.incomplete }) return "insufficient evidence: packet loss, framing loss or missing anchor"
    if (traces.any { !hasControls(it.labels) }) {
        return "insufficient evidence: require idle, local actions of different skills and a shared skill with a different actor"
    }
    val episodes = traces.map { trace ->
        trace.labels.episodes.indices.map { index ->
            ProposalEpisode(trace.labels.episodes[index], trace.samples[index], trace.labels.localActor)
        }
    }
    val positives = episodes.flatten().filter { it.label.kind == EpisodeKind.ACTION }
    val families = positives.map { row -> row.samples.mapTo(mutableSetOf(), Sample::key) }
        .reduce { left, right -> left.apply { retainAll(right) } }
        .sortedWith(compareBy(FrameKey::size, FrameKey::opcode))
    if (families.any { it.size > 4096 } || families.size > 32) {
        return "insufficient evidence: too many or oversized candidate families"
    }
    val negativeCount = episodes.flatten().count { it.label.kind == EpisodeKind.IDLE || it.label.actor != it.localActor }
    val localActions = positives.count { it.label.actor == it.localActor }
    val evidence = "controlledActions=${positives.size} negativeEpisodes=$negativeCount recordings=${traces.size} " +
        "testedFamilies=${families.size} framingAndFlagAreInputs=true"
    val consistent = "$evidence conflictingEpisodes=0 annotatedPrecision=$localActions/$localActions " +
        "annotatedRecall=$localActions/$localActions"
    val flag = requireNotNull(action.flag)
    val descriptions = buildList {
        val budget = SearchBudget()
        for (family in families) {
            if (flag.offset < headerSize || flag.end > family.size) continue
            val groups = episodes.map { group ->
                group.map { row ->
                    row.copy(samples = row.samples.filter { it.key == family && flag.read(it.bytes) == action.flagValue })
                }
            }
            val actionRows = groups.flatten().filter { it.label.kind == EpisodeKind.ACTION }
            if (actionRows.any { it.samples.isEmpty() }) continue
            for (skill in fields(headerSize, family.size, widths = listOf(2, 4), excluded = listOf(flag))) {
                val matches = actionRows.map { row ->
                    row.samples.filter { skill.read(it.bytes) == row.label.skill?.toLong() }.singleOrNull()
                }
                if (!budget.spend() || matches.any { it == null }) continue
                val byRow = actionRows.zip(matches.filterNotNull()).toMap()
                for (actor in fields(headerSize, family.size, widths = listOf(2, 4), excluded = listOf(flag, skill))) {
                    if (!budget.spend()) return "insufficient evidence: search budget exhausted"
                    if (groups.indices.all { supports(groups[it], byRow, actor, skill, traces[it].confirmedActor) }) {
                        add("size=${family.size} opcode=${family.opcode} actor=${actor.description()} " +
                            "skill=${skill.description()} flag=${flag.description()} flagValue=${action.flagValue}")
                        if (size >= 12) {
                            return "ambiguous: at least $size candidates\n$consistent\n" + joinToString("\n")
                        }
                    }
                }
            }
            if (budget.exhausted) return "insufficient evidence: search budget exhausted"
        }
    }
    return when (descriptions.size) {
        0 -> "no consistent candidate: all tested hypotheses conflict with the annotation set\n$evidence"
        1 -> "candidate: ${descriptions.single()}\n$consistent\nIndependent verification required."
        else -> "ambiguous: ${descriptions.size} candidates\n$consistent\n" +
            descriptions.joinToString("\n")
    }
}

private data class ProposalEpisode(val label: Episode, val samples: List<Sample>, val localActor: String)

private class SearchBudget {
    private var remaining = 1_000_000
    val exhausted get() = remaining <= 0

    fun spend() = remaining-- > 0
}

private fun supports(
    rows: List<ProposalEpisode>,
    matched: Map<ProposalEpisode, Sample>,
    actor: WireField,
    skill: WireField,
    confirmedActor: Long?,
): Boolean {
    val observed = mutableMapOf<String, Long>()
    for (row in rows) {
        if (row.label.kind != EpisodeKind.ACTION) continue
        val id = actor.read(matched.getValue(row).bytes)
        if (id == 0L || id == 0xffffffffL || id == 0xfffffc00L) return false
        val label = requireNotNull(row.label.actor)
        if (observed.putIfAbsent(label, id)?.let { it != id } == true) return false
    }
    if (observed.values.toSet().size != observed.size) return false
    val local = observed.getValue(rows.first().localActor)
    if (confirmedActor != null && local != confirmedActor) return false
    return rows.all { row ->
        val actual = row.samples.count { actor.read(it.bytes) == local && skill.read(it.bytes) in 1..Int.MAX_VALUE.toLong() }
        val expected = if (row.label.actor == row.localActor) 1 else 0
        actual == expected
    }
}

/** Проверяет наличие независимых контролей для отделения поля актёра от поля умения. */
internal fun hasControls(labels: Annotations): Boolean {
    val local = labels.episodes.filter { it.actor == labels.localActor }.mapNotNull { it.skill }.toSet()
    return local.size >= 2 && labels.episodes.any { it.kind == EpisodeKind.IDLE } &&
        labels.episodes.any { it.actor != labels.localActor && it.skill?.let(local::contains) == true }
}

private val WireField.end get() = offset + width

private fun WireField.description(): String =
    "u${width * 8}@$offset:${if (order == ByteOrder.LITTLE_ENDIAN) "LE" else "BE"}"

private fun fields(headerSize: Int, size: Int, widths: List<Int>, excluded: List<WireField>) = sequence {
    for (width in widths) {
        for (offset in headerSize..(size - width)) {
            if (excluded.any { it.offset < offset + width && offset < it.end }) continue
            yield(WireField(offset, width, ByteOrder.LITTLE_ENDIAN))
            yield(WireField(offset, width, ByteOrder.BIG_ENDIAN))
        }
    }
}
