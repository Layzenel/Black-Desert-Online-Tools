package com.layzen.bdotools.update.presentation

import androidx.compose.runtime.Composable
import com.layzen.bdotools.changelog.presentation.ChangelogDialog
import com.layzen.bdotools.resources.Res
import com.layzen.bdotools.resources.update_install
import com.layzen.bdotools.resources.update_install_tooltip
import com.layzen.bdotools.resources.update_later
import com.layzen.bdotools.resources.update_later_tooltip
import com.layzen.bdotools.resources.update_notes_title
import com.layzen.bdotools.uikit.components.ActionButton
import com.layzen.bdotools.uikit.components.ActionButtonState
import com.layzen.bdotools.update.domain.AppVersion
import com.layzen.bdotools.update.domain.UpdateInfo
import org.jetbrains.compose.resources.stringResource

/**
 * Предложение обновиться: изменения всех версий новее запущенной [current] из истории версий, «Позже» и
 * «Обновить». Если история не скачалась — заголовки влитых PR из `update.txt`.
 */
@Composable
internal fun UpdateNotesDialog(info: UpdateInfo, current: AppVersion?, onClose: () -> Unit, onInstall: () -> Unit) {
    ChangelogDialog(
        title = stringResource(Res.string.update_notes_title, info.version.toString()),
        since = current,
        onClose = onClose,
        fallbackNotes = info.notes,
        footer = {
            ActionButton(ActionButtonState.Neutral(stringResource(Res.string.update_later), onClick = onClose, tooltip = stringResource(Res.string.update_later_tooltip)))
            ActionButton(ActionButtonState.Positive(stringResource(Res.string.update_install), onClick = onInstall, tooltip = stringResource(Res.string.update_install_tooltip)))
        },
    )
}
