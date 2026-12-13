package com.layzen.bdotools.feature.comboassist.data.history

import com.layzen.bdotools.feature.comboassist.data.rage.BuffListPlace
import com.layzen.bdotools.feature.comboassist.data.resource.ResourceBarPlace
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

/** Области ресурса и усилений используют разрешение клиента отдельно от геометрии XML. */
class ScreenElementPlacesTest {
    private val account = """
        <UiScale Value="0.8"/>
        <UIData Index="13" RelativePosX="0.4" RelativePosY="0.6"/>
        <UIData Index="119" RelativePosX="0.5" RelativePosY="0.8"/>
    """.trimIndent()

    @Test
    fun readsPlacesWithoutXmlResolutionAndIgnoresStaleValue() {
        for (text in listOf(account, """<Resolution Width="1920" Height="1080"/>""" + account)) {
            assertEquals(ResourceBarPlace(0.4, 0.6, 0.8, 1440), ResourceBarPlace.parse(text, 1440))
            assertEquals(BuffListPlace(0.5, 0.8, 0.8, 1440), BuffListPlace.parse(text, 1440))
        }
    }

    @Test
    fun missingOrInvalidResolutionDoesNotProduceCapturePlaces() {
        for (height in listOf(null, 0, -1)) {
            assertNull(ResourceBarPlace.parse(account, height))
            assertNull(BuffListPlace.parse(account, height))
        }
    }
}
