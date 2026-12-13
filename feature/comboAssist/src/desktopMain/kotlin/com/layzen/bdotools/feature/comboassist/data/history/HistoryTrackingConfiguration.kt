package com.layzen.bdotools.feature.comboassist.data.history

import com.layzen.bdotools.core.folder.GameFolderSettings
import com.layzen.bdotools.core.game.readGameOptionsResolution
import com.layzen.bdotools.feature.comboassist.data.slots.SlotLayoutFiles
import com.layzen.bdotools.feature.comboassist.data.slots.parseHistoryVisibility
import com.layzen.bdotools.feature.comboassist.domain.history.HistoryTrackingArea

/** Сохранённая видимость, автоматическая область и аккаунт, которому они принадлежат. */
internal data class HistoryTrackingConfiguration(
    val visible: Boolean?,
    val area: HistoryTrackingArea,
    val accountKey: String?,
)

/** Читает настройки истории независимо от определения текущего персонажа и его слотов. */
internal fun readHistoryTrackingConfiguration(): HistoryTrackingConfiguration {
    val settings = GameFolderSettings()
    val folder = settings.folder
    val account = folder?.let { SlotLayoutFiles.accountDir(it, settings.account) }
    val text = account?.let(SlotLayoutFiles::accountText)
    val visibility = if (account != null && text != null) SlotLayoutFiles.visibilityText(account, text) else null
    val height = folder?.let(::readGameOptionsResolution)?.second
    val place = text?.let { HistoryPlace.parse(it, height) }
    return HistoryTrackingConfiguration(
        visibility?.let(::parseHistoryVisibility), HistoryGeometry.forScreen(place).area(), account?.toString(),
    )
}
