package com.layzen.bdotools.composable.overlay

/** Где помнятся [OverlayOptions]: в настольной версии — `Preferences`, на сайте нигде (оверлея там нет). */
internal expect object OverlayOptionsStore {
    /** Оверлей есть на этой платформе. */
    val supported: Boolean

    /** Сохранённый флаг [key] или [default]. */
    fun loadBoolean(key: String, default: Boolean): Boolean

    /** Сохранённое число [key] или [default]. */
    fun loadInt(key: String, default: Int): Int

    /** Запоминает флаг [key]. */
    fun saveBoolean(key: String, value: Boolean)

    /** Запоминает число [key]. */
    fun saveInt(key: String, value: Int)

    /** Забывает места всех окон оверлея. */
    fun clearPositions()
}
