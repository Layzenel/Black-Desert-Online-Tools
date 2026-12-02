package com.layzen.bdotools.changelog.presentation

/** Что показывает окно истории версий. */
internal sealed interface ChangelogUiState {
    /** История скачивается. */
    data object Loading : ChangelogUiState

    /** История не скачалась или не разобралась. */
    data object Failed : ChangelogUiState

    /** Записи, новые сверху; пустой список — изменений нет. */
    data class Loaded(val items: List<ChangelogItem>) : ChangelogUiState
}
