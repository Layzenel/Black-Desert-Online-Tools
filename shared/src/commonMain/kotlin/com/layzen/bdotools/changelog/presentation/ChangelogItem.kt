package com.layzen.bdotools.changelog.presentation

/**
 * Запись истории для окна: пункты уже на языке интерфейса.
 *
 * @property version номер версии этой платформы; `null` — у записи его нет, показывается только дата
 * @property date дата выхода в виде `ГГГГ-ММ-ДД`; формат для экрана — строка `changelog_date`
 */
internal data class ChangelogItem(
    val version: String?,
    val date: String,
    val notes: List<String>,
)
