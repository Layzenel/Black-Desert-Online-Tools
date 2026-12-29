package com.layzen.bdotools.feature.comboassist.presentation.ui.overlay

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.WindowPosition
import androidx.compose.ui.window.rememberWindowState
import com.layzen.bdotools.composable.overlay.setClickThrough
import com.layzen.bdotools.feature.comboassist.resources.Res
import com.layzen.bdotools.feature.comboassist.resources.combo_history_area_hint
import com.layzen.bdotools.uikit.theme.AppTheme
import org.jetbrains.compose.resources.stringResource
import java.awt.Point
import kotlin.math.roundToInt

/** Подсказка, отмена и галочка подтверждения в отдельном окне вне захватываемой рамки. */
@Composable
internal fun HistoryAreaActionsWindow(
    placement: HistoryAreaPlacement,
    frame: Point,
    onConfirm: () -> Unit,
    onCancel: () -> Unit,
) {
    val state = rememberWindowState(size = DpSize(HistoryAreaDimens.actionsMaxWidth, HistoryAreaDimens.actionsMaxWidth))
    var measured by remember { mutableStateOf<DpSize?>(null) }
    var placed by remember { mutableStateOf(false) }
    val gap = AppTheme.dimens.spaceS.value.roundToInt()
    Window(
        onCloseRequest = onCancel, state = state, visible = placed, undecorated = true, transparent = true,
        resizable = false, focusable = false, alwaysOnTop = true,
        title = stringResource(Res.string.combo_history_area_hint),
    ) {
        LaunchedEffect(window) { setClickThrough(window, false) }
        fun place(size: DpSize) {
            val width = size.width.value.roundToInt()
            val height = size.height.value.roundToInt()
            val position = placement.actionsPosition(frame, width, height, gap)
            window.setBounds(position.x, position.y, width, height)
            state.size = size
            state.position = WindowPosition(position.x.dp, position.y.dp)
            placed = true
        }
        LaunchedEffect(frame, placement) { measured?.let { place(it) } }
        val density = LocalDensity.current
        Box(Modifier.wrapContentSize(Alignment.TopStart, unbounded = true)
            .onSizeChanged {
                if (it.width > 0 && it.height > 0) {
                    measured = with(density) { DpSize(it.width.toDp(), it.height.toDp()) }
                    place(checkNotNull(measured))
                }
            },
        ) { HistoryAreaActions(onConfirm, onCancel) }
    }
}
