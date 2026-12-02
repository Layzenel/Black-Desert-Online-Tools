package com.layzen.bdotools.feature.portraitconstructor.presentation.ui.grid

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import com.layzen.bdotools.uikit.theme.AppTheme

/** Затемнение под именем: портрет под ним остаётся виден. */
private const val NAME_BACKDROP_ALPHA = 0.75f

/** Имя персонажа [name] золотом на тёмной полосе во всю ширину портрета. */
@Composable
internal fun PortraitName(name: String, modifier: Modifier = Modifier) {
    Text(
        name,
        modifier
            .fillMaxWidth()
            .background(AppTheme.colors.backgroundDeep.copy(alpha = NAME_BACKDROP_ALPHA))
            .padding(vertical = AppTheme.dimens.spaceXs),
        style = AppTheme.typography.bodyBold,
        color = AppTheme.colors.accentGold,
        textAlign = TextAlign.Center,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
    )
}
