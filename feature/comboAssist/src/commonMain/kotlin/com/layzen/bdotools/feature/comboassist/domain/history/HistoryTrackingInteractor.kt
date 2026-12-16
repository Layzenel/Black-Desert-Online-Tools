package com.layzen.bdotools.feature.comboassist.domain.history

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** Состояние автоматического трекера в меню оверлея. */
class HistoryTrackingInteractor(private val packets: PacketTrackingSettings) {
    fun observe(): Flow<HistoryTrackingState> = packets.active.map { HistoryTrackingState(it) }
}
