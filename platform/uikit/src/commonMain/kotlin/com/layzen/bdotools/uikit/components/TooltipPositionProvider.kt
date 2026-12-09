package com.layzen.bdotools.uikit.components

import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.window.PopupPositionProvider

/** Сообщает панели фактическую сторону привязки после размещения у края окна. */
internal class TooltipPositionProvider(gap: Int, beside: Boolean, private val onSide: (TooltipSide) -> Unit) : PopupPositionProvider {
    private val delegate: PopupPositionProvider = if (beside) EndAnchorPositionProvider(gap) else BelowAnchorPositionProvider(gap)

    override fun calculatePosition(anchorBounds: IntRect, windowSize: IntSize, layoutDirection: LayoutDirection, popupContentSize: IntSize): IntOffset {
        val position = delegate.calculatePosition(anchorBounds, windowSize, layoutDirection, popupContentSize)
        onSide(when {
            position.y >= anchorBounds.bottom -> TooltipSide.Top
            position.y + popupContentSize.height <= anchorBounds.top -> TooltipSide.Bottom
            position.x >= anchorBounds.right -> TooltipSide.Left
            else -> TooltipSide.Right
        })
        return position
    }
}
