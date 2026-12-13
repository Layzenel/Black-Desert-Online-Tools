package com.layzen.bdotools.feature.comboassist.presentation.ui.overlay

import androidx.compose.runtime.Composable
import com.layzen.bdotools.feature.comboassist.domain.history.HistoryTrackingArea

/** Рамка ручного выбора области истории; подтверждение отдаёт координаты, отмена сохраняет прежнюю область. */
@Composable
internal expect fun HistoryAreaSelector(
    area: HistoryTrackingArea,
    onConfirm: (HistoryTrackingArea) -> Unit,
    onCancel: () -> Unit,
)
