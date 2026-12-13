package com.layzen.bdotools.feature.comboassist.data.history

import com.layzen.bdotools.composable.overlay.OverlayOptions
import com.layzen.bdotools.composable.overlay.isGameForeground
import com.layzen.bdotools.feature.comboassist.domain.history.HistoryTrackingArea
import com.layzen.bdotools.feature.comboassist.domain.history.HistoryTrackingState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Область истории текущего запуска: ручное положение приоритетнее файла, а выбор приостанавливает чтение.
 *
 * @property readConfiguration чтение видимости и геометрии настроек игры
 * @property active разрешено ли сейчас обращаться к файлам игры
 */
internal class DesktopHistoryTracking(
    private val readConfiguration: () -> HistoryTrackingConfiguration = ::readHistoryTrackingConfiguration,
    private val active: () -> Boolean = { OverlayOptions.enabled.value && isGameForeground() },
) {
    private val state = MutableStateFlow(HistoryTrackingState())
    @Volatile private var automaticArea: HistoryTrackingArea? = null
    private var accountKey: String? = null

    /** Текущее состояние для источника кадров. */
    val current: HistoryTrackingState get() = state.value

    /** Область разрешённого чтения; скрытая или неизвестная история без ручного выбора не захватывается. */
    fun captureArea(): HistoryTrackingArea? = state.value.let { if (it.enabled) it.manualArea ?: automaticArea else null }

    /** Обновляет состояние по файлам раз в секунду, пока меню или ViewModel подписаны. */
    fun observe(): Flow<HistoryTrackingState> = channelFlow {
        launch {
            while (isActive) {
                if (active()) refresh()
                else state.update { it.copy(recognized = false) }
                delay(REFRESH_MS)
            }
        }
        state.collect { send(it) }
    }.flowOn(Dispatchers.IO)

    /** Обновляет настройки; вызывается только из IO-потока при активной игре и включённом оверлее. */
    fun refresh() {
        if (!active()) return
        val configuration = readConfiguration()
        val accountChanged = accountKey != null && configuration.accountKey != null && accountKey != configuration.accountKey
        val areaChanged = automaticArea != configuration.area
        automaticArea = configuration.area
        configuration.accountKey?.let { accountKey = it }
        state.update {
            it.copy(
                configuredVisible = configuration.visible,
                manualArea = if (accountChanged) null else it.manualArea,
                selectionArea = if (accountChanged) null else it.selectionArea,
                recognized = it.recognized && !accountChanged && !areaChanged && (it.manualArea != null || configuration.visible == true),
            )
        }
    }

    /** Начинает выбор с последней ручной или автоматической области. */
    suspend fun beginSelection() = withContext(Dispatchers.IO) {
        if (!active()) return@withContext
        refresh()
        val area = automaticArea ?: return@withContext
        state.update { it.copy(selectionArea = it.manualArea ?: area, recognized = false) }
    }

    /** Сохраняет только положение, не позволяя изменить геометрию шаблона распознавания. */
    fun confirm(area: HistoryTrackingArea) {
        state.update {
            val selection = it.selectionArea ?: return@update it
            val bounded = selection.copy(left = area.left, top = area.top).bounded() ?: return@update it
            it.copy(manualArea = bounded, selectionArea = null, recognized = false)
        }
    }

    /** Закрывает выбор без применения положения. */
    fun cancel() = state.update { it.copy(selectionArea = null, recognized = false) }

    /** Возвращает источник к настройкам игры. */
    fun reset() = state.update { it.copy(manualArea = null, selectionArea = null, recognized = false) }

    /** Подтверждает распознавание только если кадр всё ещё относится к текущей области. */
    fun recognized(area: HistoryTrackingArea) {
        state.update {
            if (it.enabled && (it.manualArea ?: automaticArea) == area) it.copy(recognized = true) else it
        }
    }

    private companion object {
        const val REFRESH_MS = 1000L
    }
}
