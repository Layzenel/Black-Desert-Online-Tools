package com.layzen.bdotools.feature.comboassist.presentation.ui.overlay

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.layzen.bdotools.feature.comboassist.resources.Res
import com.layzen.bdotools.feature.comboassist.resources.combo_history_area_cancel
import com.layzen.bdotools.feature.comboassist.resources.combo_history_area_cancel_tooltip
import com.layzen.bdotools.feature.comboassist.resources.combo_history_area_confirm
import com.layzen.bdotools.feature.comboassist.resources.combo_history_area_confirm_tooltip
import com.layzen.bdotools.feature.comboassist.resources.combo_history_area_hint
import com.layzen.bdotools.feature.comboassist.resources.menu_cancel
import com.layzen.bdotools.feature.comboassist.resources.menu_confirm
import com.layzen.bdotools.uikit.components.ActionButton
import com.layzen.bdotools.uikit.components.ActionButtonState
import com.layzen.bdotools.uikit.components.DescriptionText
import com.layzen.bdotools.uikit.components.TooltipPanel
import com.layzen.bdotools.uikit.theme.AppTheme
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/** Подсказка и кнопки находятся вне перетаскиваемой области и не меняют её координаты. */
@Composable
internal fun HistoryAreaActions(onConfirm: () -> Unit, onCancel: () -> Unit) {
    val cancelTitle = stringResource(Res.string.combo_history_area_cancel)
    val confirmTitle = stringResource(Res.string.combo_history_area_confirm)
    TooltipPanel {
        Column(
            Modifier.widthIn(max = HistoryAreaDimens.actionsMaxWidth),
            verticalArrangement = Arrangement.spacedBy(AppTheme.dimens.spaceS),
        ) {
            DescriptionText(stringResource(Res.string.combo_history_area_hint))
            Row(Modifier.align(Alignment.End), horizontalArrangement = Arrangement.spacedBy(AppTheme.dimens.spaceXs)) {
                ActionButton(ActionButtonState.Neutral(
                    text = "", icon = painterResource(Res.drawable.menu_cancel), onClick = onCancel,
                    tooltip = stringResource(Res.string.combo_history_area_cancel_tooltip),
                ), Modifier.semantics { contentDescription = cancelTitle })
                ActionButton(ActionButtonState.Positive(
                    text = "", icon = painterResource(Res.drawable.menu_confirm), onClick = onConfirm,
                    tooltip = stringResource(Res.string.combo_history_area_confirm_tooltip),
                ), Modifier.semantics { contentDescription = confirmTitle })
            }
        }
    }
}
