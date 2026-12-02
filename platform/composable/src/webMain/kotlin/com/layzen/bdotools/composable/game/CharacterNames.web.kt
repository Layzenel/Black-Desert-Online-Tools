package com.layzen.bdotools.composable.game

/** Сайт видит только папку `Документы\Black Desert`, а кэш с именами лежит в папке установки игры. */
actual suspend fun readCharacterNames(characterIds: Collection<String>): Map<String, String> = emptyMap()
