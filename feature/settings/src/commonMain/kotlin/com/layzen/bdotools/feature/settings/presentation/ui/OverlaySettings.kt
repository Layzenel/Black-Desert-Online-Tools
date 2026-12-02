package com.layzen.bdotools.feature.settings.presentation.ui

import androidx.compose.runtime.Composable
import com.layzen.bdotools.composable.overlay.OverlayOptions
import com.layzen.bdotools.composable.overlay.OverlayOptionsPanel
import com.layzen.bdotools.feature.settings.resources.Res
import com.layzen.bdotools.feature.settings.resources.settings_overlay_desktop_only
import com.layzen.bdotools.feature.settings.resources.settings_overlay_title
import com.layzen.bdotools.uikit.components.SectionHeader
import org.jetbrains.compose.resources.stringResource

/** Раздел «Оверлей» (только настольная версия): общие настройки оверлея, те же, что в меню оверлея ([OverlayOptionsPanel]). */
@Composable
internal fun OverlaySettings() {
    SectionHeader(
        stringResource(Res.string.settings_overlay_title),
        warning = if (OverlayOptions.supported) null else stringResource(Res.string.settings_overlay_desktop_only),
    )
    OverlayOptionsPanel()
}
