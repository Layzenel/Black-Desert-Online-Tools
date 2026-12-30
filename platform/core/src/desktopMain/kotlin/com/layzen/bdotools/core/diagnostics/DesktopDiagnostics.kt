package com.layzen.bdotools.core.diagnostics

import java.util.concurrent.TimeUnit
import kotlin.concurrent.thread

/** Локальная диагностика настольной версии. Запускается до инициализации Compose. */
object DesktopDiagnostics {
    private var log: DiagnosticLog? = null

    /** Подключает журнал, сохраняя прежнюю обработку необработанных исключений. */
    fun start() {
        runCatching {
            val journal = DiagnosticLog()
            log = journal
            val previous = Thread.getDefaultUncaughtExceptionHandler()
            Thread.setDefaultUncaughtExceptionHandler { source, error ->
                runCatching { journal.failure(source, error) }
                if (previous != null) previous.uncaughtException(source, error) else error.printStackTrace()
            }
            Runtime.getRuntime().addShutdownHook(Thread({ journal.stop() }, "diagnostics-shutdown"))
            journal.record(
                "start version=${System.getProperty("bdotools.version", "dev")} " +
                    "java=${System.getProperty("java.version")} os=${System.getProperty("os.name")} " +
                    "osVersion=${System.getProperty("os.version")} arch=${System.getProperty("os.arch")}",
            )
            thread(name = "diagnostics-watchdog", isDaemon = true) {
                val monitor = UiWatchdog(journal)
                while (true) {
                    runCatching { monitor.check(System.nanoTime()) }
                        .onFailure { journal.failure(Thread.currentThread(), it) }
                    TimeUnit.SECONDS.sleep(1)
                }
            }
        }
    }

    /** Записывает только идентификатор экрана и видимость главного окна. */
    fun screen(route: String, visible: Boolean) {
        log?.record("screen=$route visible=$visible")
    }

    /** Записывает обработанную ошибку. [operation] — постоянный идентификатор операции без пользовательских данных. */
    fun failure(operation: String, error: Exception) {
        runCatching { log?.failure(Thread.currentThread(), error, operation) }
    }
}
