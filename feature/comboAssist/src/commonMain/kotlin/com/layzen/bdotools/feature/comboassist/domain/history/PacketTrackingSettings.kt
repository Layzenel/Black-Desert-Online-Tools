package com.layzen.bdotools.feature.comboassist.domain.history

import kotlinx.coroutines.flow.StateFlow

/** Источник состояния автоматического трекера. */
interface PacketTrackingSettings {
    /** Текущая готовность распознавания. */
    val state: StateFlow<HistoryTrackingState>
}
