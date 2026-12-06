package com.layzen.bdotools.composable.skill

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.layzen.bdotools.composable.resources.Res
import com.layzen.bdotools.composable.resources.skill_tooltip_cooldown
import com.layzen.bdotools.composable.resources.skill_tooltip_level
import com.layzen.bdotools.composable.resources.skill_tooltip_resource
import com.layzen.bdotools.composable.resources.skill_tooltip_skill_points
import com.layzen.bdotools.composable.resources.skill_tooltip_stamina
import com.layzen.bdotools.core.skill.domain.KeyBindings
import com.layzen.bdotools.core.skill.domain.SkillText
import com.layzen.bdotools.uikit.components.SectionDivider
import com.layzen.bdotools.uikit.theme.AppTheme
import org.jetbrains.compose.resources.stringResource

/** Условия изучения, описание, затраты, команда и эффекты в порядке игрового тултипа. */
@Composable
fun SkillTooltipBody(text: SkillText, keys: KeyBindings) {
    val colors = AppTheme.colors
    val requirements = listOfNotNull(
        text.requiredLevel.takeIf { it > 0 }?.let { stringResource(Res.string.skill_tooltip_level, it) },
        text.requiredSkillPoints.takeIf { it > 0 }?.let { stringResource(Res.string.skill_tooltip_skill_points, it) },
    )
    if (requirements.isNotEmpty()) {
        TooltipBand(colors.backgroundInput) {
            Text(requirements.joinToString("\n"), style = AppTheme.typography.body, color = colors.textBeige)
        }
    }
    MarkupBand(text.description, keys, colors.backgroundSurface, colors.textButton)
    SkillCost(text)
    MarkupBand(text.command, keys, colors.backgroundSurface, colors.textBeige)
    val effects = text.effects.flatten().map(String::trim).filter(String::isNotEmpty).joinToString("\n")
    MarkupBand(effects, keys, colors.backgroundInput, colors.textButton)
}

@Composable
private fun SkillCost(text: SkillText) {
    val costs = listOfNotNull(
        text.requiredMp.takeIf { it > 0 }?.let { stringResource(Res.string.skill_tooltip_resource, it) },
        text.requiredSp.takeIf { it > 0 }?.let { stringResource(Res.string.skill_tooltip_stamina, it) },
    )
    if (costs.isEmpty() && text.cooldownMs <= 0) return
    val colors = AppTheme.colors
    TooltipBand(colors.backgroundInput) {
        for (cost in costs) Text(cost, style = AppTheme.typography.body, color = colors.textButton)
        if (text.cooldownMs > 0) {
            val seconds = text.cooldownMs / MS_IN_SECOND
            val tenths = text.cooldownMs % MS_IN_SECOND / MS_IN_TENTH
            val duration = if (tenths == 0L) seconds.toString() else "$seconds.$tenths"
            Text(
                stringResource(Res.string.skill_tooltip_cooldown, duration),
                style = AppTheme.typography.bodyBold,
                color = colors.accentGold,
            )
        }
    }
}

@Composable
private fun MarkupBand(markup: String, keys: KeyBindings, background: Color, color: Color) {
    if (markup.isBlank()) return
    TooltipBand(background) {
        SkillMarkupText(markup.trim(), keys, AppTheme.typography.body, color)
    }
}

@Composable
private fun TooltipBand(background: Color, content: @Composable () -> Unit) {
    val dimens = AppTheme.dimens
    Column(Modifier.fillMaxWidth().background(background)) {
        Column(Modifier.padding(horizontal = dimens.spaceS, vertical = dimens.spaceXs)) { content() }
        SectionDivider()
    }
}

private const val MS_IN_SECOND = 1000
private const val MS_IN_TENTH = 100
