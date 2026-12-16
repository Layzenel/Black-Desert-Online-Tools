package com.layzen.bdotools.feature.comboassist.data.history.packet

import com.layzen.bdotools.composable.overlay.isGameForeground
import com.layzen.bdotools.feature.comboassist.data.history.WatchLog

/** Одна попытка захвата. Разбор и замер предшествуют записи причин в журнал. */
internal class PacketSkillReader(
    private val log: WatchLog,
    private val gameForeground: () -> Boolean = ::isGameForeground,
) {
    private val decisions = mutableListOf<String>()
    private val player = PlayerActorLock(report = decisions::add)
    private val decoder = PacketSkillDecoder(player)

    fun read(
        sequence: Long,
        payload: ByteArray,
        capturedMs: Long,
        dispatch: (Int) -> String,
    ) {
        val skills = decoder.feed(sequence, payload)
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
    }
}
