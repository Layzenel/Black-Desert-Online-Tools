package com.layzen.bdotools.feature.comboassist.presentation.ui.overlay

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.layzen.bdotools.feature.comboassist.domain.history.TrackingMode
import com.layzen.bdotools.feature.comboassist.presentation.event.ComboEvent
import com.layzen.bdotools.feature.comboassist.presentation.state.ComboState
import com.layzen.bdotools.feature.comboassist.resources.Res
import com.layzen.bdotools.feature.comboassist.resources.combo_mode_history
import com.layzen.bdotools.feature.comboassist.resources.combo_mode_packets
import com.layzen.bdotools.uikit.components.OptionGroup
import org.jetbrains.compose.resources.stringResource

/** Выбор источника шагов и настройки только открытой вкладки. */
@Composable
internal fun TrackingModeTabs(state: ComboState, onEvent: (ComboEvent) -> Unit) {
    OptionGroup(
        options = TrackingMode.entries,
        selected = state.trackingMode,
        onSelect = { onEvent(ComboEvent.SetTrackingMode(it)) },
        label = { mode ->
            stringResource(when (mode) {
                TrackingMode.Packets -> Res.string.combo_mode_packets
                TrackingMode.History -> Res.string.combo_mode_history
            })
        },
        modifier = Modifier.fillMaxWidth(),
    )
    TrackingStatus(state.trackingMode, state.historyTracking, showRequirements = true)
    if (state.trackingMode == TrackingMode.History) HistoryTrackingSection(state.screenHistory, onEvent)
}
