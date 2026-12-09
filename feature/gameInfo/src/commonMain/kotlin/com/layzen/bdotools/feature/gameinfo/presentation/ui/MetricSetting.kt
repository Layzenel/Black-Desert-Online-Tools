package com.layzen.bdotools.feature.gameinfo.presentation.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.layzen.bdotools.feature.gameinfo.domain.ping.InfoMetric
import com.layzen.bdotools.feature.gameinfo.presentation.event.GameInfoEvent
import com.layzen.bdotools.feature.gameinfo.presentation.state.GameInfoState
import com.layzen.bdotools.feature.gameinfo.resources.Res
import com.layzen.bdotools.feature.gameinfo.resources.game_info_separate
import com.layzen.bdotools.uikit.components.ToggleSwitch
import com.layzen.bdotools.uikit.theme.AppTheme
import org.jetbrains.compose.resources.stringResource

/** Включение показателя и его отдельного окна в одной строке. */
@Composable
internal fun MetricSetting(
    metric: InfoMetric,
    shown: Boolean,
    label: String,
    state: GameInfoState,
    onEvent: (GameInfoEvent) -> Unit,
    enabled: Boolean = true,
) {
    val toggle = when (metric) {
        InfoMetric.Ping -> GameInfoEvent.TogglePing
        InfoMetric.Fps -> GameInfoEvent.ToggleFps
        InfoMetric.Time -> GameInfoEvent.ToggleTime
        InfoMetric.GameTime -> GameInfoEvent.ToggleGameTime
    }
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(AppTheme.dimens.spaceS)) {
        ToggleSwitch(shown, { onEvent(toggle) }, Modifier.weight(1f), label = label, enabled = enabled)
        ToggleSwitch(metric in state.settings.separate, { onEvent(GameInfoEvent.ToggleSeparate(metric)) },
            label = stringResource(Res.string.game_info_separate), enabled = enabled)
    }
}
