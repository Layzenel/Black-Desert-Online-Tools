package com.layzen.bdotools.composable.overlay

/** На сайте оверлея нет: настройки не хранятся. */
internal actual object OverlayOptionsStore {
    actual val supported: Boolean = false

    actual fun loadBoolean(key: String, default: Boolean): Boolean = default

    actual fun loadInt(key: String, default: Int): Int = default

    actual fun saveBoolean(key: String, value: Boolean) = Unit

    actual fun saveInt(key: String, value: Int) = Unit

    actual fun clearPositions() = Unit
}
