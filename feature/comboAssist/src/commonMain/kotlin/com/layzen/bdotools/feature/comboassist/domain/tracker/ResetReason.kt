package com.layzen.bdotools.feature.comboassist.domain.tracker

/** Почему комбо началось сначала. */
enum class ResetReason {
    /** Долго не было умений. */
    Idle,

    /** Игрок сам начал заново. */
    Manual,
}
