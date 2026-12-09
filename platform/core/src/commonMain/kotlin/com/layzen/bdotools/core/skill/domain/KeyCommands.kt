package com.layzen.bdotools.core.skill.domain

private val KEY_BIND = Regex("""\{KeyBind:(\w+)\}""")
private val ALTERNATIVE = Regex("""\s+(?:or|или)\s+""")

/** Часть команды о том, что делает клавиша во время умения: «Hold {KeyBind:Attack2} to fire continuously». */
private val PURPOSE = Regex("""\}(?:</span>)?\s+to\s""")

/**
 * Варианты клавиш команды навыка [command]: каждая строка и каждая её часть через «or»/«или» — отдельный вариант,
 * в нём действия, зажатые вместе («{KeyBind:Dash} + {KeyBind:Attack1}» → `Dash`, `Attack1`). Условия строки
 * («после навыка …») не разбираются: когда умение можно жать, решает трекер. Строки без клавиш пропускаются.
 */
fun keyVariants(command: String): List<Set<String>> {
    val parts = command.split('\n').flatMap { line -> line.split(ALTERNATIVE) }
    fun variants(of: List<String>) = of.map { part -> KEY_BIND.findAll(part).map { it.groupValues[1] }.toSet() }.filter { it.isNotEmpty() }.distinct()
    // «Hold {RMB} to fire continuously» — что делать уже во время умения, а не как его начать (у 7984 Агента
    // это «просто ПКМ», которой начинается и умение перед ним); если других вариантов нет — оставить и её
    return variants(parts.filterNot { PURPOSE.containsMatchIn(it) }).ifEmpty { variants(parts) }
}

/** Строка команды с разметкой клавиш для действий [actions], зажатых вместе: «{KeyBind:Dash} + {KeyBind:Attack1}». */
fun keyVariantLine(actions: Set<String>): String = actions.joinToString(" + ") { "{KeyBind:$it}" }
