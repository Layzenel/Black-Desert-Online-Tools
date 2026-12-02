package com.layzen.bdotools.changelog.domain

import com.layzen.bdotools.core.language.AppLanguage
import com.layzen.bdotools.update.domain.AppVersion

/**
 * Запись истории версий: изменения одного влитого PR.
 *
 * @property version версия этой платформы, в которой вышли изменения; `null` — сборки этой платформы
 * тогда не было (настольная версия появилась позже сайта)
 * @property date дата выхода в виде `ГГГГ-ММ-ДД`
 * @property notes пункты по кодам языка интерфейса ([AppLanguage.tag])
 */
data class ChangelogEntry(
    val version: AppVersion?,
    val date: String,
    val notes: Map<String, List<String>>,
) {
    /** Пункты на языке [tag]; без перевода — на [AppLanguage.Fallback], затем на любом из языков. */
    fun notesIn(tag: String): List<String> =
        listOf(tag, AppLanguage.Fallback.tag).firstNotNullOfOrNull { notes[it]?.ifEmpty { null } }
            ?: notes.values.firstOrNull { it.isNotEmpty() }.orEmpty()
}
