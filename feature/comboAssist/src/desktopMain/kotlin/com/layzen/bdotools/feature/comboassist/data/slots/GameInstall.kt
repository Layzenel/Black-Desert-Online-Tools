package com.layzen.bdotools.feature.comboassist.data.slots

import com.layzen.bdotools.composable.overlay.GameInstallFolder
import java.nio.file.Path

/** Папка установки игры — см. [GameInstallFolder]: журнал и лог нужны и тогда, когда игру свернули. */
internal object GameInstall {
    /** Папка установки игры или `null`, если её не нашли. */
    fun folder(): Path? = GameInstallFolder.find()
}
