package com.layzen.bdotools.changelog.data

import com.layzen.bdotools.changelog.domain.ChangelogEntry
import com.layzen.bdotools.update.domain.AppVersion
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/** Файл истории: записи, новые сверху. Формат пишет `.github/scripts/changelog.mjs`. */
@Serializable
private class ChangelogFileDto(val entries: List<EntryDto> = emptyList())

/** Запись: дата, версии сайта и программы, пункты по языкам. */
@Serializable
private class EntryDto(
    val date: String = "",
    val site: String? = null,
    val desktop: String? = null,
    val notes: Map<String, List<String>> = emptyMap(),
)

private val json = Json { ignoreUnknownKeys = true }

/** Разбор `changelog.json` в записи [ChangelogEntry] одной платформы. */
internal object ChangelogJson {

    /** Записи с версией [platform] или `null`, если текст не разобрался. */
    fun parse(text: String, platform: ChangelogPlatform): List<ChangelogEntry>? =
        runCatching { json.decodeFromString<ChangelogFileDto>(text) }.getOrNull()?.entries?.map { entry ->
            val version = when (platform) {
                ChangelogPlatform.Site -> entry.site
                ChangelogPlatform.Desktop -> entry.desktop
            }
            ChangelogEntry(version?.let(AppVersion::parse), entry.date, entry.notes)
        }
}
