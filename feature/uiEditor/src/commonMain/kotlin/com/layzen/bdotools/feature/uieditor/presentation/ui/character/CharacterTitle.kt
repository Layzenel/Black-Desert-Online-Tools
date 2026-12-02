package com.layzen.bdotools.feature.uieditor.presentation.ui.character

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import com.layzen.bdotools.feature.uieditor.presentation.ui.SlotsDimens
import com.layzen.bdotools.feature.uieditor.resources.class_unknown
import com.layzen.bdotools.uikit.icons.icon
import org.jetbrains.compose.resources.painterResource
import com.layzen.bdotools.core.game.CharacterClass
import com.layzen.bdotools.feature.uieditor.domain.skill.CharacterSkills
import com.layzen.bdotools.feature.uieditor.presentation.state.SkillsState
import com.layzen.bdotools.feature.uieditor.resources.Res
import com.layzen.bdotools.feature.uieditor.resources.slots_character_class_unknown
import com.layzen.bdotools.feature.uieditor.resources.slots_character_item
import com.layzen.bdotools.feature.uieditor.resources.slots_character_item_memo
import com.layzen.bdotools.uikit.icons.title
import org.jetbrains.compose.resources.stringResource

/**
 * Подпись персонажа в две строки: имён в файлах игры нет, поэтому сверху класс и в скобках подпись с его портрета
 * в «Конструкторе портретов» (если есть), снизу — сколько навыков в слотах перезарядки.
 */
@Composable
internal fun characterTitle(skills: SkillsState, character: CharacterSkills): String {
    val className = className(skills.classOf(character))
    val caption = skills.labels[character.characterNo]?.caption
        ?: return stringResource(Res.string.slots_character_item, className, character.slots.size)
    return stringResource(Res.string.slots_character_item_memo, className, caption, character.slots.size)
}

/** Название класса по ключу `CharacterClass.key`; неизвестный или новый класс — «класс не определён». */
@Composable
internal fun className(classKey: String?): String =
    classKey?.let(CharacterClass::fromKey)?.let { stringResource(it.title) }
        ?: stringResource(Res.string.slots_character_class_unknown)

/**
 * Подпись персонажа в одну строку для списка выбора: класс, имя (из кэша клиента, если есть) и подпись с его портрета
 * в «Конструкторе портретов» (если есть). Длинную строку список обрезает многоточием.
 */
@Composable
internal fun characterLine(skills: SkillsState, character: CharacterSkills): String {
    // класс не определён — его не пишем: вместо иконки класса у строки знак вопроса
    val className = skills.classOf(character)?.let(CharacterClass::fromKey)?.let { stringResource(it.title) }
    // заметка — то же название класса (значок класса на портрете) — не повторяем
    val caption = skills.labels[character.characterNo]?.caption?.takeUnless { it.trim().equals(className, ignoreCase = true) }
    return listOfNotNull(className, skills.names[character.characterNo], caption).joinToString(" · ")
}

/** Иконка класса персонажа (белый силуэт в цвете [tint]); класс не определён — знак вопроса. */
@Composable
internal fun CharacterClassIcon(classKey: String?, tint: Color, modifier: Modifier = Modifier.size(SlotsDimens.classIcon)) {
    val icon = classKey?.let(CharacterClass::fromKey)?.icon ?: Res.drawable.class_unknown
    Image(painterResource(icon), null, modifier, colorFilter = ColorFilter.tint(tint))
}
