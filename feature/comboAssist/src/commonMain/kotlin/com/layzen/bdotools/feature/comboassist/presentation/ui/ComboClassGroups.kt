package com.layzen.bdotools.feature.comboassist.presentation.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import com.layzen.bdotools.core.game.CharacterClass
import com.layzen.bdotools.feature.comboassist.domain.combo.Combo
import com.layzen.bdotools.feature.comboassist.resources.Res
import com.layzen.bdotools.feature.comboassist.resources.combo_class_count
import com.layzen.bdotools.uikit.components.ListGroupHeader
import com.layzen.bdotools.uikit.icons.icon
import com.layzen.bdotools.uikit.icons.title
import com.layzen.bdotools.uikit.theme.AppTheme
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/** Класс комбо или `null`, если ключ класса неизвестен. */
internal val Combo.characterClass: CharacterClass?
    get() = CharacterClass.entries.firstOrNull { it.key == classKey }

/**
 * Перестановка в списке [grouped] (из `groupedByClass`) как перестановка в общем списке [combos]: комбо встаёт на место
 * того, на чьё место его перетащили, порядок остальных комбо класса не меняется.
 */
internal fun groupedMove(combos: List<Combo>, grouped: List<Combo>, from: Int, to: Int): Pair<Int, Int> =
    combos.indexOf(grouped[from]) to combos.indexOf(grouped[to])

/** Иконка класса комбо — того же размера и цвета, что была у пунктов списка комбо. */
@Composable
internal fun ComboClassIcon(characterClass: CharacterClass) {
    Image(painterResource(characterClass.icon), null, Modifier.size(ComboDimens.paletteIcon), colorFilter = ColorFilter.tint(AppTheme.colors.textBeige))
}

/** Содержимое строки-заголовка класса в списке комбо: треугольник [open], иконка, название класса и число его комбо [count]. */
@Composable
internal fun ComboClassHeader(combo: Combo, open: Boolean, count: Int) {
    val characterClass = combo.characterClass ?: return
    ListGroupHeader(classTitle(combo, count), open) { ComboClassIcon(characterClass) }
}

/** Название класса комбо и в скобках число его комбо [count]; неизвестный класс — его ключ. */
@Composable
internal fun classTitle(combo: Combo, count: Int): String =
    stringResource(Res.string.combo_class_count, combo.characterClass?.let { stringResource(it.title) } ?: combo.classKey, count)
