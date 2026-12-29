package com.layzen.bdotools.feature.comboassist.presentation.ui.overlay

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import com.layzen.bdotools.feature.comboassist.domain.skill.SkillTraits
import com.layzen.bdotools.feature.comboassist.presentation.ui.ComboDimens
import com.layzen.bdotools.uikit.icons.icon
import com.layzen.bdotools.uikit.theme.AppTheme
import org.jetbrains.compose.resources.painterResource

/** Щиты защиты в верхнем правом углу умения оверлея и круглые значки контролей по его нижнему краю. */
@Composable
internal fun SchemaSkillMarks(
    traits: SkillTraits?,
    shields: Boolean,
    controls: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val protections = if (shields) traits?.protections.orEmpty().toList() else emptyList()
    val colors = protections.associateWith { shieldColor(it) }
    val outline = AppTheme.colors.track
    Box(modifier) {
        content()
        if (protections.isNotEmpty()) Canvas(Modifier.matchParentSize()) {
            protections.asReversed().forEachIndexed { index, protection ->
                val x = size.width - ComboDimens.schemaShield.toPx() - (protections.lastIndex - index) * ComboDimens.schemaShieldStep.toPx()
                drawShield(Offset(x, 0f), ComboDimens.schemaShield.toPx(), colors.getValue(protection), outline)
            }
        }
        if (controls) Row(Modifier.align(Alignment.BottomCenter)) {
            traits?.controls.orEmpty().forEach { control ->
                Image(
                    painterResource(control.icon), contentDescription = null,
                    Modifier.size(ComboDimens.schemaControl).clip(CircleShape)
                        .background(AppTheme.colors.backgroundDeep)
                        .border(ComboDimens.slotShieldOutline, AppTheme.colors.accentGoldPale, CircleShape),
                )
            }
        }
    }
}
