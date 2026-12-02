package com.layzen.bdotools.changelog.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.layzen.bdotools.changelog.domain.ChangelogEntry
import com.layzen.bdotools.changelog.domain.ChangelogInteractor
import com.layzen.bdotools.core.language.AppLanguages
import com.layzen.bdotools.update.domain.AppVersion
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * История версий для окон «История версий» и «Что нового»: скачивает её при каждом открытии окна ([load]),
 * чтобы после выхода версии видеть её изменения, и показывает пункты на текущем языке [languages].
 */
internal class ChangelogViewModel(
    private val interactor: ChangelogInteractor,
    private val languages: AppLanguages,
) : ViewModel() {

    /** Итог загрузки: `null` — идёт загрузка, `Download(null)` — не скачалась. */
    private val loaded = MutableStateFlow<Download?>(null)
    private var loading: Job? = null

    /** Состояние окна; при смене языка пункты сами переключаются на него. */
    val state: StateFlow<ChangelogUiState> = combine(loaded, languages.selected) { download, language ->
        val entries = download?.entries
        when {
            download == null -> ChangelogUiState.Loading
            entries == null -> ChangelogUiState.Failed
            else -> ChangelogUiState.Loaded(
                entries.map { ChangelogItem(it.version?.toString(), it.date, it.notesIn(language.tag)) },
            )
        }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, ChangelogUiState.Loading)

    /** Скачивает записи новее [since] (`null` — всю историю) заново. */
    fun load(since: AppVersion?) {
        loading?.cancel()
        loaded.value = null
        loading = viewModelScope.launch {
            loaded.value = Download(interactor.since(since))
        }
    }

    /** Скачанные записи; `null` — не скачались. */
    private class Download(val entries: List<ChangelogEntry>?)
}
