package com.layzen.bdotools.uikit.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import com.layzen.bdotools.uikit.theme.AppTheme

/**
 * Содержимое строки-заголовка сворачиваемой группы в списке (класс в списке комбо): треугольник [open], картинка [icon]
 * и название тем же шрифтом, что и пункты списка. Нажатие и подсветку даёт строка, в которую его ставят (пункт
 * [OptionsMenu]), поэтому заголовок выглядит как пункт.
 */
@Composable
fun ListGroupHeader(text: String, open: Boolean, modifier: Modifier = Modifier, icon: (@Composable () -> Unit)? = null) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(AppTheme.dimens.spaceS)) {
        ExpandArrow(open)
        icon?.invoke()
        Text(text, style = AppTheme.typography.bodyBold, color = AppTheme.colors.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}
