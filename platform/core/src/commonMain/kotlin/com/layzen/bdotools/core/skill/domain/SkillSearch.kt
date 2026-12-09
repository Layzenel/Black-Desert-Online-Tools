package com.layzen.bdotools.core.skill.domain

/** Поиск по имени или подписям клавиш; записанная команда совпадает с вариантом целиком. */
class SkillSearch(
    query: String,
    private val recordedActions: Set<String> = emptySet(),
    private val keyLabel: (String) -> String,
    aliases: String = "",
) {
    private val text = query.trim()
    private val words = text.lowercase().split(' ', '+').filter { it.isNotBlank() }
    private val aliases = aliases.split(';').mapNotNull { entry ->
        val pair = entry.split('=').takeIf { it.size == 2 } ?: return@mapNotNull null
        pair[0].trim().lowercase() to pair[1].split(',').map { it.trim().lowercase() }.filter { it.isNotEmpty() }
    }.toMap()

    /** Подходит ли имя [name] или один из вариантов активации [variants]. */
    fun matches(name: String, variants: List<Set<String>>): Boolean {
        if (recordedActions.isNotEmpty()) return recordedActions in variants
        if (text.isEmpty() || name.contains(text, ignoreCase = true)) return true
        return words.isNotEmpty() && variants.any { variant ->
            val labels = variant.flatMap { action ->
                val label = keyLabel(action).lowercase()
                listOf(label) + aliases[label].orEmpty()
            }
            words.all { word -> labels.any { it.startsWith(word) } }
        }
    }
}
