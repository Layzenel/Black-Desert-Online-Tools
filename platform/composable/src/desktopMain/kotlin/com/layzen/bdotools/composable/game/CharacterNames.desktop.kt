package com.layzen.bdotools.composable.game

import com.layzen.bdotools.composable.overlay.GameInstallFolder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

actual suspend fun readCharacterNames(characterIds: Collection<String>): Map<String, String> = withContext(Dispatchers.IO) {
    readCachedCharacterNames(GameInstallFolder.find()?.resolve("Cache"), characterIds)
}
