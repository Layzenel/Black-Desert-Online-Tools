package com.layzen.bdotools.uikit.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.lerp
import com.layzen.bdotools.uikit.theme.AppShapes
import com.layzen.bdotools.uikit.theme.AppTheme
import com.layzen.bdotools.uikit.theme.LocalOverlayBackgroundStyle
import com.layzen.bdotools.uikit.theme.OverlayBackgroundStyle

/** Подложка игровых оверлеев: тёплый графит либо акцент выбранной темы окон. */
@Composable
fun OverlaySurface(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    val colors = AppTheme.colors
    val theme = AppTheme.window
    val accented = LocalOverlayBackgroundStyle.current == OverlayBackgroundStyle.ThemeAccent
    val top = if (accented) lerp(colors.backgroundDeep, theme.titleBarTop, THEME_TINT) else colors.overlayTop
    val bottom = if (accented) lerp(colors.backgroundDeep, theme.titleBarDark, THEME_TINT) else colors.overlayBottom
    val frame = if (accented) theme.titleBarBottom else colors.overlayFrame
    Box(
        modifier.clip(AppShapes.Small)
            .background(Brush.verticalGradient(listOf(top, bottom)))
            .border(AppTheme.dimens.borderWidth, frame, AppShapes.Small)
            .padding(AppTheme.dimens.borderWidth),
    ) { content() }
}

private const val THEME_TINT = 0.65f
