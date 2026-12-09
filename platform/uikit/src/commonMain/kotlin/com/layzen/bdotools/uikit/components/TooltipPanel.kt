package com.layzen.bdotools.uikit.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import com.layzen.bdotools.uikit.theme.AppTheme

/** Подложка подсказки со стандартной рамкой. */
@Composable
fun TooltipPanel(content: @Composable () -> Unit) {
    TooltipPanel(framed = true, content = content)
}

/**
 * Подложка подсказки, как у тултипов игры: тёмное тело в двойной рамке — внешняя бронзовая, внутренняя тонкая
 * графитовая с зазором, — и небольшая тень, как у меню: так подсказка отделяется от того, над чем всплыла.
 * [framed] отключает контуры. [padded] оставляет место внутри рамки; карточки умений рисуются без него.
 * Крупные блоки внутри — [TooltipSection].
 */
@Composable
fun TooltipPanel(framed: Boolean, padded: Boolean = true, content: @Composable () -> Unit) {
    val dimens = AppTheme.dimens
    val colors = AppTheme.colors
    val frame = if (framed) {
        val outline = Modifier.border(dimens.borderWidth, colors.borderSelected)
        if (padded) outline.padding(dimens.tooltipFrameGap)
            .border(dimens.borderWidth, colors.border)
            .padding(horizontal = dimens.spaceS, vertical = dimens.spaceXs)
        else outline
    } else Modifier
    Box(
        Modifier
            .shadow(dimens.menuShadow)
            .background(colors.backgroundDeep)
            .then(frame),
    ) { content() }
}
