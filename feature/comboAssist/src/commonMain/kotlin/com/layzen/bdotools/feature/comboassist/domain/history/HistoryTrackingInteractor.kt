package com.layzen.bdotools.feature.comboassist.domain.history

import kotlinx.coroutines.flow.Flow

/** Состояние автоматического трекера в меню оверлея. */
class HistoryTrackingInteractor(private val packets: PacketTrackingSettings) {
    /** Наблюдает за готовностью автоматического трекера. */
    fun observe(): Flow<HistoryTrackingState> = packets.state
}
