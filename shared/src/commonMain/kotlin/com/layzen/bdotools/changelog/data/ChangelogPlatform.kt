package com.layzen.bdotools.changelog.data

/** Чью версию брать из записи `changelog.json`: у сайта и настольной версии разные счётчики сборок. */
internal enum class ChangelogPlatform {
    /** Поле `site` — номер сборки `deploy.yml`. */
    Site,

    /** Поле `desktop` — номер сборки `desktop.yml`. */
    Desktop,
}
