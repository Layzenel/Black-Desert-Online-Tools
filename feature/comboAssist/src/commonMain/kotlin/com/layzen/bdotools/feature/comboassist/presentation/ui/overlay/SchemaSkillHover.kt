package com.layzen.bdotools.feature.comboassist.presentation.ui.overlay

import androidx.compose.runtime.Composable
import com.layzen.bdotools.core.skill.domain.SkillDetails
import com.layzen.bdotools.feature.comboassist.presentation.state.SkillItem

/** Карточка умения в отдельном окне. [preferVertical] размещает её под иконкой или над ней вместо размещения сбоку. */
@Composable
internal expect fun SchemaSkillHover(
    item: SkillItem?,
    loadDetails: suspend (Int) -> SkillDetails?,
    preferVertical: Boolean = false,
    content: @Composable () -> Unit,
)
