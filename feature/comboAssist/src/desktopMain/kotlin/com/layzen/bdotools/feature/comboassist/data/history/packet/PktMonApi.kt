package com.layzen.bdotools.feature.comboassist.data.history.packet

import com.sun.jna.Library
import com.sun.jna.Native
import com.sun.jna.Pointer
import com.sun.jna.WString
import com.sun.jna.ptr.LongByReference
import com.sun.jna.ptr.PointerByReference

/** PktMonApi.dll, Windows x64, API 1.0. Только собственная live-сессия, без глобальных фильтров pktmon.exe. */
@Suppress("FunctionName")
internal interface PktMonApi : Library {
    fun PacketMonitorInitialize(version: Int, reserved: Pointer?, handle: PointerByReference): Int
    fun PacketMonitorCreateLiveSession(handle: Pointer, name: WString, session: PointerByReference): Int
    fun PacketMonitorEnumDataSources(
        handle: Pointer, kind: Int, hidden: Byte, capacity: Long, needed: LongByReference, list: Pointer?,
    ): Int
    fun PacketMonitorAddSingleDataSourceToSession(session: Pointer, source: Pointer): Int
    fun PacketMonitorAddCaptureConstraint(session: Pointer, filter: Pointer): Int
    fun PacketMonitorCreateRealtimeStream(handle: Pointer, config: Pointer, stream: PointerByReference): Int
    fun PacketMonitorAttachOutputToSession(session: Pointer, stream: Pointer): Int
    fun PacketMonitorSetSessionActive(session: Pointer, active: Byte): Int
    fun PacketMonitorCloseRealtimeStream(stream: Pointer)
    fun PacketMonitorCloseSessionHandle(session: Pointer)
    fun PacketMonitorUninitialize(handle: Pointer)

    companion object {
        val instance: PktMonApi by lazy {
            check(Native.POINTER_SIZE == 8)
            Native.load(
                System.getenv("SystemRoot") + "\\System32\\PktMonApi.dll",
                PktMonApi::class.java, mapOf(Library.OPTION_OPEN_FLAGS to 0x800),
            )
        }
    }
}

internal fun checkPktMon(code: Int, operation: String) {
    check(code >= 0) { "$operation HRESULT=0x${code.toUInt().toString(16)}" }
}
