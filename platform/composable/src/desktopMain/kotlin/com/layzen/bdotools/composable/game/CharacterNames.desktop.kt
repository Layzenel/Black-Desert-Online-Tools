package com.layzen.bdotools.composable.game

import com.layzen.bdotools.composable.overlay.GameInstallFolder
import com.layzen.bdotools.core.account.parseCharacterNames
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.io.path.isRegularFile
import kotlin.io.path.readBytes

actual suspend fun readCharacterNames(characterIds: Collection<String>): Map<String, String> = withContext(Dispatchers.IO) {
    val file = GameInstallFolder.find()?.resolve("Cache")?.resolve("11")?.resolve("Character_PcBasic.bcf")
    // игра переписывает кэш при выходе: файл могли заменить посреди чтения — тогда имён просто нет
    val bytes = file?.takeIf { it.isRegularFile() }?.let { runCatching { it.readBytes() }.getOrNull() }
    bytes?.let { parseCharacterNames(it, characterIds) }.orEmpty()
}
