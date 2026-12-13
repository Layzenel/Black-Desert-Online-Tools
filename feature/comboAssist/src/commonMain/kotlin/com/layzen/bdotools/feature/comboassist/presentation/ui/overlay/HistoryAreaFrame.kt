package com.layzen.bdotools.feature.comboassist.presentation.ui.overlay

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import com.layzen.bdotools.uikit.theme.AppTheme

/** Прозрачная рамка: нижняя иконка и полосы текста совпадают с шаблоном распознавания истории. */
@Composable
internal fun HistoryAreaFrame(modifier: Modifier) {
    val frame = AppTheme.colors.accentGold
    val guide = AppTheme.colors.textBeige
    val frameWidth = HistoryAreaDimens.frameWidth
    val guideWidth = HistoryAreaDimens.guideWidth
    Canvas(modifier) {
        val sx = size.width / HistoryAreaDimens.templateWidth
        val sy = size.height / HistoryAreaDimens.templateHeight
        val stroke = frameWidth.toPx()
        // Слабая заливка оставляет всю рамку доступной для перетаскивания в прозрачном системном окне.
        drawRect(frame.copy(alpha = HistoryAreaDimens.fillOpacity))
        drawRect(frame, Offset(stroke / 2, stroke / 2), Size(size.width - stroke, size.height - stroke), style = Stroke(stroke))
        drawRect(
            guide,
            Offset(HistoryAreaDimens.iconLeft * sx, HistoryAreaDimens.iconTop * sy),
            Size(HistoryAreaDimens.iconSize * sx, HistoryAreaDimens.iconSize * sy),
            style = Stroke(guideWidth.toPx()),
        )
        for ((top, bottom) in listOf(
            HistoryAreaDimens.middleTextTop to HistoryAreaDimens.middleTextBottom,
            HistoryAreaDimens.bottomTextTop to HistoryAreaDimens.bottomTextBottom,
        )) {
            drawRect(
                guide,
                Offset(HistoryAreaDimens.textLeft * sx, top * sy),
                Size(size.width - HistoryAreaDimens.textLeft * sx - stroke, (bottom - top) * sy),
                style = Stroke(guideWidth.toPx()),
            )
        }
    }
}
