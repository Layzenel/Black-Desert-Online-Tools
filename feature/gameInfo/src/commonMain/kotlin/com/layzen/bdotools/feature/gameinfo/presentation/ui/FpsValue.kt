package com.layzen.bdotools.feature.gameinfo.presentation.ui

import androidx.compose.runtime.Composable
import com.layzen.bdotools.feature.gameinfo.resources.Res
import com.layzen.bdotools.feature.gameinfo.resources.game_info_fps_unknown
import com.layzen.bdotools.feature.gameinfo.resources.game_info_fps_value
import com.layzen.bdotools.uikit.theme.AppTheme
import org.jetbrains.compose.resources.stringResource

/** FPS с шириной под трёхзначное число. */
@Composable
internal fun FpsValue(fps: Int?, centered: Boolean = false) {
    val colors = AppTheme.colors
    val textStyle = AppTheme.typography.sectionTitle
    FixedWidthText(
        if (fps != null) stringResource(Res.string.game_info_fps_value, fps) else stringResource(Res.string.game_info_fps_unknown),
        stringResource(Res.string.game_info_fps_value, WIDEST), textStyle,
        if (fps != null) colors.textPrimary else colors.textMuted,
        centered = centered,
    )
}

/** Самое широкое число, под которое резервируется место. */
private const val WIDEST = 999
