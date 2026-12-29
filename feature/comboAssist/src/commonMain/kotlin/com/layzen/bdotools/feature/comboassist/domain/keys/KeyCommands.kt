package com.layzen.bdotools.feature.comboassist.domain.keys

/**
 * Шаг из [steps], который подтверждает нажатие действия [pressed], пока зажаты [held] (вместе с [pressed]):
 * вариант команды содержит [pressed] и весь зажат. Шаг, которого ждут сейчас, важнее следующего за ним, а из
 * подходящих — самый точный вариант (W + ЛКМ точнее ЛКМ). Если два разных умения подходят одинаково — `null`:
 * угадывать нельзя.
 */
fun matchKeyStep(steps: List<KeyStep>, pressed: String, held: Set<String>): KeyStep? =
    best(steps.mapNotNull { step -> step.variants.filter { pressed in it && held.containsAll(it) }.maxOfOrNull { it.size }?.let { step to it } })

/**
 * Шаг из [steps], который ждут сейчас и чья команда целиком зажата ([held]): пока игрок держит клавишу, игра сама
 * применяет умения на неё подряд (зажатая ЛКМ — три умения). Самый точный вариант; два разных умения поровну — `null`.
 */
fun matchHeldStep(steps: List<KeyStep>, held: Set<String>): KeyStep? =
    best(steps.filter { it.after == null }.mapNotNull { step -> step.variants.filter { held.containsAll(it) }.maxOfOrNull { it.size }?.let { step to it } })

/** Лучший из подходящих шагов [matches] (шаг и размер подошедшего варианта): ждут сейчас, самый точный; ничья — `null`. */
private fun best(matches: List<Pair<KeyStep, Int>>): KeyStep? {
    val hits = matches.sortedWith(compareBy({ it.first.after != null }, { -it.second }))
    val best = hits.firstOrNull() ?: return null
    val tie = hits.drop(1).any { (step, size) ->
        step.after == best.first.after && size == best.second && step.skillNo != best.first.skillNo
    }
    return if (tie) null else best.first
}
