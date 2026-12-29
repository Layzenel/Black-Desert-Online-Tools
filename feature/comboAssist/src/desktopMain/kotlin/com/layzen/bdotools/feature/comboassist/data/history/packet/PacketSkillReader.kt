package com.layzen.bdotools.feature.comboassist.data.history.packet

import com.layzen.bdotools.composable.overlay.isGameForeground
import com.layzen.bdotools.feature.comboassist.data.history.WatchLog
import com.layzen.bdotools.feature.comboassist.domain.history.HistoryTrackingState
import kotlin.time.TimeSource

/** Один захватываемый поток и независимые проверки совместимости для его проверенных профилей. */
internal class PacketSkillReader(
    private val log: WatchLog,
    profiles: List<ProtocolProfile?>,
    clock: TimeSource = TimeSource.Monotonic,
    private val gameForeground: () -> Boolean = ::isGameForeground,
) {
    /** Проверяет поток только по явно заданной схеме. */
    constructor(
        log: WatchLog,
        profile: ProtocolProfile? = ProtocolProfiles.legacy,
        gameForeground: () -> Boolean = ::isGameForeground,
    ) : this(log, listOf(profile), gameForeground = gameForeground)

    /** Независимая фиксация персонажа и диагностика одного профиля. */
    private class Probe(profile: ProtocolProfile?, clock: TimeSource, gameForeground: () -> Boolean) {
        val profileId = profile?.id
        val builtIn = profile != null && ProtocolProfiles.builtIn(profile.id) === profile
        val decisions = mutableListOf<String>()
        val player = PlayerActorLock(clock, report = decisions::add)
        val decoder = PacketSkillDecoder(player, profile, canDeferAction = gameForeground)
        var observedAction = false
        var lastStatus: ProtocolStatus? = null
        var lastReportMs = 0L

        fun feed(sequence: Long, payload: ByteArray): List<Int> {
            val skills = decoder.feed(sequence, payload)
            observedAction = decoder.status == ProtocolStatus.HEALTHY && (observedAction || skills.isNotEmpty())
            return skills
        }
    }

    private val probes = profiles.distinctBy {
        it?.let { profile -> Triple(profile.framing, profile.rules.toSet(), profile.variableSizeOpcodes) }
    }.map { Probe(it, clock, gameForeground) }
    private val single = probes.singleOrNull()
    private var selected = single
    private var firstAction: FirstAction? = null
    private var lastSelectionMessage: String? = null

    private data class FirstAction(val probe: Probe, val skill: Int, val capturedMs: Long, val generation: Long)

    init {
        require(probes.isNotEmpty())
        probes.forEach { report(it, "start") }
    }

    /** Передаёт только подтверждённые умения в поток и журналирует причины. */
    fun read(
        sequence: Long,
        payload: ByteArray,
        capturedMs: Long,
        onTrackingState: (HistoryTrackingState) -> Unit = {},
        dispatch: (Int) -> String,
    ) {
        val events = probes.associateWith { it.feed(sequence, payload) }
        val previous = selected
        val compatible = probes.filter { it.observedAction }
        selected = single ?: compatible.singleOrNull()?.takeIf { it === previous || it.decoder.readyForSelection }
        val active = selected
        onTrackingState(trackingState(active, compatible.size))
        if (single == null) logSelection(active, compatible.size)
        if (previous != null && previous === active) {
            dispatchSkills(previous, events.getValue(previous), capturedMs, dispatch)
        } else {
            selectFirstAction(compatible.singleOrNull(), events, capturedMs, dispatch)
        }
        if (active != null) {
            for (decision in active.decisions) log.line(log.nowMs(), "PktMon: $decision")
        }
        for (probe in probes) {
            probe.decisions.clear()
            val now = log.nowMs()
            val changed = probe.decoder.status != probe.lastStatus
            if (changed || now - probe.lastReportMs >= 10_000) {
                report(probe, if (changed) "transition" else "sample")
            }
        }
    }

    /** Встроенный профиль может подтвердить первое умение до завершения двух чистых окон. */
    private fun selectFirstAction(
        candidate: Probe?,
        events: Map<Probe, List<Int>>,
        capturedMs: Long,
        dispatch: (Int) -> String,
    ) {
        if (candidate == null || !candidate.builtIn) {
            firstAction = null
            return
        }
        val skills = events.getValue(candidate)
        val generation = candidate.decoder.streamGeneration
        val pending = firstAction?.takeIf {
            it.probe === candidate && it.generation == generation && capturedMs - it.capturedMs in 0L..1000L
        }
        if (selected === candidate) {
            firstAction = null
            if (pending != null) dispatchSkills(candidate, listOf(pending.skill), pending.capturedMs, dispatch)
            dispatchSkills(candidate, skills, capturedMs, dispatch)
        } else {
            firstAction = pending ?: skills.firstOrNull()?.takeIf { gameForeground() }?.let {
                FirstAction(candidate, it, capturedMs, generation)
            }
        }
    }

    private fun trackingState(active: Probe?, compatibleCount: Int): HistoryTrackingState = when {
        active?.decoder?.status == ProtocolStatus.HEALTHY -> HistoryTrackingState.Ready
        compatibleCount > 1 -> HistoryTrackingState.Unavailable
        probes.any { it.decoder.status in waitingStatuses } -> HistoryTrackingState.Initializing
        else -> HistoryTrackingState.Unavailable
    }

    private fun logSelection(active: Probe?, compatibleCount: Int) {
        val message = when {
            active != null -> "selected profile=${active.profileId}"
            compatibleCount > 1 -> "ambiguous profiles"
            else -> "waiting for compatible profile"
        }
        if (message == lastSelectionMessage) return
        log.line(log.nowMs(), "PktMon: profile selection: $message")
        lastSelectionMessage = message
    }

    private fun dispatchSkills(probe: Probe, skills: List<Int>, capturedMs: Long, dispatch: (Int) -> String) {
        val foreground = skills.isEmpty() || gameForeground()
        for (skill in skills) {
            val result = when {
                !foreground -> "rejected: game in background"
                else -> dispatch(skill)
            }
            val age = System.currentTimeMillis() - capturedMs
            probe.decisions += "skill $skill $result, actor=${probe.player.id?.hexActor()}, capture-to-decision ${age}ms"
        }
    }

    /** Завершает диагностику сеанса агрегатами без содержимого кадров. */
    fun finish() = probes.forEach { report(it, "final") }

    private fun report(probe: Probe, event: String) {
        val snapshot = probe.decoder.diagnostics()
        val now = log.nowMs()
        val name = snapshot.status.name.lowercase().replace('_', '-')
        log.line(now, "PktMon: protocol/v1 event=$event status=$name profile=${snapshot.profile} " +
            "version=${snapshot.version} region=${snapshot.region} reason=${snapshot.reason} " +
            "windowErrorPercent=${snapshot.errorPercent} ${snapshot.counters}")
        probe.lastStatus = snapshot.status
        probe.lastReportMs = now
    }
}

private val waitingStatuses = setOf(ProtocolStatus.AWAITING_DATA, ProtocolStatus.AWAITING_ACTOR, ProtocolStatus.HEALTHY)
