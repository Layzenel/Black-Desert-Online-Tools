package com.layzen.bdotools.feature.comboassist.presentation.ui.overlay

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.WindowPosition
import androidx.compose.ui.window.rememberWindowState
import com.layzen.bdotools.composable.overlay.rememberCursorShown
import com.layzen.bdotools.composable.overlay.rememberOverlayShown
import com.layzen.bdotools.composable.overlay.setClickThrough
import com.layzen.bdotools.feature.comboassist.domain.history.HistoryTrackingArea
import com.layzen.bdotools.feature.comboassist.resources.Res
import com.layzen.bdotools.feature.comboassist.resources.combo_history_area_hint
import org.jetbrains.compose.resources.stringResource
import java.awt.GraphicsEnvironment

/** Настройка шаблона истории в логических координатах того же основного экрана, который читает распознаватель. */
@Composable
internal actual fun HistoryAreaSelector(
    area: HistoryTrackingArea,
    onConfirm: (HistoryTrackingArea) -> Unit,
    onCancel: () -> Unit,
) {
    val screen = remember { GraphicsEnvironment.getLocalGraphicsEnvironment().defaultScreenDevice.defaultConfiguration.bounds }
    val placement = remember(screen, area) { HistoryAreaPlacement(screen, area) }
    var position by remember(placement) { mutableStateOf(placement.initialPosition()) }
    val state = rememberWindowState(
        position = WindowPosition(position.x.dp, position.y.dp),
        size = DpSize(placement.width.dp, placement.height.dp),
    )
    val shown by rememberOverlayShown()
    val cursorShown by rememberCursorShown()
    // Состояние положения находится выше условия: Alt+Tab и переход в бой не отменяют перемещение.
    if (!shown || !cursorShown) return
    Window(
        onCloseRequest = onCancel,
        state = state,
        title = stringResource(Res.string.combo_history_area_hint),
        undecorated = true,
        transparent = true,
        resizable = false,
        focusable = false,
        alwaysOnTop = true,
    ) {
        LaunchedEffect(window, cursorShown) { setClickThrough(window, !cursorShown) }
        HistoryAreaFrame(Modifier.fillMaxSize().historyAreaDrag(window, placement) {
            position = it
            state.position = WindowPosition(it.x.dp, it.y.dp)
        })
    }
    HistoryAreaActionsWindow(placement, position, onConfirm = { onConfirm(placement.confirmedAt(position)) }, onCancel = onCancel)
}
