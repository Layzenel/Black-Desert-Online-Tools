package com.layzen.bdotools.uikit.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import com.layzen.bdotools.uikit.theme.AppTheme

/**
 * Действие-значок без подложки кнопки — внутри поля или плашки, где кнопка была бы тяжёлой (карандаш у названия).
 * Белый силуэт [icon] бежевый, под курсором или с [highlighted] — золотой; подсказка [description] — что сделает нажатие.
 */
@Composable
fun IconAction(icon: Painter, description: String, onClick: () -> Unit, modifier: Modifier = Modifier, highlighted: Boolean = false) {
    val interaction = remember { MutableInteractionSource() }
    val hovered by interaction.collectIsHoveredAsState()
    val colors = AppTheme.colors
    HoverTooltip(description, modifier) {
        Image(
            icon,
            contentDescription = description,
            colorFilter = ColorFilter.tint(if (hovered || highlighted) colors.accentGold else colors.textBeige),
            modifier = Modifier
                .size(AppTheme.dimens.iconActionSize)
                .pointerHoverIcon(PointerIcon.Hand)
                .clickable(interaction, null, onClick = onClick),
        )
    }
}
