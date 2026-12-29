package com.layzen.bdotools.feature.comboassist.presentation.ui.overlay

import androidx.compose.runtime.Composable
import com.layzen.bdotools.uikit.components.ToggleSwitch
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

/** Переключатель с локализованной подсказкой у элемента. */
@Composable
internal fun OverlayMenuToggle(
    checked: Boolean,
    onChange: (Boolean) -> Unit,
    title: StringResource,
    hint: StringResource,
) {
    ToggleSwitch(checked, onChange, label = stringResource(title), description = stringResource(hint))
}
