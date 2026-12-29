package com.layzen.bdotools.feature.comboassist.presentation.ui.overlay

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.WindowPosition
import androidx.compose.ui.window.rememberWindowState
import com.layzen.bdotools.composable.overlay.setClickThrough
import com.layzen.bdotools.core.skill.domain.SkillDetails
import com.layzen.bdotools.feature.comboassist.presentation.state.SkillItem
import com.layzen.bdotools.feature.comboassist.presentation.ui.ComboDimens
import com.layzen.bdotools.feature.comboassist.presentation.ui.skill.SkillTooltipCard
import com.layzen.bdotools.uikit.components.TooltipPanel
import java.awt.Dimension
import java.awt.GraphicsEnvironment
import java.awt.Rectangle
import kotlin.math.roundToInt

/** Неактивируемое сквозное окно карточки: измеряется отдельно от оверлея и появляется уже на своём месте. */
@Composable
internal fun SchemaSkillTooltipWindow(
    item: SkillItem, anchor: Rectangle, loadDetails: suspend (Int) -> SkillDetails?, preferVertical: Boolean,
) {
    val details by produceState<Result<SkillDetails?>?>(null, item.skillNo) {
        value = Result.success(loadDetails(item.skillNo))
    }
    val loaded = details ?: return
    val screen = GraphicsEnvironment.getLocalGraphicsEnvironment().screenDevices
        .map { it.defaultConfiguration.bounds }
        .firstOrNull { it.contains(anchor.centerX, anchor.centerY) }
        ?: GraphicsEnvironment.getLocalGraphicsEnvironment().defaultScreenDevice.defaultConfiguration.bounds
    val gap = ComboDimens.slotTooltipGap.value.roundToInt()
    val start = DpSize(ComboDimens.slotTooltipWidth, ComboDimens.slotTooltipWidth)
    val state = rememberWindowState(size = start)
    var measured by remember { mutableStateOf<DpSize?>(null) }
    var placed by remember { mutableStateOf(false) }
    Window(
        onCloseRequest = {}, state = state, undecorated = true, transparent = true,
        resizable = false, focusable = false, alwaysOnTop = true,
    ) {
        DisposableEffect(window) {
            setClickThrough(window, enabled = true)
            onDispose { }
        }
        fun place(size: DpSize) {
            val dimensions = Dimension(size.width.value.roundToInt(), size.height.value.roundToInt())
            val position = if (preferVertical) poolTooltipPosition(anchor, dimensions, screen, gap)
            else schemaTooltipPosition(anchor, dimensions, screen, gap)
            // Вместе меняем размеры и позицию: новая карточка не рисуется на старом месте или обрезанной.
            window.setBounds(position.x, position.y, dimensions.width, dimensions.height)
            state.size = size
            state.position = WindowPosition(position.x.dp, position.y.dp)
            placed = true
        }
        LaunchedEffect(anchor, screen) { measured?.let { place(it) } }
        val density = LocalDensity.current
        Box(
            Modifier.wrapContentSize(Alignment.TopStart, unbounded = true)
                .alpha(if (placed) 1f else 0f)
                .onSizeChanged {
                    if (it.width > 0 && it.height > 0) {
                        measured = with(density) { DpSize(it.width.toDp(), it.height.toDp()) }
                        place(checkNotNull(measured))
                    }
                },
        ) { TooltipPanel(framed = false) { SkillTooltipCard(item, loaded.getOrNull()) } }
    }
}
