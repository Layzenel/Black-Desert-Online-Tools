package com.layzen.bdotools.uikit.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.layzen.bdotools.uikit.theme.AppTheme

/**
 * Модальное окно поверх страницы: [GameWindow] с крестиком в шапке.
 * Закрывается крестиком, клавишей Esc и кликом мимо окна, если [dismissible].
 * [aside] — панель слева от окна вровень с его верхним краем (описание элемента, на который навели):
 * без [asideWidth] окно из-за неё не сдвигается. [asideWidth] резервирует место слева и ограничивает
 * высоту панели доступным местом на экране. [rightAside] выровнено по верхнему краю окна, справа под него
 * зарезервирована ширина [rightAsideWidth]. Резерв сохраняется и при пустом содержимом панели.
 */
@Composable
fun ModalWindow(
    title: String,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    dismissible: Boolean = true,
    footer: (@Composable RowScope.() -> Unit)? = null,
    aside: (@Composable () -> Unit)? = null,
    rightAsideWidth: Dp = Dp.Unspecified,
    rightAside: (@Composable () -> Unit)? = null,
    asideWidth: Dp = Dp.Unspecified,
    content: @Composable ColumnScope.() -> Unit,
) {
    Dialog(
        onDismissRequest = { if (dismissible) onDismissRequest() },
        properties = DialogProperties(
            dismissOnBackPress = dismissible,
            dismissOnClickOutside = dismissible,
            usePlatformDefaultWidth = false,
        ),
    ) {
        val margin = AppTheme.dimens.spaceXl
        val gap = AppTheme.dimens.spaceS
        Layout(
            content = {
                GameWindow(
                    title = title,
                    modifier = modifier.padding(margin),
                    actions = { if (dismissible) WindowCloseButton(onClick = onDismissRequest) },
                    footer = footer,
                    content = content,
                )
                Box { aside?.invoke() }
                if (rightAside != null) Box { rightAside() }
            },
        ) { measurables, constraints ->
            val marginPx = margin.roundToPx()
            val reserve = if (rightAside != null && rightAsideWidth != Dp.Unspecified) {
                rightAsideWidth.roundToPx().coerceIn(0, constraints.maxWidth / 2)
            } else 0
            val leftReserve = if (aside != null && asideWidth != Dp.Unspecified) {
                asideWidth.roundToPx().coerceIn(0, constraints.maxWidth / 2)
            } else 0
            val window = measurables[0].measure(constraints.copy(maxWidth = constraints.maxWidth - reserve - leftReserve))
            val sideConstraints = if (leftReserve > 0) Constraints(
                maxWidth = leftReserve,
                maxHeight = ((constraints.maxHeight - window.height) / 2 + window.height - marginPx).coerceAtLeast(0),
            ) else Constraints()
            val side = measurables[1].measure(sideConstraints)
            if (leftReserve > 0) {
                val right = if (rightAside != null) measurables[2].measure(sideConstraints.copy(maxWidth = reserve)) else null
                val top = (maxOf(side.height, right?.height ?: 0) + marginPx - window.height).coerceAtLeast(0)
                layout(leftReserve + window.width + reserve, window.height + top * 2) {
                    window.place(leftReserve, top)
                    side.place(leftReserve + marginPx - side.width, top + marginPx)
                    right?.place(leftReserve + window.width - marginPx, top + marginPx)
                }
            } else if (rightAside != null) {
                val right = measurables[2].measure(
                    Constraints(
                        maxWidth = reserve,
                        maxHeight = ((constraints.maxHeight - window.height) / 2 + window.height - marginPx).coerceAtLeast(0),
                    ),
                )
                // Симметричное место сверху и снизу сохраняет центр окна при смене карточки.
                val top = (right.height + marginPx - window.height).coerceAtLeast(0)
                val left = (constraints.maxWidth - window.width - reserve).coerceIn(0, reserve)
                layout(left + window.width + reserve, window.height + top * 2) {
                    window.place(left, top)
                    side.place(left + marginPx - gap.roundToPx() - side.width, top + marginPx)
                    right.place(left + window.width - marginPx, top + marginPx)
                }
            } else {
                // Размер — только окна: панель рисуется за его краем и не двигает окно по центру
                layout(window.width, window.height) {
                    window.place(0, 0)
                    side.place(marginPx - gap.roundToPx() - side.width, marginPx)
                }
            }
        }
    }
}
