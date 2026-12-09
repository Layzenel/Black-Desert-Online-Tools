package com.layzen.bdotools.uikit.components

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class TabReorderStateTest {
    private fun state() = TabReorderState().apply {
        gap = 4f
        widths.putAll(mapOf(0 to 100, 1 to 200, 2 to 80))
    }

    @Test
    fun unequalWidthsShiftNeighborsAndExposeInsertionSlot() {
        val state = state()
        var moved: Pair<Int, Int>? = null
        state.onMove = { from, to -> moved = from to to }
        state.start(0)
        state.drag(110f)
        assertEquals(1, state.target())
        assertEquals(-104f, state.shiftOf(1))
        assertEquals(0f, state.shiftOf(2))
        assertEquals(204f, state.insertionStart())
        state.end()
        assertEquals(0 to 1, moved)
        assertNull(state.dragged)
    }

    @Test
    fun movingLeftUsesTheWidthOfCrossedTabsAndClampsToTheRow() {
        val state = state()
        state.start(2)
        state.drag(-110f)
        assertEquals(1, state.target())
        assertEquals(84f, state.shiftOf(1))
        assertEquals(104f, state.insertionStart())
        state.drag(-1000f)
        assertEquals(-308f, state.offset)
        assertEquals(0, state.target())
        assertEquals(0f, state.insertionStart())
    }

    @Test
    fun cancellingLeavesThePersistedOrderUnchanged() {
        val state = state()
        var moves = 0
        state.onMove = { _, _ -> moves++ }
        state.start(0)
        state.drag(300f)
        state.cancel()
        state.end()
        assertEquals(0, moves)
        assertNull(state.dragged)
    }
}
