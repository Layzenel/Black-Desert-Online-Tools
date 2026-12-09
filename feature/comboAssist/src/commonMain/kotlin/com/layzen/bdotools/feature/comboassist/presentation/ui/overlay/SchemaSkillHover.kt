package com.layzen.bdotools.feature.comboassist.presentation.ui.overlay

import androidx.compose.runtime.Composable
import com.layzen.bdotools.core.skill.domain.SkillDetails
import com.layzen.bdotools.feature.comboassist.presentation.state.SkillItem

/** Карточка умения реального оверлея в отдельном системном окне: не расширяет и не обрезается окном схемы. */
@Composable
internal expect fun SchemaSkillHover(
    item: SkillItem?,
    loadDetails: suspend (Int) -> SkillDetails?,
    content: @Composable () -> Unit,
)
