package com.layzen.bdotools.feature.comboassist.domain.tracker

/** Что трекер понял из очередного применённого умения. [chain] — что случилось со связкой, если она оборвалась. */
sealed interface TrackerEvent {
    val skillNo: Int?
    val chain: ChainRecovery?

    /** Шаг по комбо; [wrapped] — начался новый проход, [rescueEntry] — это вход в оборванную связку. */
    data class Step(override val skillNo: Int, val wrapped: Boolean = false, val rescueEntry: Boolean = false, override val chain: ChainRecovery? = null) : TrackerEvent

    /** Филлер на время ожидания: позиция не меняется. */
    data class Filler(override val skillNo: Int, override val chain: ChainRecovery? = null) : TrackerEvent

    /** Умение, которое не было допустимым следующим шагом, филлером или умением пула. */
    data class Off(override val skillNo: Int, override val chain: ChainRecovery? = null) : TrackerEvent

    /** Комбо начинается сначала. */
    data class Reset(val reason: ResetReason) : TrackerEvent {
        override val skillNo: Int? get() = null
        override val chain: ChainRecovery? get() = null
    }

    /** Связка оборвалась сама: продолжение не пришло вовремя. */
    data class ChainTimeout(override val chain: ChainRecovery) : TrackerEvent {
        override val skillNo: Int? get() = null
    }
}
