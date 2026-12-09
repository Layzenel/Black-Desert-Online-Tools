package com.layzen.bdotools

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.layzen.bdotools.navigation.AppTabOrder
import com.layzen.bdotools.composable.overlay.isRunningAsAdmin
import com.layzen.bdotools.composable.overlay.OverlayOptions
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.layzen.bdotools.account.AccountPicker
import com.layzen.bdotools.account.AccountSwitcher
import com.layzen.bdotools.composable.game.GameProcessEnvironment
import com.layzen.bdotools.core.account.GameAccounts
import com.layzen.bdotools.core.account.accountsModule
import com.layzen.bdotools.core.language.AppLanguages
import com.layzen.bdotools.core.language.languageModule
import com.layzen.bdotools.core.handoff.HandoffTarget
import com.layzen.bdotools.core.handoff.ImageHandoff
import com.layzen.bdotools.core.handoff.handoffModule
import com.layzen.bdotools.core.theme.AppThemes
import com.layzen.bdotools.core.keyhint.keyHintModule
import com.layzen.bdotools.core.theme.themeModule
import com.layzen.bdotools.core.skill.skillCatalogModule
import com.layzen.bdotools.feature.portraitconstructor.di.portraitsModule
import com.layzen.bdotools.feature.portraitconstructor.presentation.ui.PortraitsRoute
import com.layzen.bdotools.feature.portraitconstructor.presentation.ui.preloadPortraitsStrings
import com.layzen.bdotools.feature.comboassist.di.comboModule
import com.layzen.bdotools.feature.gameinfo.di.gameInfoModule
import com.layzen.bdotools.feature.settings.di.settingsModule
import com.layzen.bdotools.feature.screenshoteditor.di.screenshotEditorModule
import com.layzen.bdotools.feature.screenshoteditor.presentation.ui.ScreenshotEditorRoute
import com.layzen.bdotools.feature.screenshoteditor.presentation.ui.preloadScreenshotEditorStrings
import com.layzen.bdotools.feature.settings.presentation.ui.SettingsRoute
import com.layzen.bdotools.feature.comboassist.presentation.ui.ComboRoute
import com.layzen.bdotools.navigation.openTab
import com.layzen.bdotools.feature.comboassist.presentation.ui.preloadComboStrings
import com.layzen.bdotools.feature.uieditor.di.slotsModule
import com.layzen.bdotools.feature.uieditor.presentation.ui.SlotsRoute
import com.layzen.bdotools.feature.uieditor.presentation.ui.preloadSlotsStrings
import com.layzen.bdotools.language.LanguageEnvironment
import com.layzen.bdotools.language.LanguageSwitcher
import com.layzen.bdotools.navigation.AppTab
import com.layzen.bdotools.navigation.Destination
import com.layzen.bdotools.navigation.PageTitle
import com.layzen.bdotools.navigation.PlatformNavigation
import com.layzen.bdotools.resources.Res
import com.layzen.bdotools.resources.app_title
import com.layzen.bdotools.resources.page_title
import com.layzen.bdotools.uikit.components.ToolbarButton
import com.layzen.bdotools.uikit.components.TopNavigation
import com.layzen.bdotools.resources.menu_settings
import com.layzen.bdotools.resources.settings_open
import com.layzen.bdotools.uikit.showcase.ComponentShowcase
import com.layzen.bdotools.uikit.theme.AppTheme
import com.layzen.bdotools.update.di.updateModule
import com.layzen.bdotools.changelog.di.changelogModule
import com.layzen.bdotools.update.presentation.AppUpdateBanner
import com.layzen.bdotools.update.presentation.AppVersionInfo
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.KoinApplication
import org.koin.compose.koinInject
import org.koin.dsl.koinConfiguration

/** Koin-модули: общий список аккаунтов, язык интерфейса, обновление, история версий и все фичи. Новая фича добавляет сюда свой модуль. */
private val featureModules = listOf(
    accountsModule,
    skillCatalogModule,
    languageModule,
    themeModule,
    handoffModule,
    keyHintModule,
    updateModule,
    changelogModule,
    portraitsModule,
    slotsModule,
    comboModule,
    gameInfoModule,
    settingsModule,
    screenshotEditorModule,
)

/** Корень сайта: Koin, тема, язык ([AppRoot]) и экран с верхней навигацией ([AppScreen]). */
@Composable
@Preview
fun App() {
    val backStack = remember { mutableStateListOf<Destination>(Destination.Tab(AppTab.Portraits)) }
    AppRoot(backStack) { AppScreen(backStack) }
}

/**
 * Koin, тема и язык вокруг [content]. Настольная версия кладёт сюда и окно программы, и окна поверх игры, и трей —
 * так у них общие Koin и язык, а окна поверх игры не зависят от того, видно ли окно программы.
 * [backStack] — стек вкладок; он и его связь с адресом страницы живут снаружи смены языка.
 */
@Composable
fun AppRoot(backStack: SnapshotStateList<Destination>, content: @Composable () -> Unit) {
    KoinApplication(configuration = koinConfiguration { modules(featureModules) }) {
        val theme by koinInject<AppThemes>().selected.collectAsState()
        val overlayBackground by OverlayOptions.backgroundStyle.collectAsState()
        AppTheme(windowTheme = theme, overlayBackgroundStyle = overlayBackground) {
            val languages = koinInject<AppLanguages>()
            val language by languages.selected.collectAsState()
            // смена языка не возвращает на первую вкладку и не сбивает адрес
            PlatformNavigation(backStack)
            GameProcessEnvironment {
                LanguageEnvironment(language) { content() }
            }
        }
    }
}

/** Экран программы: верхняя навигация и открытая вкладка из [backStack]. */
@Composable
fun AppScreen(backStack: SnapshotStateList<Destination>) {
    AppContent(backStack, koinInject())
}

@Composable
private fun AppContent(backStack: SnapshotStateList<Destination>, languages: AppLanguages) {
    val language by languages.selected.collectAsState()
    val current = backStack.last()
    val accounts = koinInject<GameAccounts>()
    val accountsState by accounts.state.collectAsState()
    val selectedAccount = accountsState.selected
    val appTitle = stringResource(Res.string.app_title)
    val tabTitle = (current as? Destination.Tab)?.let { stringResource(it.tab.title).replace('\n', ' ') }
    PageTitle(tabTitle?.let { stringResource(Res.string.page_title, it, appTitle) } ?: appTitle)
    // Строки фич грузятся при первом показе; заранее — чтобы вкладка не мелькала пустыми кнопками
    LaunchedEffect(language) {
        preloadPortraitsStrings()
        preloadSlotsStrings()
        preloadComboStrings()
        preloadScreenshotEditorStrings()
    }

    HandoffNavigation(backStack)
    val runningAsAdmin = remember { isRunningAsAdmin() }
    var tabs by remember {
        val saved = AppTabOrder.load()
        mutableStateOf(AppTab.available.sortedBy { tab -> saved.indexOf(tab.route).takeIf { it >= 0 } ?: (saved.size + tab.ordinal) })
    }
    Column(Modifier.fillMaxSize().background(AppTheme.colors.backgroundDeep)) {
        TopNavigation(
            tabs = tabs,
            selected = (current as? Destination.Tab)?.tab,
            onSelect = { tab ->
                backStack.openTab(tab)
            },
            label = { stringResource(it.title) },
            icon = { painterResource(it.icon) },
            title = stringResource(Res.string.app_title),
            onMove = { moved, offset ->
                val from = tabs.indexOf(moved)
                val to = (from + offset).coerceIn(tabs.indices)
                tabs = tabs.toMutableList().apply { add(to, removeAt(from)) }
                AppTabOrder.save(tabs.map { it.route })
            },
            titleIcon = if (runningAsAdmin) { { AdminBadge() } } else null,
            trailing = {
                if (accountsState.accounts.size > 1 && selectedAccount != null) {
                    AccountSwitcher(selectedAccount, accountsState.accounts, accounts::select, accounts::readPortrait)
                }
                LanguageSwitcher(language, languages::select)
                AppVersionInfo()
                ToolbarButton(
                    painterResource(Res.drawable.menu_settings),
                    stringResource(Res.string.settings_open),
                    onClick = { if (current != Destination.Settings) backStack.add(Destination.Settings) },
                    selected = current == Destination.Settings,
                )
            },
        )
        if (accountsState.needsChoice) {
            AccountPicker(accountsState.accounts, accounts::select, accounts::readPortrait)
        }
        AppUpdateBanner()
        Box(Modifier.weight(1f)) {
            when (current) {
                Destination.Showcase -> ComponentShowcase()
                Destination.Settings -> SettingsRoute()
                is Destination.Tab -> Box(
                    Modifier
                        .fillMaxSize()
                        .then(
                            if (current.tab.fillsScreen) Modifier
                            else Modifier.verticalScroll(rememberScrollState()).padding(AppTheme.dimens.spaceXl),
                        ),
                    contentAlignment = Alignment.TopCenter,
                ) {
                    TabContent(current.tab)
                }
            }
            DisclaimerFooter(Modifier.align(Alignment.BottomCenter))
        }
    }
}

@Composable
private fun TabContent(tab: AppTab) {
    when (tab) {
        AppTab.Portraits -> PortraitsRoute()
        AppTab.Slots -> SlotsRoute()
        AppTab.Combo -> ComboRoute()
        AppTab.Screenshots -> ScreenshotEditorRoute()
    }
}

/** Картинку передали из одной тулзы в другую — открываем вкладку получателя, он заберёт её сам. */
@Composable
private fun HandoffNavigation(backStack: SnapshotStateList<Destination>) {
    val handoff = koinInject<ImageHandoff>()
    LaunchedEffect(handoff) {
        handoff.sent.collect { target ->
            backStack.openTab(
                when (target) {
                    HandoffTarget.PortraitBackground -> AppTab.Portraits
                },
            )
        }
    }
}
