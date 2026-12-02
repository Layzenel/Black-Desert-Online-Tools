package com.layzen.bdotools.changelog.presentation

import androidx.compose.runtime.Composable
import com.layzen.bdotools.resources.Res
import com.layzen.bdotools.resources.changelog_empty
import com.layzen.bdotools.resources.changelog_failed
import com.layzen.bdotools.resources.changelog_loading
import com.layzen.bdotools.uikit.components.BulletList
import com.layzen.bdotools.uikit.components.DescriptionText
import com.layzen.bdotools.uikit.components.LoadingRow
import com.layzen.bdotools.uikit.components.WarningText
import org.jetbrains.compose.resources.stringResource

/** Содержимое окна истории: загрузка, ошибка, записи или [fallbackNotes], когда записей нет. */
@Composable
internal fun ChangelogContent(state: ChangelogUiState, fallbackNotes: List<String>) {
    when (state) {
        ChangelogUiState.Loading -> LoadingRow(stringResource(Res.string.changelog_loading))
        ChangelogUiState.Failed ->
            if (fallbackNotes.isNotEmpty()) BulletList(fallbackNotes) else WarningText(stringResource(Res.string.changelog_failed))
        is ChangelogUiState.Loaded -> when {
            state.items.isNotEmpty() -> state.items.forEach { ChangelogEntryView(it) }
            fallbackNotes.isNotEmpty() -> BulletList(fallbackNotes)
            else -> DescriptionText(stringResource(Res.string.changelog_empty))
        }
    }
}
