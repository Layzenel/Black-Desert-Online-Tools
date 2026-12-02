package com.layzen.bdotools.changelog.data

/**
 * Файл `changelog.json`, который `deploy.yml` кладёт рядом с `index.html` сайта: сайт читает его со своего
 * адреса, настольная версия — с адреса сайта.
 */
internal interface ChangelogSource {

    /** Платформа, чья версия нужна из записей. */
    val platform: ChangelogPlatform

    /** Текст файла или `null`, если он не скачался. */
    suspend fun text(): String?
}

/** Источник истории версий своей платформы. */
internal expect fun createChangelogSource(): ChangelogSource
