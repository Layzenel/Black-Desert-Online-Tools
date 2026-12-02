package com.layzen.bdotools.update.presentation

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.layzen.bdotools.changelog.presentation.ChangelogDialog
import com.layzen.bdotools.resources.Res
import com.layzen.bdotools.resources.update_later
import com.layzen.bdotools.resources.update_later_tooltip
import com.layzen.bdotools.resources.update_notes_title
import com.layzen.bdotools.resources.web_update_notes
import com.layzen.bdotools.resources.web_update_notes_tooltip
import com.layzen.bdotools.resources.web_update_available
import com.layzen.bdotools.resources.web_update_reload
import com.layzen.bdotools.resources.web_update_reload_tooltip
import com.layzen.bdotools.uikit.components.ActionButton
import com.layzen.bdotools.uikit.components.ActionButtonState
import com.layzen.bdotools.uikit.theme.AppTheme
import com.layzen.bdotools.update.domain.AppVersion
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

/** Плашка «вышла новая версия сайта» с кнопками «Что нового», «Позже» и «Обновить страницу». */
@Composable
internal actual fun AppUpdateBanner() {
    val viewModel = koinViewModel<WebUpdateViewModel>()
    val newVersion by viewModel.newVersion.collectAsStateWithLifecycle()
    val version = newVersion ?: return
    var notesOpen by remember { mutableStateOf(false) }
    UpdateBannerRow {
        Text(
            stringResource(Res.string.web_update_available, version),
            Modifier.weight(1f),
            style = AppTheme.typography.bodyBold,
            color = AppTheme.colors.accentGold,
        )
        ActionButton(ActionButtonState.Neutral(stringResource(Res.string.web_update_notes), onClick = { notesOpen = true }, tooltip = stringResource(Res.string.web_update_notes_tooltip)))
        ActionButton(ActionButtonState.Neutral(stringResource(Res.string.update_later), onClick = viewModel::postpone, tooltip = stringResource(Res.string.update_later_tooltip)))
        ActionButton(ActionButtonState.Positive(stringResource(Res.string.web_update_reload), onClick = ::reloadPage, tooltip = stringResource(Res.string.web_update_reload_tooltip)))
    }
    if (notesOpen) {
        ChangelogDialog(
            stringResource(Res.string.update_notes_title, version),
            since = viewModel.ownVersion?.let(AppVersion::parse),
            onClose = { notesOpen = false },
        )
    }
}
