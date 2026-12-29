package com.layzen.bdotools.feature.comboassist.data.history

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class HistoryPlaceTest {

    @Test
    fun readsHistoryCenterAndScale() {
        val account = """
            <UiScale Value="0.8"/>
            <Resolution Width="2560" Height="1440"/>
            <UIData Index="158" IsShow="true" PendingType="LeftBottom" PosX="18" PosY="142" RelativePosX="0.03687499836" RelativePosY="0.7429205775"/>
        """.trimIndent()
        assertEquals(HistoryPlace(0.03687499836, 0.7429205775, 0.8, 1440), HistoryPlace.parse(account, 1440))
    }

    @Test
    fun withoutPositionThereIsNoPlace() {
        assertNull(HistoryPlace.parse("""<Resolution Width="2560" Height="1440"/><UIData Index="158" IsShow="true"/>""", 1440))
    }

    @Test
    fun usesGameOptionsHeightWithoutXmlResolution() {
        val account = """<UiScale Value="0.8"/><UIData Index="158" RelativePosX="0.1" RelativePosY="0.7"/>"""
        assertEquals(HistoryPlace(0.1, 0.7, 0.8, 1440), HistoryPlace.parse(account, 1440))
    }

    @Test
    fun ignoresStaleXmlResolution() {
        val account = """<Resolution Width="1920" Height="1080"/><UIData Index="158" RelativePosX="0.1" RelativePosY="0.7"/>"""
        assertEquals(HistoryPlace(0.1, 0.7, 1.0, 1440), HistoryPlace.parse(account, 1440))
        assertNull(HistoryPlace.parse(account, null))
        assertNull(HistoryPlace.parse(account, 0))
    }
}
