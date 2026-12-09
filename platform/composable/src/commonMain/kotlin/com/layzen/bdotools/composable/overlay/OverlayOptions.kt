package com.layzen.bdotools.composable.overlay

import com.layzen.bdotools.uikit.theme.OverlayBackgroundStyle
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Общие настройки оверлея из «Настройки → Оверлей» (только настольная версия, на сайте [supported] — `false`).
 * Помнятся между запусками.
 */
object OverlayOptions {
    /** Настройки есть на этой платформе. */
    val supported: Boolean get() = OverlayOptionsStore.supported

    private val mutableEnabled = MutableStateFlow(OverlayOptionsStore.loadBoolean(ENABLED_KEY, true))

    /**
     * Оверлей включён. Выключенный не рисуется совсем, и всё, ради чего он есть, стоит: чтение экрана игры, замер
     * пинга и FPS, слежение за скриншотами.
     */
    val enabled: StateFlow<Boolean> = mutableEnabled.asStateFlow()

    private val mutableButtonScale = MutableStateFlow(OverlayOptionsStore.loadInt(BUTTON_SCALE_KEY, DEFAULT_BUTTON_SCALE).coerceIn(OverlayButtonScalePercent))

    /** Размер кнопки меню оверлея, проценты от обычного ([OverlayButtonScalePercent]). */
    val buttonScale: StateFlow<Int> = mutableButtonScale.asStateFlow()

    private val mutableButtonStyle = MutableStateFlow(
        OverlayButtonStyle.entries.getOrElse(OverlayOptionsStore.loadInt(BUTTON_STYLE_KEY, 0)) { OverlayButtonStyle.entries.first() },
    )

    /** Вид кнопки меню оверлея. */
    val buttonStyle: StateFlow<OverlayButtonStyle> = mutableButtonStyle.asStateFlow()

    private val mutableBackgroundStyle = MutableStateFlow(
        OverlayBackgroundStyle.entries.firstOrNull {
            it.storedValue == OverlayOptionsStore.loadInt(BACKGROUND_STYLE_KEY, OverlayBackgroundStyle.Default.storedValue)
        } ?: OverlayBackgroundStyle.Default,
    )

    /** Подложка трекера, схемы и информационной панели. */
    val backgroundStyle: StateFlow<OverlayBackgroundStyle> = mutableBackgroundStyle.asStateFlow()

    private val mutableResets = MutableStateFlow(0)

    /** Сколько раз сбрасывали места окон: окна оверлея пересоздаются по смене этого числа и встают на места по умолчанию. */
    internal val resets: StateFlow<Int> = mutableResets.asStateFlow()

    /** Включает или выключает оверлей. */
    fun setEnabled(enabled: Boolean) {
        mutableEnabled.value = enabled
        OverlayOptionsStore.saveBoolean(ENABLED_KEY, enabled)
    }

    /** Меняет размер кнопки меню; [save] — запомнить (конец перетаскивания слайдера). */
    fun setButtonScale(percent: Int, save: Boolean) {
        mutableButtonScale.value = percent.coerceIn(OverlayButtonScalePercent)
        if (save) OverlayOptionsStore.saveInt(BUTTON_SCALE_KEY, mutableButtonScale.value)
    }

    /** Меняет вид кнопки меню. */
    fun setButtonStyle(style: OverlayButtonStyle) {
        mutableButtonStyle.value = style
        OverlayOptionsStore.saveInt(BUTTON_STYLE_KEY, style.ordinal)
    }

    /** Меняет подложку игровых оверлеев и запоминает выбор. */
    fun setBackgroundStyle(style: OverlayBackgroundStyle) {
        mutableBackgroundStyle.value = style
        OverlayOptionsStore.saveInt(BACKGROUND_STYLE_KEY, style.storedValue)
    }

    /** Забывает места всех окон оверлея (кнопки, меню, окон фич): они встают туда, где появляются впервые. */
    fun resetPositions() {
        OverlayOptionsStore.clearPositions()
        mutableResets.value++
    }
}

/** Допустимый размер кнопки меню оверлея, проценты. */
val OverlayButtonScalePercent = 50..200

private const val DEFAULT_BUTTON_SCALE = 100
private const val ENABLED_KEY = "enabled"
private const val BUTTON_SCALE_KEY = "buttonScale"
private const val BUTTON_STYLE_KEY = "buttonStyle"
private const val BACKGROUND_STYLE_KEY = "backgroundStyle"
