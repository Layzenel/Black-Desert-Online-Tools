package com.layzen.bdotools.feature.comboassist.presentation.ui.skill

import androidx.compose.runtime.MutableState
import androidx.compose.runtime.compositionLocalOf
import com.layzen.bdotools.core.skill.domain.SkillDetails
import com.layzen.bdotools.feature.comboassist.presentation.state.SkillItem

/** Источник карточки и способ загрузить её подробности. */
internal class EditorSkillPreview(
    val item: SkillItem,
    val cell: CellNote?,
    val loadDetails: suspend (Int) -> SkillDetails?,
)

/** Отдельная область карточки есть только в редакторе комбо. */
internal val LocalEditorSkillPreview = compositionLocalOf<MutableState<EditorSkillPreview?>?> { null }
