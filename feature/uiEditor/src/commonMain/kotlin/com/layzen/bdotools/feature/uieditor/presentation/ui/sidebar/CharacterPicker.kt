package com.layzen.bdotools.feature.uieditor.presentation.ui.sidebar

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.layzen.bdotools.feature.uieditor.presentation.event.SlotsEvent
import com.layzen.bdotools.feature.uieditor.presentation.state.SkillsState
import com.layzen.bdotools.feature.uieditor.presentation.ui.character.CharacterCard
import com.layzen.bdotools.feature.uieditor.presentation.ui.character.CharacterClassIcon
import com.layzen.bdotools.feature.uieditor.presentation.ui.character.characterLine
import com.layzen.bdotools.feature.uieditor.resources.Res
import com.layzen.bdotools.feature.uieditor.resources.slots_character_none
import com.layzen.bdotools.feature.uieditor.resources.slots_skills_unavailable
import com.layzen.bdotools.uikit.components.DropdownSelect
import com.layzen.bdotools.uikit.components.WarningText
import com.layzen.bdotools.uikit.theme.AppTheme
import org.jetbrains.compose.resources.stringResource

/**
 * Персонаж, чьи навыки и надписи в слотах перезарядки, — отдельным блоком между разделителями: это контекст
 * редактора, а не пресет. В списке и в поле — одна строка: иконка класса, класс, имя и подпись с портрета
 * ([characterLine]); при наведении на пункт или на поле справа — карточка с портретом ([CharacterCard]). Навыки
 * выбранного персонажа попадают в редактор, «Применить» записывает их ему.
 */
@Composable
internal fun CharacterPicker(skills: SkillsState, onEvent: (SlotsEvent) -> Unit) {
    val tint = AppTheme.colors.textBeige
    val selected = skills.selectedCharacter
    Column(verticalArrangement = Arrangement.spacedBy(AppTheme.dimens.spaceS)) {
        DropdownSelect(
            selected = selected,
            options = skills.characters,
            onSelect = { onEvent(SlotsEvent.SelectCharacter(it.characterNo)) },
            label = { characterLine(skills, it) },
            modifier = Modifier.fillMaxWidth(),
            fieldText = if (selected == null) stringResource(Res.string.slots_character_none) else null,
            icon = { CharacterClassIcon(skills.classOf(it), tint) },
            hoverCard = { character -> { CharacterCard(skills, character) } },
        )
        if (skills.catalogFailed) WarningText(stringResource(Res.string.slots_skills_unavailable))
    }
}
