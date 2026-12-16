package com.layzen.bdotools.feature.comboassist.domain.history

import kotlinx.coroutines.flow.StateFlow

/** Состояние PktMon. */
interface PacketTrackingSettings {
    val active: StateFlow<Boolean>
}
