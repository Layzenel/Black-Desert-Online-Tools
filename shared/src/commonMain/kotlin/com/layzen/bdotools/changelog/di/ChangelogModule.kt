package com.layzen.bdotools.changelog.di

import com.layzen.bdotools.changelog.data.ChangelogRepositoryImpl
import com.layzen.bdotools.changelog.data.createChangelogSource
import com.layzen.bdotools.changelog.domain.ChangelogInteractor
import com.layzen.bdotools.changelog.domain.ChangelogRepository
import com.layzen.bdotools.changelog.presentation.ChangelogViewModel
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

/** Koin-модуль истории версий: источник своей платформы, репозиторий, интерактор и ViewModel. */
internal val changelogModule = module {
    single<ChangelogRepository> { ChangelogRepositoryImpl(createChangelogSource()) }
    factoryOf(::ChangelogInteractor)
    viewModelOf(::ChangelogViewModel)
}
