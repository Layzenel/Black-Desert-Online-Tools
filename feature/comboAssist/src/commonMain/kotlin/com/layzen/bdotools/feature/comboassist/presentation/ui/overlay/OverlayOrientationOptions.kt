package com.layzen.bdotools.feature.comboassist.presentation.ui.overlay

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.layzen.bdotools.feature.comboassist.resources.Res
import com.layzen.bdotools.feature.comboassist.resources.combo_overlay_horizontal
import com.layzen.bdotools.feature.comboassist.resources.combo_overlay_vertical
import com.layzen.bdotools.uikit.components.OptionGroup
import org.jetbrains.compose.resources.stringResource

/** Прямой выбор положения схемы или окна перезарядок. */
@Composable
internal fun OverlayOrientationOptions(vertical: Boolean, onSelect: (Boolean) -> Unit, modifier: Modifier = Modifier) {
    OptionGroup(listOf(false, true), vertical, onSelect, {
        stringResource(if (it) Res.string.combo_overlay_vertical else Res.string.combo_overlay_horizontal)
    }, modifier)
}
