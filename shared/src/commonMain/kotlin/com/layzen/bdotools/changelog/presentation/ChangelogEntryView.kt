package com.layzen.bdotools.changelog.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.layzen.bdotools.resources.Res
import com.layzen.bdotools.resources.changelog_date
import com.layzen.bdotools.resources.changelog_entry_version
import com.layzen.bdotools.uikit.components.BulletList
import com.layzen.bdotools.uikit.theme.AppTheme
import org.jetbrains.compose.resources.stringResource

/** Одна запись истории: «Версия … — дата» и пункты изменений. */
@Composable
internal fun ChangelogEntryView(item: ChangelogItem) {
    Column(verticalArrangement = Arrangement.spacedBy(AppTheme.dimens.spaceXs)) {
        val date = formatDate(item.date)
        Text(
            item.version?.let { stringResource(Res.string.changelog_entry_version, it, date) } ?: date,
            style = AppTheme.typography.sectionTitle,
            color = AppTheme.colors.textBeige,
        )
        BulletList(item.notes)
    }
}

/** Дата `ГГГГ-ММ-ДД` в формате языка интерфейса; непохожая на неё строка — как есть. */
@Composable
private fun formatDate(date: String): String {
    val parts = date.split('-')
    if (parts.size != 3) return date
    return stringResource(Res.string.changelog_date, parts[0], parts[1], parts[2])
}
