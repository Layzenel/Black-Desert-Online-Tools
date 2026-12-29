package com.layzen.bdotools.feature.comboassist.presentation.ui.overlay

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.layzen.bdotools.composable.overlay.ScaledOverlay
import com.layzen.bdotools.core.skill.domain.SkillDetails
import com.layzen.bdotools.feature.comboassist.domain.combo.OverlayStyle
import com.layzen.bdotools.feature.comboassist.domain.combo.cells
import com.layzen.bdotools.feature.comboassist.domain.graph.ComboGraph
import com.layzen.bdotools.feature.comboassist.domain.tracker.PlannedStep
import com.layzen.bdotools.feature.comboassist.presentation.state.ComboState
import com.layzen.bdotools.feature.comboassist.presentation.state.OverlayState

/** Первые шаги выбранного комбо в режиме под курсором, независимо от живого распознавания. */
@Composable
internal fun TrackerStylePreview(style: OverlayStyle, state: ComboState, loadDetails: suspend (Int) -> SkillDetails?) {
    val combo = state.tracked ?: return
    val example = remember(combo) {
        val graph = ComboGraph.of(combo)
        val nodes = generateSequence(graph.start.firstOrNull()) { it.next.firstOrNull() }.take(3).distinctBy { it.id }
        OverlayState(
            plan = nodes.map { PlannedStep(it.skillNo, 0L, it) }.toList(),
            cellKeys = combo.cells().mapNotNull { (at, cell) -> cell.keys?.let { at to it } }.toMap(),
        )
    }
    ScaledOverlay(state.settings.comboScale, state.settings.comboOpacity) {
        ComboOverlayContent(combo.copy(overlayStyle = style), example, state.skills, loadDetails, state.settings, state.rageTracked)
    }
}
