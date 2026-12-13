package com.layzen.bdotools.core.game

import java.io.IOException
import java.nio.file.Files
import java.nio.file.Path

/** Разрешение из `GameOption.txt` папки игры или `null`, если настройки недоступны либо некорректны. */
fun readGameOptionsResolution(folder: Path): Pair<Int, Int>? = try {
    val file = folder.resolve("GameOption.txt")
    if (Files.isRegularFile(file)) parseGameOptionsResolution(Files.readString(file)) else null
} catch (_: IOException) {
    null
}
