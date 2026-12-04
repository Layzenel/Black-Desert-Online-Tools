package com.layzen.bdotools.core.game

import com.sun.jna.Native
import com.sun.jna.platform.win32.Kernel32
import com.sun.jna.platform.win32.Tlhelp32
import com.sun.jna.platform.win32.WinBase
import com.sun.jna.platform.win32.WinDef
import com.sun.jna.platform.win32.WinError

private val GAME_EXECUTABLES = setOf("blackdesert64.exe", "blackdesert32.exe")

actual val canDetectGameProcess: Boolean = true

/** Снимок списка процессов видит имя клиента игры и при запуске с повышенными правами. */
actual fun isGameRunning(): Boolean? {
    val kernel = Kernel32.INSTANCE
    val snapshot = kernel.CreateToolhelp32Snapshot(Tlhelp32.TH32CS_SNAPPROCESS, WinDef.DWORD(0))
    if (snapshot == WinBase.INVALID_HANDLE_VALUE) return null

    try {
        val entry = Tlhelp32.PROCESSENTRY32.ByReference()
        if (!kernel.Process32First(snapshot, entry)) return null
        do {
            if (Native.toString(entry.szExeFile).lowercase() in GAME_EXECUTABLES) return true
        } while (kernel.Process32Next(snapshot, entry))
        return if (kernel.GetLastError() == WinError.ERROR_NO_MORE_FILES) false else null
    } finally {
        kernel.CloseHandle(snapshot)
    }
}
