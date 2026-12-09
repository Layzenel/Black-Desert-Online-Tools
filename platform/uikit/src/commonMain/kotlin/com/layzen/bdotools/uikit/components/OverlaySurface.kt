package com.layzen.bdotools.uikit.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.lerp
import com.layzen.bdotools.uikit.theme.AppShapes
import com.layzen.bdotools.uikit.theme.AppTheme
import com.layzen.bdotools.uikit.theme.LocalOverlayBackgroundStyle
import com.layzen.bdotools.uikit.theme.OverlayBackgroundStyle

/** Подложки оверлеев с общей рамкой и отступами: тёмная, нейтральная или акцент темы. */
@Composable
fun OverlaySurface(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    val colors = AppTheme.colors
    val theme = AppTheme.window
    val dark = LocalOverlayBackgroundStyle.current == OverlayBackgroundStyle.Original
    val accented = LocalOverlayBackgroundStyle.current == OverlayBackgroundStyle.ThemeAccent
    val top = when {
        dark -> colors.backgroundDeep
        accented -> lerp(colors.backgroundDeep, theme.titleBarTop, THEME_TINT)
        else -> colors.overlayTop
    }
    val bottom = when {
        dark -> colors.backgroundDeep
        accented -> lerp(colors.backgroundDeep, theme.titleBarDark, THEME_TINT)
        else -> colors.overlayBottom
    }
    val frame = when {
        dark -> colors.borderSelected
        accented -> theme.titleBarBottom
        else -> colors.overlayFrame
    }
    Box(
        modifier.then(if (dark) Modifier.shadow(AppTheme.dimens.menuShadow) else Modifier)
            .clip(AppShapes.Small)
            .background(Brush.verticalGradient(listOf(top, bottom)))
            .border(AppTheme.dimens.borderWidth, frame, AppShapes.Small)
            .padding(AppTheme.dimens.borderWidth),
    ) { content() }
}

private const val THEME_TINT = 0.65f
