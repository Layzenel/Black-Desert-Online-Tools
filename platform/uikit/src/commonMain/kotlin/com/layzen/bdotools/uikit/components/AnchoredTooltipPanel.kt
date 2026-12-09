package com.layzen.bdotools.uikit.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import com.layzen.bdotools.uikit.theme.AppTheme

/** Панель с уголком по центру стороны, обращённой к кнопке. */
@Composable
internal fun AnchoredTooltipPanel(side: TooltipSide, framed: Boolean = true, padded: Boolean = true, content: @Composable () -> Unit) {
    if (!framed) return TooltipPanel(framed = false, content = content)
    val dimens = AppTheme.dimens
    val colors = AppTheme.colors
    val arrow = dimens.tooltipPointerSize
    Box(
        Modifier.drawWithContent {
            drawContent()
            val a = arrow.toPx()
            val x = size.width / 2
            val y = size.height / 2
            val path = Path().apply {
                when (side) {
                    TooltipSide.Top -> { moveTo(x - a, a); lineTo(x, 0f); lineTo(x + a, a) }
                    TooltipSide.Bottom -> { moveTo(x - a, size.height - a); lineTo(x, size.height); lineTo(x + a, size.height - a) }
                    TooltipSide.Left -> { moveTo(a, y - a); lineTo(0f, y); lineTo(a, y + a) }
                    TooltipSide.Right -> { moveTo(size.width - a, y - a); lineTo(size.width, y); lineTo(size.width - a, y + a) }
                }
            }
            val fill = Path().apply { addPath(path); close() }
            drawPath(fill, colors.backgroundDeep)
            drawPath(path, colors.borderSelected, style = Stroke(dimens.borderWidth.toPx()))
        // Размер не зависит от стороны: иначе у края окна смена стороны меняла размер и запускала новый переворот.
        }.padding(arrow),
    ) { TooltipPanel(framed = true, padded = padded, content = content) }
}
