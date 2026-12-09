package com.layzen.bdotools.uikit.theme

/** Подложка оверлеев; [storedValue] сохраняет совместимость настройки при перестановке вариантов. */
enum class OverlayBackgroundStyle(val storedValue: Int) {
    Original(2),
    Default(0),
    ThemeAccent(1),
}
