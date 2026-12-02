package com.layzen.bdotools.feature.uieditor.presentation.ui.character

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.layout.ContentScale
import com.layzen.bdotools.core.game.CharacterClass
import com.layzen.bdotools.feature.uieditor.domain.skill.CharacterSkills
import com.layzen.bdotools.feature.uieditor.presentation.state.SkillsState
import com.layzen.bdotools.feature.uieditor.presentation.ui.SlotsDimens
import com.layzen.bdotools.feature.uieditor.resources.Res
import com.layzen.bdotools.feature.uieditor.resources.slots_character_hint
import com.layzen.bdotools.feature.uieditor.resources.slots_character_skills
import com.layzen.bdotools.uikit.icons.icon
import com.layzen.bdotools.uikit.theme.AppTheme
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/**
 * Карточка персонажа при наведении на выбор персонажа: текущий портрет, под ним класс с иконкой, имя и сколько навыков
 * в слотах перезарядки; внизу — что умения и заметки у каждого персонажа свои.
 */
@Composable
internal fun CharacterCard(skills: SkillsState, character: CharacterSkills) {
    val colors = AppTheme.colors
    val dimens = AppTheme.dimens
    val classKey = skills.classOf(character)
    // ширина — по портрету: текст под ним переносится в его ширину
    Column(Modifier.width(SlotsDimens.cardPortraitWidth), verticalArrangement = Arrangement.spacedBy(dimens.spaceXs)) {
        Box(Modifier.size(SlotsDimens.cardPortraitWidth, SlotsDimens.cardPortraitHeight).background(colors.backgroundInput)) {
            skills.portraits[character.characterNo]?.let { Image(it, null, Modifier.matchParentSize(), contentScale = ContentScale.Crop, filterQuality = FilterQuality.Medium) }
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(dimens.spaceXs)) {
            CharacterClassIcon(classKey, colors.textBeige)
            Text(className(classKey), style = AppTheme.typography.bodyBold, color = colors.textBeige)
        }
        skills.names[character.characterNo]?.let { Text(it, style = AppTheme.typography.sectionTitle, color = colors.accentGold) }
        Text(stringResource(Res.string.slots_character_skills, character.slots.size), style = AppTheme.typography.bodyBold, color = colors.textPrimary)
        Text(stringResource(Res.string.slots_character_hint), style = AppTheme.typography.caption, color = colors.textMuted)
    }
}
