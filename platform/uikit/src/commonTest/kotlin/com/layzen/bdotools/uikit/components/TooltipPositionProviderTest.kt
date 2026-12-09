package com.layzen.bdotools.uikit.components

import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import kotlin.test.Test
import kotlin.test.assertEquals

class TooltipPositionProviderTest {
    @Test
    fun pointsToActualSideWhenTooltipFlipsNearEdges() {
        val window = IntSize(500, 400)
        val popup = IntSize(100, 100)
        var side: TooltipSide? = null
        val below = TooltipPositionProvider(4, false) { side = it }
        below.calculatePosition(IntRect(200, 20, 240, 40), window, LayoutDirection.Ltr, popup)
        assertEquals(TooltipSide.Top, side)
        below.calculatePosition(IntRect(200, 360, 240, 380), window, LayoutDirection.Ltr, popup)
        assertEquals(TooltipSide.Bottom, side)
        val beside = TooltipPositionProvider(4, true) { side = it }
        beside.calculatePosition(IntRect(20, 100, 40, 120), window, LayoutDirection.Ltr, popup)
        assertEquals(TooltipSide.Left, side)
        beside.calculatePosition(IntRect(460, 100, 480, 120), window, LayoutDirection.Ltr, popup)
        assertEquals(TooltipSide.Right, side)
    }

    @Test
    fun menuRemainsVisibleAtBottomRightEdge() {
        val position = OptionsMenuPositionProvider.calculatePosition(
            IntRect(450, 350, 490, 380), IntSize(500, 400), LayoutDirection.Ltr, IntSize(150, 200),
        )
        assertEquals(IntOffset(350, 150), position)
    }
}
