package com.layzen.bdotools.core.account

/**
 * Меняет местами порядок персонажей [first] и [second] в файле аккаунта `gamevariable.xml`
 * (`<CharacterOrderList CharacterNo="…" Order="…"/>`). Меняются только два значения `Order`, остальные байты
 * остаются прежними (файл в смешанной кодировке, поэтому работаем с ним как с Latin-1).
 * `null` — у одного из персонажей нет записи.
 */
fun swapCharacterOrder(gameVariable: ByteArray, first: String, second: String): ByteArray? {
    val text = gameVariable.latin1()
    // место и значение Order у каждого: диапазон группы в общем коде недоступен, поэтому считаем от начала записи
    val entries = listOf(first, second).map { id ->
        val match = Regex("""(<CharacterOrderList\s+CharacterNo="$id"\s+Order=")(-?\d+)"""").find(text) ?: return null
        val start = match.range.first + match.groupValues[1].length
        start until start + match.groupValues[2].length to match.groupValues[2]
    }
    val (a, b) = entries
    // сначала дальняя замена: так позиция ближней не сдвигается
    val replacements = listOf(a.first to b.second, b.first to a.second).sortedByDescending { it.first.first }
    val swapped = replacements.fold(text) { acc, (range, value) -> acc.replaceRange(range, value) }
    return swapped.toLatin1Bytes()
}

private fun ByteArray.latin1(): String = buildString(size) { this@latin1.forEach { append((it.toInt() and 0xFF).toChar()) } }

private fun String.toLatin1Bytes(): ByteArray = ByteArray(length) { this[it].code.toByte() }
