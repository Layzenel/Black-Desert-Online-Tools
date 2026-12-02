package com.layzen.bdotools.feature.portraitconstructor.presentation.ui.decoration

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import com.layzen.bdotools.feature.portraitconstructor.resources.Res
import com.layzen.bdotools.feature.portraitconstructor.resources.menu_edit
import com.layzen.bdotools.feature.portraitconstructor.resources.portraits_character_name_label
import com.layzen.bdotools.feature.portraitconstructor.resources.portraits_character_name_use
import com.layzen.bdotools.uikit.components.IconAction
import com.layzen.bdotools.uikit.theme.AppShapes
import com.layzen.bdotools.uikit.theme.AppTheme
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/**
 * Плашка «Имя персонажа в игре: имя» под предпросмотром (имя золотом) и в её конце значок-карандаш «Использовать как
 * заметку» — [onUse]: окно узкое, подпись действия — в подсказке.
 */
@Composable
internal fun CharacterNameRow(name: String, onUse: () -> Unit) {
    val colors = AppTheme.colors
    val dimens = AppTheme.dimens
    Row(
        Modifier
            .fillMaxWidth()
            .background(colors.backgroundRaised, AppShapes.Small)
            .border(dimens.borderWidth, colors.border, AppShapes.Small)
            .padding(horizontal = dimens.spaceS, vertical = dimens.spaceS),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(dimens.spaceXs),
    ) {
        Text(stringResource(Res.string.portraits_character_name_label), style = AppTheme.typography.bodyBold, color = colors.textBeige, maxLines = 1)
        Text(
            name,
            Modifier.weight(1f),
            style = AppTheme.typography.bodyBold,
            color = colors.accentGold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        IconAction(painterResource(Res.drawable.menu_edit), stringResource(Res.string.portraits_character_name_use), onUse)
    }
}
