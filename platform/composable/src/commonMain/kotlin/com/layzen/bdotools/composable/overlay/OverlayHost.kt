package com.layzen.bdotools.composable.overlay

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.layzen.bdotools.composable.resources.Res
import com.layzen.bdotools.composable.resources.overlay_tab_settings
import com.layzen.bdotools.composable.resources.overlay_tab_display

/** Место общей вкладки «Настройки»: первой, левее вкладок фич. */
private const val SETTINGS_ORDER = Int.MIN_VALUE

/**
 * Всё поверх игры в настольной версии: окна фич из [contributions], кнопка меню оверлея и само меню с их вкладками
 * (кнопка и меню — отдельные окна, каждое двигается само).
 * Пункты [OverlayContribution.settings] всех фич собираются в одну вкладку «Настройки» — первую.
 * Ставится в корень приложения рядом с окном программы, а не внутри него: свёрнутое в трей окно не перерисовывается.
 * [onOpenApp] — развернуть программу на вкладке с маршрутом из [OverlayContribution.id].
 */
@Composable
fun OverlayHost(contributions: List<OverlayContribution>, onOpenApp: (id: String) -> Unit) {
    val enabled by OverlayOptions.enabled.collectAsState()
    val resets by OverlayOptions.resets.collectAsState()
    // выключенный оверлей не рисуется совсем; сброс мест пересоздаёт окна — они встают на места по умолчанию
    if (enabled) key(resets) { OverlayWindows(contributions, onOpenApp) }
}

/** Окна фич, кнопка и меню оверлея — см. [OverlayHost]. */
@Composable
private fun OverlayWindows(contributions: List<OverlayContribution>, onOpenApp: (id: String) -> Unit) {
    contributions.forEach { contribution -> contribution.windows { onOpenApp(contribution.id) } }
    val settings = contributions.filter { it.settings != null }
    val settingsTab = settings.firstOrNull()?.let { first ->
        // общие настройки оверлея — те же, что в «Настройки → Оверлей» программы, — первыми, за ними пункты фич
        first.id to OverlayTab(SETTINGS_ORDER, Res.string.overlay_tab_settings) { OverlayOptionsPanel(showSwitch = false); settings.forEach { it.settings?.invoke() } }
    }
    val display = contributions.filter { it.display != null }
    val displayTab = display.firstOrNull()?.let { first ->
        first.id to OverlayTab(SETTINGS_ORDER + 1, Res.string.overlay_tab_display) { display.forEach { it.display?.invoke() } }
    }
    val tabs = (listOfNotNull(settingsTab, displayTab) + contributions.flatMap { contribution -> contribution.tabs.map { contribution.id to it } })
        .sortedBy { it.second.order }
    if (tabs.isEmpty()) return
    var open by remember { mutableStateOf(false) }
    // то, что вкладка показывает рядом с меню (схема комбо под курсором)
    var aside by remember { mutableStateOf<(@Composable () -> Unit)?>(null) }
    OverlayMenuWindow(open) { dragModifier, gameElevated -> OverlayMenuButton(open, { open = it }, dragModifier, gameElevated) }
    OverlayPanelWindow(open, aside.takeIf { open }) { dragModifier ->
        if (open) OverlayMenuPanel(tabs, onOpenApp, onClose = { open = false }, dragModifier, onAside = { aside = it })
    }
}
