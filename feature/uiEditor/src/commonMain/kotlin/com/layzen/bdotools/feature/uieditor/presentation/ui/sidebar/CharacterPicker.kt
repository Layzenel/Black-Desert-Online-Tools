package com.layzen.bdotools.feature.uieditor.presentation.ui.sidebar

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import com.layzen.bdotools.core.game.CharacterClass
import com.layzen.bdotools.feature.uieditor.presentation.event.SlotsEvent
import com.layzen.bdotools.feature.uieditor.presentation.state.SkillsState
import com.layzen.bdotools.feature.uieditor.presentation.ui.SlotsDimens
import com.layzen.bdotools.feature.uieditor.presentation.ui.character.CharacterCard
import com.layzen.bdotools.feature.uieditor.presentation.ui.character.CharacterClassIcon
import com.layzen.bdotools.feature.uieditor.presentation.ui.character.characterLine
import com.layzen.bdotools.feature.uieditor.resources.Res
import com.layzen.bdotools.feature.uieditor.resources.slots_character_none
import com.layzen.bdotools.feature.uieditor.resources.slots_skills_unavailable
import com.layzen.bdotools.uikit.components.DropdownSelect
import com.layzen.bdotools.uikit.components.WarningText
import com.layzen.bdotools.uikit.icons.icon
import com.layzen.bdotools.uikit.theme.AppTheme
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/** Пункт «Выбрать персонажа» в списке: персонаж не выбран. */
private const val NONE = -1

/**
 * Персонаж, чьи навыки и надписи в слотах перезарядки, — отдельным блоком между разделителями: это контекст
 * редактора, а не пресет. В списке и в поле — одна строка: иконка класса, класс, имя и подпись с портрета
 * ([characterLine]); при наведении на пункт или на поле справа — карточка с портретом ([CharacterCard]). Навыки
 * выбранного персонажа попадают в редактор, «Применить» записывает их ему.
 */
@Composable
internal fun CharacterPicker(skills: SkillsState, onEvent: (SlotsEvent) -> Unit) {
    val tint = AppTheme.colors.textBeige
    Column(verticalArrangement = Arrangement.spacedBy(AppTheme.dimens.spaceS)) {
        DropdownSelect(
            selected = skills.characters.indexOfFirst { it.characterNo == skills.selected },
            options = listOf(NONE) + skills.characters.indices,
            onSelect = { index -> onEvent(SlotsEvent.SelectCharacter(skills.characters.getOrNull(index)?.characterNo)) },
            label = { index ->
                skills.characters.getOrNull(index)?.let { characterLine(skills, it) } ?: stringResource(Res.string.slots_character_none)
            },
            modifier = Modifier.fillMaxWidth(),
            icon = { index -> skills.characters.getOrNull(index)?.let { CharacterClassIcon(skills.classOf(it), tint) } },
            hoverCard = { index -> skills.characters.getOrNull(index)?.let { character -> { CharacterCard(skills, character) } } },
        )
        if (skills.catalogFailed) WarningText(stringResource(Res.string.slots_skills_unavailable))
    }
}
