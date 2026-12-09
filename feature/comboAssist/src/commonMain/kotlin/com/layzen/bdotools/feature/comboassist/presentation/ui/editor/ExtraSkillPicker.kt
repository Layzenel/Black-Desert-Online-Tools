package com.layzen.bdotools.feature.comboassist.presentation.ui.editor

import com.layzen.bdotools.composable.skill.KeyRecorder
import com.layzen.bdotools.composable.skill.SkillTooltipDimens
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.layzen.bdotools.composable.skill.rememberKeyLabel
import com.layzen.bdotools.core.skill.domain.KeyBindings
import com.layzen.bdotools.core.skill.domain.SkillDetails
import com.layzen.bdotools.feature.comboassist.presentation.state.SkillItem
import com.layzen.bdotools.feature.comboassist.presentation.ui.ComboDimens
import com.layzen.bdotools.feature.comboassist.presentation.ui.sidebar.SkillSearchControls
import com.layzen.bdotools.feature.comboassist.presentation.ui.sidebar.rememberSkillSearch
import com.layzen.bdotools.feature.comboassist.presentation.ui.skill.EditorSkillPreview
import com.layzen.bdotools.feature.comboassist.presentation.ui.skill.EditorSkillPreviewPanel
import com.layzen.bdotools.feature.comboassist.presentation.ui.skill.LocalEditorSkillPreview
import com.layzen.bdotools.feature.comboassist.presentation.ui.skill.SkillHover
import com.layzen.bdotools.feature.comboassist.presentation.ui.skill.SkillIconView
import com.layzen.bdotools.feature.comboassist.resources.Res
import com.layzen.bdotools.feature.comboassist.resources.combo_names_language
import com.layzen.bdotools.feature.comboassist.resources.combo_optional_search
import com.layzen.bdotools.feature.comboassist.resources.combo_picker_no_matches
import com.layzen.bdotools.uikit.components.DescriptionText
import com.layzen.bdotools.uikit.components.MenuItem
import com.layzen.bdotools.uikit.components.ModalWindow
import com.layzen.bdotools.uikit.components.verticalScrollbar
import com.layzen.bdotools.uikit.theme.AppTheme
import org.jetbrains.compose.resources.stringResource

/** Выбор дополнительного умения по названию или команде активации. */
@Composable
internal fun ExtraSkillPicker(
    title: String,
    candidates: List<SkillItem>,
    loadDetails: suspend (Int) -> SkillDetails?,
    onDismiss: () -> Unit,
    onSelect: (SkillItem) -> Unit,
) {
    var query by remember { mutableStateOf("") }
    var recordedActions by remember { mutableStateOf(emptySet<String>()) }
    var recording by remember { mutableStateOf(false) }
    val keyLabel = rememberKeyLabel(KeyBindings.Default)
    if (recording) {
        KeyRecorder { actions ->
            recording = false
            if (actions.isNotEmpty()) {
                recordedActions = actions
                query = actions.joinToString(" + ", transform = keyLabel)
            }
        }
        return
    }

    val language = stringResource(Res.string.combo_names_language)
    val matches = rememberSkillSearch(query, recordedActions)
    val results = candidates.filter(matches).sortedBy { it.skill.name(language).lowercase() }
    val scroll = rememberScrollState()
    val preview = remember { mutableStateOf<EditorSkillPreview?>(null) }
    ModalWindow(
        title = title,
        onDismissRequest = onDismiss,
        modifier = Modifier.width(ComboDimens.confirmWidth),
        asideWidth = SkillTooltipDimens.width + AppTheme.dimens.spaceS,
        aside = { EditorSkillPreviewPanel(preview.value, Modifier.padding(end = AppTheme.dimens.spaceS)) },
    ) {
        Column(Modifier.padding(AppTheme.dimens.spaceL), verticalArrangement = Arrangement.spacedBy(AppTheme.dimens.spaceS)) {
            SkillSearchControls(
                query,
                onQueryChange = {
                    query = it
                    recordedActions = emptySet()
                },
                placeholder = stringResource(Res.string.combo_optional_search),
                onStartRecording = { recording = true },
            )
            if (results.isEmpty()) DescriptionText(stringResource(Res.string.combo_picker_no_matches))
            Column(Modifier.fillMaxWidth().heightIn(max = ComboDimens.paletteHeight).verticalScrollbar(scroll).verticalScroll(scroll)) {
                CompositionLocalProvider(LocalEditorSkillPreview provides preview) {
                    results.forEach { item ->
                        key(item.skillNo) {
                            SkillHover(item, loadDetails, fixed = true) {
                                MenuItem(
                                    item.skill.name(language), { onSelect(item) }, Modifier.fillMaxWidth(),
                                    icon = { SkillIconView(item.icon, ComboDimens.paletteIcon) },
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
