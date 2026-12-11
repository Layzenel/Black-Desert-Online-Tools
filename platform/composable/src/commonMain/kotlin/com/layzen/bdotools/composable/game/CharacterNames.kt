package com.layzen.bdotools.composable.game

/**
 * Имена персонажей [characterIds] из кэша клиента `<папка установки игры>\Cache\<регион>\Character_PcBasic.bcf`. Папку
 * установки видит только настольная версия; на сайте, если папку не нашли или кэш не прочитался, — пусто.
 * Персонажа без имени в ответе нет.
 */
expect suspend fun readCharacterNames(characterIds: Collection<String>): Map<String, String>
