package com.layzen.bdotools.feature.gameinfo.presentation.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.layzen.bdotools.feature.gameinfo.domain.ping.PingQuality
import com.layzen.bdotools.feature.gameinfo.domain.ping.InfoMetric
import com.layzen.bdotools.feature.gameinfo.domain.ping.pingQuality
import com.layzen.bdotools.feature.gameinfo.presentation.state.GameInfoState
import com.layzen.bdotools.feature.gameinfo.resources.Res
import com.layzen.bdotools.feature.gameinfo.resources.game_info_ping_ms
import com.layzen.bdotools.feature.gameinfo.resources.game_info_ping_unknown
import com.layzen.bdotools.uikit.theme.AppTheme
import com.layzen.bdotools.uikit.components.OverlaySurface
import org.jetbrains.compose.resources.stringResource

/** Информационная панель с выбранными показателями игры и временем ПК. */
@Composable
internal fun PingBadge(state: GameInfoState, metrics: List<InfoMetric> = state.visibleMetrics.filter { it !in state.settings.separate }) {
    OverlaySurface {
        Column(
            Modifier.width(IntrinsicSize.Max)
                .padding(horizontal = AppTheme.dimens.spaceS, vertical = AppTheme.dimens.spaceXs),
            verticalArrangement = Arrangement.spacedBy(AppTheme.dimens.spaceXs),
            horizontalAlignment = if (state.settings.vertical) Alignment.CenterHorizontally else Alignment.Start,
        ) {
            if (state.settings.vertical) {
                metrics.forEach { MetricValue(it, state) }
            } else {
                val upper = metrics.filter { it != InfoMetric.GameTime }
                if (upper.isNotEmpty()) Row(
                    horizontalArrangement = Arrangement.spacedBy(AppTheme.dimens.spaceS),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    upper.forEach { MetricValue(it, state) }
                }
                if (InfoMetric.GameTime in metrics) GameTimeValue(Modifier.align(Alignment.CenterHorizontally))
            }
        }
    }
}

@Composable
private fun MetricValue(metric: InfoMetric, state: GameInfoState) {
    when (metric) {
        InfoMetric.Ping -> PingValue(state.ping, centered = state.settings.vertical)
        InfoMetric.Fps -> FpsValue(state.fps, centered = state.settings.vertical)
        InfoMetric.Time -> TimeValue()
        InfoMetric.GameTime -> GameTimeValue()
    }
}

/** Миллисекунды цвета качества пинга. */
@Composable
private fun PingValue(ping: Int?, centered: Boolean) {
    val quality = pingQuality(ping)
    val color = qualityColor(quality)
    // ширина — под трёхзначный пинг, чтобы панель не прыгала
    FixedWidthText(
        if (ping != null) stringResource(Res.string.game_info_ping_ms, ping) else stringResource(Res.string.game_info_ping_unknown),
        stringResource(Res.string.game_info_ping_ms, WIDEST_PING), AppTheme.typography.sectionTitle, color,
        centered = centered,
    )
}

@Composable
private fun qualityColor(quality: PingQuality?): Color = when (quality) {
    PingQuality.Good -> AppTheme.colors.success
    PingQuality.Fair -> AppTheme.colors.accentGold
    PingQuality.Poor -> AppTheme.colors.textNote
    PingQuality.Bad -> AppTheme.colors.accentRed
    null -> AppTheme.colors.textMuted
}

/** Самый широкий пинг, под который резервируется место. */
private const val WIDEST_PING = 999
