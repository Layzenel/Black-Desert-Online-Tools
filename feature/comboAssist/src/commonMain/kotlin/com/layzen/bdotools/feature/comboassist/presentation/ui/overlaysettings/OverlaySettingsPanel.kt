package com.layzen.bdotools.feature.comboassist.presentation.ui.overlaysettings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.layzen.bdotools.composable.overlay.ScaledOverlay
import com.layzen.bdotools.core.skill.domain.SkillDetails
import com.layzen.bdotools.feature.comboassist.presentation.event.ComboEvent
import com.layzen.bdotools.feature.comboassist.presentation.state.ComboState
import com.layzen.bdotools.feature.comboassist.presentation.ui.overlay.ComboOverlayContent
import com.layzen.bdotools.feature.comboassist.presentation.ui.overlay.OverlayOrientationOptions
import com.layzen.bdotools.feature.comboassist.presentation.ui.overlay.TrackingStatus
import com.layzen.bdotools.feature.comboassist.presentation.ui.overlay.PoolSkillTooltips
import com.layzen.bdotools.feature.comboassist.presentation.ui.overlay.SchemaOverlay
import com.layzen.bdotools.feature.comboassist.presentation.ui.overlay.TrackerNameToggle
import com.layzen.bdotools.feature.comboassist.presentation.ui.overlay.TrackerStyleOptions
import com.layzen.bdotools.feature.comboassist.presentation.ui.overlay.TrackerStylePreview
import com.layzen.bdotools.feature.comboassist.resources.Res
import com.layzen.bdotools.feature.comboassist.resources.combo_panel_schema
import com.layzen.bdotools.feature.comboassist.resources.combo_panel_tracker
import com.layzen.bdotools.uikit.components.SectionHeader
import com.layzen.bdotools.uikit.theme.AppTheme
import org.jetbrains.compose.resources.stringResource

/**
 * Настройка оверлея (только настольная версия): вид трекера и его предпросмотр, под ним — схема комбо и её
 * ориентация. Всё того же размера и непрозрачности, что поверх игры; умения в схеме жмутся кликом по иконке.
 */
@Composable
internal fun OverlaySettingsPanel(state: ComboState, onEvent: (ComboEvent) -> Unit, loadDetails: suspend (Int) -> SkillDetails?) {
    val combo = state.tracked ?: return
    val settings = state.settings
    Column(verticalArrangement = Arrangement.spacedBy(AppTheme.dimens.spaceM)) {
        SectionHeader(stringResource(Res.string.combo_panel_tracker))
        TrackingStatus(state.trackingMode, state.historyTracking, showRequirements = true)
        TrackerStyleOptions(combo.overlayStyle, { onEvent(ComboEvent.SetOverlayStyle(it)) },
            Modifier.widthIn(max = AppTheme.dimens.contentMaxWidth)) {
            TrackerStylePreview(it, state, loadDetails)
        }
        TrackerNameToggle(settings, onEvent)
        ScaledOverlay(settings.comboScale, settings.comboOpacity) {
            ComboOverlayContent(
                combo, state.overlay, state.skills, loadDetails, settings, state.rageTracked, tooltips = PoolSkillTooltips.InApp,
            )
        }
        SectionHeader(stringResource(Res.string.combo_panel_schema))
        OverlayOrientationOptions(combo.vertical, { onEvent(ComboEvent.SetSchemaVertical(it)) },
            Modifier.widthIn(max = AppTheme.dimens.contentMaxWidth))
        ScaledOverlay(settings.comboScale, settings.comboOpacity) {
            SchemaOverlay(combo, state.overlay, state.skills, loadDetails, onPress = { onEvent(ComboEvent.Press(it)) }, rage = state.rageTracked, keys = settings.schemaKeys, shields = settings.schemaShields, controls = settings.schemaControls)
        }
    }
}
