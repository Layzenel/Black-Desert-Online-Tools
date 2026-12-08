package com.layzen.bdotools.feature.gameinfo.presentation.ui

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import com.layzen.bdotools.feature.gameinfo.domain.time.GameDayCycle
import com.layzen.bdotools.feature.gameinfo.resources.Res
import com.layzen.bdotools.feature.gameinfo.resources.game_info_game_time_day
import com.layzen.bdotools.feature.gameinfo.resources.game_info_game_time_night
import com.layzen.bdotools.uikit.theme.AppTheme
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.stringResource
import kotlin.time.Clock
import kotlin.time.Duration.Companion.nanoseconds
import kotlin.time.Duration.Companion.seconds

/** Текущее игровое время суток и отсчёт до следующей фазы. */
@Composable
internal fun GameTimeValue(modifier: Modifier = Modifier) {
    val cycle by produceState(GameDayCycle.at(Clock.System.now())) {
        while (true) {
            val now = Clock.System.now()
            value = GameDayCycle.at(now)
            delay(1.seconds - now.nanosecondsOfSecond.nanoseconds)
        }
    }
    val label = if (cycle.isNight) Res.string.game_info_game_time_night else Res.string.game_info_game_time_day
    val countdown = cycle.secondsLeft.seconds.toComponents { hours, minutes, seconds, _ ->
        listOf(hours.toInt(), minutes, seconds).joinToString(":") { it.toString().padStart(2, '0') }
    }
    Text(
        stringResource(label, countdown),
        modifier = modifier,
        style = AppTheme.typography.sectionTitle,
        color = AppTheme.colors.textPrimary,
    )
}
