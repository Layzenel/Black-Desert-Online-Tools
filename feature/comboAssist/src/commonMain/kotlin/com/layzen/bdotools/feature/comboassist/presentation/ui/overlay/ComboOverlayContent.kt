package com.layzen.bdotools.feature.comboassist.presentation.ui.overlay

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.text.style.TextAlign
import com.layzen.bdotools.core.skill.domain.SkillDetails
import com.layzen.bdotools.feature.comboassist.domain.combo.Combo
import com.layzen.bdotools.feature.comboassist.domain.history.HistoryTrackingState
import com.layzen.bdotools.feature.comboassist.domain.settings.OverlaySettings
import com.layzen.bdotools.feature.comboassist.presentation.state.OverlayState
import com.layzen.bdotools.feature.comboassist.presentation.state.SkillItem
import com.layzen.bdotools.feature.comboassist.presentation.ui.ComboDimens
import com.layzen.bdotools.feature.comboassist.resources.Res
import com.layzen.bdotools.feature.comboassist.resources.combo_tracker_no_step
import com.layzen.bdotools.uikit.theme.AppTheme
import org.jetbrains.compose.resources.stringResource

/** Оба режима и статус распознавания занимают одну область. Встроенный пул добавляет ряды снизу. */
@Composable
internal fun ComboOverlayContent(
    combo: Combo,
    overlay: OverlayState,
    skills: Map<Int, SkillItem>,
    loadDetails: suspend (Int) -> SkillDetails?,
    settings: OverlaySettings,
    rage: Boolean = false,
    tracking: HistoryTrackingState = HistoryTrackingState.Ready,
    tooltips: PoolSkillTooltips = PoolSkillTooltips.None,
) {
    val dimens = AppTheme.dimens
    val trackerSize = ComboDimens.trackerSize(combo.overlayStyle, settings.trackerSkillName)
    val panelInset = if (rage) dimens.tooltipFrameGap + dimens.spaceXs else dimens.borderWidth
    val trackerHeight = trackerSize.height - (panelInset + dimens.spaceXs) * 2
    Box(Modifier.width(trackerSize.width).clipToBounds(), propagateMinConstraints = true) {
        OverlayPanel(rage) {
            Column(
                Modifier.fillMaxWidth().padding(dimens.spaceXs),
                verticalArrangement = Arrangement.spacedBy(dimens.spaceXs),
            ) {
                Box(Modifier.fillMaxWidth().height(trackerHeight), contentAlignment = Alignment.Center) {
                    when {
                        tracking != HistoryTrackingState.Ready -> TrackingStatus(settings.trackingMode, tracking)
                        overlay.next == null -> Text(
                            stringResource(Res.string.combo_tracker_no_step),
                            color = AppTheme.colors.textMuted,
                            style = AppTheme.typography.caption,
                            textAlign = TextAlign.Center,
                        )
                        else -> TrackerSteps(combo, overlay, skills, loadDetails, settings.trackerSkillName)
                    }
                }
                if (settings.poolShown && settings.poolInTracker && combo.pool.isNotEmpty()) {
                    val cooldowns = overlay.cooldownLeft.takeIf { tracking == HistoryTrackingState.Ready }
                    TrackerSkillPool(combo.pool, cooldowns, skills, settings, loadDetails, tooltips)
                }
            }
        }
    }
}
