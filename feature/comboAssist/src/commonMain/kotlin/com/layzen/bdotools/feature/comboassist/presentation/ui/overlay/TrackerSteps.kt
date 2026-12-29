package com.layzen.bdotools.feature.comboassist.presentation.ui.overlay

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import com.layzen.bdotools.core.skill.domain.SkillDetails
import com.layzen.bdotools.feature.comboassist.domain.combo.Combo
import com.layzen.bdotools.feature.comboassist.domain.combo.OverlayStyle
import com.layzen.bdotools.feature.comboassist.domain.tracker.PlannedStep
import com.layzen.bdotools.feature.comboassist.presentation.state.OverlayState
import com.layzen.bdotools.feature.comboassist.presentation.state.SkillItem
import com.layzen.bdotools.feature.comboassist.presentation.ui.ComboDimens
import com.layzen.bdotools.feature.comboassist.presentation.ui.common.StepArrow
import com.layzen.bdotools.feature.comboassist.presentation.ui.skill.SkillIconView
import com.layzen.bdotools.feature.comboassist.presentation.ui.skill.cooldownText
import com.layzen.bdotools.feature.comboassist.resources.Res
import com.layzen.bdotools.feature.comboassist.resources.combo_next_entry
import com.layzen.bdotools.feature.comboassist.resources.combo_next_now
import com.layzen.bdotools.feature.comboassist.resources.combo_next_start
import com.layzen.bdotools.feature.comboassist.resources.combo_next_wait
import com.layzen.bdotools.feature.comboassist.resources.combo_tracker_upcoming
import com.layzen.bdotools.uikit.theme.AppTheme
import com.layzen.bdotools.uikit.theme.AppShapes
import org.jetbrains.compose.resources.stringResource

/** В «Команде» виден текущий шаг, в «Ленте» справа от него есть две ячейки будущих шагов. */
@Composable
internal fun TrackerSteps(
    combo: Combo,
    overlay: OverlayState,
    skills: Map<Int, SkillItem>,
    loadDetails: suspend (Int) -> SkillDetails?,
    showSkillName: Boolean,
) {
    val current = overlay.next ?: return
    val ribbon = combo.overlayStyle == OverlayStyle.Focus
    val compactRibbon = ribbon && !showSkillName
    val status = trackerStatus(overlay, showSkillName)
    val frame = nextFrameColor(overlay)
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(AppTheme.dimens.spaceXxs)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(AppTheme.dimens.spaceXs)) {
            CurrentSkill(combo, current, overlay, skills, showSkillName, status.takeUnless { compactRibbon }, Modifier.weight(1f, fill = false))
            if (ribbon && overlay.plan.size > 1) UpcomingSkills(combo, overlay, skills)
        }
        TrackerCommands(rememberNextCommandLine(overlay, skills, loadDetails), nextStepNote(combo, overlay), overlay.filler, skills) {
            if (compactRibbon && status != null) {
                Text(status, style = AppTheme.typography.caption, color = frame, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

@Composable
private fun CurrentSkill(
    combo: Combo, current: PlannedStep, overlay: OverlayState, skills: Map<Int, SkillItem>,
    showSkillName: Boolean, status: String?, modifier: Modifier,
) {
    val frame = nextFrameColor(overlay)
    val gap = if (showSkillName) AppTheme.dimens.spaceS else AppTheme.dimens.spaceXs
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(gap), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(ComboDimens.nextIcon)) {
            AnimatedContent(current.skillNo, transitionSpec = { stepSwap() }) { skillNo ->
                val item = skills[skillNo]
                SkillIconView(item?.icon, ComboDimens.nextIcon, frame = frame, frameWidth = ComboDimens.nextFrame,
                    cooldownLeftMs = overlay.cooldownLeft[skillNo] ?: 0, cooldownMs = item?.skill?.cooldownMs ?: 0)
            }
            val at = current.node?.takeIf { it.isFork && it.at.index == 0 }?.at
            val alternative = at?.let { cell ->
                combo.columns[cell.column].lanes.withIndex().firstNotNullOfOrNull { (lane, cells) ->
                    if (lane == cell.lane) null else cells.firstNotNullOfOrNull { it.skillNo }
                }
            }
            if (combo.overlayStyle == OverlayStyle.Focus && alternative != null) {
                SkillIconView(skills[alternative]?.icon, ComboDimens.focusAltIcon, Modifier.align(Alignment.TopStart), frame = AppTheme.colors.accentBlue)
            }
        }
        if (status != null || showSkillName) {
            Column {
                if (status != null) {
                    Text(status, style = AppTheme.typography.caption, color = frame,
                        maxLines = if (showSkillName) 1 else 2, overflow = TextOverflow.Ellipsis)
                }
                if (showSkillName) {
                    Text(skillName(skills, current.skillNo), style = AppTheme.typography.bodyBold, color = AppTheme.colors.textPrimary,
                        maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}

@Composable
private fun trackerStatus(overlay: OverlayState, showSkillName: Boolean): String? = when {
    overlay.waitMs > 0 -> stringResource(Res.string.combo_next_wait, cooldownText(overlay.waitMs))
    overlay.next?.isEntry == true -> stringResource(Res.string.combo_next_entry)
    !showSkillName -> null
    overlay.pass == 0 -> stringResource(Res.string.combo_next_start)
    else -> stringResource(Res.string.combo_next_now)
}

@Composable
private fun UpcomingSkills(combo: Combo, overlay: OverlayState, skills: Map<Int, SkillItem>) {
    Row(horizontalArrangement = Arrangement.spacedBy(AppTheme.dimens.spaceXs), verticalAlignment = Alignment.CenterVertically) {
        val label = stringResource(Res.string.combo_tracker_upcoming)
        StepArrow(Modifier.semantics { contentDescription = label })
        repeat(2) { index ->
            val step = overlay.plan.getOrNull(index + 1)
            Box(Modifier.size(ComboDimens.upcomingIcon)) {
                AnimatedContent(step, transitionSpec = { stepFade() }, contentKey = { it?.node?.id to it?.skillNo }) { upcoming ->
                    if (upcoming != null) UpcomingSkill(combo, upcoming, overlay, skills)
                }
            }
        }
    }
}

@Composable
private fun UpcomingSkill(combo: Combo, step: PlannedStep, overlay: OverlayState, skills: Map<Int, SkillItem>) {
    val item = skills[step.skillNo]
    val node = step.node
    val frame = if (node?.chain == true) AppTheme.colors.textNote else AppTheme.colors.border
    Box {
        SkillIconView(item?.icon, ComboDimens.upcomingIcon, frame = frame,
            cooldownLeftMs = overlay.cooldownLeft[step.skillNo] ?: 0, cooldownMs = item?.skill?.cooldownMs ?: 0)
        val laneCount = node?.takeIf { it.isFork && it.at.index == 0 }
            ?.let { combo.columns.getOrNull(it.at.column)?.lanes?.size }
        if (laneCount != null && laneCount > 1) {
            Box(Modifier.align(Alignment.TopEnd).size(ComboDimens.forkBadge).background(AppTheme.colors.accentBlue, AppShapes.Pill),
                contentAlignment = Alignment.Center) {
                Text(laneCount.toString(), style = AppTheme.typography.badge, color = AppTheme.colors.onBadge)
            }
        }
    }
}

@Composable
private fun TrackerCommands(line: String, note: String, filler: Int?, skills: Map<Int, SkillItem>, status: @Composable () -> Unit) {
    Row(Modifier.fillMaxWidth().height(ComboDimens.trackerKeysHeight), horizontalArrangement = Arrangement.spacedBy(AppTheme.dimens.spaceS),
        verticalAlignment = Alignment.CenterVertically) {
        KeyCaps(line)
        status()
        if (note.isNotEmpty()) StepNote(note, Modifier.weight(1f, fill = false))
        if (filler != null) FillerCard(filler, skills, Modifier.weight(1f, fill = false))
    }
}
