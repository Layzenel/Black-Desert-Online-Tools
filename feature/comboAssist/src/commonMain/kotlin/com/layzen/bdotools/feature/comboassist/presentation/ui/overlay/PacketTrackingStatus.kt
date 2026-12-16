package com.layzen.bdotools.feature.comboassist.presentation.ui.overlay

import androidx.compose.runtime.Composable
import com.layzen.bdotools.feature.comboassist.resources.Res
import com.layzen.bdotools.feature.comboassist.resources.combo_packets_active
import com.layzen.bdotools.feature.comboassist.resources.combo_packets_waiting
import com.layzen.bdotools.uikit.components.DescriptionText
import org.jetbrains.compose.resources.stringResource

/** Последние подтверждения применения умений из игрового соединения. */
@Composable
internal fun PacketTrackingStatus(active: Boolean) {
    DescriptionText(stringResource(if (active) Res.string.combo_packets_active else Res.string.combo_packets_waiting))
}
