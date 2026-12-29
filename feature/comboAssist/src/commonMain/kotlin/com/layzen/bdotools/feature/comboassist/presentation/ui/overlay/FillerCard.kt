package com.layzen.bdotools.feature.comboassist.presentation.ui.overlay

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import com.layzen.bdotools.feature.comboassist.presentation.state.SkillItem
import com.layzen.bdotools.feature.comboassist.presentation.ui.ComboDimens
import com.layzen.bdotools.feature.comboassist.presentation.ui.skill.SkillIconView
import com.layzen.bdotools.feature.comboassist.resources.Res
import com.layzen.bdotools.feature.comboassist.resources.combo_filler
import com.layzen.bdotools.uikit.theme.AppTheme
import org.jetbrains.compose.resources.stringResource

/** Филлер на время ожидания в одной строке рядом с командой. */
@Composable
internal fun FillerCard(skillNo: Int, skills: Map<Int, SkillItem>, modifier: Modifier = Modifier) {
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(AppTheme.dimens.spaceXs), verticalAlignment = Alignment.CenterVertically) {
        SkillIconView(skills[skillNo]?.icon, ComboDimens.buttonIcon, frame = AppTheme.colors.textBeige)
        Text(stringResource(Res.string.combo_filler, skillName(skills, skillNo)), style = AppTheme.typography.caption,
            color = AppTheme.colors.textBeige, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}
