package com.layzen.bdotools.core.diagnostics

import com.layzen.bdotools.core.folder.GAME_FOLDER_NAME
import com.layzen.bdotools.core.folder.defaultDocumentsDirectory
import java.io.IOException
import java.nio.file.Files
import java.nio.file.Path
import java.time.Instant
import java.util.concurrent.ArrayBlockingQueue
import java.util.concurrent.ThreadPoolExecutor
import java.util.concurrent.TimeUnit
import java.util.logging.FileHandler
import java.util.logging.Formatter
import java.util.logging.Level
import java.util.logging.LogRecord

/**
 * Общий журнал приложения в `Документы\Black Desert\BDO Tools\logs`.
 * Путь определяется в потоке записи, чтобы поиск перенесённой папки «Документы» не задерживал запуск.
 */
internal class DiagnosticLog(
    private val documents: () -> Path? = ::defaultDocumentsDirectory,
    private val localData: () -> Path = { Path.of(System.getenv("LOCALAPPDATA") ?: System.getProperty("user.home")) },
) {
    private val pid = ProcessHandle.current().pid()
    private val writer = ThreadPoolExecutor(
        1, 1, 0, TimeUnit.MILLISECONDS, ArrayBlockingQueue(128),
        { task -> Thread(task, "diagnostics-writer").apply { isDaemon = true } },
        ThreadPoolExecutor.DiscardOldestPolicy(),
    )
    private val file by lazy { openFile() }

    /** Ставит запись в очередь с временем события, а не временем записи на диск. */
    fun record(event: String, urgent: Boolean = false) {
        val entry = LogRecord(Level.INFO, event)
        val task = writer.submit { runCatching { file.publish(entry) } }
        if (urgent) runCatching { task.get(1, TimeUnit.SECONDS) }
    }

    /** Сохраняет типы исключений и стеки без сообщений, в которых могут быть пути и данные игрока. */
    fun failure(source: Thread, error: Throwable, operation: String = "uncaught") {
        val details = buildString {
            append("$operation thread=${source.threadId()} ")
            var cause: Throwable? = error
            repeat(8) {
                val current = cause ?: return@repeat
                if (current !== error) append("\ncaused by ")
                append(current.javaClass.name)
                current.stackTrace.take(64).forEach { append("\n  at $it") }
                cause = current.cause
            }
        }
        record(details, urgent = operation == "uncaught")
    }

    /** Завершает запись при штатном выходе, в том числе при обновлении программы. */
    fun stop() {
        record("shutdown")
        writer.submit { runCatching { file.close() } }
        writer.shutdown()
        writer.awaitTermination(1, TimeUnit.SECONDS)
    }

    private fun openFile(): FileHandler {
        val game = documents()?.resolve(GAME_FOLDER_NAME)
        if (game != null && Files.isDirectory(game)) {
            try {
                return openIn(game)
            } catch (_: IOException) {
                // Например, Windows запретила запись в защищённую папку «Документы».
            } catch (_: SecurityException) {
                // Запись в локальную папку пользователя всё ещё может быть доступна.
            }
        }
        return openIn(localData())
    }

    private fun openIn(base: Path): FileHandler {
        val directory = base.resolve("BDO Tools").resolve("logs")
        Files.createDirectories(directory)
        val pattern = directory.toString().replace("%", "%%") + "/app-%u-%g.log"
        return FileHandler(pattern, 1_048_576, 5, true).apply {
            encoding = "UTF-8"
            formatter = object : Formatter() {
                override fun format(record: LogRecord): String =
                    "${Instant.ofEpochMilli(record.millis)} pid=$pid ${record.message}\n"
            }
        }
    }
}
