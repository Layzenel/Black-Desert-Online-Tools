package com.layzen.bdotools.core.account

/** От начала `CharacterNo` до имени: int64 номер и int32 (не разобран). */
private const val NAME_OFFSET = 12

/** Самое длинное имя персонажа, знаков. */
private const val NAME_MAX_CHARS = 30

/**
 * Имена персонажей [characterIds] из кэша клиента `<папка установки>\Cache\<регион>\Character_PcBasic.bcf`: после int64
 * `CharacterNo` (little-endian) и int32 — имя в UTF-16 LE до нулевого знака. В кэше и чужие персонажи, поэтому
 * ищутся только свои. Персонажа без записи в ответе нет.
 */
fun parseCharacterNames(pcBasic: ByteArray, characterIds: Collection<String>): Map<String, String> =
    characterIds.mapNotNull { id ->
        val number = id.toLongOrNull() ?: return@mapNotNull null
        val start = pcBasic.indexOf(number.littleEndian()).takeIf { it >= 0 } ?: return@mapNotNull null
        pcBasic.utf16Name(start + NAME_OFFSET).takeIf { it.isNotBlank() }?.let { id to it }
    }.toMap()

private fun Long.littleEndian(): ByteArray = ByteArray(Long.SIZE_BYTES) { (this shr (it * Byte.SIZE_BITS)).toByte() }

private fun ByteArray.indexOf(pattern: ByteArray): Int =
    (0..size - pattern.size).firstOrNull { start -> pattern.indices.all { this[start + it] == pattern[it] } } ?: -1

private fun ByteArray.utf16Name(offset: Int): String = buildString {
    for (i in 0 until NAME_MAX_CHARS) {
        val at = offset + i * Char.SIZE_BYTES
        if (at + 1 >= this@utf16Name.size) break
        val code = (this@utf16Name[at].toInt() and 0xFF) or ((this@utf16Name[at + 1].toInt() and 0xFF) shl Byte.SIZE_BITS)
        if (code == 0) break
        append(code.toChar())
    }
}
