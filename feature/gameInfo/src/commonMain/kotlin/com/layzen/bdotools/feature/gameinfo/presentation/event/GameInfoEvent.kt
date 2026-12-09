package com.layzen.bdotools.feature.gameinfo.presentation.event

import com.layzen.bdotools.feature.gameinfo.domain.grid.GridStep
import com.layzen.bdotools.feature.gameinfo.domain.ping.InfoMetric

/** Действия игрока во вкладке «Информация» меню оверлея. */
sealed interface GameInfoEvent {
    /** Перенести показатель между общей панелью и отдельным окном. */
    data class ToggleSeparate(val metric: InfoMetric) : GameInfoEvent

    /** Переключить ориентацию общей панели. */
    data object ToggleVertical : GameInfoEvent

    data object TogglePing : GameInfoEvent

    /** Показ FPS; без прав администратора не меняется. */
    data object ToggleFps : GameInfoEvent

    /** Время ПК в окне пинга: показать или спрятать. */
    data object ToggleTime : GameInfoEvent

    /** День или ночь в нижней строке панели: показать или спрятать. */
    data object ToggleGameTime : GameInfoEvent

    /** Сетка на весь экран игры: показать или спрятать. */
    data object ToggleGrid : GameInfoEvent

    /** Шаг линий сетки. */
    data class SetGridStep(val step: GridStep) : GameInfoEvent

    /** Непрозрачность сетки в процентах; [save] — закончили двигать ползунок, сохранить. */
    data class SetGridOpacity(val percent: Int, val save: Boolean) : GameInfoEvent

    /** Размер пинга в процентах; [save] — закончили двигать ползунок, сохранить. */
    data class SetScale(val percent: Int, val save: Boolean) : GameInfoEvent

    /** Непрозрачность пинга в процентах; [save] — закончили двигать ползунок, сохранить. */
    data class SetOpacity(val percent: Int, val save: Boolean) : GameInfoEvent
}
