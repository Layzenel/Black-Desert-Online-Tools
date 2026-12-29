package com.layzen.bdotools.feature.comboassist.presentation.controller

import com.layzen.bdotools.feature.comboassist.domain.history.TrackingMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collectLatest

/** Последний запрос слежения. Смена источника ждёт завершения предыдущего захвата. */
internal class TrackingSession {
    // Новая правка комбо требует перезапуска даже при том же источнике.
    private class Request(val mode: TrackingMode)

    private val request = MutableStateFlow<Request?>(null)

    /** Запускает источник или останавливает слежение, если комбо скрыто. */
    fun select(mode: TrackingMode?) {
        request.value = mode?.let(::Request)
    }

    /** Владеет источником до его отмены, включая освобождение ресурсов в finally. */
    suspend fun collect(watch: suspend (TrackingMode) -> Unit) {
        request.collectLatest { current ->
            if (current != null) watch(current.mode)
        }
    }
}
