package com.layzen.bdotools.feature.comboassist.data.history

import com.layzen.bdotools.feature.comboassist.domain.history.HistoryTrackingState
import com.layzen.bdotools.feature.comboassist.domain.history.PacketTrackingSettings
import kotlinx.coroutines.flow.MutableStateFlow

/** Общее состояние захвата для трекера, окна приложения и меню оверлея. */
internal object PacketTracking : PacketTrackingSettings {
    override val state = MutableStateFlow(HistoryTrackingState.Inactive)
}
