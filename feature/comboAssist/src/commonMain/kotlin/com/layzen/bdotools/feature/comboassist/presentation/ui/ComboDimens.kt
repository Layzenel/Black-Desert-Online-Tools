package com.layzen.bdotools.feature.comboassist.presentation.ui

import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import com.layzen.bdotools.feature.comboassist.domain.combo.OverlayStyle

/** Размеры экрана комбо и оверлея. */
internal object ComboDimens {
    val sidebarWidth = 280.dp
    val editorIcon = 52.dp
    val addSlot = 32.dp
    val plusIcon = 12.dp
    val removeButton = 16.dp
    val crossIcon = 8.dp
    val overlayIcon = 44.dp
    val nextIcon = 40.dp
    val paletteIcon = 28.dp
    val suggestionIcon = 24.dp
    val logIcon = 18.dp
    val tooltipIcon = 40.dp
    val tooltipWidth = 300.dp
    val noticeWidth = 640.dp
    val noticeMaxHeight = 560.dp
    val confirmWidth = 420.dp
    val arrowLength = 18.dp
    val arrowHeight = 10.dp
    val chainHeight = 10.dp
    val bracketWidth = 7.dp
    val frame = 2.dp
    val nextFrame = 3.dp
    val gapButton = 22.dp
    val activationWidth = 200.dp
    val forkIcon = 12.dp
    val keyCapPadding = 3.dp
    val keyCapMinWidth = 18.dp
    val logHeight = 180.dp
    val paletteHeight = 360.dp
    val panelWidth = 320.dp
    val overlaySchemaMaxHeight = 760.dp
    val overlayWindow = DpSize(960.dp, 300.dp)
    val overlayWindowVertical = DpSize(560.dp, 900.dp)

    val overlayPanelListHeight = 220.dp
    val overlayPanelContentHeight = 720.dp
    val upcomingIcon = 32.dp
    val slotTooltipWidth = 420.dp
    val slotTooltipGap = 6.dp
    val slotShieldOutline = 1.dp
    val schemaShield = 14.dp
    val schemaShieldStep = 9.dp
    val schemaControl = 14.dp
    /** Размер основной части трекера зависит только от режима и показа названия. */
    fun trackerSize(style: OverlayStyle, showSkillName: Boolean): DpSize {
        val width = when (style) {
            OverlayStyle.Next -> if (showSkillName) 216.dp else 148.dp
            OverlayStyle.Focus -> if (showSkillName) 288.dp else 176.dp
        }
        return DpSize(width, 84.dp)
    }
    val trackerKeysHeight = 20.dp
    val focusAltIcon = 22.dp
    val forkBadge = 14.dp
    val noteMaxWidth = 240.dp
    val cooldownIcon = 12.dp
    val buttonIcon = 16.dp
    val dropArrow = 10.dp
    val dropSlop = 14.dp
    val poolIcon = 44.dp
    val poolKeyCellWidth = 92.dp
    val poolKeyLineHeight = 16.dp
}
