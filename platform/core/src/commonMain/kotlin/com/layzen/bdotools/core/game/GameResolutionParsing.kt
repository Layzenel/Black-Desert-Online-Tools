package com.layzen.bdotools.core.game

/** Разрешение из общих настроек клиента `GameOption.txt`. */
fun parseGameOptionsResolution(text: String): Pair<Int, Int>? {
    val options = text.removePrefix("\uFEFF").lineSequence().mapNotNull { line ->
        val separator = line.indexOf('=')
        if (separator < 0) null else line.take(separator).trim() to line.substring(separator + 1).trim()
    }.toMap()
    return positiveResolution(options["width"], options["height"])
}

private fun positiveResolution(width: String?, height: String?): Pair<Int, Int>? {
    val x = width?.toIntOrNull()?.takeIf { it > 0 } ?: return null
    val y = height?.toIntOrNull()?.takeIf { it > 0 } ?: return null
    return x to y
}
