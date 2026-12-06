package com.layzen.bdotools.composable.skill

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.ImageBitmap
import com.layzen.bdotools.composable.resources.Res
import com.layzen.bdotools.composable.resources.skill_tooltip_failed
import com.layzen.bdotools.composable.resources.skill_tooltip_loading
import com.layzen.bdotools.core.skill.domain.KeyBindings
import com.layzen.bdotools.core.skill.domain.SkillText
import com.layzen.bdotools.uikit.components.DescriptionText
import com.layzen.bdotools.uikit.components.SectionDivider
import com.layzen.bdotools.uikit.components.WarningText
import com.layzen.bdotools.uikit.theme.AppTheme
import org.jetbrains.compose.resources.stringResource

/**
 * Полный тултип навыка: иконка [icon] в декоративной рамке и название [name] в шапке,
 * затем требования, описание, команда и эффекты ([SkillTooltipBody]) из [text] с клавишами [keys].
 * Пока [text] нет — «загрузка», а при [failed] — предупреждение. Загрузку подробностей делает вызывающий.
 * Рамку всего тултипа рисует `TooltipPanel`.
 */
@Composable
fun SkillTooltipContent(
    name: String,
    icon: ImageBitmap?,
    text: SkillText?,
    keys: KeyBindings,
    failed: Boolean,
    modifier: Modifier = Modifier,
) {
    val colors = AppTheme.colors
    val dimens = AppTheme.dimens
    Column(modifier.width(SkillTooltipDimens.width)) {
        Row(
            Modifier.fillMaxWidth()
                .background(Brush.verticalGradient(listOf(colors.backgroundSurface, colors.backgroundSelected)))
                .padding(horizontal = dimens.spaceXs, vertical = dimens.spaceXs),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(dimens.spaceS),
        ) {
            SkillTooltipIcon(icon)
            Text(name, style = AppTheme.typography.windowTitle, color = colors.textBeige)
        }
        SectionDivider()
        if (text != null) {
            SkillTooltipBody(text, keys)
        } else {
            Column(Modifier.padding(dimens.spaceS)) {
                if (failed) WarningText(stringResource(Res.string.skill_tooltip_failed))
                else DescriptionText(stringResource(Res.string.skill_tooltip_loading))
            }
        }
    }
}
