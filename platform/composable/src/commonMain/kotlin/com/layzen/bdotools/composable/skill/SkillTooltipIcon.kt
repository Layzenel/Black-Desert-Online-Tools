package com.layzen.bdotools.composable.skill

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import com.layzen.bdotools.uikit.theme.AppTheme

/** Иконка в прозрачной контурной рамке с залитыми указателями по сторонам. */
@Composable
internal fun SkillTooltipIcon(icon: ImageBitmap?) {
    val frameColor = AppTheme.colors.actionButtonEdge
    Box(
        Modifier.drawBehind {
            scale(size.width / FRAME_SIDE, size.height / FRAME_SIDE, pivot = Offset.Zero) {
                drawRect(frameColor, Offset(9f, 9f), Size(46f, 46f), style = FrameStroke)
                drawRect(frameColor, Offset(11f, 11f), Size(42f, 42f), style = FrameStroke)
                repeat(4) { side ->
                    rotate(90f * side, pivot = FrameCenter) {
                        drawPath(InnerCorner, frameColor, style = FrameStroke)
                        drawPath(OuterChevron, frameColor, style = FrameStroke)
                        drawPath(InnerTriangle, frameColor)
                    }
                }
            }
        }.padding(SkillTooltipDimens.frameInset),
    ) {
        SkillIcon(icon, SkillTooltipDimens.icon)
    }
}

// Координаты контуров в квадрате прототипа, центр иконки совпадает с центром рамки.
private const val FRAME_SIDE = 64f
private val FrameCenter = Offset(FRAME_SIDE / 2, FRAME_SIDE / 2)
private val FrameStroke = Stroke(width = 0.75f)

private val InnerCorner = Path().apply {
    moveTo(13f, 19f)
    lineTo(13f, 13f)
    lineTo(19f, 13f)
}

private val OuterChevron = Path().apply {
    moveTo(26.5f, 7f)
    lineTo(32f, 1.5f)
    lineTo(37.5f, 7f)
}

private val InnerTriangle = Path().apply {
    moveTo(29.5f, 7f)
    lineTo(32f, 4.5f)
    lineTo(34.5f, 7f)
    close()
}
