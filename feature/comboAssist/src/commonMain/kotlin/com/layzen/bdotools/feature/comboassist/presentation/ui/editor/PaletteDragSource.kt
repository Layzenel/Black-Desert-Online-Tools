package com.layzen.bdotools.feature.comboassist.presentation.ui.editor

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerType
import androidx.compose.ui.input.pointer.isPrimaryPressed
import androidx.compose.ui.input.pointer.isSecondaryPressed
import androidx.compose.ui.input.pointer.isShiftPressed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import com.layzen.bdotools.feature.comboassist.presentation.state.ExtraSkillTarget
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.platform.LocalWindowInfo

/** Перехватывает ПКМ и Shift+ЛКМ для дополнительных рядов и передаёт обычный ЛКМ обработчику строки. */
internal fun Modifier.paletteDragSource(
    skillNo: Int,
    drag: PaletteDrag,
    onExtraClick: (ExtraSkillTarget) -> Unit,
): Modifier = composed {
    var origin by remember { mutableStateOf(Offset.Zero) }
    val slop = LocalViewConfiguration.current.touchSlop
    val windowInfo = LocalWindowInfo.current
    val currentExtraClick by rememberUpdatedState(onExtraClick)
    onGloballyPositioned { origin = it.positionInRoot() }.pointerInput(skillNo, drag) {
        awaitEachGesture {
            var press = awaitPointerEvent(PointerEventPass.Initial)
            while (press.type != PointerEventType.Press) {
                press = awaitPointerEvent(PointerEventPass.Initial)
            }
            val down = press.changes.firstOrNull { it.pressed } ?: return@awaitEachGesture
            if (down.isConsumed) return@awaitEachGesture
            if (press.buttons.isSecondaryPressed) {
                down.consume()
                currentExtraClick(ExtraSkillTarget.Optional)
                return@awaitEachGesture
            }
            if (down.type == PointerType.Mouse && !press.buttons.isPrimaryPressed) return@awaitEachGesture
            val fillerClick = press.keyboardModifiers.isShiftPressed || windowInfo.keyboardModifiers.isShiftPressed
            if (fillerClick) down.consume()
            var dragging = false
            try {
                while (true) {
                    val change = awaitPointerEvent(PointerEventPass.Initial).changes.firstOrNull { it.id == down.id } ?: break
                    if (!change.pressed) {
                        if (dragging) {
                            change.consume()
                            drag.move(skillNo, origin + change.position)
                            drag.release()
                        } else if (fillerClick) {
                            change.consume()
                            if (change.position.x in 0f..<size.width.toFloat() && change.position.y in 0f..<size.height.toFloat()) {
                                currentExtraClick(ExtraSkillTarget.Filler)
                            }
                        }
                        break
                    }
                    if (!dragging && (change.position - down.position).getDistance() > slop) dragging = true
                    if (dragging) {
                        change.consume()
                        drag.move(skillNo, origin + change.position)
                    }
                }
            } finally {
                if (dragging && !drag.released) drag.clear()
            }
        }
    }
}