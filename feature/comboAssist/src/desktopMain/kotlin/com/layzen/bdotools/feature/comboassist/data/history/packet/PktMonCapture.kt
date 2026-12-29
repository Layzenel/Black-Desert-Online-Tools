package com.layzen.bdotools.feature.comboassist.data.history.packet

import com.layzen.bdotools.composable.overlay.isRunningAsAdmin
import com.sun.jna.Callback
import com.sun.jna.CallbackReference
import com.sun.jna.Memory
import com.sun.jna.Pointer
import com.sun.jna.WString
import com.sun.jna.ptr.PointerByReference
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.isActive
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.lang.ref.Reference
import java.util.UUID
import java.util.concurrent.atomic.AtomicInteger
import kotlin.time.TimeSource

/** Пассивный поток PktMon. В callback копируем только входящие IP-пакеты игрового соединения. */
internal class PktMonCapture {
    private fun interface DataCallback : Callback {
        fun receive(context: Pointer?, descriptor: Pointer)
    }

    private val queue = Channel<Pair<ByteArray, Long>>(1024)
    private val missed = AtomicInteger()

    suspend fun collect(game: GameConnection, onSegment: (Long, ByteArray, Long) -> Unit) = withContext(Dispatchers.IO) {
        check(isRunningAsAdmin()) { "Administrator required" }
        val filter = PktMonFilter(game)
        capture(game, PktMonApi.instance, filter::install, onSegment)
    }

    /** Владеет сеансом и фильтром до завершения чтения или отмены. */
    internal suspend fun capture(
        game: GameConnection,
        api: PktMonApi,
        installFilter: (PktMonApi, Pointer, Pointer) -> Unit,
        onSegment: (Long, ByteArray, Long) -> Unit,
    ) {
        currentCoroutineContext().ensureActive()
        val handle = open("initialize") { api.PacketMonitorInitialize(0x10000, null, it) }
        try {
            val name = WString("BDO-${UUID.randomUUID()}")
            val session = open("session") { api.PacketMonitorCreateLiveSession(handle, name, it) }
            try {
                currentCoroutineContext().ensureActive()
                installFilter(api, handle, session)
                currentCoroutineContext().ensureActive()
                stream(api, handle, session, game, onSegment)
            } finally {
                api.PacketMonitorCloseSessionHandle(session)
            }
        } finally {
            queue.cancel()
            api.PacketMonitorUninitialize(handle)
        }
    }

    private fun open(name: String, create: (PointerByReference) -> Int): Pointer {
        val result = PointerByReference()
        checkPktMon(create(result), name)
        return checkNotNull(result.value)
    }

    private suspend fun stream(
        api: PktMonApi, handle: Pointer, session: Pointer, game: GameConnection,
        onSegment: (Long, ByteArray, Long) -> Unit,
    ) {
        val callback = DataCallback { _, descriptor ->
            try {
                copyPacket(descriptor, game)
            } catch (_: Exception) {
                missed.incrementAndGet()
            }
        }
        val stream = Memory(32).use { config ->
            config.clear()
            config.setPointer(16, CallbackReference.getFunctionPointer(callback))
            config.setShort(24, 4)
            config.setShort(26, 9000)
            open("stream") { api.PacketMonitorCreateRealtimeStream(handle, config, it) }
        }
        try {
            checkPktMon(api.PacketMonitorAttachOutputToSession(session, stream), "attach")
            currentCoroutineContext().ensureActive()
            checkPktMon(api.PacketMonitorSetSessionActive(session, 1), "activate")
            try {
                read(game, onSegment)
            } finally {
                queue.cancel()
                checkPktMon(api.PacketMonitorSetSessionActive(session, 0), "deactivate")
            }
        } finally {
            api.PacketMonitorCloseRealtimeStream(stream)
            Reference.reachabilityFence(callback)
        }
    }

    private suspend fun read(game: GameConnection, onSegment: (Long, ByteArray, Long) -> Unit) {
        var checked = TimeSource.Monotonic.markNow()
        var received = checked
        while (currentCoroutineContext().isActive) {
            withTimeoutOrNull(1000) { queue.receive() }?.let { (ip, capturedMs) ->
                received = TimeSource.Monotonic.markNow()
                readGameSegment(ip) { seq, payload -> onSegment(seq, payload, capturedMs) }
            }
            if (checked.elapsedNow().inWholeSeconds >= 1) {
                check(game == GameConnection.current()) { "Game connection changed" }
                check(received.elapsedNow().inWholeSeconds < 10) { "No game traffic" }
                check(missed.get() == 0) { "Stream missed ${missed.get()} packets" }
                checked = TimeSource.Monotonic.markNow()
            }
        }
    }

    // PACKETMONITOR_STREAM_DATA_DESCRIPTOR и STREAM_METADATA, x64. TimeStamp — FILETIME в единицах 100 нс.
    private fun copyPacket(descriptor: Pointer, game: GameConnection) {
        val data = descriptor.getPointer(0) ?: return
        val size = descriptor.getInt(8).toLong()
        val meta = descriptor.getInt(12).toLong()
        val offset = descriptor.getInt(16).toLong()
        val length = descriptor.getInt(20)
        missed.addAndGet(descriptor.getInt(24) + descriptor.getInt(28))
        if (meta < 0 || offset < meta || length !in 40..9000 || offset + length > size) return
        val capturedMs = captureTimeMs(data, meta, offset) ?: run {
            missed.incrementAndGet()
            return
        }
        val frame = data.getByteArray(offset, length)
        val ip = incomingGameIp(frame, game) ?: return
        if (!queue.trySend(ip to capturedMs).isSuccess) missed.incrementAndGet()
    }
}

/** Последнее поле метаданных — FILETIME. На Windows 26300 размер блока 40, в описании SDK — 48. */
internal fun captureTimeMs(data: Pointer, meta: Long, packet: Long): Long? {
    if (packet - meta != 40L && packet - meta != 48L) return null
    return data.getLong(packet - 8) / 10000 - 11644473600000L
}
