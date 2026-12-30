package com.layzen.bdotools.core.diagnostics

import com.sun.jna.Memory
import com.sun.jna.Native
import com.sun.jna.platform.win32.Kernel32
import com.sun.jna.platform.win32.WinNT.HANDLE
import com.sun.jna.win32.StdCallLibrary
import java.lang.management.ManagementFactory

private const val MIB = 1024 * 1024

/** Сопоставляет кучу JVM с памятью всего процесса, включая нативные выделения. */
internal fun memoryUsage(): String {
    val runtime = Runtime.getRuntime()
    val used = runtime.totalMemory() - runtime.freeMemory()
    val gc = ManagementFactory.getGarbageCollectorMXBeans()
    val process = runCatching { processMemory() }.getOrNull()
    return "heapMiB=${used / MIB} committedMiB=${runtime.totalMemory() / MIB} maxMiB=${runtime.maxMemory() / MIB} " +
        "gcCount=${gc.sumOf { it.collectionCount }} gcMs=${gc.sumOf { it.collectionTime }} ${process.orEmpty()}"
}

/** Windows API для чтения счётчиков текущего процесса. */
private interface ProcessMemoryApi : StdCallLibrary {
    /** Заполняет PROCESS_MEMORY_COUNTERS_EX. */
    fun GetProcessMemoryInfo(process: HANDLE, counters: Memory, size: Int): Boolean
}

private val api by lazy { Native.load("psapi", ProcessMemoryApi::class.java) }

private fun processMemory(): String? {
    // PROCESS_MEMORY_COUNTERS_EX состоит из двух DWORD и девяти SIZE_T.
    val size = 8 + 9 * Native.SIZE_T_SIZE
    Memory(size.toLong()).use { counters ->
        counters.setInt(0, size)
        if (!api.GetProcessMemoryInfo(Kernel32.INSTANCE.GetCurrentProcess(), counters, size)) return null
        fun field(index: Int): Long {
            val offset = 8L + index * Native.SIZE_T_SIZE
            return if (Native.SIZE_T_SIZE == 8) counters.getLong(offset) else counters.getInt(offset).toUInt().toLong()
        }
        return "workingSetMiB=${field(1) / MIB} privateMiB=${field(8) / MIB}"
    }
}
