package com.layzen.bdotools.changelog.domain

import com.layzen.bdotools.update.domain.AppVersion

/** Сценарии истории версий: вся история и изменения, которых ещё нет в запущенной версии. */
class ChangelogInteractor(private val repository: ChangelogRepository) {

    /**
     * Записи новее [version], новые сверху; при `version == null` — вся история. Записи без версии этой
     * платформы старше любой её версии и в «новое» не попадают. `null` — история не скачалась.
     */
    suspend fun since(version: AppVersion?): List<ChangelogEntry>? {
        val history = repository.history() ?: return null
        if (version == null) return history
        return history.filter { entry -> entry.version?.let { it > version } ?: false }
    }
}
