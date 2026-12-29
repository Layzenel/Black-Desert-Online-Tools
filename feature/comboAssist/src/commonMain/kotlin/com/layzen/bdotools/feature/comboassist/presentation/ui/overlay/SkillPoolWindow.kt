package com.layzen.bdotools.feature.comboassist.presentation.ui.overlay

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import com.layzen.bdotools.composable.overlay.GameOverlayWindow
import com.layzen.bdotools.composable.overlay.OverlayAnchor
import com.layzen.bdotools.composable.overlay.OverlayScalePercent
import com.layzen.bdotools.composable.overlay.ScaledOverlay
import com.layzen.bdotools.core.skill.domain.SkillDetails
import com.layzen.bdotools.feature.comboassist.domain.settings.OverlaySettings
import com.layzen.bdotools.feature.comboassist.presentation.state.SkillItem
import com.layzen.bdotools.feature.comboassist.presentation.ui.ComboDimens
import com.layzen.bdotools.feature.comboassist.presentation.ui.skill.SkillHover
import com.layzen.bdotools.feature.comboassist.presentation.ui.skill.SkillIconView
import com.layzen.bdotools.uikit.theme.AppTheme

private const val POOL_WINDOW = "combo-pool"
private const val ICONS_PER_LINE = 12
private const val LABELLED_ICONS_PER_ROW = 6
private const val LABELLED_ICONS_PER_COLUMN = 8

/** Окно опциональных умений со своими позицией и ориентацией. Умения идут в порядке из редактора.
 * [cooldownLeft] отсутствует, пока отслеживание недоступно.
 */
@Composable
internal fun SkillPoolWindow(
    pool: List<Int>,
    cooldownLeft: Map<Int, Long>?,
    skills: Map<Int, SkillItem>,
    settings: OverlaySettings,
    rage: Boolean,
    loadDetails: suspend (Int) -> SkillDetails?,
) {
    val iconsPerLine = when {
        !settings.poolKeys -> ICONS_PER_LINE
        settings.poolVertical -> LABELLED_ICONS_PER_COLUMN
        else -> LABELLED_ICONS_PER_ROW
    }
    val lines = remember(pool, iconsPerLine) { pool.chunked(iconsPerLine) }
    val size = poolWindowSize(minOf(pool.size, iconsPerLine), lines.size, settings)
    GameOverlayWindow(POOL_WINDOW, OverlayAnchor.BottomRight, size) {
        ScaledOverlay(settings.comboScale, settings.comboOpacity) {
            OverlayPanel(rage) {
                SkillPoolGrid(lines, cooldownLeft, skills, settings, loadDetails, PoolSkillTooltips.InGame)
            }
        }
    }
}

/** Перезарядки внутри трекера: ряды переносятся по доступной ширине и не меняются при смене команд или откатов. */
@Composable
internal fun TrackerSkillPool(
    pool: List<Int>,
    cooldownLeft: Map<Int, Long>?,
    skills: Map<Int, SkillItem>,
    settings: OverlaySettings,
    loadDetails: suspend (Int) -> SkillDetails?,
    tooltips: PoolSkillTooltips,
) {
    val cellWidth = if (settings.poolKeys) ComboDimens.poolKeyCellWidth else ComboDimens.poolIcon
    val gap = AppTheme.dimens.spaceXs
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val columns = ((maxWidth + gap) / (cellWidth + gap)).toInt().coerceAtLeast(1)
        val lines = remember(pool, columns) { pool.chunked(columns) }
        SkillPoolGrid(lines, cooldownLeft, skills, settings, loadDetails, tooltips, fixedCellWidth = cellWidth)
    }
}

@Composable
private fun poolWindowSize(lineLength: Int, lineCount: Int, settings: OverlaySettings): DpSize {
    val dimensions = AppTheme.dimens
    val scale = settings.comboScale.coerceIn(OverlayScalePercent) / 100f
    val columns = if (settings.poolVertical) lineCount else lineLength
    val rows = if (settings.poolVertical) lineLength else lineCount
    val cellWidth = if (settings.poolKeys) ComboDimens.poolKeyCellWidth else ComboDimens.poolIcon
    val cellHeight = if (settings.poolKeys) ComboDimens.poolIcon + ComboDimens.poolKeyLineHeight + dimensions.spaceXxs else ComboDimens.poolIcon
    fun span(cell: Dp, count: Int) =
        (cell * count + dimensions.spaceXs * (count - 1) + dimensions.borderWidth * 2) * scale + dimensions.spaceS * 2
    return DpSize(span(cellWidth, columns), span(cellHeight, rows))
}

@Composable
private fun SkillPoolGrid(
    lines: List<List<Int>>,
    cooldownLeft: Map<Int, Long>?,
    skills: Map<Int, SkillItem>,
    settings: OverlaySettings,
    loadDetails: suspend (Int) -> SkillDetails?,
    tooltips: PoolSkillTooltips,
    fixedCellWidth: Dp? = null,
) {
    val gap = Arrangement.spacedBy(AppTheme.dimens.spaceXs)
    val lineItems: @Composable (List<Int>) -> Unit = { line ->
        line.forEach { skillNo ->
            key(skillNo) {
                PoolSkillCell(
                    skillNo, skills[skillNo], cooldownLeft?.getOrElse(skillNo) { 0L }, settings, loadDetails, tooltips, fixedCellWidth,
                )
            }
        }
    }
    if (settings.poolVertical && fixedCellWidth == null) {
        Row(horizontalArrangement = gap) {
            lines.forEach { line ->
                Column(verticalArrangement = gap) { lineItems(line) }
            }
        }
    } else {
        Column(verticalArrangement = gap) {
            lines.forEach { line ->
                Row(horizontalArrangement = gap) { lineItems(line) }
            }
        }
    }
}

@Composable
private fun PoolSkillCell(
    skillNo: Int,
    item: SkillItem?,
    cooldownLeft: Long?,
    settings: OverlaySettings,
    loadDetails: suspend (Int) -> SkillDetails?,
    tooltips: PoolSkillTooltips,
    fixedCellWidth: Dp?,
) {
    val width = when {
        fixedCellWidth != null -> Modifier.width(fixedCellWidth)
        settings.poolKeys -> Modifier.widthIn(min = ComboDimens.poolKeyCellWidth)
        else -> Modifier
    }
    Column(width, horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(AppTheme.dimens.spaceXxs)) {
        PoolSkillIcon(item, cooldownLeft, settings, loadDetails, tooltips)
        if (settings.poolKeys) {
            val label = if (fixedCellWidth == null) Modifier.heightIn(min = ComboDimens.poolKeyLineHeight)
            else Modifier.height(ComboDimens.poolKeyLineHeight).clipToBounds()
            Box(label, contentAlignment = Alignment.Center) {
                SkillCommandKeys(skillNo, loadDetails)
            }
        }
    }
}

@Composable
private fun PoolSkillIcon(
    item: SkillItem?,
    cooldownLeft: Long?,
    settings: OverlaySettings,
    loadDetails: suspend (Int) -> SkillDetails?,
    tooltips: PoolSkillTooltips,
) {
    val icon: @Composable () -> Unit = {
        SchemaSkillMarks(item?.traits, settings.poolShields, settings.poolControls, Modifier.size(ComboDimens.poolIcon)) {
            SkillIconView(
                item?.icon, ComboDimens.poolIcon,
                frame = if (cooldownLeft == 0L) AppTheme.colors.accentGold else AppTheme.colors.border,
                cooldownLeftMs = cooldownLeft ?: 0L, cooldownMs = item?.skill?.cooldownMs ?: 0L,
            )
        }
    }
    when (tooltips) {
        PoolSkillTooltips.None -> icon()
        PoolSkillTooltips.InApp -> SkillHover(item, loadDetails, content = icon)
        PoolSkillTooltips.InGame -> SchemaSkillHover(item, loadDetails, preferVertical = true, content = icon)
    }
}
