package com.layzen.bdotools.changelog.presentation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.layzen.bdotools.resources.Res
import com.layzen.bdotools.resources.changelog_history
import com.layzen.bdotools.resources.menu_history
import com.layzen.bdotools.uikit.components.ToolbarButton
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/** Кнопка-часы рядом с версией: открывает окно «История версий» со всеми изменениями. */
@Composable
internal fun VersionHistoryButton() {
    var open by remember { mutableStateOf(false) }
    val title = stringResource(Res.string.changelog_history)
    ToolbarButton(painterResource(Res.drawable.menu_history), title, onClick = { open = true })
    if (open) ChangelogDialog(title, since = null, onClose = { open = false })
}
