package com.layzen.bdotools.feature.comboassist.presentation.ui.overlay

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.IntSize
import com.layzen.bdotools.composable.overlay.rememberCursorShown
import com.layzen.bdotools.composable.overlay.rememberOverlayShown
import com.layzen.bdotools.core.skill.domain.SkillDetails
import com.layzen.bdotools.feature.comboassist.presentation.state.SkillItem
import java.awt.MouseInfo
import java.awt.Rectangle
import kotlin.math.roundToInt

/** Наведение только наблюдает ввод; положение иконки переводится из пикселей Compose в экранные координаты Java. */
@Composable
internal actual fun SchemaSkillHover(
    item: SkillItem?,
    loadDetails: suspend (Int) -> SkillDetails?,
    preferVertical: Boolean,
    content: @Composable () -> Unit,
) {
    var size by remember { mutableStateOf(IntSize.Zero) }
    var anchor by remember(item?.skillNo) { mutableStateOf<Rectangle?>(null) }
    val shown by rememberOverlayShown()
    val cursorShown by rememberCursorShown()
    LaunchedEffect(shown, cursorShown) { if (!shown || !cursorShown) anchor = null }
    Box(Modifier.onSizeChanged { size = it }.pointerInput(item?.skillNo, size) {
        awaitPointerEventScope {
            while (true) {
                val event = awaitPointerEvent(PointerEventPass.Initial)
                if (event.type == PointerEventType.Exit || event.changes.any { it.pressed }) {
                    anchor = null
                } else if (event.type == PointerEventType.Enter || event.type == PointerEventType.Move) {
                    val pointer = event.changes.firstOrNull()?.position ?: continue
                    val mouse = MouseInfo.getPointerInfo() ?: continue
                    val transform = mouse.device.defaultConfiguration.defaultTransform
                    // MouseInfo уже в логических пикселях Windows; масштаб оверлея входит в размер/позицию Compose.
                    anchor = Rectangle(
                        mouse.location.x - (pointer.x / transform.scaleX).roundToInt(),
                        mouse.location.y - (pointer.y / transform.scaleY).roundToInt(),
                        (size.width / transform.scaleX).roundToInt(),
                        (size.height / transform.scaleY).roundToInt(),
                    )
                }
            }
        }
    }) { content() }
    if (item != null && shown && cursorShown) anchor?.let { SchemaSkillTooltipWindow(item, it, loadDetails, preferVertical) }
}
