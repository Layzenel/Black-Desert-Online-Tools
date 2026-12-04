package com.layzen.bdotools.feature.portraitconstructor.presentation.state

import androidx.compose.ui.graphics.ImageBitmap
import com.layzen.bdotools.core.folder.FolderAccess
import com.layzen.bdotools.core.game.canDetectGameProcess
import com.layzen.bdotools.feature.portraitconstructor.domain.backup.BackupInfo
import com.layzen.bdotools.core.portrait.PortraitDecoration

/** Всё, что показывает страница портретов: доступ к папке, портреты, открытые окна и ожидание. */
data class PortraitsState(
    /** `null`, пока проверяется доступ к папке. */
    val access: FolderAccess? = null,
    val portraits: List<PortraitItem> = emptyList(),
    /** Аккаунт, чьи портреты на странице; `null`, если аккаунт не определён (тогда заметки игры недоступны). */
    val accountId: String? = null,
    /** Имена персонажей из кэша клиента (только настольная версия); персонажа без имени нет. */
    val names: Map<String, String> = emptyMap(),
    /** Показывать ли имена [names] под портретами сетки. */
    val namesShown: Boolean = false,
    /** Состояние процесса игры. `null`, пока проверка недоступна. */
    val gameRunning: Boolean? = null,
    /** Идёт чтение портретов; `null`, когда все прочитаны. */
    val loading: LoadProgress? = null,
    val decorations: Map<String, PortraitDecoration> = emptyMap(),
    val backups: List<BackupInfo> = emptyList(),
    val sourceDialog: SourceDialogState? = null,
    val editor: EditorState? = null,
    val decorationDialog: DecorationDialogState? = null,
    val decorationColors: DecorationColorsState? = null,
    val restoreDialog: RestoreDialogState? = null,
    val favoritesDialog: FavoritesDialogState? = null,
    val notesSyncDialog: NotesSyncDialogState? = null,
    /** Режим изменения порядка на сетке; `null`, когда он выключен. */
    val reorder: ReorderState? = null,
    /** Идущая анимация обмена двух портретов. */
    val swapAnimation: SwapAnimation? = null,
    val busy: Busy? = null,
    val notice: Notice? = null,
) {
    /** Разрешено ли менять порядок персонажей в файлах выбранного аккаунта. */
    val canReorderCharacters: Boolean
        get() = accountId != null && (!canDetectGameProcess || gameRunning == false)

    /** Есть ли хотя бы одна копия с портретом [characterId]. */
    fun hasBackups(characterId: String) = backups.any { characterId in it.characterIds }

    /** Украшение персонажа [characterId] или пустое, если его нет. */
    fun decorationOf(characterId: String) = decorations[characterId] ?: PortraitDecoration()

    /** Заменяет картинки у перечисленных персонажей, порядок сетки не меняется. */
    fun withPortraitImages(images: Map<String, ImageBitmap>) = copy(
        portraits = portraits.map { item -> images[item.characterId]?.let { PortraitItem(item.characterId, it) } ?: item },
    )
}
