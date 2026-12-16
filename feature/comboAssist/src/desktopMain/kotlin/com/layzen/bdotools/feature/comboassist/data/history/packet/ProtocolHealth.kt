package com.layzen.bdotools.feature.comboassist.data.history.packet

/** Наблюдаемое состояние одного соединения. */
internal enum class ProtocolStatus {
    AWAITING_DATA, AWAITING_ACTOR, HEALTHY, SUSPECTED_DRIFT, UNSUPPORTED_PROFILE,
}

/** Счётчики сеанса без содержимого кадров и идентификаторов персонажей. */
internal data class ProtocolCounters(
    val inputBytes: Long,
    val validFrames: Long,
    val invalidHeaders: Long,
    val headerCandidates: Long,
    val discardedBytes: Long,
    val gaps: Long,
    val resyncs: Long,
    val unknownOpcodes: Long,
    val sizeMismatches: Long,
    val actorObservations: Long,
    val rejectedActions: Long,
    val confirmedSkills: Long,
)

/** Безопасное представление статуса для watch.log и диагностического отчёта. */
internal data class ProtocolReport(
    val status: ProtocolStatus,
    val profile: String,
    val version: String,
    val region: String,
    val reason: String,
    val errorPercent: Long,
    val counters: ProtocolCounters,
)

/** Проверяет качество потока по окнам входных данных. Бездействие не закрывает окно. */
internal class ProtocolHealth(private val profile: ProtocolProfile?) {
    private var inputBytes = 0L
    private var validFrames = 0L
    private var invalidHeaders = 0L
    private var headerCandidates = 0L
    private var discardedBytes = 0L
    private var gaps = 0L
    private var resyncs = 0L
    private var unknownOpcodes = 0L
    private var sizeMismatches = 0L
    private var actorObservations = 0L
    private var rejectedActions = 0L
    private var confirmedSkills = 0L
    private var windowBytes = 0L
    private var windowFrames = 0
    private var windowDiscarded = 0L
    private var windowMismatches = 0
    private var windowRecognized = 0
    private var badWindows = 0
    private var cleanWindows = 0
    private var drift = false
    private var terminal = profile == null
    private var reason = if (terminal) "profile-not-approved" else "no-payload"
    private var errorPercent = 0L

    /** Разрешает обработку событий только при подходящей схеме. */
    val permitsEvents: Boolean get() = !terminal && !drift

    /** Применяет агрегаты сегмента до разбора его действий. */
    fun record(batch: FramedBatch, unknown: Int, mismatches: Int) {
        inputBytes += batch.inputBytes
        validFrames += batch.frames.size - mismatches
        invalidHeaders += batch.invalidHeaders
        headerCandidates += batch.headerCandidates
        discardedBytes += batch.discardedBytes
        gaps += batch.gaps
        resyncs += batch.resyncs
        unknownOpcodes += unknown
        sizeMismatches += mismatches
        if (terminal || batch.inputBytes == 0) return
        windowBytes += batch.inputBytes
        windowFrames += batch.frames.size
        windowDiscarded += batch.discardedBytes
        windowMismatches += mismatches
        windowRecognized += batch.frames.size - unknown - mismatches
        if (windowFrames >= 32 || windowDiscarded >= 512) closeWindow()
    }

    /** Отмечает наблюдение одного из сигналов идентичности. */
    fun actorObserved() {
        actorObservations++
    }

    /** Учитывает проверенное или отклонённое действие. */
    fun action(accepted: Boolean) {
        if (accepted) confirmedSkills++ else rejectedActions++
    }

    /** Слепок накопленных агрегатов с долей ошибок последнего полного окна. */
    fun report(hasActor: Boolean): ProtocolReport {
        val status = status(hasActor)
        val detail = when (status) {
            ProtocolStatus.SUSPECTED_DRIFT, ProtocolStatus.UNSUPPORTED_PROFILE -> reason
            ProtocolStatus.AWAITING_DATA -> "no-payload"
            ProtocolStatus.AWAITING_ACTOR -> "actor-unconfirmed"
            ProtocolStatus.HEALTHY -> "actor-confirmed"
        }
        return ProtocolReport(
            status, profile?.id ?: "none", profile?.version ?: "none", profile?.region ?: "none", detail, errorPercent,
            ProtocolCounters(inputBytes, validFrames, invalidHeaders, headerCandidates, discardedBytes, gaps,
                resyncs, unknownOpcodes, sizeMismatches, actorObservations, rejectedActions, confirmedSkills),
        )
    }

    /** Состояние без создания снимка счётчиков. */
    fun status(hasActor: Boolean): ProtocolStatus = when {
        terminal -> ProtocolStatus.UNSUPPORTED_PROFILE
        drift -> ProtocolStatus.SUSPECTED_DRIFT
        inputBytes == 0L -> ProtocolStatus.AWAITING_DATA
        !hasActor -> ProtocolStatus.AWAITING_ACTOR
        else -> ProtocolStatus.HEALTHY
    }

    private fun closeWindow() {
        val framingRate = windowDiscarded * 100 / windowBytes.coerceAtLeast(1)
        val sizeRate = windowMismatches * 100L / windowFrames.coerceAtLeast(1)
        errorPercent = maxOf(framingRate.coerceAtMost(100), sizeRate)
        val framingLost = windowDiscarded >= 512 && framingRate >= 25
        val sizesChanged = windowMismatches >= 4 && sizeRate >= 25
        if (framingLost || sizesChanged) {
            cleanWindows = 0
            badWindows++
            drift = true
            terminal = badWindows >= 3
            reason = if (framingLost) "framing-loss" else "known-opcode-size-mismatch"
        } else {
            badWindows = 0
            val clean = windowFrames >= 32 && windowRecognized > 0 && windowDiscarded == 0L && windowMismatches == 0
            cleanWindows = if (drift && clean) cleanWindows + 1 else 0
            if (cleanWindows >= 2) drift = false
        }
        windowBytes = 0
        windowFrames = 0
        windowDiscarded = 0
        windowMismatches = 0
        windowRecognized = 0
    }
}
