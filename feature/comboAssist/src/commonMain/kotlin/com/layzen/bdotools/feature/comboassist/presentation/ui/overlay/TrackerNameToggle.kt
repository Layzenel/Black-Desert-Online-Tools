package com.layzen.bdotools.feature.comboassist.presentation.ui.overlay

import androidx.compose.runtime.Composable
import com.layzen.bdotools.feature.comboassist.domain.settings.OverlaySettings
import com.layzen.bdotools.feature.comboassist.presentation.event.ComboEvent
import com.layzen.bdotools.feature.comboassist.resources.Res
import com.layzen.bdotools.feature.comboassist.resources.combo_tracker_skill_name
import com.layzen.bdotools.feature.comboassist.resources.combo_tracker_skill_name_hint

/** Переключатель названия текущего умения в настройках трекера. */
@Composable
internal fun TrackerNameToggle(settings: OverlaySettings, onEvent: (ComboEvent) -> Unit) {
    OverlayMenuToggle(settings.trackerSkillName, { onEvent(ComboEvent.SetTrackerSkillName(it)) },
        Res.string.combo_tracker_skill_name, Res.string.combo_tracker_skill_name_hint)
}
