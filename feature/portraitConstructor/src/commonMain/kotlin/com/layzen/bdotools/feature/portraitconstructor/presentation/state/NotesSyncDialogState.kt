package com.layzen.bdotools.feature.portraitconstructor.presentation.state

import com.layzen.bdotools.core.game.canDetectGameProcess
import com.layzen.bdotools.feature.portraitconstructor.domain.memo.MemoChange

/**
 * Окно синхронизации надписей с заметками игры. [changes] — `null`, пока заметки читаются; пустой — менять нечего.
 * На сайте пользователь отмечает [gameClosedConfirmed] перед записью.
 */
data class NotesSyncDialogState(
    val changes: List<MemoChange>? = null,
    val gameClosedConfirmed: Boolean = false,
) {
    /** Записывать можно, когда есть что и игра точно закрыта. */
    fun canApply(gameRunning: Boolean?): Boolean = !changes.isNullOrEmpty() &&
        (gameRunning == false || !canDetectGameProcess && gameRunning == null && gameClosedConfirmed)
}
