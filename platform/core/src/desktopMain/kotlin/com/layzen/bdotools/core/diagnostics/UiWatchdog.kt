package com.layzen.bdotools.core.diagnostics

import java.awt.EventQueue
import java.lang.management.ManagementFactory
import java.util.concurrent.TimeUnit

/** Проверяет очередь AWT с отдельного потока. Во время зависания в очереди остаётся одна проба. */
internal class UiWatchdog(private val log: DiagnosticLog) {
    private val threads = ManagementFactory.getThreadMXBean()
    private var sentAt: Long? = null
    private var lastReport: Long? = null
    private var lastSample: Long? = null
    @Volatile private var answeredAt: Long? = null
    @Volatile private var uiThreadId: Long? = null

    /** Проверяет отклик по монотонным часам и раз в минуту пишет показатели памяти. */
    fun check(now: Long) {
        val sample = lastSample
        if (sample == null || elapsedMs(sample, now) >= 60_000) {
            lastSample = now
            log.record("memory ${memoryUsage()}")
        }
        val answer = answeredAt
        val sent = sentAt
        val reported = lastReport
        if (answer != null || sent == null) {
            if (answer != null && sent != null) reportRecovery(elapsedMs(sent, answer))
            sentAt = now
            lastReport = null
            answeredAt = null
            EventQueue.invokeLater {
                uiThreadId = Thread.currentThread().threadId()
                answeredAt = System.nanoTime()
            }
        } else if (elapsedMs(sent, now) >= 5_000 && (reported == null || elapsedMs(reported, now) >= 30_000)) {
            lastReport = now
            log.record("ui_stall durationMs=${elapsedMs(sent, now)} ${memoryUsage()}\n${threadSnapshot()}")
        }
    }

    private fun reportRecovery(duration: Long) {
        if (lastReport != null || duration >= 5_000) log.record("ui_recovered durationMs=$duration")
    }

    private fun elapsedMs(start: Long, end: Long) = TimeUnit.NANOSECONDS.toMillis(end - start)

    private fun threadSnapshot(): String = buildString {
        val deadlocked = threads.findDeadlockedThreads() ?: longArrayOf()
        val ui = (uiThreadId ?: findUiThread())?.let { threads.getThreadInfo(it, 64) }
        if (ui != null) {
            append("EDT id=${ui.threadId} state=${ui.threadState} owner=${ui.lockOwnerId} deadlocked=${ui.threadId in deadlocked}")
            ui.stackTrace.forEach { append("\n  at $it") }
        } else {
            append("EDT unavailable")
        }
        val others = (deadlocked.toList() + listOfNotNull(ui?.lockOwnerId)).filter { it > 0 && it != ui?.threadId }
        for (id in others.distinct().take(8)) {
            val info = threads.getThreadInfo(id, 32) ?: continue
            append("\nthread=$id state=${info.threadState} owner=${info.lockOwnerId} deadlocked=${id in deadlocked}")
            info.stackTrace.forEach { append("\n  at $it") }
        }
    }

    private fun findUiThread(): Long? = threads.getThreadInfo(threads.allThreadIds)
        .firstOrNull { it?.threadName?.startsWith("AWT-EventQueue-") == true }?.threadId
}
