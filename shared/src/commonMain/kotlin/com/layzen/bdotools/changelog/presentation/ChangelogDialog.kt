package com.layzen.bdotools.changelog.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.layzen.bdotools.uikit.components.ModalWindow
import com.layzen.bdotools.uikit.components.verticalScrollbar
import com.layzen.bdotools.uikit.theme.AppTheme
import com.layzen.bdotools.update.domain.AppVersion
import org.koin.compose.viewmodel.koinViewModel

/**
 * Окно со списком изменений: вся история при [since] `== null` или «Что нового» — записи новее [since].
 * Историю скачивает при каждом открытии.
 *
 * @param fallbackNotes что показать, если история не скачалась или записей в ней нет (заголовки PR из
 * `update.txt` в настольной версии)
 * @param footer кнопки окна; без них окно закрывается только крестиком
 */
@Composable
internal fun ChangelogDialog(
    title: String,
    since: AppVersion?,
    onClose: () -> Unit,
    fallbackNotes: List<String> = emptyList(),
    footer: (@Composable RowScope.() -> Unit)? = null,
) {
    val viewModel = koinViewModel<ChangelogViewModel>()
    LaunchedEffect(since) { viewModel.load(since) }
    val state by viewModel.state.collectAsStateWithLifecycle()
    ModalWindow(title, onClose, Modifier.width(ChangelogDimens.dialogWidth), footer = footer) {
        val scroll = rememberScrollState()
        Column(
            Modifier
                .heightIn(max = ChangelogDimens.listMaxHeight)
                .verticalScrollbar(scroll)
                .verticalScroll(scroll)
                .padding(AppTheme.dimens.spaceL),
            verticalArrangement = Arrangement.spacedBy(AppTheme.dimens.spaceL),
        ) {
            ChangelogContent(state, fallbackNotes)
        }
    }
}
