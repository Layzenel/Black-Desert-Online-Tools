package com.layzen.bdotools.feature.comboassist.presentation.ui.overlay

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.layzen.bdotools.composable.overlay.GameOverlayWindow
import com.layzen.bdotools.composable.overlay.OverlayAnchor
import com.layzen.bdotools.composable.overlay.OverlayContribution
import com.layzen.bdotools.composable.overlay.OverlayScope
import com.layzen.bdotools.composable.overlay.OverlayTab
import com.layzen.bdotools.composable.overlay.ScaledOverlay
import com.layzen.bdotools.feature.comboassist.domain.history.HistoryTrackingState
import com.layzen.bdotools.feature.comboassist.domain.history.TrackingMode
import com.layzen.bdotools.feature.comboassist.domain.combo.Combo
import com.layzen.bdotools.feature.comboassist.presentation.ComboViewModel
import com.layzen.bdotools.feature.comboassist.presentation.event.ComboEvent
import com.layzen.bdotools.feature.comboassist.presentation.ui.ComboDimens
import com.layzen.bdotools.feature.comboassist.resources.Res
import com.layzen.bdotools.feature.comboassist.resources.combo_panel_tab_combo
import com.layzen.bdotools.feature.comboassist.resources.combo_setting_slot_controls
import com.layzen.bdotools.feature.comboassist.resources.combo_setting_slot_controls_description
import com.layzen.bdotools.feature.comboassist.resources.combo_setting_slot_shields
import com.layzen.bdotools.feature.comboassist.resources.combo_setting_slot_shields_description
import com.layzen.bdotools.feature.comboassist.resources.combo_setting_slot_tooltips
import com.layzen.bdotools.feature.comboassist.resources.combo_setting_slot_tooltips_description
import com.layzen.bdotools.uikit.components.ToggleSwitch
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

/** Маршрут вкладки комбо в программе: «Редактировать комбо» в меню оверлея открывает её. */
private const val COMBO_ROUTE = "combo"

/** Окно схемы комбо: своё место на экране и свой режим перемещения. */
private const val SCHEMA_WINDOW = "combo-schema"

private const val COMBO_ORDER = 10

/**
 * Что помощник комбо добавляет поверх игры: трекер, схему, опциональные умения и тултипы слотов перезарядки, а в меню оверлея —
 * вкладка «Комбо» и пункт общей вкладки «Настройки». Окна живут вне окна программы, поэтому ViewModel берётся из владельца приложения,
 * а подписка на состояние — без жизненного цикла окна.
 */
internal fun comboOverlayContribution(): OverlayContribution = OverlayContribution(
    id = COMBO_ROUTE,
    windows = { ComboOverlayWindows(koinViewModel()) },
    display = { SettingsSection(koinViewModel()) },
    tabs = listOf(
        OverlayTab(COMBO_ORDER, Res.string.combo_panel_tab_combo) { scope ->
            ComboOverlayMenu(scope, koinViewModel())
        },
    ),
)

@Composable
private fun ComboOverlayMenu(scope: OverlayScope, viewModel: ComboViewModel) {
    val state by viewModel.state.collectAsState()
    var hoveredCombo by remember { mutableStateOf<Combo?>(null) }
    LaunchedEffect(hoveredCombo) {
        scope.aside(hoveredCombo?.let { combo ->
            { ComboPreview(combo, state.combo?.vertical ?: combo.vertical, state.settings.schemaKeys, viewModel) }
        })
    }
    DisposableEffect(Unit) { onDispose { scope.aside(null) } }
    OverlayComboTab(state, viewModel::onEvent, scope::openApp, { hoveredCombo = it }) {
        TrackerStylePreview(it, state, viewModel::details)
    }
}

@Composable
private fun ComboOverlayWindows(viewModel: ComboViewModel) {
    if (!viewModel.canWatchGame) return
    val state by viewModel.state.collectAsState()
    // видимость слотов снимает экран 10 раз в секунду: подписываемся, только пока её кто-то использует —
    // тултипы умений или показанный трекер; без подписки поток останавливается
    if (state.trackingMode == TrackingMode.History) {
        state.screenHistory.selectionArea?.let { area ->
            HistoryAreaSelector(
                area,
                onConfirm = { viewModel.onEvent(ComboEvent.ConfirmHistoryArea(it)) },
                onCancel = { viewModel.onEvent(ComboEvent.CancelHistoryArea) },
            )
        }
    }
    val needsVisibility = state.settings.slotTooltips || (state.overlayShown && state.tracked != null)
    val hidden = if (needsVisibility) viewModel.hiddenSlots.collectAsState().value else emptySet()
    val visibleSlots = state.slots.filterIndexed { index, _ -> index !in hidden }
    // все слоты закрыты окном игры (умения, настройки, карта) — трекер и схема прячутся вместе с ними
    val slotsCovered = state.slots.isNotEmpty() && visibleSlots.isEmpty()
    val tracking = when {
        !state.watching -> HistoryTrackingState.Inactive
        state.historyTracking == HistoryTrackingState.Inactive -> HistoryTrackingState.Initializing
        else -> state.historyTracking
    }
    state.tracked?.let { combo ->
        val settings = state.settings
        if (state.overlayShown && !slotsCovered) {
            GameOverlayWindow(COMBO_ROUTE, OverlayAnchor.BottomCenter, ComboDimens.trackerSize(combo.overlayStyle, settings.trackerSkillName)) {
                ScaledOverlay(settings.comboScale, settings.comboOpacity) {
                    ComboOverlayContent(
                        combo, state.overlay, state.skills, viewModel::details, settings, state.rageTracked, tracking,
                        tooltips = PoolSkillTooltips.InGame,
                    )
                }
            }
        }
        if (state.overlayShown && settings.schemaShown && !slotsCovered) {
            val size = if (combo.vertical) ComboDimens.overlayWindowVertical else ComboDimens.overlayWindow
            GameOverlayWindow(SCHEMA_WINDOW, OverlayAnchor.CenterLeft, size) {
                ScaledOverlay(settings.comboScale, settings.comboOpacity) {
                    SchemaOverlay(combo, state.overlay, state.skills, viewModel::details, inGame = true, rage = state.rageTracked, keys = settings.schemaKeys, shields = settings.schemaShields, controls = settings.schemaControls, tooltips = true)
                }
            }
        }
        if (state.overlayShown && settings.poolShown && !settings.poolInTracker && combo.pool.isNotEmpty() && !slotsCovered) {
            val cooldowns = state.overlay.cooldownLeft.takeIf { tracking == HistoryTrackingState.Ready }
            SkillPoolWindow(combo.pool, cooldowns, state.skills, settings, state.rageTracked, viewModel::details)
        }
    }
    val protections = if (state.settings.slotShields) state.slotProtections else emptyMap()
    val controls = if (state.settings.slotControls) state.slotControls else emptyMap()
    if (state.settings.slotTooltips) SlotTooltipWindow(visibleSlots, state.slotSkills, viewModel::details)
    // значки видны только при спрятанном курсоре (окна игры с курсором), проверка видимости слотов их только прятала зря
    if (state.settings.slotShields || state.settings.slotControls) SlotShieldsWindow(state.slots, protections, controls)
}

/** Пункт общей вкладки «Настройки»: тултипы над слотами перезарядки, щиты защиты и значки контролей на слотах. */
@Composable
private fun SettingsSection(viewModel: ComboViewModel) {
    val state by viewModel.state.collectAsState()
    SettingToggle(state.settings.slotTooltips, Res.string.combo_setting_slot_tooltips, Res.string.combo_setting_slot_tooltips_description) {
        viewModel.onEvent(ComboEvent.ToggleSlotTooltips)
    }
    SettingToggle(state.settings.slotShields, Res.string.combo_setting_slot_shields, Res.string.combo_setting_slot_shields_description) {
        viewModel.onEvent(ComboEvent.ToggleSlotShields)
    }
    SettingToggle(state.settings.slotControls, Res.string.combo_setting_slot_controls, Res.string.combo_setting_slot_controls_description) {
        viewModel.onEvent(ComboEvent.ToggleSlotControls)
    }
}

/** Переключатель настройки с названием [label]; пояснение [hint] — в подсказке при наведении курсора. */
@Composable
private fun SettingToggle(checked: Boolean, label: StringResource, hint: StringResource, onToggle: () -> Unit) {
    ToggleSwitch(checked, { onToggle() }, label = stringResource(label), description = stringResource(hint))
}
