package com.layzen.bdotools.feature.uieditor.presentation.ui.dialog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import com.layzen.bdotools.core.skill.domain.SkillStance
import com.layzen.bdotools.core.skill.domain.SkillSearch
import com.layzen.bdotools.core.skill.domain.keyVariants
import com.layzen.bdotools.composable.skill.KeyRecorder
import com.layzen.bdotools.composable.skill.SkillTooltipDimens
import com.layzen.bdotools.composable.skill.rememberKeyLabel
import com.layzen.bdotools.feature.uieditor.domain.skill.SkillPickerOrder
import com.layzen.bdotools.feature.uieditor.presentation.event.SlotsEvent
import com.layzen.bdotools.feature.uieditor.presentation.state.SkillsState
import com.layzen.bdotools.feature.uieditor.presentation.state.SlotsDialog
import com.layzen.bdotools.feature.uieditor.presentation.ui.SlotsDimens
import com.layzen.bdotools.feature.uieditor.presentation.ui.skill.SkillEffectsPlate
import com.layzen.bdotools.feature.uieditor.resources.*
import com.layzen.bdotools.uikit.components.ActionButton
import com.layzen.bdotools.uikit.components.ActionButtonState
import com.layzen.bdotools.uikit.components.DescriptionText
import com.layzen.bdotools.uikit.components.OptionGroup
import com.layzen.bdotools.uikit.components.InputField
import com.layzen.bdotools.uikit.components.ModalWindow
import com.layzen.bdotools.uikit.components.IconAction
import com.layzen.bdotools.uikit.components.verticalScrollbar
import com.layzen.bdotools.uikit.theme.AppTheme
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/**
 * «Добавить умение» (в заголовке — номер слота, для которого выбирают): навыки последнего ранга класса и стойки персонажа в редакторе из справочника, с поиском по
 * названию и клавишам активации. Клик по навыку ставит его в слот; наведение на плашку — его тултип слева от окна.
 * Сначала — навыки, которые уже стоят в слотах перезарядки ([slotted]: `SkillNo` → номер слота), по номеру слота
 * (номер — на плашке); за ними остальные по алфавиту. Сортировка по эффектам группирует защиту или контроли.
 */
@Composable
internal fun SkillPickerDialog(dialog: SlotsDialog.PickSkill, skills: SkillsState, slotted: Map<Int, Int>, onEvent: (SlotsEvent) -> Unit) {
    val close = { onEvent(SlotsEvent.CloseDialog) }
    val language = stringResource(Res.string.slots_skill_names_language)
    var order by remember { mutableStateOf(SkillPickerOrder.Slots) }
    var recordedActions by remember { mutableStateOf(emptySet<String>()) }
    var recording by remember { mutableStateOf(false) }
    val keyLabel = rememberKeyLabel(skills.keyBindings)
    if (recording) {
        KeyRecorder(skills.keyBindings) { actions ->
            recording = false
            if (actions.isNotEmpty()) {
                recordedActions = actions
                onEvent(SlotsEvent.SkillQueryChanged(actions.joinToString(" + ", transform = keyLabel)))
            }
        }
        return
    }
    val search = SkillSearch(dialog.query, recordedActions, keyLabel, stringResource(Res.string.slots_skill_key_aliases))
    val choices = remember(skills.catalog, dialog.classKey, dialog.filterStance, dialog.hideAbsolute, language, slotted) {
        skills.catalog?.choicesFor(dialog.classKey, dialog.filterStance, dialog.hideAbsolute).orEmpty()
            .entries.sortedWith(compareBy({ slotted[it.key] ?: Int.MAX_VALUE }, { it.value.name(language).lowercase() }))
    }
    val found = choices.filter { (skillNo, skill) ->
        val variants = skills.details[skillNo]?.texts?.values.orEmpty().flatMap { keyVariants(it.command) }.distinct()
        search.matches(skill.name(language), variants)
    }.sortedByDescending { order.rank(skills.effectsOf(it.key), dialog.hidePveControls) }
    // Навык, чей тултип слева от окна; только вид, поэтому не в состоянии экрана
    var tooltipSkill by remember { mutableStateOf<Int?>(null) }
    // Окно — по самому длинному навыку и не уже обычного; только растёт, чтобы не дёргаться при вводе поиска
    var widest by remember { mutableStateOf(SlotsDimens.dialogWidth) }
    val density = LocalDensity.current
    ModalWindow(
        title = stringResource(Res.string.slots_skill_picker_title, dialog.slot.number),
        onDismissRequest = close,
        modifier = Modifier
            .widthIn(min = widest)
            .width(IntrinsicSize.Max)
            .onSizeChanged { size -> with(density) { size.width.toDp() }.let { if (it > widest) widest = it } },
        footer = { ActionButton(ActionButtonState.Neutral(stringResource(Res.string.slots_cancel), onClick = close, tooltip = stringResource(Res.string.slots_cancel_tooltip))) },
        asideWidth = SkillTooltipDimens.width + AppTheme.dimens.spaceS,
        aside = { SkillPickerPreviewPanel(tooltipSkill, skills, onEvent) },
    ) {
        Column(Modifier.padding(AppTheme.dimens.spaceL), verticalArrangement = Arrangement.spacedBy(AppTheme.dimens.spaceS)) {
            val hasAbsoluteWithPrime = remember(skills.catalog, dialog.classKey) {
                skills.catalog?.choicesFor(dialog.classKey, SkillStance.Succession, hideAbsoluteWithPrime = false)
                    .orEmpty().values.any { it.hasPrimeVariant }
            }
            SkillPickerFilters(dialog, showHideAbsolute = hasAbsoluteWithPrime, onEvent)
            InputField(
                value = dialog.query,
                onValueChange = {
                    recordedActions = emptySet()
                    onEvent(SlotsEvent.SkillQueryChanged(it))
                },
                modifier = Modifier.fillMaxWidth(),
                placeholder = stringResource(Res.string.slots_skill_search),
                leading = {
                    IconAction(
                        icon = painterResource(Res.drawable.menu_keyboard),
                        onClick = { recording = true },
                        description = stringResource(Res.string.slots_skill_start_keys),
                    )
                },
            )
            OptionGroup(
                selected = order,
                options = SkillPickerOrder.entries,
                onSelect = { order = it },
                label = { stringResource(when (it) {
                    SkillPickerOrder.Slots -> Res.string.slots_skill_sort_slots
                    SkillPickerOrder.Protection -> Res.string.slots_skill_sort_protection
                    SkillPickerOrder.Control -> Res.string.slots_skill_sort_controls
                }) },
                modifier = Modifier.fillMaxWidth(),
            )
            DescriptionText(stringResource(Res.string.slots_skill_picker_tooltip_hint), Modifier.ignoreIntrinsicWidth())
            val scroll = rememberScrollState()
            Column(Modifier.heightIn(max = SlotsDimens.skillListHeight).verticalScrollbar(scroll).verticalScroll(scroll)) {
                found.forEach { (skillNo, skill) ->
                    key(skillNo) {
                        SkillChoice(
                            name = skill.name(language),
                            slotNumber = slotted[skillNo],
                            icon = skills.icons[skill.icon],
                            effects = {
                                SkillEffectsPlate(
                                    skills.effectsOf(skillNo),
                                    skills.details[skillNo]?.text(language),
                                    skills.keyBindings,
                                    dialog.hidePveControls,
                                )
                            },
                            onPick = { onEvent(SlotsEvent.PickSkill(skillNo)) },
                            onTooltip = { show ->
                                if (show) tooltipSkill = skillNo else if (tooltipSkill == skillNo) tooltipSkill = null
                            },
                        )
                    }
                }
            }
            if (found.isEmpty()) DescriptionText(stringResource(Res.string.slots_skill_nothing_found))
        }
    }
}
