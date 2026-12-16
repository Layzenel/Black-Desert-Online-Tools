package com.layzen.bdotools.feature.comboassist.domain.history

/** Готовность автоматического трекера по данным PktMon. */
enum class HistoryTrackingState {
    Inactive,
    Initializing,
    Ready,
    Unavailable,
}
