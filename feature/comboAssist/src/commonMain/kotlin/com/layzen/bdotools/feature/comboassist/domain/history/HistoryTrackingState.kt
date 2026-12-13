package com.layzen.bdotools.feature.comboassist.domain.history

/**
 * Источник истории навыков: сохранённая видимость и ручная область текущего запуска программы.
 *
 * @property configuredVisible видимость по настройкам игры; `null` — настройки ещё не прочитаны
 * @property manualArea подтверждённая ручная область, приоритетнее автоматической
 * @property selectionArea область открытого редактора; пока он открыт, чтение истории приостановлено
 * @property recognized в выбранной области уже распознано умение
 */
data class HistoryTrackingState(
    val configuredVisible: Boolean? = null,
    val manualArea: HistoryTrackingArea? = null,
    val selectionArea: HistoryTrackingArea? = null,
    val recognized: Boolean = false,
) {
    /** Историю можно читать: она включена в настройках или её область указана вручную. */
    val enabled: Boolean get() = selectionArea == null && (manualArea != null || configuredVisible == true)
}
