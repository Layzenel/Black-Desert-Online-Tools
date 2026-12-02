package com.layzen.bdotools.changelog.domain

/** История версий, которую CI собирает из описаний влитых PR (скилл `whats-new`). */
interface ChangelogRepository {

    /** Все записи, новые сверху, или `null`, если история не скачалась или не разобралась. */
    suspend fun history(): List<ChangelogEntry>?
}
