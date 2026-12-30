package com.layzen.bdotools.core.diagnostics

import java.awt.EventQueue
import java.io.IOException
import java.nio.file.Files
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import kotlin.io.path.readText
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class DiagnosticLogTest {
    private val documents = Files.createTempDirectory("bdo-diagnostics")
    private val game = Files.createDirectory(documents.resolve("Black Desert"))
    private val directory = game.resolve("BDO Tools").resolve("logs")
    private val log = DiagnosticLog(documents = { documents })

    @Test
    fun usesLocalDataWhenGameFolderIsMissingOrReadOnly() {
        val local = Files.createTempDirectory("bdo-local")
        val missing = Files.createTempDirectory("bdo-empty-documents")
        val first = DiagnosticLog({ missing }, { local })
        first.record("missing")
        first.stop()
        assertFalse(Files.exists(missing.resolve("Black Desert")))

        Files.createFile(game.resolve("BDO Tools"))
        val second = DiagnosticLog({ documents }, { local })
        second.record("unavailable")
        second.stop()
        val text = local.resolve("BDO Tools/logs/app-0-0.log").readText()
        assertTrue("missing" in text && "unavailable" in text)
    }

    @Test
    fun recordsCauseAndStackWithoutPrivateMessages() {
        val error = IllegalStateException("character name", IOException("private path"))
        log.failure(Thread.currentThread(), error)
        log.stop()
        val text = directory.resolve("app-0-0.log").readText()
        assertTrue("uncaught" in text && "IllegalStateException" in text && "caused by java.io.IOException" in text)
        assertTrue("DiagnosticLogTest.kt" in text && "shutdown" in text)
        assertFalse("character name" in text || "private path" in text)
    }

    @Test
    fun reportsBlockedUiOnceAndThenRecovery() {
        val monitor = UiWatchdog(log)
        val blocked = CountDownLatch(1)
        val release = CountDownLatch(1)
        EventQueue.invokeLater {
            blocked.countDown()
            release.await(10, TimeUnit.SECONDS)
        }
        try {
            assertTrue(blocked.await(5, TimeUnit.SECONDS))
            val now = System.nanoTime()
            monitor.check(now)
            monitor.check(now + TimeUnit.SECONDS.toNanos(5))
            monitor.check(now + TimeUnit.SECONDS.toNanos(6))
        } finally {
            release.countDown()
        }
        EventQueue.invokeAndWait {}
        monitor.check(System.nanoTime())
        log.stop()
        val text = directory.resolve("app-0-0.log").readText()
        assertEquals(1, text.lines().count { "ui_stall" in it })
        assertTrue("EDT id=" in text && "CountDownLatch.await" in text && "ui_recovered" in text)
    }

    @Test
    fun rotatesAndPreservesPreviousLaunch() {
        log.record("first session")
        log.stop()
        val next = DiagnosticLog(documents = { documents })
        next.record("x".repeat(1_048_576), urgent = true)
        next.stop()
        assertTrue("first session" in directory.resolve("app-0-1.log").readText())
        assertTrue("shutdown" in directory.resolve("app-0-0.log").readText())
    }
}
