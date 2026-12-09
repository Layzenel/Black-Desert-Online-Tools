package com.layzen.bdotools.uikit.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.zIndex
import com.layzen.bdotools.uikit.theme.AppTheme

/** Общее состояние ряда: после жеста вызывает прежний callback с вкладкой и числом мест. */
@Composable
internal fun <T> rememberTabReorderState(tabs: List<T>, gap: Dp, onMove: ((T, Int) -> Unit)?): TabReorderState {
    val state = remember(tabs) { TabReorderState() }
    val currentMove by rememberUpdatedState(onMove)
    state.gap = with(LocalDensity.current) { gap.toPx() }
    state.onMove = { from, to -> currentMove?.invoke(tabs[from], to - from) }
    return state
}

/** Вкладка следует за мышью поверх соседей, которые плавно уступают ей место. */
internal fun Modifier.tabDrag(state: TabReorderState, index: Int, enabled: Boolean): Modifier = composed {
    if (!enabled) return@composed this
    val shift by animateFloatAsState(state.shiftOf(index), if (state.dragged == null) snap() else tween(TAB_SHIFT_MS))
    onSizeChanged { state.widths[index] = it.width }
        .zIndex(if (state.dragged == index) 1f else 0f)
        .graphicsLayer { translationX = if (state.dragged == index) state.offset else shift }
        .pointerInput(state, index) {
            detectHorizontalDragGestures(
                onDragStart = { state.start(index) },
                onDragEnd = { state.end() },
                onDragCancel = { state.cancel() },
            ) { change, delta -> change.consume(); state.drag(delta) }
        }
}

/** Подсвеченное свободное место показывает, куда попадёт вкладка после отпускания. */
@Composable
internal fun Modifier.tabInsertionPlace(state: TabReorderState): Modifier {
    val colors = AppTheme.colors
    val stroke = with(LocalDensity.current) { AppTheme.dimens.borderWidth.toPx() }
    return drawBehind {
        val from = state.dragged ?: return@drawBehind
        val slot = Size((state.widths[from] ?: 0).toFloat(), size.height)
        val origin = Offset(state.insertionStart(), 0f)
        drawRect(colors.accentGold.copy(alpha = 0.18f), origin, slot)
        drawRect(colors.borderSelected, origin + Offset(stroke / 2, stroke / 2),
            Size((slot.width - stroke).coerceAtLeast(0f), (slot.height - stroke).coerceAtLeast(0f)), style = Stroke(stroke))
    }
}

private const val TAB_SHIFT_MS = 150
