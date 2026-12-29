package com.layzen.bdotools.feature.comboassist.presentation.ui.overlay

import androidx.compose.runtime.Composable
import com.layzen.bdotools.feature.comboassist.domain.history.HistoryTrackingState
import com.layzen.bdotools.feature.comboassist.domain.history.TrackingMode
import com.layzen.bdotools.feature.comboassist.resources.Res
import com.layzen.bdotools.feature.comboassist.resources.combo_history_initializing
import com.layzen.bdotools.feature.comboassist.resources.combo_history_limits
import com.layzen.bdotools.feature.comboassist.resources.combo_history_unavailable
import com.layzen.bdotools.feature.comboassist.resources.combo_packets_initializing
import com.layzen.bdotools.feature.comboassist.resources.combo_packets_unavailable
import com.layzen.bdotools.feature.comboassist.resources.combo_tracker_limits
import com.layzen.bdotools.feature.comboassist.resources.combo_tracking_active
import com.layzen.bdotools.feature.comboassist.resources.combo_tracking_waiting
import com.layzen.bdotools.uikit.components.DescriptionText
import org.jetbrains.compose.resources.stringResource

/** Готовность выбранного источника. В настройках также показывает условия его работы. */
@Composable
internal fun TrackingStatus(mode: TrackingMode, state: HistoryTrackingState, showRequirements: Boolean = false) {
    val packets = mode == TrackingMode.Packets
    if (showRequirements) {
        DescriptionText(stringResource(if (packets) Res.string.combo_tracker_limits else Res.string.combo_history_limits))
    }
    val title = when (state) {
        HistoryTrackingState.Inactive -> Res.string.combo_tracking_waiting
        HistoryTrackingState.Initializing -> if (packets) Res.string.combo_packets_initializing else Res.string.combo_history_initializing
        HistoryTrackingState.Ready -> Res.string.combo_tracking_active
        HistoryTrackingState.Unavailable -> if (packets) Res.string.combo_packets_unavailable else Res.string.combo_history_unavailable
    }
    DescriptionText(stringResource(title))
}
