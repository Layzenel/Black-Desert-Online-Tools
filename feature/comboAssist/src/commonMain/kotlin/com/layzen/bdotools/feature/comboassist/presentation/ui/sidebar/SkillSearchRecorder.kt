package com.layzen.bdotools.feature.comboassist.presentation.ui.sidebar

import androidx.compose.runtime.Composable
import com.layzen.bdotools.composable.skill.rememberKeyLabel
import com.layzen.bdotools.core.skill.domain.KeyBindings
import com.layzen.bdotools.feature.comboassist.presentation.ui.editor.KeyRecorder

/** Превращает записанную команду в поисковый запрос. При отмене передаёт null. */
@Composable
internal fun SkillSearchRecorder(onDone: (String?) -> Unit) {
    val keyLabel = rememberKeyLabel(KeyBindings.Default)
    KeyRecorder { actions ->
        onDone(actions.takeIf { it.isNotEmpty() }?.joinToString(" + ") { keyLabel(it) })
    }
}
