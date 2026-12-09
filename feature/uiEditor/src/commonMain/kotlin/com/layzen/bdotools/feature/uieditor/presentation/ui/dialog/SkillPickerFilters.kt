package com.layzen.bdotools.feature.uieditor.presentation.ui.dialog

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import com.layzen.bdotools.core.game.CharacterClass
import com.layzen.bdotools.core.skill.domain.SkillStance
import com.layzen.bdotools.feature.uieditor.presentation.event.SlotsEvent
import com.layzen.bdotools.feature.uieditor.presentation.state.SlotsDialog
import com.layzen.bdotools.feature.uieditor.presentation.ui.SlotsDimens
import com.layzen.bdotools.feature.uieditor.presentation.ui.character.className
import com.layzen.bdotools.feature.uieditor.resources.*
import com.layzen.bdotools.uikit.components.CheckBox
import com.layzen.bdotools.uikit.components.DropdownSelect
import com.layzen.bdotools.uikit.icons.icon
import com.layzen.bdotools.uikit.theme.AppTheme
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/**
 * Шапка выбора: иконка и название класса персонажа, стойка списком (у класса «Освобождения» её нет) и у наследия —
 * «Скрыть умения «Абсолют»» и всегда — «Скрыть PvE контроли» для плашек навыков,
 * если у класса есть «Абсолют» с вариантом «Мощь» ([showHideAbsolute]). У пробуждения «Мощи» нет и так:
 * её прячет сама стойка.
 */
@Composable
internal fun SkillPickerFilters(dialog: SlotsDialog.PickSkill, showHideAbsolute: Boolean, onEvent: (SlotsEvent) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(AppTheme.dimens.spaceS)) {
        CharacterClass.fromKey(dialog.classKey)?.let {
            Image(
                painterResource(it.icon),
                contentDescription = null,
                modifier = Modifier.size(SlotsDimens.classIcon),
                colorFilter = ColorFilter.tint(AppTheme.colors.textBeige),
            )
        }
        Text(className(dialog.classKey), style = AppTheme.typography.bodyBold, color = AppTheme.colors.textPrimary, modifier = Modifier.weight(1f))
        // У класса «Освобождения» стоек нет: выбирать нечего
        if (dialog.filterStance != null) {
            DropdownSelect(
                selected = dialog.stance,
                options = SkillStance.entries,
                onSelect = { onEvent(SlotsEvent.SkillStanceChanged(it)) },
                label = { stanceTitle(it) },
                modifier = Modifier.width(SlotsDimens.stanceSelectWidth),
            )
        }
    }
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(AppTheme.dimens.spaceL)) {
        if (dialog.filterStance == SkillStance.Succession && showHideAbsolute) {
            PickerCheckBox(stringResource(Res.string.slots_skill_hide_absolute), dialog.hideAbsolute) {
                onEvent(SlotsEvent.SkillHideAbsoluteChanged(it))
            }
        }
        PickerCheckBox(stringResource(Res.string.slots_skill_hide_pve_controls), dialog.hidePveControls) {
            onEvent(SlotsEvent.SkillHidePveControlsChanged(it))
        }
    }
}

@Composable
private fun PickerCheckBox(text: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(AppTheme.dimens.spaceS)) {
        CheckBox(checked, onCheckedChange = onCheckedChange)
        Text(text, style = AppTheme.typography.bodyBold, color = AppTheme.colors.textBeige)
    }
}

@Composable
private fun stanceTitle(stance: SkillStance): String = stringResource(
    when (stance) {
        SkillStance.Succession -> Res.string.slots_stance_succession
        SkillStance.Awakening -> Res.string.slots_stance_awakening
    },
)
