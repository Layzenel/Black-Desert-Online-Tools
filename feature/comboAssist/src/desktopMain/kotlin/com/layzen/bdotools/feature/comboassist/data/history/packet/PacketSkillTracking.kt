package com.layzen.bdotools.feature.comboassist.data.history.packet

import com.layzen.bdotools.feature.comboassist.data.history.PacketTracking
import com.layzen.bdotools.feature.comboassist.data.history.WatchLog
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.ProducerScope
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.isActive

/** Шаги автоматического трекера поступают исключительно из PktMon. */
internal fun packetSkills(log: WatchLog, character: StateFlow<Long>): Flow<Int> = channelFlow<Int> {
    character.collectLatest {
        try {
            observePackets(log)
        } finally {
            PacketTracking.active.value = false
        }
    }
}.flowOn(Dispatchers.IO)

private suspend fun ProducerScope<Int>.observePackets(log: WatchLog) {
    var lastStatus = ""
    fun status(message: String) {
        if (message != lastStatus) log.line(log.nowMs(), "PktMon: $message")
        lastStatus = message
    }
    while (kotlinx.coroutines.currentCoroutineContext().isActive) {
        try {
            val game = checkNotNull(GameConnection.current()) { "No game connection" }
            val reader = PacketSkillReader(log)
            status("new stream, awaiting actor confirmation")
            PktMonCapture().collect(game) { sequence, payload, capturedMs ->
                reader.read(sequence, payload, capturedMs) { skill ->
                    if (trySend(skill).isSuccess) {
                        PacketTracking.active.value = true
                        "sent: actor matches"
                    } else "rejected: queue unavailable"
                }
            }
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (error: Exception) {
            status(error.message ?: error.javaClass.simpleName)
        } catch (_: LinkageError) {
            status("API unavailable")
        }
        PacketTracking.active.value = false
        delay(3000)
    }
}
