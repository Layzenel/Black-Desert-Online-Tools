package com.layzen.bdotools.feature.comboassist.domain.history

import kotlinx.coroutines.flow.Flow

/** Настройка источника истории навыков без изменения игровых файлов. */
class HistoryTrackingInteractor(private val history: SkillHistorySource) {
    /** Состояние видимости и области отслеживания. */
    fun observe(): Flow<HistoryTrackingState> = history.observeHistoryTracking()

    /** Открывает выбор области с текущим размером шаблона истории. */
    suspend fun beginSelection() = history.beginHistoryAreaSelection()

    /** Подтверждает положение области текущего выбора. */
    fun confirm(area: HistoryTrackingArea) = history.confirmHistoryArea(area)

    /** Отменяет выбор без изменения подтверждённой области. */
    fun cancel() = history.cancelHistoryAreaSelection()

    /** Возвращает чтение истории по настройкам игры. */
    fun reset() = history.resetHistoryArea()
}
