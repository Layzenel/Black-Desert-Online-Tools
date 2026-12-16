package com.layzen.bdotools.feature.comboassist.data.history.packet

import com.layzen.bdotools.feature.comboassist.data.history.PacketTracking
import com.layzen.bdotools.feature.comboassist.data.history.WatchLog
import com.layzen.bdotools.feature.comboassist.domain.history.HistoryTrackingState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.ProducerScope
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.isActive
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.nio.file.Path

// При быстрой смене комбо завершаем старое слежение до публикации статуса нового.
private val captureLock = Mutex()

/** Шаги автоматического трекера поступают исключительно из PktMon. */
internal fun packetSkills(logFile: Path?, character: StateFlow<Long>): Flow<Int> = channelFlow<Int> {
    captureLock.withLock {
        try {
            val log = WatchLog(logFile)
            character.collectLatest {
                PacketTracking.state.value = HistoryTrackingState.Initializing
                observePackets(log)
            }
        } finally {
            PacketTracking.state.value = HistoryTrackingState.Inactive
        }
    }
}.flowOn(Dispatchers.IO)

private suspend fun ProducerScope<Int>.observePackets(log: WatchLog) {
    var lastStatus = ""
    var connection: GameConnection? = null
    var reader: PacketSkillReader? = null
    val profile = ProtocolProfiles.selected()
    fun status(message: String) {
        if (message != lastStatus) log.line(log.nowMs(), "PktMon: $message")
        lastStatus = message
    }
    try {
        while (currentCoroutineContext().isActive) {
            try {
                val game = checkNotNull(GameConnection.current()) { "No game connection" }
                val activeReader = if (connection == game) checkNotNull(reader) else {
                    reader?.finish()
                    connection = game
                    status("new stream")
                    PacketSkillReader(log, profile).also { reader = it }
                }
                PktMonCapture().collect(game) { sequence, payload, capturedMs ->
                    activeReader.read(
                        sequence, payload, capturedMs,
                        onTrackingState = { if (isActive) PacketTracking.state.value = it },
                    ) { skill ->
                        if (trySend(skill).isSuccess) "sent: actor matches" else "rejected: queue unavailable"
                    }
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: Exception) {
                status(captureFailure(error))
                PacketTracking.state.value = if (error.message in capturePendingReasons) {
                    HistoryTrackingState.Initializing
                } else HistoryTrackingState.Unavailable
            } catch (_: LinkageError) {
                status("API unavailable")
                PacketTracking.state.value = HistoryTrackingState.Unavailable
            }
            delay(3000)
        }
    } finally {
        reader?.finish()
    }
}

private val captureFailureDetail = Regex("[A-Za-z ]+ HRESULT=0x[0-9a-f]+|Stream missed [0-9]+ packets")
private val capturePendingReasons = setOf("No game connection", "No game traffic", "Game connection changed")

private fun captureFailure(error: Exception): String {
    val message = error.message.orEmpty()
    return if (message in capturePendingReasons || message == "Administrator required" || captureFailureDetail.matches(message)) message
    else "Capture failed (${error.javaClass.simpleName})"
}
