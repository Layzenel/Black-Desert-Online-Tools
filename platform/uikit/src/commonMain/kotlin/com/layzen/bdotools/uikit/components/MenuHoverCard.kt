package com.layzen.bdotools.uikit.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties
import com.layzen.bdotools.uikit.theme.AppTheme

/**
 * Карточка варианта [card] справа от списка [OptionsMenu], вровень с верхом его панели, — на одном месте, какой бы
 * пункт ни был под курсором. Ставится в столбец списка: якорь — этот столбец, а он едет при прокрутке, поэтому
 * сдвиг прокрутки [scroll] (в пикселях) возвращается обратно.
 */
@Composable
internal fun MenuHoverCard(card: @Composable () -> Unit, scroll: Int) {
    val gap = with(LocalDensity.current) { AppTheme.dimens.spaceXs.roundToPx() }
    val position = remember(gap, scroll) {
        val beside = EndAnchorPositionProvider(gap)
        object : PopupPositionProvider {
            override fun calculatePosition(
                anchorBounds: IntRect,
                windowSize: IntSize,
                layoutDirection: LayoutDirection,
                popupContentSize: IntSize,
            ): IntOffset = beside.calculatePosition(anchorBounds.translate(0, scroll), windowSize, layoutDirection, popupContentSize)
        }
    }
    Popup(popupPositionProvider = position, properties = PopupProperties(focusable = false)) { TooltipPanel(card) }
}
