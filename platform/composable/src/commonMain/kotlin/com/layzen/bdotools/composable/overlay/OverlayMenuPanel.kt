package com.layzen.bdotools.composable.overlay

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.layzen.bdotools.composable.resources.Res
import com.layzen.bdotools.composable.resources.overlay_panel_title
import com.layzen.bdotools.uikit.components.GameWindow
import com.layzen.bdotools.uikit.components.TabBar
import com.layzen.bdotools.uikit.components.WindowCloseButton
import com.layzen.bdotools.uikit.components.windowDecorationHeight
import com.layzen.bdotools.uikit.theme.AppTheme
import org.jetbrains.compose.resources.stringResource

/**
 * Меню оверлея: окно «BDO Tools оверлей» с вкладками всех фич ([tabs]: маршрут фичи и вкладка).
 * [dragModifier] — перетаскивание окна меню за шапку. То, что вкладка показывает рядом с меню
 * ([OverlayScope.aside]), уходит в [onAside]: его рисует отдельное окно, чтобы окно меню не менялось под курсором.
 */
@Composable
internal fun OverlayMenuPanel(
    tabs: List<Pair<String, OverlayTab>>,
    onOpenApp: (id: String) -> Unit,
    onClose: () -> Unit,
    dragModifier: Modifier,
    onAside: ((@Composable () -> Unit)?) -> Unit,
) {
    val keys = tabs.map(::tabPositionKey)
    var orderedKeys by remember(keys) {
        mutableStateOf(tabs.sortedBy { OverlayOptionsStore.loadInt(tabPositionKey(it), it.second.order) }.map(::tabPositionKey))
    }
    val ordered = orderedKeys.mapNotNull { key -> tabs.find { tabPositionKey(it) == key } }
    var selectedKey by remember { mutableStateOf(orderedKeys.first()) }
    val selected = ordered.find { tabPositionKey(it) == selectedKey } ?: ordered.first()
    val (id, tab) = selected
    val scope = object : OverlayScope {
        override fun openApp() {
            onOpenApp(id)
            onClose()
        }
        override fun aside(content: (@Composable () -> Unit)?) = onAside(content)
    }
    // место над окном под украшение темы: окно меню — отдельное окно ОС, за его краем ничего не рисуется
    GameWindow(
        stringResource(Res.string.overlay_panel_title),
        Modifier.padding(top = windowDecorationHeight()).width(OverlayDimens.panelWidth),
        titleBarModifier = dragModifier,
        actions = { WindowCloseButton(onClose) },
    ) {
        Column(Modifier.padding(AppTheme.dimens.spaceM), verticalArrangement = Arrangement.spacedBy(AppTheme.dimens.spaceM)) {
            TabBar(ordered, selected, { selectedKey = tabPositionKey(it) }, { stringResource(it.second.title) }, Modifier.fillMaxWidth(), fill = true,
                onMove = { moved, offset ->
                    val from = ordered.indexOf(moved)
                    val to = (from + offset).coerceIn(ordered.indices)
                    orderedKeys = orderedKeys.toMutableList().apply { add(to, removeAt(from)) }
                    orderedKeys.forEachIndexed { index, key -> OverlayOptionsStore.saveInt(key, index) }
                },
            )
            tab.content(scope)
        }
    }
}

private fun tabPositionKey(tab: Pair<String, OverlayTab>): String = "tabPosition-${tab.first}-${tab.second.order}"
