package com.layzen.bdotools.feature.comboassist.presentation.ui.editor

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.zIndex
import com.layzen.bdotools.core.skill.domain.SkillDetails
import com.layzen.bdotools.feature.comboassist.presentation.event.ComboEvent
import com.layzen.bdotools.feature.comboassist.presentation.state.ComboState
import com.layzen.bdotools.feature.comboassist.presentation.state.ExtraSkillTarget
import com.layzen.bdotools.feature.comboassist.presentation.state.SkillItem
import com.layzen.bdotools.feature.comboassist.presentation.ui.ComboDimens
import com.layzen.bdotools.feature.comboassist.presentation.ui.common.CrossIcon
import com.layzen.bdotools.feature.comboassist.presentation.ui.skill.SkillHover
import com.layzen.bdotools.feature.comboassist.presentation.ui.skill.SkillIconView
import com.layzen.bdotools.feature.comboassist.resources.Res
import com.layzen.bdotools.feature.comboassist.resources.combo_fillers_add
import com.layzen.bdotools.feature.comboassist.resources.combo_fillers_description
import com.layzen.bdotools.feature.comboassist.resources.combo_fillers_title
import com.layzen.bdotools.feature.comboassist.resources.combo_optional_add
import com.layzen.bdotools.feature.comboassist.resources.combo_optional_description
import com.layzen.bdotools.feature.comboassist.resources.combo_optional_title
import com.layzen.bdotools.feature.comboassist.resources.combo_remove
import com.layzen.bdotools.uikit.components.HoverTooltip
import com.layzen.bdotools.uikit.components.SectionHeader
import com.layzen.bdotools.uikit.components.onSecondaryClick
import com.layzen.bdotools.uikit.theme.AppTheme
import org.jetbrains.compose.resources.stringResource
import kotlin.math.roundToInt

/** Прокручиваемые ряды дополнительных умений с доступной кнопкой добавления. */
@Composable
internal fun ExtraSkillsEditor(state: ComboState, onEvent: (ComboEvent) -> Unit, loadDetails: suspend (Int) -> SkillDetails?, paletteDrag: PaletteDrag) {
    val combo = state.edited ?: return
    ExtraSkillRow(
        title = stringResource(Res.string.combo_optional_title),
        description = stringResource(Res.string.combo_optional_description),
        addLabel = stringResource(Res.string.combo_optional_add),
        skills = combo.pool,
        state = state,
        target = ExtraSkillTarget.Optional,
        paletteDrag = paletteDrag,
        loadDetails = loadDetails,
        onAdd = { onEvent(ComboEvent.AddPool(it)) },
        onRemove = { onEvent(ComboEvent.RemovePool(it)) },
        onMove = { skillNo, by -> onEvent(ComboEvent.MovePool(skillNo, by)) },
    )
    ExtraSkillRow(
        title = stringResource(Res.string.combo_fillers_title),
        description = stringResource(Res.string.combo_fillers_description),
        addLabel = stringResource(Res.string.combo_fillers_add),
        skills = combo.fillers,
        state = state,
        target = ExtraSkillTarget.Filler,
        paletteDrag = paletteDrag,
        loadDetails = loadDetails,
        onAdd = { onEvent(ComboEvent.AddFiller(it)) },
        onRemove = { onEvent(ComboEvent.RemoveFiller(it)) },
    )
}

@Composable
private fun ExtraSkillRow(
    title: String,
    description: String,
    addLabel: String,
    skills: List<Int>,
    state: ComboState,
    target: ExtraSkillTarget,
    paletteDrag: PaletteDrag,
    loadDetails: suspend (Int) -> SkillDetails?,
    onAdd: (Int) -> Unit,
    onRemove: (Int) -> Unit,
    onMove: ((Int, Int) -> Unit)? = null,
) {
    val candidates = remember(state.edited, state.skills, target) { target.candidates(state) }
    val highlighted = paletteDrag.extraTarget == target && candidates.any { it.skillNo == paletteDrag.skillNo }
    DisposableEffect(paletteDrag, target) {
        onDispose { paletteDrag.removeExtra(target) }
    }
    Column(
        Modifier.fillMaxWidth()
            .onGloballyPositioned { paletteDrag.placeExtra(target, it.boundsInRoot()) }
            .then(if (highlighted) Modifier.border(AppTheme.dimens.borderWidth, AppTheme.colors.accentGold) else Modifier),
        verticalArrangement = Arrangement.spacedBy(AppTheme.dimens.spaceS),
    ) {
        SectionHeader(title, description = description)
        ExtraSkillIcons(addLabel, skills, state.skills, title, candidates, loadDetails, onAdd, onRemove, onMove)
    }
}

@Composable
private fun ExtraSkillIcons(
    addLabel: String,
    skills: List<Int>,
    items: Map<Int, SkillItem>,
    title: String,
    candidates: List<SkillItem>,
    loadDetails: suspend (Int) -> SkillDetails?,
    onAdd: (Int) -> Unit,
    onRemove: (Int) -> Unit,
    onMove: ((Int, Int) -> Unit)?,
) {
    val spacing = AppTheme.dimens.spaceXs
    val step = with(LocalDensity.current) { (ComboDimens.editorIcon + spacing).toPx() }
    var dragged by remember { mutableStateOf<Int?>(null) }
    var offset by remember { mutableFloatStateOf(0f) }
    Row(horizontalArrangement = Arrangement.spacedBy(spacing)) {
        if (skills.isNotEmpty()) {
            Row(
                Modifier.weight(1f, fill = false).horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(spacing),
            ) {
                skills.forEach { skillNo ->
                    val drag = onMove?.let { move ->
                        PoolDrag(
                            onStart = { dragged = skillNo; offset = 0f },
                            onMove = { offset += it },
                            onEnd = {
                                val by = (offset / step).roundToInt()
                                if (by != 0) move(skillNo, by)
                                dragged = null
                            },
                            onCancel = { dragged = null },
                        )
                    }
                    ExtraSkill(skillNo, items[skillNo], if (dragged == skillNo) offset else null, drag, { onRemove(skillNo) }, loadDetails)
                }
            }
        }
        var open by remember { mutableStateOf(false) }
        AddCellSlot(addLabel) { open = true }
        if (open) {
            ExtraSkillPicker(title, candidates, loadDetails, onDismiss = { open = false }) {
                open = false
                onAdd(it.skillNo)
            }
        }
    }
}

/** Перетаскивание опционального умения: начало, сдвиг по горизонтали в пикселях, конец и отмена. */
private class PoolDrag(val onStart: () -> Unit, val onMove: (Float) -> Unit, val onEnd: () -> Unit, val onCancel: () -> Unit)

/** Одно дополнительное умение: иконка с крестиком в правом углу; [offset] — сдвиг, пока его тянут (`null` — не тянут). */
@Composable
private fun ExtraSkill(
    skillNo: Int,
    item: SkillItem?,
    offset: Float?,
    drag: PoolDrag?,
    onRemove: () -> Unit,
    loadDetails: suspend (Int) -> SkillDetails?,
) {
    val current by rememberUpdatedState(drag)
    Box(Modifier.zIndex(if (offset != null) 1f else 0f).graphicsLayer { translationX = offset ?: 0f }) {
        SkillHover(item, loadDetails) {
            SkillIconView(
                item?.icon, ComboDimens.editorIcon,
                Modifier.pointerHoverIcon(PointerIcon.Hand)
                    .onSecondaryClick { onRemove() }
                    .then(if (drag == null) Modifier else Modifier.pointerInput(skillNo) {
                        detectDragGestures(
                            onDragStart = { current?.onStart?.invoke() },
                            onDrag = { change, amount -> change.consume(); current?.onMove?.invoke(amount.x) },
                            onDragEnd = { current?.onEnd?.invoke() },
                            onDragCancel = { current?.onCancel?.invoke() },
                        )
                    }),
            )
        }
        // обёртка с выравниванием: HoverTooltip модификатор позиции в Box не передаёт
        Box(Modifier.align(Alignment.TopEnd)) {
            HoverTooltip(stringResource(Res.string.combo_remove)) {
                Box(
                    Modifier.padding(ComboDimens.nextFrame).size(ComboDimens.removeButton).background(AppTheme.colors.backgroundDeep)
                        .pointerHoverIcon(PointerIcon.Hand).clickable { onRemove() },
                    contentAlignment = Alignment.Center,
                ) { CrossIcon() }
            }
        }
    }
}
