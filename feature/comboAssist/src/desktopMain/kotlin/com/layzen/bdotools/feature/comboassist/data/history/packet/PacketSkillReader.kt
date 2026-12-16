package com.layzen.bdotools.feature.comboassist.data.history.packet

import com.layzen.bdotools.composable.overlay.isGameForeground
import com.layzen.bdotools.feature.comboassist.data.history.WatchLog
import com.layzen.bdotools.feature.comboassist.domain.history.HistoryTrackingState

/** Одна попытка захвата. Разбор и замер предшествуют записи причин в журнал. */
internal class PacketSkillReader(
    private val log: WatchLog,
    profile: ProtocolProfile? = ProtocolProfiles.legacy,
    private val gameForeground: () -> Boolean = ::isGameForeground,
) {
    private val decisions = mutableListOf<String>()
    private val player = PlayerActorLock(report = decisions::add)
    private val decoder = PacketSkillDecoder(player, profile)
    private var lastStatus: ProtocolStatus? = null
    private var lastReportMs = 0L

    private val status: ProtocolStatus get() = decoder.status

    init {
        report("start")
    }

    /** Передаёт только подтверждённые умения в поток и журналирует причины. */
    fun read(
        sequence: Long,
        payload: ByteArray,
        capturedMs: Long,
        onTrackingState: (HistoryTrackingState) -> Unit = {},
        dispatch: (Int) -> String,
    ) {
        val skills = decoder.feed(sequence, payload)
        onTrackingState(
            when (status) {
                ProtocolStatus.AWAITING_DATA, ProtocolStatus.AWAITING_ACTOR -> HistoryTrackingState.Initializing
                ProtocolStatus.HEALTHY -> HistoryTrackingState.Ready
                ProtocolStatus.SUSPECTED_DRIFT, ProtocolStatus.UNSUPPORTED_PROFILE -> HistoryTrackingState.Unavailable
            }
        )
        val foreground = skills.isEmpty() || gameForeground()
        for (skill in skills) {
            val result = when {
                !foreground -> "rejected: game in background"
                else -> dispatch(skill)
            }
            val age = System.currentTimeMillis() - capturedMs
            decisions += "skill $skill $result, actor=${player.id?.hexActor()}, capture-to-decision ${age}ms"
        }
        for (decision in decisions) log.line(log.nowMs(), "PktMon: $decision")
        decisions.clear()
        val now = log.nowMs()
        if (status != lastStatus || now - lastReportMs >= 10_000) {
            report(if (status != lastStatus) "transition" else "sample")
        }
    }

    /** Завершает диагностику сеанса агрегатами без содержимого кадров. */
    fun finish() = report("final")

    private fun report(event: String) {
        val snapshot = decoder.diagnostics()
        val now = log.nowMs()
        val name = snapshot.status.name.lowercase().replace('_', '-')
        log.line(now, "PktMon: protocol/v1 event=$event status=$name profile=${snapshot.profile} " +
            "version=${snapshot.version} region=${snapshot.region} reason=${snapshot.reason} " +
            "windowErrorPercent=${snapshot.errorPercent} ${snapshot.counters}")
        lastStatus = snapshot.status
        lastReportMs = now
    }
}
