package com.layzen.bdotools.core.account

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class CharacterOrderSwapTest {
    private fun bytes(text: String) = ByteArray(text.length) { text[it].code.toByte() }

    @Test
    fun swapsOnlyOrderValuesOfTwoCharacters() {
        val file = "x\u00E9\r\n<CharacterOrderList CharacterNo=\"1\" Order=\"0\"/>\r\n" +
            "<CharacterOrderList CharacterNo=\"2\" Order=\"30\"/>\r\n<CharacterOrderList CharacterNo=\"3\" Order=\"4\"/>"
        val swapped = swapCharacterOrder(bytes(file), "3", "1")!!
        assertEquals(mapOf("1" to 4, "2" to 30, "3" to 0), parseCharacterOrder(swapped.decodeToString().replace("\uFFFD", "")))
        assertEquals(0xE9.toByte(), swapped[1])
    }

    @Test
    fun missingCharacterGivesNull() {
        assertNull(swapCharacterOrder(bytes("<CharacterOrderList CharacterNo=\"1\" Order=\"0\"/>"), "1", "2"))
    }

    @Test
    fun readsOwnCharacterNames() {
        val record = byteArrayOf(1, 0, 0, 0) + byteArrayOf(5, 0, 0, 0, 0, 0, 0, 0) + byteArrayOf(1, 0, 0, 0) +
            "Ая".flatMap { listOf((it.code and 0xFF).toByte(), (it.code shr 8).toByte()) }.toByteArray() + ByteArray(4)
        assertEquals(mapOf("5" to "Ая"), parseCharacterNames(byteArrayOf(0x50, 0x41, 0x42, 0x52) + record, listOf("5", "6")))
    }
}
