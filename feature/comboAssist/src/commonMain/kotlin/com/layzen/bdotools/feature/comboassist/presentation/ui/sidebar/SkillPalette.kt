package com.layzen.bdotools.feature.comboassist.presentation.ui.sidebar

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import com.layzen.bdotools.uikit.components.verticalScrollbar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.layzen.bdotools.feature.comboassist.presentation.ui.editor.PaletteDrag
import com.layzen.bdotools.feature.comboassist.presentation.ui.editor.paletteDragSource
import androidx.compose.ui.Modifier
import com.layzen.bdotools.core.skill.domain.SkillDetails
import com.layzen.bdotools.feature.comboassist.presentation.event.ComboEvent
import com.layzen.bdotools.feature.comboassist.presentation.state.ComboState
import com.layzen.bdotools.feature.comboassist.presentation.state.ExtraSkillTarget
import com.layzen.bdotools.feature.comboassist.presentation.state.SkillItem
import com.layzen.bdotools.feature.comboassist.presentation.ui.ComboDimens
import com.layzen.bdotools.feature.comboassist.presentation.ui.skill.SkillHover
import com.layzen.bdotools.feature.comboassist.presentation.ui.skill.SkillIconView
import com.layzen.bdotools.feature.comboassist.presentation.ui.skill.CooldownBadge
import com.layzen.bdotools.feature.comboassist.resources.Res
import com.layzen.bdotools.feature.comboassist.resources.combo_catalog_failed
import com.layzen.bdotools.feature.comboassist.resources.combo_extra_skill_unavailable
import com.layzen.bdotools.feature.comboassist.resources.combo_loading
import com.layzen.bdotools.feature.comboassist.resources.combo_names_language
import com.layzen.bdotools.feature.comboassist.resources.combo_search
import com.layzen.bdotools.feature.comboassist.resources.combo_section_skills
import com.layzen.bdotools.feature.comboassist.resources.combo_suggest_chain
import com.layzen.bdotools.feature.comboassist.resources.combo_suggest_title
import com.layzen.bdotools.uikit.components.LoadingRow
import com.layzen.bdotools.uikit.components.MenuItem
import com.layzen.bdotools.uikit.components.SectionHeader
import com.layzen.bdotools.uikit.components.WarningText
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.stringResource

/** Умения класса: сверху — что можно поставить после выбранной ячейки (связки из данных), ниже — поиск и весь список. */
@Composable
internal fun SkillPalette(state: ComboState, onEvent: (ComboEvent) -> Unit, loadDetails: suspend (Int) -> SkillDetails?, paletteDrag: PaletteDrag, listModifier: Modifier) {
    val language = stringResource(Res.string.combo_names_language)
    var unavailable by remember(state.edited) { mutableStateOf(false) }
    LaunchedEffect(unavailable) {
        if (unavailable) {
            delay(UNAVAILABLE_HINT_MS)
            unavailable = false
        }
    }
    val onExtraClick: (SkillItem, ExtraSkillTarget) -> Unit = { item, target ->
        unavailable = target.candidates(state).none { it.skillNo == item.skillNo }
        if (!unavailable) onEvent(target.add(item.skillNo))
    }
    if (state.suggestions.isNotEmpty()) {
        SectionHeader(stringResource(Res.string.combo_suggest_title))
        val chain = stringResource(Res.string.combo_suggest_chain)
        // колонкой без промежутков, как список умений ниже
        Column(Modifier.fillMaxWidth()) {
            state.suggestions.mapNotNull { state.skills[it] }.forEach { item ->
                SkillRow(item, onEvent, loadDetails, paletteDrag, onExtraClick, hint = if (item.skill.onlyAfter) chain else null)
            }
        }
    }
    SectionHeader(stringResource(Res.string.combo_section_skills))
    when {
        state.loading && state.skills.isEmpty() -> LoadingRow(stringResource(Res.string.combo_loading))
        state.catalogFailed -> WarningText(stringResource(Res.string.combo_catalog_failed))
    }
    var recording by remember { mutableStateOf(false) }
    SkillSearchControls(state.query, { onEvent(ComboEvent.Query(it)) }, stringResource(Res.string.combo_search)) { recording = true }
    if (recording) SkillSearchRecorder {
        recording = false
        if (it != null) onEvent(ComboEvent.Query(it))
    }
    if (unavailable) WarningText(stringResource(Res.string.combo_extra_skill_unavailable))
    // список занимает остаток меню и прокручивается самостоятельно
    val search = rememberSkillSearch(state.query)
    val scroll = rememberScrollState()
    Column(listModifier.fillMaxWidth().verticalScrollbar(scroll).verticalScroll(scroll)) {
        state.skills.values
            // без перезарядки комбо не ждёт — им место в связках, а не в списке
            .filter { it.skill.cooldownMs > 0 || it.skill.onlyAfter }
            .filter(search)
            .sortedBy { it.skill.name(language).lowercase() }
            .forEach { item -> SkillRow(item, onEvent, loadDetails, paletteDrag, onExtraClick, hint = null, cooldownMs = item.skill.cooldownMs) }
    }
}

@Composable
private fun SkillRow(
    item: SkillItem,
    onEvent: (ComboEvent) -> Unit,
    loadDetails: suspend (Int) -> SkillDetails?,
    paletteDrag: PaletteDrag,
    onExtraClick: (SkillItem, ExtraSkillTarget) -> Unit,
    hint: String?,
    cooldownMs: Long = 0,
) {
    val language = stringResource(Res.string.combo_names_language)
    SkillHover(item, loadDetails, beside = true, fixed = true) {
        MenuItem(
            item.skill.name(language), { onEvent(ComboEvent.Fill(item.skillNo)) }, Modifier.fillMaxWidth().paletteDragSource(item.skillNo, paletteDrag) { onExtraClick(item, it) },
            icon = { SkillIconView(item.icon, ComboDimens.paletteIcon) },
            hotkey = hint,
            badge = if (cooldownMs > 0) ({ CooldownBadge(cooldownMs) }) else null,
        )
    }
}

private const val UNAVAILABLE_HINT_MS = 2500L
