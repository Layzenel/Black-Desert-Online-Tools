package com.layzen.bdotools.feature.comboassist.presentation.ui.sidebar

import androidx.compose.runtime.Composable
import com.layzen.bdotools.composable.skill.rememberKeyLabel
import com.layzen.bdotools.core.skill.domain.KeyBindings
import com.layzen.bdotools.core.skill.domain.SkillSearch
import com.layzen.bdotools.feature.comboassist.presentation.state.SkillItem
import com.layzen.bdotools.feature.comboassist.resources.Res
import com.layzen.bdotools.feature.comboassist.resources.combo_key_aliases
import com.layzen.bdotools.feature.comboassist.resources.combo_names_language
import org.jetbrains.compose.resources.stringResource

/**
 * Поиск умения по строке [query]: по названию или по клавишам активации («shift лкм», «W+C»). Клавиши — те же
 * подписи, что в тултипе, и их другие написания языка интерфейса («шифт», «lmb», «ку»); каждое слово
 * запроса должно быть началом одной из клавиш одного сочетания. [recordedActions] сверяются с командой целиком.
 */
@Composable
internal fun rememberSkillSearch(query: String, recordedActions: Set<String> = emptySet()): (SkillItem) -> Boolean {
    val language = stringResource(Res.string.combo_names_language)
    val keyLabel = rememberKeyLabel(KeyBindings.Default)
    val search = SkillSearch(
        query, recordedActions, keyLabel, stringResource(Res.string.combo_key_aliases),
    )
    return { item -> search.matches(item.skill.name(language), item.traits?.keyVariants.orEmpty()) }
}
