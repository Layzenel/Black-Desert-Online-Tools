package com.layzen.bdotools.uikit.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import com.layzen.bdotools.uikit.theme.AppShapes
import com.layzen.bdotools.uikit.theme.AppTheme

/**
 * Вкладки, как «Продажа / Покупка» на рынке игры: ряд у левого края, ширина вкладки — по подписи, но не уже
 * `tabMinWidth`; на всю ширину не растягиваются. Невыбранная — тёмная с серой подписью, под курсором светлее
 * с белой подписью, выбранная — светлая графитовая с белой подписью.
 * Вкладки одного ряда одной ширины — по самой широкой подписи.
 * [fill] — вкладки делят ширину ряда поровну (узкое окно, например меню оверлея); ряду тогда нужна ширина.
 * [onMove] — перенос вкладки на указанное число мест горизонтальным перетаскиванием.
 */
@Composable
fun <T> TabBar(
    tabs: List<T>,
    selected: T,
    onSelect: (T) -> Unit,
    label: @Composable (T) -> String,
    modifier: Modifier = Modifier,
    fill: Boolean = false,
    onMove: ((T, Int) -> Unit)? = null,
) {
    val gap = AppTheme.dimens.spaceXxs
    val reorder = rememberTabReorderState(tabs, gap, onMove)
    if (fill) {
        Row(modifier.tabInsertionPlace(reorder), horizontalArrangement = Arrangement.spacedBy(gap)) {
            tabs.forEachIndexed { index, tab -> TabItem(label(tab), tab == selected, Modifier.weight(1f).tabDrag(reorder, index, onMove != null)) { onSelect(tab) } }
        }
        return
    }
    Layout(
        content = { tabs.forEachIndexed { index, tab -> TabItem(label(tab), tab == selected, Modifier.tabDrag(reorder, index, onMove != null)) { onSelect(tab) } } },
        modifier = modifier.tabInsertionPlace(reorder),
    ) { measurables, constraints ->
        if (measurables.isEmpty()) return@Layout layout(0, 0) {}
        val gapPx = gap.roundToPx()
        val widest = measurables.maxOf { it.maxIntrinsicWidth(constraints.maxHeight) }
        val fit = if (constraints.hasBoundedWidth) (constraints.maxWidth - gapPx * (measurables.size - 1)) / measurables.size else widest
        val width = minOf(widest, fit).coerceAtLeast(0)
        val placeables = measurables.map { it.measure(Constraints.fixedWidth(width)) }
        val step = width + gapPx
        layout(step * placeables.size - gapPx, placeables.maxOf { it.height }) {
            placeables.forEachIndexed { index, placeable -> placeable.placeRelative(index * step, 0) }
        }
    }
}

@Composable
private fun TabItem(text: String, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val colors = AppTheme.colors
    val dimens = AppTheme.dimens
    val interaction = remember { MutableInteractionSource() }
    val hovered by interaction.collectIsHoveredAsState()
    val background = when {
        selected -> colors.tabSelected
        hovered -> colors.tabHover
        else -> colors.tab
    }
    Box(
        modifier
            .widthIn(min = dimens.tabMinWidth)
            .height(dimens.tabHeight)
            .pointerHoverIcon(if (selected) PointerIcon.Default else PointerIcon.Hand)
            .clickable(interaction, indication = null, enabled = !selected, role = Role.Tab, onClick = onClick)
            .background(background, AppShapes.Small)
            .border(dimens.borderWidth, if (selected || hovered) colors.tabSelectedBorder else colors.tabBorder, AppShapes.Small)
            .padding(horizontal = dimens.spaceL),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text,
            style = AppTheme.typography.button,
            color = if (selected || hovered) colors.textButton else colors.textTab,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
