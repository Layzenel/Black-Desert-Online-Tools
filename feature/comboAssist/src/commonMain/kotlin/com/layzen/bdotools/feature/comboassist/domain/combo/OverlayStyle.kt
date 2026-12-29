package com.layzen.bdotools.feature.comboassist.domain.combo

/**
 * Вид трекера комбо поверх игры. Схема комбо — отдельное окно, её показ —
 * [com.layzen.bdotools.feature.comboassist.domain.settings.OverlaySettings.schemaShown].
 */
enum class OverlayStyle {
    /** «Команда» показывает текущий шаг. Имя Next используется в сохранённых комбо. */
    Next,

    /** «Лента» показывает текущий и ближайшие шаги. Имя Focus используется в сохранённых комбо. */
    Focus,
}
