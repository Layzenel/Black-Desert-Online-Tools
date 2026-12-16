package com.layzen.bdotools.feature.comboassist.data.history.packet

import com.sun.jna.Memory
import com.sun.jna.Pointer
import com.sun.jna.ptr.LongByReference

/** Выбирает адаптер и TCP-соединение игрового клиента. Размеры ABI Windows x64. */
internal class PktMonFilter(private val game: GameConnection) {
    fun install(api: PktMonApi, handle: Pointer, session: Pointer) {
        val size = LongByReference()
        api.PacketMonitorEnumDataSources(handle, 1, 0, 0, size, null)
        check(size.value in 8..16_777_216L) { "Invalid network interface list" }
        Memory(size.value).use { list ->
            checkPktMon(api.PacketMonitorEnumDataSources(handle, 1, 0, list.size(), size, list), "interfaces")
            val count = list.getInt(0)
            check(count >= 0 && 8L + count * 8L <= list.size())
            // GUID в памяти Windows хранит первые три поля little-endian, в отличие от GUID.toByteArray().
            val guid = game.interfaceGuid().pointer.getByteArray(0, 16)
            val source = (0 until count).map { list.getPointer(8L + it * 8L) }.firstOrNull {
                // DATA_SOURCE_SPECIFICATION: Kind, WCHAR[64+128], 3 ID, IsPresent, выровненный Detail.
                it.getInt(400) and 1 != 0 && it.getByteArray(408, 16).contentEquals(guid)
            }
            checkNotNull(source) { "Game interface unavailable ($count sources)" }
            checkPktMon(api.PacketMonitorAddSingleDataSourceToSession(session, source), "interface")
        }
        constraint().use { checkPktMon(api.PacketMonitorAddCaptureConstraint(session, it), "filter") }
    }

    /** PROTOCOL_CONSTRAINT: IsPresent после WCHAR Name[64], адреса выровнены по 8 байтам. */
    private fun constraint() = Memory(224).apply {
        clear()
        setWideString(0, "BDO Combo")
        setInt(128, (1 shl 5) or (1 shl 6) or (1 shl 7) or (1 shl 11) or (1 shl 12))
        setByte(150, 6)
        write(152, game.server.address, 0, 4)
        write(168, game.local.address, 0, 4)
        setShort(186, 8889)
        setShort(188, game.localPort.toShort())
    }
}
