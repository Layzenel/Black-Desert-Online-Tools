package com.layzen.bdotools.feature.comboassist.domain.history

import kotlinx.coroutines.flow.Flow

/** Состояние автоматического трекера в меню оверлея. */
class HistoryTrackingInteractor(private val packets: PacketTrackingSettings, private val history: SkillHistorySource) {
    /** Наблюдает за настройками области истории в игре. */
    fun observeScreen(): Flow<ScreenHistoryState> = history.observeHistoryTracking()
    suspend fun beginSelection() = history.beginHistoryAreaSelection()
    fun confirm(area: HistoryTrackingArea) = history.confirmHistoryArea(area)
    fun cancel() = history.cancelHistoryAreaSelection()
    fun reset() = history.resetHistoryArea()

    /** Наблюдает за готовностью выбранного источника. */
    fun observe(mode: TrackingMode): Flow<HistoryTrackingState> = when (mode) {
        TrackingMode.Packets -> packets.state
        TrackingMode.History -> history.screenTrackingState
    }
}
