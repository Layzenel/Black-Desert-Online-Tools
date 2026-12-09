package com.layzen.bdotools.feature.comboassist.presentation.ui.sidebar

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.layzen.bdotools.feature.comboassist.resources.Res
import com.layzen.bdotools.feature.comboassist.resources.combo_search_start_keys
import com.layzen.bdotools.feature.comboassist.resources.menu_keyboard
import com.layzen.bdotools.uikit.components.InputField
import com.layzen.bdotools.uikit.components.IconAction
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/** Поиск с ручным вводом и записью команды клавиатурой и мышью. */
@Composable
internal fun SkillSearchControls(query: String, onQueryChange: (String) -> Unit, placeholder: String, onStartRecording: () -> Unit) {
    InputField(
        query, onQueryChange, Modifier.fillMaxWidth(), placeholder = placeholder,
        leading = {
            IconAction(
                icon = painterResource(Res.drawable.menu_keyboard),
                description = stringResource(Res.string.combo_search_start_keys),
                onClick = onStartRecording,
            )
        },
    )
}
