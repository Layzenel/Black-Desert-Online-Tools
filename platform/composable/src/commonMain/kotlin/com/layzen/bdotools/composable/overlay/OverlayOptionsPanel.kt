package com.layzen.bdotools.composable.overlay

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import com.layzen.bdotools.composable.resources.Res
import com.layzen.bdotools.composable.resources.overlay_options_button_scale
import com.layzen.bdotools.composable.resources.overlay_options_button_style
import com.layzen.bdotools.composable.resources.overlay_options_background
import com.layzen.bdotools.composable.resources.overlay_background_default
import com.layzen.bdotools.composable.resources.overlay_background_original
import com.layzen.bdotools.composable.resources.overlay_background_theme_accent
import com.layzen.bdotools.composable.resources.overlay_options_enabled
import com.layzen.bdotools.composable.resources.overlay_options_enabled_description
import com.layzen.bdotools.composable.resources.overlay_options_reset
import com.layzen.bdotools.composable.resources.overlay_options_reset_tooltip
import com.layzen.bdotools.uikit.components.ActionButton
import com.layzen.bdotools.uikit.components.ActionButtonState
import com.layzen.bdotools.uikit.components.OptionButton
import com.layzen.bdotools.uikit.components.OptionGroup
import com.layzen.bdotools.uikit.components.SectionHeader
import com.layzen.bdotools.uikit.components.ToggleSwitch
import com.layzen.bdotools.uikit.components.ValueSlider
import com.layzen.bdotools.uikit.theme.AppTheme
import com.layzen.bdotools.uikit.theme.OverlayBackgroundStyle
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/**
 * Общие настройки оверлея ([OverlayOptions]): включить, размер и вид кнопки меню, сбросить места окон. Одни и те же
 * в «Настройки → Оверлей» программы и во вкладке «Настройки» меню оверлея. [enabled] = `false` — платформа без
 * оверлея (сайт): включатель серый, остального нет. [showSwitch] = `false` — без включателя (в самом меню оверлея:
 * выключив оверлей там, обратно его уже не включить).
 */
@Composable
fun OverlayOptionsPanel(enabled: Boolean = OverlayOptions.supported, showSwitch: Boolean = true) {
    val overlayOn by OverlayOptions.enabled.collectAsState()
    val scale by OverlayOptions.buttonScale.collectAsState()
    val style by OverlayOptions.buttonStyle.collectAsState()
    val background by OverlayOptions.backgroundStyle.collectAsState()
    if (showSwitch) ToggleSwitch(
        checked = overlayOn,
        onCheckedChange = OverlayOptions::setEnabled,
        label = stringResource(Res.string.overlay_options_enabled),
        description = stringResource(Res.string.overlay_options_enabled_description),
        enabled = enabled,
    )
    if (!enabled || !overlayOn) return
    SectionHeader(stringResource(Res.string.overlay_options_background))
    OptionGroup(
        OverlayBackgroundStyle.entries, background, OverlayOptions::setBackgroundStyle,
        label = { option -> stringResource(when (option) {
            OverlayBackgroundStyle.Original -> Res.string.overlay_background_original
            OverlayBackgroundStyle.Default -> Res.string.overlay_background_default
            OverlayBackgroundStyle.ThemeAccent -> Res.string.overlay_background_theme_accent
        }) },
    )
    SectionHeader(stringResource(Res.string.overlay_options_button_scale, scale))
    ValueSlider(
        scale, { OverlayOptions.setButtonScale(it, save = false) }, OverlayButtonScalePercent, Modifier.fillMaxWidth(),
        onValueChangeFinished = { OverlayOptions.setButtonScale(scale, save = true) },
    )
    SectionHeader(stringResource(Res.string.overlay_options_button_style))
    // варианты — настоящие значки кнопки в цвете, а не силуэты: OptionGroup красит картинку в цвет подписи
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(AppTheme.dimens.spaceS)) {
        OverlayButtonStyle.entries.forEach { option ->
            OptionButton(
                stringResource(option.title), option == style, { OverlayOptions.setButtonStyle(option) }, Modifier.weight(1f),
            ) {
                // отступ справа — под квадратик-индикатор слева: значок встаёт по центру всей кнопки
                Image(
                    painterResource(option.icon), stringResource(option.title),
                    Modifier.padding(end = AppTheme.dimens.checkboxSize + AppTheme.dimens.spaceS).size(AppTheme.dimens.iconSize),
                )
            }
        }
    }
    ActionButton(
        ActionButtonState.Neutral(
            stringResource(Res.string.overlay_options_reset),
            onClick = OverlayOptions::resetPositions,
            tooltip = stringResource(Res.string.overlay_options_reset_tooltip),
        ),
        Modifier.fillMaxWidth(),
    )
}
