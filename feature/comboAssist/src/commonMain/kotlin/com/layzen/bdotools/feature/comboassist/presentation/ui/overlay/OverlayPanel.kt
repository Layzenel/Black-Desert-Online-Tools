package com.layzen.bdotools.feature.comboassist.presentation.ui.overlay

import androidx.compose.runtime.Composable
import com.layzen.bdotools.uikit.components.OverlaySurface

/** Подложка окон трекера: игровая панель или, пока трекер ведёт комбо под гневом Чёрного духа ([rage]), [RagePanel]. */
@Composable
internal fun OverlayPanel(rage: Boolean, content: @Composable () -> Unit) {
    if (rage) RagePanel(content) else OverlaySurface(content = content)
}
