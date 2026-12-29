package com.layzen.bdotools.feature.comboassist.presentation.ui.overlay

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.layzen.bdotools.feature.comboassist.domain.combo.OverlayStyle
import com.layzen.bdotools.uikit.components.HoverTooltip
import com.layzen.bdotools.uikit.components.OptionButton
import com.layzen.bdotools.uikit.theme.AppTheme
import org.jetbrains.compose.resources.stringResource

/** Выбор вида трекера с [preview] под кнопкой или над ней у нижнего края окна. */
@Composable
internal fun TrackerStyleOptions(
    selected: OverlayStyle,
    onSelect: (OverlayStyle) -> Unit,
    modifier: Modifier = Modifier,
    preview: @Composable (OverlayStyle) -> Unit,
) {
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(AppTheme.dimens.spaceS)) {
        OverlayStyle.entries.forEach { style ->
            HoverTooltip(tooltip = { preview(style) }, modifier = Modifier.weight(1f), framed = false, padded = false) {
                OptionButton(stringResource(style.title), style == selected, { onSelect(style) }, Modifier.fillMaxWidth())
            }
        }
    }
}
