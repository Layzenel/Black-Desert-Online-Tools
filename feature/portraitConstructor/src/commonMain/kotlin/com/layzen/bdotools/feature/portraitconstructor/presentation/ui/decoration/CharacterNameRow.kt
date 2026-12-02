package com.layzen.bdotools.feature.portraitconstructor.presentation.ui.decoration

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import com.layzen.bdotools.feature.portraitconstructor.resources.Res
import com.layzen.bdotools.feature.portraitconstructor.resources.menu_edit
import com.layzen.bdotools.feature.portraitconstructor.resources.portraits_character_name_use
import com.layzen.bdotools.uikit.components.ToolbarButton
import com.layzen.bdotools.uikit.theme.AppTheme
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/**
 * Имя персонажа под предпросмотром (золотом) и рядом кнопка-значок «Использовать как заметку» — [onUse]: окно узкое,
 * подпись кнопки — в подсказке.
 */
@Composable
internal fun CharacterNameRow(name: String, onUse: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(AppTheme.dimens.spaceS)) {
        Text(
            name,
            Modifier.weight(1f, fill = false),
            style = AppTheme.typography.sectionTitle,
            color = AppTheme.colors.accentGold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        ToolbarButton(painterResource(Res.drawable.menu_edit), stringResource(Res.string.portraits_character_name_use), onUse)
    }
}
