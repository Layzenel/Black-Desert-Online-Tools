package com.layzen.bdotools.uikit.components

import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import com.layzen.bdotools.uikit.theme.AppTheme
import kotlinx.coroutines.delay

/**
 * Меню под элементом по наведению курсора, как у [ToolbarDropdownButton]: пока курсор над элементом [content] или над
 * меню, под элементом открыта панель с пунктами [items] (обычно [ActionMenuItem]), не уже самого элемента.
 * [enabled] = `false` — меню не открывается (элемент в другом режиме). [onOpen] — меню только что открылось
 * (обновить то, от чего зависят пункты). Меню не перехватывает фокус.
 */
@Composable
fun HoverMenuBox(
    items: @Composable ColumnScope.() -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onOpen: () -> Unit = {},
    content: @Composable () -> Unit,
) {
    val anchorHover = remember { MutableInteractionSource() }
    val panelHover = remember { MutableInteractionSource() }
    val anchorHovered by anchorHover.collectIsHoveredAsState()
    val panelHovered by panelHover.collectIsHoveredAsState()
    var open by remember { mutableStateOf(false) }
    var anchorWidth by remember { mutableStateOf(Dp.Unspecified) }
    val density = LocalDensity.current
    LaunchedEffect(anchorHovered, panelHovered, enabled) {
        if (enabled && (anchorHovered || panelHovered)) {
            if (!open) onOpen()
            open = true
        } else {
            // пауза перед закрытием — курсор успевает перейти с элемента на меню
            if (enabled) delay(SUBMENU_CLOSE_DELAY_MS)
            open = false
        }
    }
    val dimens = AppTheme.dimens
    Box(modifier.hoverable(anchorHover).onSizeChanged { anchorWidth = with(density) { it.width.toDp() } }) {
        content()
        if (open) {
            Popup(popupPositionProvider = BelowAnchor, properties = PopupProperties(focusable = false)) {
                Column(
                    // ширина по пунктам, не уже элемента; длинный текст (предупреждение) переносится, а не тянет меню на всё окно
                    Modifier.hoverable(panelHover).width(IntrinsicSize.Max)
                        .widthIn(min = anchorWidth, max = maxOf(anchorWidth.takeIf { it != Dp.Unspecified } ?: dimens.tooltipMaxWidth, dimens.tooltipMaxWidth))
                        .shadow(dimens.menuShadow).menuPanel().padding(dimens.spaceXs),
                    content = items,
                )
            }
        }
    }
}
