package com.layzen.bdotools.navigation

/** Сохранённый порядок основных вкладок на текущем устройстве. */
internal expect object AppTabOrder {
    /** Маршруты в пользовательском порядке. */
    fun load(): List<String>

    /** Запоминает порядок маршрутов. */
    fun save(routes: List<String>)
}
