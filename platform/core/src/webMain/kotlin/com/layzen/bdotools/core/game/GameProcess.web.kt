package com.layzen.bdotools.core.game

actual val canDetectGameProcess: Boolean = false

/** Браузер не видит процессов компьютера: о запущенной игре узнаём только по изменившемуся файлу при записи. */
actual fun isGameRunning(): Boolean? = null
