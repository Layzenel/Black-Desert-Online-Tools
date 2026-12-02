package com.layzen.bdotools.changelog.data

import com.layzen.bdotools.changelog.domain.ChangelogEntry
import com.layzen.bdotools.changelog.domain.ChangelogRepository

/** История версий из `changelog.json` сайта, который читает [source]. */
internal class ChangelogRepositoryImpl(private val source: ChangelogSource) : ChangelogRepository {

    override suspend fun history(): List<ChangelogEntry>? =
        source.text()?.let { ChangelogJson.parse(it, source.platform) }
}
