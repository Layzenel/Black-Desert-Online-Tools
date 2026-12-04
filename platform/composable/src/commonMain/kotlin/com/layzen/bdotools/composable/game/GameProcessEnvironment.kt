package com.layzen.bdotools.composable.game

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.layzen.bdotools.core.game.canDetectGameProcess
import com.layzen.bdotools.core.game.isGameRunning
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

private const val GAME_PROCESS_POLL_INTERVAL_MS = 2_000L

/** Последнее состояние процесса игры. До первой проверки, при ошибке и в браузере — `null`. */
val LocalGameRunning = compositionLocalOf<Boolean?> { null }

/** Один опрос процесса на приложение, пока корневая композиция активна. */
@Composable
fun GameProcessEnvironment(content: @Composable () -> Unit) {
    var gameRunning by remember { mutableStateOf<Boolean?>(null) }
    if (canDetectGameProcess) {
        LaunchedEffect(Unit) {
            while (true) {
                gameRunning = withContext(Dispatchers.Default) { isGameRunning() }
                delay(GAME_PROCESS_POLL_INTERVAL_MS)
            }
        }
    }
    CompositionLocalProvider(LocalGameRunning provides gameRunning, content = content)
}
