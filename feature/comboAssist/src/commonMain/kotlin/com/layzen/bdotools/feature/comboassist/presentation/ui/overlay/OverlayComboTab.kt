package com.layzen.bdotools.feature.comboassist.presentation.ui.overlay

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.key
import com.layzen.bdotools.feature.comboassist.domain.combo.Combo
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import com.layzen.bdotools.composable.overlay.OverlayScalePercent
import com.layzen.bdotools.feature.comboassist.domain.combo.OverlayStyle
import com.layzen.bdotools.feature.comboassist.presentation.event.ComboEvent
import com.layzen.bdotools.feature.comboassist.presentation.state.ComboMode
import com.layzen.bdotools.feature.comboassist.presentation.state.ComboState
import com.layzen.bdotools.feature.comboassist.presentation.ui.ComboClassIcon
import com.layzen.bdotools.feature.comboassist.presentation.ui.characterClass
import com.layzen.bdotools.feature.comboassist.presentation.ui.classTitle
import com.layzen.bdotools.feature.comboassist.presentation.ui.ComboDimens
import com.layzen.bdotools.feature.comboassist.domain.combo.groupedByClass
import com.layzen.bdotools.feature.comboassist.presentation.ui.groupedMove
import com.layzen.bdotools.feature.comboassist.resources.Res
import com.layzen.bdotools.feature.comboassist.resources.combo_menu_edit
import com.layzen.bdotools.feature.comboassist.resources.combo_menu_edit_tooltip
import com.layzen.bdotools.feature.comboassist.resources.combo_menu_empty
import com.layzen.bdotools.feature.comboassist.resources.combo_menu_hide
import com.layzen.bdotools.feature.comboassist.resources.combo_menu_hide_tooltip
import com.layzen.bdotools.feature.comboassist.resources.combo_menu_show
import com.layzen.bdotools.feature.comboassist.resources.menu_edit
import com.layzen.bdotools.feature.comboassist.resources.menu_hide
import com.layzen.bdotools.feature.comboassist.resources.combo_overlay_vertical
import com.layzen.bdotools.feature.comboassist.resources.combo_panel_scale
import com.layzen.bdotools.feature.comboassist.resources.combo_panel_schema
import com.layzen.bdotools.feature.comboassist.resources.combo_panel_tracker
import com.layzen.bdotools.feature.comboassist.resources.combo_schema_shields
import com.layzen.bdotools.feature.comboassist.resources.combo_schema_controls
import com.layzen.bdotools.feature.comboassist.resources.combo_schema_keys
import com.layzen.bdotools.feature.comboassist.resources.combo_schema_show
import com.layzen.bdotools.feature.comboassist.resources.combo_tracker_limits
import com.layzen.bdotools.feature.comboassist.resources.combo_panel_opacity
import com.layzen.bdotools.feature.comboassist.resources.combo_untitled
import com.layzen.bdotools.uikit.components.ActionButton
import com.layzen.bdotools.uikit.components.ActionButtonState
import com.layzen.bdotools.uikit.components.DescriptionText
import com.layzen.bdotools.uikit.components.MenuItem
import com.layzen.bdotools.uikit.components.DragHandle
import com.layzen.bdotools.uikit.components.ExpandArrow
import com.layzen.bdotools.uikit.components.rememberReorderState
import com.layzen.bdotools.uikit.components.ReorderState
import com.layzen.bdotools.uikit.components.reorderItem
import com.layzen.bdotools.uikit.components.OptionGroup
import com.layzen.bdotools.uikit.components.SectionHeader
import com.layzen.bdotools.uikit.components.ToggleSwitch
import com.layzen.bdotools.uikit.components.ValueSlider
import com.layzen.bdotools.uikit.components.verticalScrollbar
import com.layzen.bdotools.uikit.icons.title
import com.layzen.bdotools.uikit.theme.AppTheme
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/**
 * Вкладка «Комбо» меню оверлея: какое комбо показать (выбор сразу включает его в оверлее), скрыть или открыть
 * в редакторе ([onEdit]); комбо под курсором — в [onHover] (`null` — ни одно); трекер — вид и перемещение; схема — показ, перемещение и ориентация; общие размер
 * и непрозрачность.
 */
@Composable
internal fun OverlayComboTab(state: ComboState, onEvent: (ComboEvent) -> Unit, onEdit: () -> Unit, onHover: (Combo?) -> Unit = {}) {
    val scroll = rememberScrollState()
    Column(
        Modifier.fillMaxWidth().heightIn(max = ComboDimens.overlayPanelContentHeight).verticalScrollbar(scroll).verticalScroll(scroll),
        verticalArrangement = Arrangement.spacedBy(AppTheme.dimens.spaceM),
    ) { ComboTabContent(state, onEvent, onEdit, onHover) }
}

/** Настройки вкладки в ограниченной по высоте прокручиваемой области. */
@Composable
private fun ComboTabContent(state: ComboState, onEvent: (ComboEvent) -> Unit, onEdit: () -> Unit, onHover: (Combo?) -> Unit) {
    SectionHeader(stringResource(Res.string.combo_menu_show))
    ComboList(state, onEvent, onHover)
    Row(horizontalArrangement = Arrangement.spacedBy(AppTheme.dimens.spaceXs)) {
        if (state.overlayShown) {
            ActionButton(ActionButtonState.Neutral(stringResource(Res.string.combo_menu_hide), icon = painterResource(Res.drawable.menu_hide), onClick = { onEvent(ComboEvent.HideCombo) }, tooltip = stringResource(Res.string.combo_menu_hide_tooltip)), Modifier.weight(1f))
        }
        ActionButton(
            ActionButtonState.Neutral(
                stringResource(Res.string.combo_menu_edit),
                icon = painterResource(Res.drawable.menu_edit),
                onClick = { onEvent(ComboEvent.SetMode(ComboMode.Editor)); onEdit() },
                tooltip = stringResource(Res.string.combo_menu_edit_tooltip),
            ),
            Modifier.weight(1f),
        )
    }
    SectionHeader(stringResource(Res.string.combo_panel_tracker))
    state.combo?.let { combo ->
        OptionGroup(OverlayStyle.entries, combo.overlayStyle, { onEvent(ComboEvent.SetOverlayStyle(it)) }, { stringResource(it.title) }, Modifier.fillMaxWidth())
    }
    DescriptionText(stringResource(Res.string.combo_tracker_limits))
    PacketTrackingStatus(state.historyTracking.packetsActive)
    SectionHeader(stringResource(Res.string.combo_panel_schema))
    ToggleSwitch(state.settings.schemaShown, { onEvent(ComboEvent.ToggleSchema) }, label = stringResource(Res.string.combo_schema_show))
    ToggleSwitch(state.settings.schemaKeys, { onEvent(ComboEvent.ToggleSchemaKeys) }, label = stringResource(Res.string.combo_schema_keys))
    ToggleSwitch(state.settings.schemaShields, { onEvent(ComboEvent.ToggleSchemaShields) }, label = stringResource(Res.string.combo_schema_shields))
    ToggleSwitch(state.settings.schemaControls, { onEvent(ComboEvent.ToggleSchemaControls) }, label = stringResource(Res.string.combo_schema_controls))
    state.combo?.let { combo ->
        ToggleSwitch(combo.vertical, { onEvent(ComboEvent.ToggleVertical) }, label = stringResource(Res.string.combo_overlay_vertical))
    }
    val settings = state.settings
    val scale = settings.comboScale.coerceIn(OverlayScalePercent)
    SectionHeader(stringResource(Res.string.combo_panel_scale, scale))
    ValueSlider(
        scale, { onEvent(ComboEvent.SetComboScale(it, save = false)) }, OverlayScalePercent, Modifier.fillMaxWidth(),
        onValueChangeFinished = { onEvent(ComboEvent.SetComboScale(scale, save = true)) },
    )
    SectionHeader(stringResource(Res.string.combo_panel_opacity, settings.comboOpacity))
    ValueSlider(
        settings.comboOpacity, { onEvent(ComboEvent.SetComboOpacity(it, save = false)) }, COMBO_OPACITY, Modifier.fillMaxWidth(),
        onValueChangeFinished = { onEvent(ComboEvent.SetComboOpacity(settings.comboOpacity, save = true)) },
    )
    ResetSecondsSlider(settings.resetSeconds, onEvent)
}

/**
 * Сохранённые комбо по классам (заголовок класса сворачивает и раскрывает его комбо, сначала всё свёрнуто); открытое
 * в оверлее подсвечено. Любое комбо
 * выбирается, даже если не подходит классу в игре. Порядок меняется перетаскиванием за ⠿. Список своей высоты.
 */
@Composable
private fun ComboList(state: ComboState, onEvent: (ComboEvent) -> Unit, onHover: (Combo?) -> Unit) {
    if (state.combos.isEmpty()) {
        DescriptionText(stringResource(Res.string.combo_menu_empty))
        return
    }
    val untitled = stringResource(Res.string.combo_untitled)
    val scroll = rememberScrollState()
    var hovered by remember { mutableStateOf<Combo?>(null) }
    LaunchedEffect(hovered) {
        // между строками курсор на миг ни над одной: схема не прячется, чтобы её окно не мигало при переходе
        if (hovered == null) delay(HOVER_HIDE_DELAY_MS)
        onHover(hovered)
    }
    val grouped = state.combos.groupedByClass()
    // классы свёрнуты, пока их не раскрыли кликом по заголовку; пока класс тянут, свёрнуты все — едут одни заголовки
    var openClasses by remember { mutableStateOf(emptySet<String>()) }
    val classes = grouped.map { it.classKey }.distinct()
    val classReorder = rememberReorderState { from, to -> onEvent(ComboEvent.MoveClassGroup(from, to)) }
    val isOpen = { classKey: String -> classReorder.dragged == null && classKey in openClasses }
    val visible = grouped.filter { isOpen(it.classKey) }
    val reorder = rememberReorderState { from, to -> groupedMove(state.combos, visible, from, to).let { (a, b) -> onEvent(ComboEvent.MoveCombo(a, b)) } }
    Column(Modifier.fillMaxWidth().heightIn(max = ComboDimens.overlayPanelListHeight).verticalScrollbar(scroll).verticalScroll(scroll)) {
        grouped.forEachIndexed { groupedIndex, combo ->
            val classKey = combo.classKey
            if (groupedIndex == 0 || grouped[groupedIndex - 1].classKey != classKey) {
                val classIndex = classes.indexOf(classKey)
                // заголовок класса — такая же плашка, как у комбо: вся нажимается и подсвечивается, ⠿ на ней — тянуть класс целиком
                val characterClass = combo.characterClass
                MenuItem(
                    classTitle(combo, grouped.count { it.classKey == classKey }),
                    { openClasses = if (classKey in openClasses) openClasses - classKey else openClasses + classKey },
                    Modifier.fillMaxWidth().reorderItem(classReorder, classIndex),
                    accentHover = true,
                    icon = {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(AppTheme.dimens.spaceS)) {
                            DragHandle(classReorder, classIndex)
                            ExpandArrow(isOpen(classKey))
                            characterClass?.let { ComboClassIcon(it) }
                        }
                    },
                )
            }
            val index = visible.indexOf(combo)
            if (index >= 0) key(combo.id) { ComboRow(state, combo, index, reorder, untitled, onEvent) { over -> if (over) hovered = combo else if (hovered?.id == combo.id) hovered = null } }
        }
    }
}

/** Строка комбо в раскрытом классе: [index] — среди видимых строк, [onOver] — курсор над строкой или ушёл с неё. */
@Composable
private fun ComboRow(state: ComboState, combo: Combo, index: Int, reorder: ReorderState, untitled: String, onEvent: (ComboEvent) -> Unit, onOver: (Boolean) -> Unit) {
    val updateHover by rememberUpdatedState(onOver)
    DisposableEffect(combo.id) { onDispose { updateHover(false) } }
    // ⠿ на плашке, с отступом — под стрелкой заголовка класса
    MenuItem(
        combo.name.ifBlank { untitled }, { onEvent(ComboEvent.ShowCombo(combo.id)) },
        Modifier.fillMaxWidth().reorderItem(reorder, index).pointerInput(combo.id) {
            awaitPointerEventScope {
                while (true) {
                    when (awaitPointerEvent(PointerEventPass.Initial).type) {
                        PointerEventType.Enter, PointerEventType.Move -> updateHover(true)
                        PointerEventType.Exit -> updateHover(false)
                    }
                }
            }
        },
        accentHover = true,
        icon = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Spacer(Modifier.width(AppTheme.dimens.spaceL))
                DragHandle(reorder, index)
            }
        },
        selected = state.overlayShown && state.combo?.id == combo.id,
    )
}

/** Через сколько мс после ухода курсора с комбо прятать его схему. */
private const val HOVER_HIDE_DELAY_MS = 150L

/** Непрозрачность оверлея комбо, проценты: совсем прозрачный не нужен — его не найти. */
private val COMBO_OPACITY = 20..100
