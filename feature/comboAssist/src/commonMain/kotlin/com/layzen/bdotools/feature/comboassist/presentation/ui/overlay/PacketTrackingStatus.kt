package com.layzen.bdotools.feature.comboassist.presentation.ui.overlay

import androidx.compose.runtime.Composable
import com.layzen.bdotools.feature.comboassist.domain.history.HistoryTrackingState
import com.layzen.bdotools.feature.comboassist.resources.Res
import com.layzen.bdotools.feature.comboassist.resources.combo_packets_active
import com.layzen.bdotools.feature.comboassist.resources.combo_packets_initializing
import com.layzen.bdotools.feature.comboassist.resources.combo_packets_unavailable
import com.layzen.bdotools.feature.comboassist.resources.combo_packets_waiting
import com.layzen.bdotools.uikit.components.DescriptionText
import org.jetbrains.compose.resources.stringResource

/** Текущее состояние автоматического распознавания в игровом соединении. */
@Composable
internal fun PacketTrackingStatus(state: HistoryTrackingState) {
    val title = when (state) {
        HistoryTrackingState.Inactive -> Res.string.combo_packets_waiting
        HistoryTrackingState.Initializing -> Res.string.combo_packets_initializing
        HistoryTrackingState.Ready -> Res.string.combo_packets_active
        HistoryTrackingState.Unavailable -> Res.string.combo_packets_unavailable
    }
    DescriptionText(stringResource(title))
}
