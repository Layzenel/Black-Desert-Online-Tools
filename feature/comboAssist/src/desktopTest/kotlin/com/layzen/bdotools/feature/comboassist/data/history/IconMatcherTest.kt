package com.layzen.bdotools.feature.comboassist.data.history

import java.awt.image.BufferedImage
import java.io.ByteArrayOutputStream
import javax.imageio.ImageIO
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class IconMatcherTest {
    private val icon = BufferedImage(31, 31, BufferedImage.TYPE_INT_RGB).apply {
        for (y in 0 until height) for (x in 0 until width) {
            setRGB(x, y, (x * 0x395723 + y * 0x179ba1) and 0xffffff)
        }
    }
    private val bytes = ByteArrayOutputStream().apply { ImageIO.write(icon, "png", this) }.toByteArray()

    private val shifted = BufferedImage(31, 31, BufferedImage.TYPE_INT_RGB).apply {
        createGraphics().apply {
            drawImage(icon, 2, 0, null)
            dispose()
        }
    }

    @Test
    fun recoversTwoPixelShiftWithoutChangingSlotComparison() {
        val matcher = IconMatcher(mapOf(7608 to bytes), setOf(7608))
        assertTrue(matcher.difference(shifted, 7608)!! > 55)
        val match = matcher.match(shifted)
        assertTrue(match.accepted)
        assertEquals(7608, match.skillNo)
    }

    @Test
    fun rejectsIndistinguishableComboIcons() {
        val icons = mapOf(1 to bytes, 2 to bytes)
        assertFalse(IconMatcher(icons, icons.keys).match(shifted).accepted)
    }
}
