package com.layzen.bdotools.feature.comboassist.domain.combo

/** Комбо по классам: классы — в порядке их первого комбо в списке, внутри класса — порядок списка. */
fun List<Combo>.groupedByClass(): List<Combo> = groupBy { it.classKey }.values.flatten()

/**
 * Переставляет класс номер [from] на место класса [to] (номера — в порядке [groupedByClass]): комбо класса едут
 * вместе, порядок внутри класса не меняется. Результат уже сгруппирован по классам.
 */
fun List<Combo>.withClassGroupMoved(from: Int, to: Int): List<Combo> {
    val groups = groupBy { it.classKey }.values.toMutableList()
    if (from !in groups.indices || to !in groups.indices) return this
    groups.add(to, groups.removeAt(from))
    return groups.flatten()
}
