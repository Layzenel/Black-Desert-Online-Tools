package com.layzen.bdotools.feature.comboassist.presentation.ui.overlay

import androidx.compose.runtime.Composable
import com.layzen.bdotools.feature.comboassist.domain.history.HistoryTrackingArea

/** В браузере чтение истории игры недоступно. */
@Composable
internal actual fun HistoryAreaSelector(
    area: HistoryTrackingArea,
    onConfirm: (HistoryTrackingArea) -> Unit,
    onCancel: () -> Unit,
) = Unit
