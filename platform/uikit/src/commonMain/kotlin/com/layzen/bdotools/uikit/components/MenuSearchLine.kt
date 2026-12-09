package com.layzen.bdotools.uikit.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import com.layzen.bdotools.uikit.theme.AppTheme

/** Закреплённое поле поиска списка, сразу получающее фокус при открытии. */
@Composable
internal fun MenuSearchLine(query: String, placeholder: String, modifier: Modifier, onQueryChange: (String) -> Unit) {
    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) { focus.requestFocus() }
    Box(modifier.menuPanel().padding(AppTheme.dimens.spaceXs)) {
        InputField(query, onQueryChange, Modifier.fillMaxWidth().focusRequester(focus), placeholder = placeholder)
    }
}
