package com.layzen.bdotools.feature.comboassist.presentation.ui.sidebar

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import com.layzen.bdotools.core.game.CharacterClass
import com.layzen.bdotools.feature.comboassist.presentation.ui.ComboDimens
import com.layzen.bdotools.feature.comboassist.resources.Res
import com.layzen.bdotools.feature.comboassist.resources.combo_class_search
import com.layzen.bdotools.uikit.components.DropdownSelect
import com.layzen.bdotools.uikit.icons.icon
import com.layzen.bdotools.uikit.icons.title
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/**
 * Класс комбо: поиск закреплён в самом выпадающем списке.
 * Пока список открыт, набор с клавиатуры попадает в это же поле.
 * [selected] — выбранный класс, [onSelect] — выбор другого, [tint] — цвет иконок классов.
 */
@Composable
internal fun ClassSelect(selected: CharacterClass, onSelect: (CharacterClass) -> Unit, tint: ColorFilter) {
    DropdownSelect(
        selected, CharacterClass.entries, onSelect, { stringResource(it.title) }, Modifier.fillMaxWidth(),
        icon = { Image(painterResource(it.icon), null, Modifier.size(ComboDimens.paletteIcon), colorFilter = tint) },
        searchPlaceholder = stringResource(Res.string.combo_class_search),
    )
}
