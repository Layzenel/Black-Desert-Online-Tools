package com.layzen.bdotools.feature.gameinfo.presentation.ui

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import com.layzen.bdotools.composable.overlay.GameOverlayWindow
import com.layzen.bdotools.composable.overlay.OverlayAnchor
import com.layzen.bdotools.composable.overlay.OverlayContribution
import com.layzen.bdotools.composable.overlay.OverlayScalePercent
import com.layzen.bdotools.composable.overlay.OverlayTab
import com.layzen.bdotools.composable.overlay.ScaledOverlay
import com.layzen.bdotools.feature.gameinfo.presentation.GameInfoViewModel
import com.layzen.bdotools.feature.gameinfo.domain.ping.InfoMetric
import com.layzen.bdotools.feature.gameinfo.presentation.event.GameInfoEvent
import com.layzen.bdotools.feature.gameinfo.resources.Res
import com.layzen.bdotools.feature.gameinfo.resources.game_info_fps_needs_admin
import com.layzen.bdotools.feature.gameinfo.resources.game_info_fps_show
import com.layzen.bdotools.feature.gameinfo.resources.game_info_game_time_show
import com.layzen.bdotools.feature.gameinfo.resources.game_info_time_show
import com.layzen.bdotools.feature.gameinfo.resources.game_info_ping_needs_admin
import com.layzen.bdotools.feature.gameinfo.resources.game_info_ping_opacity
import com.layzen.bdotools.feature.gameinfo.resources.game_info_ping_scale
import com.layzen.bdotools.feature.gameinfo.resources.game_info_ping_show
import com.layzen.bdotools.feature.gameinfo.resources.game_info_tab
import com.layzen.bdotools.feature.gameinfo.resources.game_info_vertical
import com.layzen.bdotools.uikit.components.SectionHeader
import com.layzen.bdotools.uikit.components.ToggleSwitch
import com.layzen.bdotools.uikit.components.ValueSlider
import com.layzen.bdotools.uikit.components.WarningText
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

/** Окно пинга запоминает место под этим именем. */
private const val PING_WINDOW = "ping"

/** У фичи нет своей вкладки в программе: «открыть программу» ей не нужно. */
private const val GAME_INFO_ID = "game-info"

private const val INFO_ORDER = 20

/** Что фича добавляет поверх игры: окно пинга, сетку на весь экран, вкладку «Информация» и пункты «Настроек» меню оверлея. */
internal fun gameInfoOverlayContribution(): OverlayContribution = OverlayContribution(
    id = GAME_INFO_ID,
    windows = {
        PingWindow(koinViewModel())
        GridWindow(koinViewModel())
    },
    settings = { GridSettings(koinViewModel()) },
    tabs = listOf(OverlayTab(INFO_ORDER, Res.string.game_info_tab) { InfoTab(koinViewModel()) }),
)

@Composable
private fun PingWindow(viewModel: GameInfoViewModel) {
    val state by viewModel.state.collectAsState()
    if (!viewModel.supported || !state.windowShown) return
    val combined = state.visibleMetrics.filter { it !in state.settings.separate }
    if (combined.isNotEmpty()) GameOverlayWindow(PING_WINDOW, OverlayAnchor.TopRight, GameInfoDimens.pingWindow) {
        ScaledOverlay(state.settings.scale, state.settings.opacity) { PingBadge(state, combined) }
    }
    state.visibleMetrics.filter { it in state.settings.separate }.forEach { metric ->
        key(metric) {
            GameOverlayWindow("info-${metric.name}", metricAnchor(metric), GameInfoDimens.pingWindow) {
                ScaledOverlay(state.settings.scale, state.settings.opacity) { PingBadge(state, listOf(metric)) }
            }
        }
    }
}

private fun metricAnchor(metric: InfoMetric): OverlayAnchor = when (metric) {
    InfoMetric.Ping -> OverlayAnchor.BottomCenter
    InfoMetric.Fps -> OverlayAnchor.BottomRight
    InfoMetric.Time -> OverlayAnchor.CenterLeft
    InfoMetric.GameTime -> OverlayAnchor.Center
}

/** Вкладка «Информация»: пинг, FPS игры, время ПК и игровое время суток — показ, размер и непрозрачность их окна. */
@Composable
private fun InfoTab(viewModel: GameInfoViewModel) {
    val state by viewModel.state.collectAsState()
    val settings = state.settings
    val onEvent = viewModel::onEvent
    MetricSetting(InfoMetric.Ping, settings.shown, stringResource(Res.string.game_info_ping_show), state, onEvent)
    // без прав администратора задержку нового подключения игры не собрать: пинг пустой, а почему — здесь
    if (settings.shown && state.needsAdmin) WarningText(stringResource(Res.string.game_info_ping_needs_admin))
    MetricSetting(InfoMetric.Time, settings.timeShown, stringResource(Res.string.game_info_time_show), state, onEvent)
    MetricSetting(InfoMetric.Fps, state.fpsShown, stringResource(Res.string.game_info_fps_show), state, onEvent, state.fpsAvailable)
    // события о кадрах Windows отдаёт только администратору: без прав включатель недоступен, а почему — здесь
    if (!state.fpsAvailable) WarningText(stringResource(Res.string.game_info_fps_needs_admin))
    MetricSetting(InfoMetric.GameTime, settings.gameTimeShown, stringResource(Res.string.game_info_game_time_show), state, onEvent)
    ToggleSwitch(settings.vertical, { onEvent(GameInfoEvent.ToggleVertical) }, label = stringResource(Res.string.game_info_vertical))
    if (!state.windowShown) return
    val scale = settings.scale.coerceIn(OverlayScalePercent)
    SectionHeader(stringResource(Res.string.game_info_ping_scale, scale))
    ValueSlider(
        scale, { onEvent(GameInfoEvent.SetScale(it, save = false)) }, OverlayScalePercent, Modifier.fillMaxWidth(),
        onValueChangeFinished = { onEvent(GameInfoEvent.SetScale(scale, save = true)) },
    )
    SectionHeader(stringResource(Res.string.game_info_ping_opacity, settings.opacity))
    ValueSlider(
        settings.opacity, { onEvent(GameInfoEvent.SetOpacity(it, save = false)) }, OPACITY, Modifier.fillMaxWidth(),
        onValueChangeFinished = { onEvent(GameInfoEvent.SetOpacity(settings.opacity, save = true)) },
    )
}

/** Непрозрачность пинга и сетки, проценты. */
internal val OPACITY = 20..100

/** Сетка на весь экран игры, пока она включена и размер экрана игры прочитан. */
@Composable
private fun GridWindow(viewModel: GameInfoViewModel) {
    val state by viewModel.state.collectAsState()
    val uiHeight = state.uiHeight
    if (viewModel.supported && state.settings.gridShown && uiHeight != null) GameGridWindow(state.settings.gridStep, state.settings.gridOpacity, uiHeight)
}
