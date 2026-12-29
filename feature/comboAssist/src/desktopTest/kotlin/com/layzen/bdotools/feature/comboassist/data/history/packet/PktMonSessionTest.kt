package com.layzen.bdotools.feature.comboassist.data.history.packet

import com.layzen.bdotools.feature.comboassist.domain.history.TrackingMode
import com.layzen.bdotools.feature.comboassist.presentation.controller.TrackingSession
import com.sun.jna.Pointer
import com.sun.jna.ptr.PointerByReference
import java.lang.reflect.Proxy
import java.net.InetAddress
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalCoroutinesApi::class)
class PktMonSessionTest {
    private val address = InetAddress.getByName("192.0.2.1")
    private val game = GameConnection(address, 61000, address, 1)
    private val calls = mutableListOf<String>()
    private val api = Proxy.newProxyInstance(
        PktMonApi::class.java.classLoader,
        arrayOf(PktMonApi::class.java),
    ) { _, method, args ->
        when (method.name) {
            "PacketMonitorInitialize", "PacketMonitorCreateLiveSession", "PacketMonitorCreateRealtimeStream" ->
                (args.last() as PointerByReference).value = Pointer.createConstant(1)
            "PacketMonitorSetSessionActive" -> calls += if (args[1] == 1.toByte()) "start" else "stop"
            "PacketMonitorCloseRealtimeStream" -> calls += "close stream"
            "PacketMonitorCloseSessionHandle" -> calls += "close session"
            "PacketMonitorUninitialize" -> calls += "uninitialize"
        }
        0
    } as PktMonApi

    @Test
    fun historyAndHiddenComboReleasePacketSessionBeforeAnotherCapture() = runTest {
        val session = TrackingSession()
        backgroundScope.launch {
            session.collect { mode ->
                if (mode == TrackingMode.History) {
                    calls += "history"
                    awaitCancellation()
                }
                PktMonCapture().capture(game, api, { _, _, _ -> calls += "filter" }) { _, _, _ -> }
            }
        }
        session.select(TrackingMode.History)
        runCurrent()
        assertEquals(listOf("history"), calls)
        calls.clear()
        val capture = listOf("filter", "start", "stop", "close stream", "close session", "uninitialize")
        session.select(TrackingMode.Packets)
        runCurrent()
        session.select(TrackingMode.History)
        runCurrent()
        assertEquals(capture + "history", calls)
        calls.clear()
        session.select(TrackingMode.Packets)
        runCurrent()
        session.select(null)
        runCurrent()
        assertEquals(capture, calls)
        session.select(TrackingMode.Packets)
        session.select(null)
        runCurrent()
        assertEquals(capture, calls)
    }

    @Test
    fun cancellationDuringSetupDoesNotActivateSession() = runTest {
        val job = launch {
            val capture = PktMonCapture()
            capture.capture(game, api, { _, _, _ -> cancel() }) { _, _, _ -> }
        }
        job.join()
        assertEquals(listOf("close session", "uninitialize"), calls)
    }
}
