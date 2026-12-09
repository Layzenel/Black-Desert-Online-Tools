package com.layzen.bdotools.uikit.components

import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import com.layzen.bdotools.uikit.theme.AppTheme

/** Подсказка [text] под [content], пока над ним курсор: как у кнопок панели инструментов. */
@Composable
fun HoverTooltip(text: String, modifier: Modifier = Modifier, isError: Boolean = false, content: @Composable () -> Unit) {
    // сразу, как у кнопок ([HoverHint]): у TooltipBox Material3 своя задержка, и подсказки появлялись по-разному
    HoverTooltip(tooltip = { HintText(text, isError) }, modifier = modifier, content = content)
}

/** Текст подсказки: мелкий, переносится по ширине `tooltipMaxWidth`. */
@Composable
private fun HintText(text: String, isError: Boolean = false) {
    Text(
        text,
        style = AppTheme.typography.caption,
        color = if (isError) AppTheme.colors.danger else AppTheme.colors.textPrimary,
        modifier = Modifier.widthIn(max = AppTheme.dimens.tooltipMaxWidth),
    )
}

/**
 * Подсказка с любым содержимым [tooltip] (карточка навыка, предмета) под [content]: появляется сразу, пока над ним
 * курсор, и пропадает, как только курсор ушёл или элемент нажали (до следующего наведения). Ширину задаёт [tooltip].
 * [enabled] = `false` прячет подсказку, а [content] остаётся тем же: её можно выключать посреди жеста
 * или по клавише-модификатору, не пересоздавая элемент. [beside] — справа от элемента, а не под ним
 * (строки списка в меню: подсказка встаёт справа от меню и не закрывает соседние строки).
 * [framed] управляет внешней рамкой панели.
 * [padded] — отступы между рамкой и содержимым; для карточек умений выключены.
 */
@Composable
fun HoverTooltip(
    tooltip: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    beside: Boolean = false,
    framed: Boolean = true,
    padded: Boolean = true,
    content: @Composable () -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    val hovered by interaction.collectIsHoveredAsState()
    var pressed by remember { mutableStateOf(false) }
    LaunchedEffect(hovered) { if (!hovered) pressed = false }
    Box(
        modifier
            .hoverable(interaction)
            // Только смотрит на нажатие в ранней фазе, ничего не поглощая: жесты элемента работают как прежде
            .pointerInput(Unit) {
                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent(PointerEventPass.Initial)
                        if (event.changes.any { it.pressed }) pressed = true
                    }
                }
            },
    ) {
        content()
        if (enabled && hovered && !pressed) {
            val gap = with(LocalDensity.current) { AppTheme.dimens.spaceXs.roundToPx() }
            var side by remember { mutableStateOf(TooltipSide.Top) }
            val position = remember(gap, beside) { TooltipPositionProvider(gap, beside) { side = it } }
            Popup(popupPositionProvider = position, properties = PopupProperties(focusable = false)) {
                AnchoredTooltipPanel(side, framed = framed, padded = padded, content = tooltip)
            }
        }
    }
}



/**
 * Текстовая подсказка [text] под элементом, внутри которого она стоит, пока [visible] (курсор над элементом) —
 * сразу, у всех кнопок одинаково. Места в раскладке не занимает: так подсказку получает элемент
 * с `weight` или `fillMaxWidth`, которому обёртка-`Box` сломала бы ширину ([ActionButton]).
 */
@Composable
internal fun HoverHint(text: String, visible: Boolean, isError: Boolean = false) {
    if (!visible) return
    val gap = with(LocalDensity.current) { AppTheme.dimens.spaceXs.roundToPx() }
    var side by remember { mutableStateOf(TooltipSide.Top) }
    val position = remember(gap) { TooltipPositionProvider(gap, false) { side = it } }
    Popup(popupPositionProvider = position, properties = PopupProperties(focusable = false)) {
        AnchoredTooltipPanel(side) { HintText(text, isError) }
    }
}
