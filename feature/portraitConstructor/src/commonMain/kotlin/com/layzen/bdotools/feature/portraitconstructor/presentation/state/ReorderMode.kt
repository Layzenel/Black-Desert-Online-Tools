package com.layzen.bdotools.feature.portraitconstructor.presentation.state

/** Что меняется местами в режиме изменения порядка. */
enum class ReorderMode {
    /** Персонажи меняются местами в окне выбора персонажа игры: фон остаётся на месте, заметки и значки едут с ними. */
    Characters,

    /** Фон двух портретов: заметки, значки и порядок персонажей остаются на месте. */
    Background,
}
