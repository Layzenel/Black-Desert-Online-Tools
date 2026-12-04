package com.layzen.bdotools.core.game

/** Может ли платформа проверить список процессов. */
expect val canDetectGameProcess: Boolean

/**
 * Запущена ли игра: пока она работает, она перезаписывает свои файлы и затрёт записанное тулзой.
 * `null` означает, что список процессов недоступен или платформа не умеет его читать.
 */
expect fun isGameRunning(): Boolean?
