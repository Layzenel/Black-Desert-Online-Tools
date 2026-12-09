package com.layzen.bdotools.feature.uieditor.presentation.ui.dialog

import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.layzen.bdotools.feature.uieditor.presentation.event.SlotsEvent
import com.layzen.bdotools.feature.uieditor.presentation.state.SkillsState
import com.layzen.bdotools.feature.uieditor.presentation.ui.skill.SkillTooltip
import com.layzen.bdotools.uikit.components.TooltipPanel
import com.layzen.bdotools.uikit.components.verticalScrollbar
import com.layzen.bdotools.uikit.theme.AppTheme
import kotlinx.coroutines.delay

/** Подсказка слева от выбора умений; остаётся открытой для перевода курсора и прокрутки. */
@Composable
internal fun SkillPickerPreviewPanel(skillNo: Int?, skills: SkillsState, onEvent: (SlotsEvent) -> Unit) {
    var shown by remember { mutableStateOf<Int?>(null) }
    val interaction = remember { MutableInteractionSource() }
    val hovered by interaction.collectIsHoveredAsState()
    LaunchedEffect(skillNo, hovered) {
        if (skillNo != null) shown = skillNo
        else if (!hovered) {
            delay(PREVIEW_HIDE_DELAY_MS)
            shown = null
        }
    }
    Box(Modifier.padding(end = AppTheme.dimens.spaceS)) {
        shown?.let { number ->
            key(number) {
                val scroll = rememberScrollState()
                Box(Modifier.hoverable(interaction).verticalScrollbar(scroll).verticalScroll(scroll)) {
                    TooltipPanel(framed = true, padded = false) { SkillTooltip(number, skills, onEvent) }
                }
            }
        }
    }
}

private const val PREVIEW_HIDE_DELAY_MS = 250L / 3
