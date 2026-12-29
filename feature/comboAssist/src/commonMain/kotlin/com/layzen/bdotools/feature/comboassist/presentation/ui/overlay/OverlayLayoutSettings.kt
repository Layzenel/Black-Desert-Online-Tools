package com.layzen.bdotools.feature.comboassist.presentation.ui.overlay

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.layzen.bdotools.feature.comboassist.domain.settings.OverlaySettings
import com.layzen.bdotools.feature.comboassist.presentation.event.ComboEvent
import com.layzen.bdotools.feature.comboassist.resources.Res
import com.layzen.bdotools.feature.comboassist.resources.combo_panel_pool
import com.layzen.bdotools.feature.comboassist.resources.combo_panel_schema
import com.layzen.bdotools.feature.comboassist.resources.combo_schema_controls_short
import com.layzen.bdotools.feature.comboassist.resources.combo_schema_keys_short
import com.layzen.bdotools.feature.comboassist.resources.combo_schema_shields_short
import com.layzen.bdotools.feature.comboassist.resources.combo_overlay_show
import com.layzen.bdotools.feature.comboassist.resources.combo_pool_in_tracker
import com.layzen.bdotools.feature.comboassist.resources.combo_pool_in_tracker_hint
import com.layzen.bdotools.feature.comboassist.resources.combo_pool_show_hint
import com.layzen.bdotools.feature.comboassist.resources.combo_schema_show_hint
import com.layzen.bdotools.feature.comboassist.resources.combo_skill_overlay_controls_hint
import com.layzen.bdotools.feature.comboassist.resources.combo_skill_overlay_keys_hint
import com.layzen.bdotools.feature.comboassist.resources.combo_skill_overlay_shields_hint
import com.layzen.bdotools.uikit.components.SectionHeader
import com.layzen.bdotools.uikit.theme.AppTheme
import org.jetbrains.compose.resources.stringResource

/** У схемы и опциональных умений свои настройки отображения и ориентации. */
@Composable
internal fun OverlayLayoutSettings(settings: OverlaySettings, schemaVertical: Boolean?, onEvent: (ComboEvent) -> Unit) {
    SchemaSettings(settings, schemaVertical, onEvent)
    PoolSettings(settings, onEvent)
}

@Composable
private fun SchemaSettings(settings: OverlaySettings, schemaVertical: Boolean?, onEvent: (ComboEvent) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(AppTheme.dimens.spaceXs)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            SectionHeader(stringResource(Res.string.combo_panel_schema), modifier = Modifier.weight(1f))
            OverlayMenuToggle(settings.schemaShown, { onEvent(ComboEvent.ToggleSchema) },
                Res.string.combo_overlay_show, Res.string.combo_schema_show_hint)
        }
        if (settings.schemaShown) {
            if (schemaVertical != null) {
                OverlayOrientationOptions(schemaVertical, { onEvent(ComboEvent.SetSchemaVertical(it)) }, Modifier.fillMaxWidth())
            }
            SkillOverlayOptions(
                settings.schemaKeys, settings.schemaShields, settings.schemaControls,
                onKeys = { onEvent(ComboEvent.ToggleSchemaKeys) },
                onShields = { onEvent(ComboEvent.ToggleSchemaShields) },
                onControls = { onEvent(ComboEvent.ToggleSchemaControls) },
            )
        }
    }
}

@Composable
private fun PoolSettings(settings: OverlaySettings, onEvent: (ComboEvent) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(AppTheme.dimens.spaceXs)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            SectionHeader(stringResource(Res.string.combo_panel_pool), modifier = Modifier.weight(1f))
            OverlayMenuToggle(settings.poolShown, { onEvent(ComboEvent.SetPoolShown(it)) },
                Res.string.combo_overlay_show, Res.string.combo_pool_show_hint)
        }
        if (settings.poolShown) {
            if (!settings.poolInTracker) {
                OverlayOrientationOptions(settings.poolVertical, { onEvent(ComboEvent.SetPoolVertical(it)) }, Modifier.fillMaxWidth())
            }
            SkillOverlayOptions(
                settings.poolKeys, settings.poolShields, settings.poolControls,
                onKeys = { onEvent(ComboEvent.SetPoolKeys(it)) },
                onShields = { onEvent(ComboEvent.SetPoolShields(it)) },
                onControls = { onEvent(ComboEvent.SetPoolControls(it)) },
            ) {
                OverlayMenuToggle(settings.poolInTracker, { onEvent(ComboEvent.SetPoolInTracker(it)) },
                    Res.string.combo_pool_in_tracker, Res.string.combo_pool_in_tracker_hint)
            }
        }
    }
}

@Composable
private fun SkillOverlayOptions(
    keys: Boolean,
    shields: Boolean,
    controls: Boolean,
    onKeys: (Boolean) -> Unit,
    onShields: (Boolean) -> Unit,
    onControls: (Boolean) -> Unit,
    trailing: @Composable () -> Unit = {},
) {
    Row(horizontalArrangement = Arrangement.spacedBy(AppTheme.dimens.spaceS), verticalAlignment = Alignment.CenterVertically) {
        OverlayMenuToggle(keys, onKeys, Res.string.combo_schema_keys_short, Res.string.combo_skill_overlay_keys_hint)
        OverlayMenuToggle(shields, onShields, Res.string.combo_schema_shields_short, Res.string.combo_skill_overlay_shields_hint)
        OverlayMenuToggle(controls, onControls, Res.string.combo_schema_controls_short, Res.string.combo_skill_overlay_controls_hint)
        trailing()
    }
}
