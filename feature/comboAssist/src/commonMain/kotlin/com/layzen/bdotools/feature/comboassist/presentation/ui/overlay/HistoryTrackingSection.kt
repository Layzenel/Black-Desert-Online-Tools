package com.layzen.bdotools.feature.comboassist.presentation.ui.overlay

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.layzen.bdotools.feature.comboassist.domain.history.HistoryTrackingState
import com.layzen.bdotools.feature.comboassist.presentation.event.ComboEvent
import com.layzen.bdotools.feature.comboassist.resources.Res
import com.layzen.bdotools.feature.comboassist.resources.combo_history_title
import com.layzen.bdotools.feature.comboassist.resources.combo_history_visible
import com.layzen.bdotools.feature.comboassist.resources.combo_history_invisible
import com.layzen.bdotools.feature.comboassist.resources.combo_history_unknown
import com.layzen.bdotools.feature.comboassist.resources.combo_history_source_auto
import com.layzen.bdotools.feature.comboassist.resources.combo_history_source_manual
import com.layzen.bdotools.feature.comboassist.resources.combo_history_source_disabled
import com.layzen.bdotools.feature.comboassist.resources.combo_history_source_selecting
import com.layzen.bdotools.feature.comboassist.resources.combo_history_recognized
import com.layzen.bdotools.feature.comboassist.resources.combo_history_set_area
import com.layzen.bdotools.feature.comboassist.resources.combo_history_set_area_tooltip
import com.layzen.bdotools.feature.comboassist.resources.combo_history_edit_area
import com.layzen.bdotools.feature.comboassist.resources.combo_history_reset_area
import com.layzen.bdotools.feature.comboassist.resources.combo_history_reset_area_tooltip
import com.layzen.bdotools.uikit.components.ActionButton
import com.layzen.bdotools.uikit.components.ActionButtonState
import com.layzen.bdotools.uikit.components.DescriptionText
import com.layzen.bdotools.uikit.components.SectionHeader
import org.jetbrains.compose.resources.stringResource

/** Видимость истории по настройкам игры и выбор области, из которой читаются навыки. */
@Composable
internal fun HistoryTrackingSection(state: HistoryTrackingState, onEvent: (ComboEvent) -> Unit) {
    SectionHeader(stringResource(Res.string.combo_history_title))
    DescriptionText(stringResource(when (state.configuredVisible) {
        true -> Res.string.combo_history_visible
        false -> Res.string.combo_history_invisible
        null -> Res.string.combo_history_unknown
    }))
    DescriptionText(stringResource(when {
        state.selectionArea != null -> Res.string.combo_history_source_selecting
        state.manualArea != null -> Res.string.combo_history_source_manual
        state.enabled -> Res.string.combo_history_source_auto
        else -> Res.string.combo_history_source_disabled
    }))
    if (state.enabled && state.recognized) DescriptionText(stringResource(Res.string.combo_history_recognized))
    ActionButton(
        ActionButtonState.Neutral(
            stringResource(if (state.manualArea == null) Res.string.combo_history_set_area else Res.string.combo_history_edit_area),
            onClick = { onEvent(ComboEvent.SelectHistoryArea) },
            enabled = state.selectionArea == null,
            tooltip = stringResource(Res.string.combo_history_set_area_tooltip),
        ),
        Modifier.fillMaxWidth(),
    )
    if (state.manualArea != null) ActionButton(
        ActionButtonState.Neutral(
            stringResource(Res.string.combo_history_reset_area),
            onClick = { onEvent(ComboEvent.ResetHistoryArea) },
            enabled = state.selectionArea == null,
            tooltip = stringResource(Res.string.combo_history_reset_area_tooltip),
        ),
        Modifier.fillMaxWidth(),
    )
}
