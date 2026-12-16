package com.layzen.bdotools.feature.comboassist.data.history.packet

import com.sun.jna.Library
import com.sun.jna.Memory
import com.sun.jna.Native
import com.sun.jna.Pointer
import com.sun.jna.platform.win32.Guid
import com.sun.jna.platform.win32.Kernel32
import com.sun.jna.platform.win32.Tlhelp32
import com.sun.jna.platform.win32.WinBase
import com.sun.jna.platform.win32.WinDef
import com.sun.jna.ptr.IntByReference
import com.sun.jna.ptr.LongByReference
import java.net.InetAddress
import java.net.NetworkInterface

/** Один TCP-поток клиента. Адрес локального конца определяет адаптер, в том числе виртуальный. */
internal data class GameConnection(
    val local: InetAddress,
    val localPort: Int,
    val server: InetAddress,
    val pid: Int,
) {
    fun interfaceGuid(): Guid.GUID {
        val index = checkNotNull(NetworkInterface.getByInetAddress(local)).index
        val luid = LongByReference()
        val guid = Guid.GUID()
        check(ipHelper.ConvertInterfaceIndexToLuid(index, luid) == 0)
        check(ipHelper.ConvertInterfaceLuidToGuid(luid, guid) == 0)
        return guid
    }

    companion object {
        private const val GAME_PORT = 8889
        private const val AF_INET = 2
        private const val TCP_TABLE_OWNER_PID_ALL = 5
        private const val ESTABLISHED = 5
        private const val ROW_BYTES = 24L
        private val ipHelper by lazy { Native.load("iphlpapi", IpHelper::class.java) }

        /** При смене канала или нескольких подходящих соединениях выбор откладывается. */
        fun current(): GameConnection? {
            val pid = gamePid() ?: return null
            val size = IntByReference()
            ipHelper.GetExtendedTcpTable(null, size, false, AF_INET, TCP_TABLE_OWNER_PID_ALL, 0)
            if (size.value < 4) return null
            Memory(size.value.toLong()).use { table ->
                if (ipHelper.GetExtendedTcpTable(table, size, false, AF_INET, TCP_TABLE_OWNER_PID_ALL, 0) != 0) return null
                return (0 until table.getInt(0)).mapNotNull { index ->
                    val row = table.share(4 + index * ROW_BYTES)
                    if (row.getInt(0) != ESTABLISHED || row.getInt(20) != pid || row.port(16) != GAME_PORT) {
                        return@mapNotNull null
                    }
                    GameConnection(row.address(4), row.port(8), row.address(12), pid)
                }.singleOrNull()
            }
        }

        private fun Pointer.address(offset: Long) = InetAddress.getByAddress(getByteArray(offset, 4))
        private fun Pointer.port(offset: Long) = java.lang.Short.reverseBytes(getShort(offset)).toInt() and 0xffff

        private fun gamePid(): Int? {
            val kernel = Kernel32.INSTANCE
            val snapshot = kernel.CreateToolhelp32Snapshot(Tlhelp32.TH32CS_SNAPPROCESS, WinDef.DWORD(0))
            if (snapshot == WinBase.INVALID_HANDLE_VALUE) return null
            try {
                val entry = Tlhelp32.PROCESSENTRY32.ByReference()
                if (!kernel.Process32First(snapshot, entry)) return null
                do {
                    if (Native.toString(entry.szExeFile).equals("BlackDesert64.exe", ignoreCase = true)) {
                        return entry.th32ProcessID.toInt()
                    }
                } while (kernel.Process32Next(snapshot, entry))
                return null
            } finally {
                kernel.CloseHandle(snapshot)
            }
        }
    }
}

@Suppress("FunctionName")
private interface IpHelper : Library {
    fun ConvertInterfaceIndexToLuid(index: Int, luid: LongByReference): Int
    fun ConvertInterfaceLuidToGuid(luid: LongByReference, guid: Guid.GUID): Int
    fun GetExtendedTcpTable(table: Pointer?, size: IntByReference, order: Boolean, family: Int, type: Int, reserved: Int): Int
}
