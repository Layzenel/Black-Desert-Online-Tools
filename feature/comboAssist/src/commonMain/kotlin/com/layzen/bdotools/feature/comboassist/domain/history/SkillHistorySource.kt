package com.layzen.bdotools.feature.comboassist.domain.history

import kotlinx.coroutines.flow.Flow

/** События PktMon и данные для подсказок оверлея. */
interface SkillHistorySource {

    /** Может ли платформа следить за игрой. */
    val supported: Boolean

    /**
     * Какие слоты перезарядок персонажа, последнего узнанного [playedSlots], не видны (номера по порядку его слотов),
     * пока поток собирают: окно умений, настроек или скрытый интерфейс закрывают их целиком или частью. Пока персонаж
     * не узнан — пусто.
     */
    fun hiddenSlots(): Flow<Set<Int>>

    /** Подтверждённые умения персонажа из PktMon. */
    fun watch(): Flow<Int>

    /**
     * Висят ли в «Списке усилений» (`UIData Index="119"`) три бафа гнева Чёрного духа, пока поток собирают.
     * Пока игра не на переднем плане, значение не меняется.
     */
    fun rageActive(): Flow<Boolean>

    /**
     * Слоты перезарядок персонажа, которым сейчас играют: он узнаётся по иконкам в слотах на экране, иконки
     * умений даёт [icon]. `null`, если игра не на переднем плане, слотов нет или персонажа не понять.
     */
    suspend fun playedSlots(icon: suspend (Int) -> ByteArray?): List<ScreenSlot>?
}
