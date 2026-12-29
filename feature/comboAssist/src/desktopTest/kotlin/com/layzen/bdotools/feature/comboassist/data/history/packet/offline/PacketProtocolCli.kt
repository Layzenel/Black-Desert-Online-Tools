package com.layzen.bdotools.feature.comboassist.data.history.packet.offline

import com.layzen.bdotools.feature.comboassist.data.history.packet.MessageKind
import com.layzen.bdotools.feature.comboassist.data.history.packet.ProtocolProfile
import java.io.IOException
import java.nio.file.Path
import kotlin.system.exitProcess

/** CLI для локального анализа classic PCAP из JVM-набора desktopTest. */
fun main(args: Array<String>) {
    val result = try {
        protocolCommand(args.toList())
    } catch (error: IOException) {
        System.err.println("Cannot read input files or decompress capture")
        exitProcess(2)
    } catch (error: IllegalArgumentException) {
        System.err.println("Invalid command or input data. See the packet protocol documentation.")
        exitProcess(2)
    }
    println(result)
    if (args.firstOrNull() == "verify" && !result.startsWith("verified")) exitProcess(3)
}

/** Выполняет команду, возвращая только обезличенный текстовый отчёт. */
internal fun protocolCommand(args: List<String>): String = when (args.firstOrNull()) {
    "discover" -> {
        require(args.size == 3)
        discoverActions(Path.of(args[1]), args[2].split(',').map(String::toInt))
    }
    "inspect" -> {
        require(args.size in 3..4)
        inspect(loadProfile(args[1]), Path.of(args[2]), args.getOrNull(3)?.toInt() ?: 8889)
    }
    "compare", "propose" -> {
        require(args.size >= 4 && (args.size - 1) % 3 == 0)
        val inputs = args.drop(1).chunked(3).map { (profile, pcap, labels) ->
            LabeledCapture(loadProfile(profile), Path.of(pcap), loadAnnotations(Path.of(labels)))
        }
        if (args.first() == "compare") {
            compare(inputs)
        } else {
            val seed = inputs.first().profile
            require(inputs.all {
                it.labels.region == inputs.first().labels.region && it.labels.version == inputs.first().labels.version &&
                    it.profile.id == seed.id && it.profile.framing == seed.framing && it.profile.rules == seed.rules
            }) { "Propose requires one experimental protocol version and one seed profile" }
            require(inputs.map { it.labels.captureId to it.labels.sessionId }.distinct().size == inputs.size)
            val action = seed.rules.single { it.kind == MessageKind.ACTION }
            propose(inputs.map(LabeledCapture::trace), seed.framing.headerSize, action)
        }
    }
    "verify" -> {
        require(args.size == 6)
        val profile = loadProfile(args[1])
        verify(
            profile,
            Path.of(args[2]), loadAnnotations(Path.of(args[3])),
            Path.of(args[4]), loadAnnotations(Path.of(args[5])),
        )
    }
    else -> throw IllegalArgumentException("Expected discover, inspect, compare, propose or verify")
}

private data class LabeledCapture(val profile: ProtocolProfile, val path: Path, val labels: Annotations) {
    fun trace() = trace(profile, path, labels)
}

private fun compare(inputs: List<LabeledCapture>): String = buildString {
    val baseline = inputs.first().profile
    for ((index, input) in inputs.withIndex()) {
        val profile = input.profile
        val trace = input.trace()
        appendLine("recording=${index + 1} profile=${profile.id} version=${profile.version} " +
            "profileRegion=${profile.region} episodes=${trace.labels.episodes.size} incomplete=${trace.incomplete} " +
            "framingChanged=${profile.framing != baseline.framing} rulesChanged=${profile.rules != baseline.rules}")
        if (index > 0) appendLine(describeProfileChanges(baseline, profile))
        val action = profile.rules.singleOrNull { it.kind == MessageKind.ACTION }
        if (action == null) {
            appendLine("insufficient evidence: choose one action flag hypothesis")
        } else {
            appendLine(propose(listOf(trace), profile.framing.headerSize, action))
        }
    }
    append("Families are evaluated against actor and skill controls within each recording.")
}

private fun describeProfileChanges(baseline: ProtocolProfile, profile: ProtocolProfile): String = buildString {
    val old = baseline.framing
    val current = profile.framing
    append("inputFramingChanges headerSize=${old.headerSize != current.headerSize} length=${old.length != current.length} " +
        "opcode=${old.opcode != current.opcode} guard=${old.guard != current.guard || old.guardValue != current.guardValue}")
    val first = baseline.rules.singleOrNull { it.kind == MessageKind.ACTION }
    val second = profile.rules.singleOrNull { it.kind == MessageKind.ACTION }
    if (first != null && second != null) {
        append("\ninputActionChanges size=${first.size != second.size} opcode=${first.opcode != second.opcode} " +
            "actor=${first.actor != second.actor} skill=${first.skill != second.skill} " +
            "flag=${first.flag != second.flag || first.flagValue != second.flagValue}")
    }
}

/** Сверяет учебную и независимую выборки, повторяя реальный отбор событий приложения. */
internal fun verify(
    profile: ProtocolProfile,
    trainingPcap: Path,
    trainingLabels: Annotations,
    holdoutPcap: Path,
    holdoutLabels: Annotations,
): String {
    if (trainingLabels.region != holdoutLabels.region || trainingLabels.version != holdoutLabels.version ||
        profile.version != holdoutLabels.version || profile.region != holdoutLabels.region
    ) return "insufficient evidence: profile and recordings must have matching region and version"
    if (trainingLabels.captureId == holdoutLabels.captureId || trainingLabels.sessionId == holdoutLabels.sessionId) {
        return "insufficient evidence: verification requires an independent capture and session"
    }
    if (!hasControls(trainingLabels) || !hasControls(holdoutLabels)) {
        return "insufficient evidence: training and verification both require positive and negative controls"
    }
    val training = verifyReplay(profile, trainingPcap, trainingLabels)
    val holdout = verifyReplay(profile, holdoutPcap, holdoutLabels)
    if (training.capture.contentDigest == holdout.capture.contentDigest) {
        return "insufficient evidence: capture contents are identical"
    }
    if (training.incomplete || holdout.incomplete) {
        return "insufficient evidence: packet loss, framing loss, timestamp order or missing anchor"
    }
    val learning = score(training, trainingLabels)
    val verification = score(holdout, holdoutLabels)
    val accepted = learning.errors == 0 && verification.errors == 0
    return buildString {
        appendLine(if (accepted) "verified on annotated intervals; eligible for manual review" else "verification failed")
        appendLine("training $learning")
        appendLine("holdout $verification")
        append("Metrics cover the annotated intervals only.")
    }
}

private data class Score(val matched: Int, val missed: Int, val extra: Int, val unscored: Int, val conflicts: List<Int>) {
    val errors get() = missed + extra

    override fun toString(): String =
        "matched=$matched missed=$missed extra=$extra unscored=$unscored conflictEpisodes=$conflicts " +
            "precision=${ratio(matched, matched + extra)} recall=${ratio(matched, matched + missed)}"

    private fun ratio(numerator: Int, denominator: Int) = if (denominator == 0) "undefined" else "$numerator/$denominator"
}

private fun score(replay: VerificationReplay, labels: Annotations): Score {
    var matched = 0
    var missed = 0
    var extra = 0
    val conflicts = mutableListOf<Int>()
    for ((index, label) in labels.episodes.withIndex()) {
        val expected = label.skill.takeIf { label.actor == labels.localActor }
        val events = replay.skills[index]
        val hit = if (expected != null && expected in events) 1 else 0
        val currentMissed = if (expected != null) 1 - hit else 0
        val currentExtra = events.size - hit
        if (currentMissed + currentExtra > 0) conflicts += index + 1
        matched += hit
        missed += currentMissed
        extra += currentExtra
    }
    return Score(matched, missed, extra, replay.unscored, conflicts)
}
