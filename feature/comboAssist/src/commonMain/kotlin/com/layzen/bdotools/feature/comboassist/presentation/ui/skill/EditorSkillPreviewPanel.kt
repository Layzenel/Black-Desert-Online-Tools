package com.layzen.bdotools.feature.comboassist.presentation.ui.skill

import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.layzen.bdotools.core.skill.domain.SkillDetails
import com.layzen.bdotools.uikit.components.TooltipPanel
import com.layzen.bdotools.uikit.components.verticalScrollbar
import kotlinx.coroutines.delay

/** Карточка в фиксированной области редактора. Колесо прокручивает её, пока курсор над панелью. */
@Composable
internal fun EditorSkillPreviewPanel(target: EditorSkillPreview?, modifier: Modifier = Modifier) {
    var shown by remember { mutableStateOf<EditorSkillPreview?>(null) }
    val interaction = remember { MutableInteractionSource() }
    val hovered by interaction.collectIsHoveredAsState()
    LaunchedEffect(target, hovered) {
        if (target != null) {
            shown = target
        } else if (!hovered) {
            delay(PREVIEW_HIDE_DELAY_MS)
            shown = null
        }
    }
    Box(modifier) {
        shown?.let { preview ->
            Box(Modifier.hoverable(interaction)) {
                key(preview) {
                    val details by produceState<Result<SkillDetails?>?>(null, preview) {
                        value = Result.success(preview.loadDetails(preview.item.skillNo))
                    }
                    val scroll = rememberScrollState()
                    TooltipPanel(framed = true, padded = false) {
                        Box(Modifier.verticalScrollbar(scroll).verticalScroll(scroll)) {
                            SkillTooltipCard(
                                preview.item, details?.getOrNull(),
                                loading = details == null,
                            )
                        }
                    }
                }
            }
        }
    }
}

// Даём перевести курсор с умения на карточку, прежде чем скрыть её.
private const val PREVIEW_HIDE_DELAY_MS = 250L / 3
