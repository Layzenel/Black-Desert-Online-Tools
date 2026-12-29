package com.layzen.bdotools.feature.comboassist.domain.history

import com.layzen.bdotools.feature.comboassist.domain.keys.KeyStep
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flowOf

/** Источники умений в игре и данные для подсказок оверлея. */
interface SkillHistorySource {

    /** Может ли платформа следить за игрой. */
    val supported: Boolean

    /**
     * Какие слоты перезарядок персонажа, последнего узнанного [playedSlots], не видны (номера по порядку его слотов),
     * пока поток собирают: окно умений, настроек или скрытый интерфейс закрывают их целиком или частью. Пока персонаж
     * не узнан — пусто.
     */
    fun hiddenSlots(): Flow<Set<Int>>

    /** Готовность чтения истории, слотов и ввода в экранном режиме. */
    val screenTrackingState: StateFlow<HistoryTrackingState>

    /** Распознаёт применение по экрану и вводу, пока поток собирают. */
    fun watchScreen(icons: Map<Int, ByteArray>, preferred: Set<Int>, keySteps: () -> List<KeyStep>): Flow<Int> = emptyFlow()
    fun observeHistoryTracking(): Flow<ScreenHistoryState> = flowOf(ScreenHistoryState())
    suspend fun beginHistoryAreaSelection() {}
    fun confirmHistoryArea(area: HistoryTrackingArea) {}
    fun cancelHistoryAreaSelection() {}
    fun resetHistoryArea() {}

    /** Подтверждённые умения персонажа из PktMon. [classKey] меняется при распознавании класса. */
    fun watch(classKey: Flow<String?>): Flow<Int>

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
