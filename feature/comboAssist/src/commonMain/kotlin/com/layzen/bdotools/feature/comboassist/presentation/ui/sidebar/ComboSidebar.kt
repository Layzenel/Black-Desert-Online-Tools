package com.layzen.bdotools.feature.comboassist.presentation.ui.sidebar

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import com.layzen.bdotools.core.skill.domain.SkillDetails
import com.layzen.bdotools.feature.comboassist.domain.skill.ComboStance
import com.layzen.bdotools.feature.comboassist.presentation.event.ComboEvent
import com.layzen.bdotools.feature.comboassist.presentation.state.ComboState
import com.layzen.bdotools.feature.comboassist.presentation.ui.ComboClassHeader
import com.layzen.bdotools.feature.comboassist.presentation.ui.ComboDimens
import com.layzen.bdotools.feature.comboassist.domain.combo.groupedByClass
import com.layzen.bdotools.feature.comboassist.presentation.ui.groupedMove
import com.layzen.bdotools.feature.comboassist.presentation.ui.editor.PaletteDrag
import com.layzen.bdotools.feature.comboassist.resources.Res
import com.layzen.bdotools.feature.comboassist.resources.combo_name_placeholder
import com.layzen.bdotools.feature.comboassist.resources.combo_rename_done_tooltip
import com.layzen.bdotools.feature.comboassist.resources.combo_rename_tooltip
import com.layzen.bdotools.feature.comboassist.resources.combo_new
import com.layzen.bdotools.feature.comboassist.resources.combo_new_tooltip
import com.layzen.bdotools.feature.comboassist.resources.combo_none
import com.layzen.bdotools.feature.comboassist.resources.combo_section_combo
import com.layzen.bdotools.feature.comboassist.resources.combo_section_class
import com.layzen.bdotools.feature.comboassist.resources.menu_add
import com.layzen.bdotools.feature.comboassist.resources.combo_stance_purgatum
import com.layzen.bdotools.feature.comboassist.resources.combo_stance_sacramentum
import com.layzen.bdotools.feature.comboassist.resources.combo_stance_awakening
import com.layzen.bdotools.feature.comboassist.resources.combo_stance_succession
import com.layzen.bdotools.feature.comboassist.resources.combo_untitled
import com.layzen.bdotools.uikit.components.DropdownSelect
import com.layzen.bdotools.uikit.components.ActionButton
import com.layzen.bdotools.uikit.components.ActionButtonState
import com.layzen.bdotools.uikit.components.SectionDivider
import com.layzen.bdotools.uikit.components.SectionHeader
import com.layzen.bdotools.uikit.icons.icon
import com.layzen.bdotools.uikit.icons.title
import com.layzen.bdotools.uikit.theme.AppTheme
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/** Меню слева: комбо и его класс, список умений, филлеры. Комбо всегда повторяется с первой ячейки. */
@Composable
internal fun ComboSidebarContent(state: ComboState, onEvent: (ComboEvent) -> Unit, loadDetails: suspend (Int) -> SkillDetails?, paletteDrag: PaletteDrag, skillListModifier: Modifier) {
    val tint = ColorFilter.tint(AppTheme.colors.textBeige)
    SectionHeader(stringResource(Res.string.combo_section_class))
    ClassSelect(state.characterClass, { onEvent(ComboEvent.SelectClass(it)) }, tint)
    // у классов Освобождения стоек нет (кроме Серафима): все навыки в одном наборе
    val stances = ComboStance.of(state.characterClass)
    if (stances.isNotEmpty()) StanceSelect(state, stances, onEvent)
    SectionHeader(stringResource(Res.string.combo_section_combo))
    SavedCombos(state, onEvent)
    // открыто несохранённое новое комбо — второе новое не нужно
    if (state.combo == null || state.combos.any { it.id == state.combo.id }) {
        ActionButton(
            ActionButtonState.Neutral(
                stringResource(Res.string.combo_new), icon = painterResource(Res.drawable.menu_add),
                onClick = { onEvent(ComboEvent.NewCombo) }, tooltip = stringResource(Res.string.combo_new_tooltip),
            ),
            Modifier.fillMaxWidth(),
        )
    }
    SectionDivider()
    SkillPalette(state, onEvent, loadDetails, paletteDrag, skillListModifier)
    SectionDivider()
    FillersSection(state, onEvent, loadDetails)
}

/**
 * Сохранённые комбо всех классов и название открытого комбо в одном поле: текст поля — название (новое комбо — пустое,
 * с подсказкой), карандаш слева делает его полем ввода, галка применяет и сразу сохраняет; клик по полю открывает список. Выбор открывает комбо и переключает
 * класс и его умения. Комбо не открыто — в поле «Нет комбо».
 */
@Composable
private fun SavedCombos(state: ComboState, onEvent: (ComboEvent) -> Unit) {
    val untitled = stringResource(Res.string.combo_untitled)
    val saved = state.combos.firstOrNull { it.id == state.combo?.id }
    val grouped = state.combos.groupedByClass()
    val combo = state.combo
    DropdownSelect(
        saved, grouped, { onEvent(ComboEvent.SelectCombo(it.id)) },
        // класс — в заголовке группы, в подписи и иконкой не повторяется
        { option -> option.name.ifBlank { untitled } },
        Modifier.fillMaxWidth(),
        fieldText = if (combo == null) stringResource(Res.string.combo_none) else null,
        editText = combo?.name.orEmpty(),
        onEditTextCommit = combo?.let { { name: String -> onEvent(ComboEvent.Rename(name)) } },
        editPlaceholder = stringResource(Res.string.combo_name_placeholder),
        editTooltip = stringResource(Res.string.combo_rename_tooltip),
        editDoneTooltip = stringResource(Res.string.combo_rename_done_tooltip),
        onMove = { from, to -> groupedMove(state.combos, grouped, from, to).let { (a, b) -> onEvent(ComboEvent.MoveCombo(a, b)) } },
        groupOf = { it.classKey },
        groupHeader = { combo, open -> ComboClassHeader(combo, open, state.combos.count { it.classKey == combo.classKey }) },
        onMoveGroup = { from, to -> onEvent(ComboEvent.MoveClassGroup(from, to)) },
    )
}

/** Стойка класса из [stances], умения которой показывать, или все. */
@Composable
private fun StanceSelect(state: ComboState, stances: List<ComboStance>, onEvent: (ComboEvent) -> Unit) {
    DropdownSelect(
        state.stance ?: stances.first(), stances, { onEvent(ComboEvent.SelectStance(it)) },
        { stance ->
            when (stance) {
                ComboStance.Succession -> stringResource(Res.string.combo_stance_succession)
                ComboStance.Awakening -> stringResource(Res.string.combo_stance_awakening)
                ComboStance.Sacramentum -> stringResource(Res.string.combo_stance_sacramentum)
                ComboStance.Purgatum -> stringResource(Res.string.combo_stance_purgatum)
            }
        },
        Modifier.fillMaxWidth(),
    )
}
