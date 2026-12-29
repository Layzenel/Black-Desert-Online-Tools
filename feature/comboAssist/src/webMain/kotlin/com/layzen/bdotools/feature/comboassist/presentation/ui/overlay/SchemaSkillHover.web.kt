package com.layzen.bdotools.feature.comboassist.presentation.ui.overlay

import androidx.compose.runtime.Composable
import com.layzen.bdotools.core.skill.domain.SkillDetails
import com.layzen.bdotools.feature.comboassist.presentation.state.SkillItem

/** В браузере отдельного системного окна оверлея нет. */
@Composable
internal actual fun SchemaSkillHover(
    item: SkillItem?,
    loadDetails: suspend (Int) -> SkillDetails?,
    preferVertical: Boolean,
    content: @Composable () -> Unit,
) = content()
