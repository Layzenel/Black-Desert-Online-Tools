package com.layzen.bdotools.feature.comboassist.domain.tracker

import com.layzen.bdotools.feature.comboassist.domain.combo.Combo
import com.layzen.bdotools.feature.comboassist.domain.graph.ComboGraph
import com.layzen.bdotools.feature.comboassist.domain.graph.ComboNode
import com.layzen.bdotools.feature.comboassist.domain.skill.ComboSkills

/**
 * Следит, где игрок в комбо, по применённым умениям (тем, что вышли и попали в историю умений игры).
 *
 * Позиция меняется после допустимого следующего шага или восстановления оборванной связки. Любое применённое умение
 * обновляет свой откат и учитывается как активность.
 * Время подаётся снаружи: обрыв связки по времени и простой проверяет [tick].
 *
 * @property combo комбо
 * @property skills перезарядки и связки умений
 * @property settings темп и пороги
 */
class ComboTracker(private val combo: Combo, private val skills: ComboSkills, private val settings: TrackerSettings = TrackerSettings()) {
    /** Граф комбо. */
    val graph: ComboGraph = ComboGraph.of(combo)

    /** Подсказка по этому комбо. */
    val planner: ComboPlanner = ComboPlanner(graph, skills, settings)

    /** Где игрок сейчас. */
    val state: TrackerState = TrackerState()

    /** Игрок применил умение [skillNo] в момент [nowMs]. */
    fun onSkill(skillNo: Int, nowMs: Long): TrackerEvent {
        state.readyAt[skillNo] = nowMs + skills.cooldown(skillNo)
        state.lastUseMs = nowMs
        state.rescue?.let {
            if (!it.armed && it.entry == skillNo) {
                state.rescue = it.copy(armed = true)
                state.previousSkill = skillNo
                return TrackerEvent.Step(skillNo, rescueEntry = true)
            }
        }
        planner.candidates(state).filter { it.skillNo == skillNo }.takeIf { it.isNotEmpty() }?.let { return advance(it, skillNo, nowMs) }
        val chain = planner.expectedChain(state)?.let { breakChain(it, nowMs) }
        if (chain != null) {
            planner.candidates(state).filter { it.skillNo == skillNo }.takeIf { it.isNotEmpty() }?.let { return advance(it, skillNo, nowMs, chain) }
        }
        if (skillNo in combo.fillers || skillNo in combo.pool) return TrackerEvent.Filler(skillNo, chain)
        return TrackerEvent.Off(skillNo, chain)
    }

    /**
     * Проверка по времени: связка, продолжение которой не пришло за окно, обрывается. Комбо начинается сначала
     * после [TrackerSettings.idleMs] без умений сверх ожидания перезарядки следующего шага.
     */
    fun tick(nowMs: Long): TrackerEvent? {
        val last = state.lastUseMs ?: return null
        val chainNext = planner.expectedChain(state)
        if (chainNext != null) {
            return if (nowMs - last > settings.chainWindowMs) TrackerEvent.ChainTimeout(breakChain(chainNext, nowMs)) else null
        }
        val waitingSince = maxOf(last, state.recoveryStartedMs ?: last)
        if (!state.atStart && nowMs - idleSince(waitingSince) > settings.idleMs) { resetPosition(); return TrackerEvent.Reset(ResetReason.Idle) }
        return null
    }

    /** Простой начинается после последней активности и готовности следующего шага. */
    private fun idleSince(waitingSince: Long): Long =
        planner.predict(state, waitingSince).firstOrNull()?.atMs ?: waitingSince

    /** Начать комбо сначала. Перезарядки остаются: умения в игре не откатываются от сброса подсказки. */
    fun reset(): TrackerEvent { resetPosition(); return TrackerEvent.Reset(ResetReason.Manual) }

    private fun advance(hit: List<ComboNode>, skillNo: Int, nowMs: Long, chain: ChainRecovery? = null): TrackerEvent {
        val chosen = sameLane(hit)
        val wrapped = chosen.all { planner.startsNextPass(state, it) }
        if (wrapped) { state.pass++; state.done.clear(); state.burned.clear() }
        state.positions = chosen.map { it.id }
        remember(chosen, nowMs)
        chosen.forEach { node -> state.done += node.id; chainFrom(node).forEach { state.burned -= it.id } }
        state.forced = null; state.rescue = null
        state.previousSkill = skillNo
        state.recoveryStartedMs = null
        return TrackerEvent.Step(skillNo, wrapped, chain = chain)
    }

    /** Комбо сначала: и позиция, и очередь веток развилок. */
    private fun resetPosition() {
        state.positions = emptyList(); state.done.clear(); state.burned.clear()
        state.usedAt.clear(); state.lane = null
        state.forced = null; state.rescue = null
        state.previousSkill = null
        state.recoveryStartedMs = null
    }

    /** Связка оборвалась перед [brokenAt]: вход через другое готовое умение, повтор с запуска или пропуск — что дешевле. */
    private fun breakChain(brokenAt: ComboNode, nowMs: Long): ChainRecovery {
        val lost = chainFrom(brokenAt)
        // игрок мог быть в нескольких местах: сгорают продолжения во всех, дальше — как будто он был у [brokenAt]
        planner.expectedChains(state).forEach { start -> chainFrom(start).forEach { state.burned += it.id } }
        lost.forEach { state.burned += it.id }
        state.positions = brokenAt.previous.filter { it.id in state.positions }.map { it.id }.ifEmpty { state.positions }.take(1)
        val step = settings.stepMs
        // вход — только умением из комбо или филлером: чужое умение игроку незнакомо, а у умения другой стойки нет иконки
        val entry = skills[brokenAt.skillNo].after.firstOrNull {
            (it in graph.skills || it in combo.fillers) && !skills[it].onlyAfter && state.cooldownLeft(it, nowMs) == 0L
        }
        val launcher = launcherOf(brokenAt)
        val options = buildList {
            entry?.let { add(ChainRecovery.Rescue(brokenAt, it) to step + planner.chainWait(brokenAt, nowMs + step, state.readyAt)) }
            add(ChainRecovery.Relaunch(brokenAt, launcher) to planner.chainWait(launcher, nowMs, state.readyAt))
            add(ChainRecovery.Skip(brokenAt, lost.size) to (lost.size * step * settings.skipWeight).toLong())
        }
        val best = options.minBy { it.second }.first
        state.rescue = null
        state.forced = null
        state.previousSkill = null
        state.recoveryStartedMs = nowMs
        when (best) {
            is ChainRecovery.Rescue -> state.rescue = TrackerState.Rescue(best.entry, brokenAt.id)
            is ChainRecovery.Relaunch -> state.forced = best.launcher.id
            is ChainRecovery.Skip -> state.positions = listOf(lost.last().id)
        }
        return best
    }

    /** Из нескольких одинаковых шагов — те, что в ветке, по которой игрок шёл ([TrackerState.lane]), если такие есть. */
    private fun sameLane(nodes: List<ComboNode>): List<ComboNode> =
        if (nodes.size < 2) nodes else nodes.filter { it.isFork && it.at.lane == state.lane }.ifEmpty { nodes }

    /** Запоминает, когда прошли шаги [nodes], и ветку развилки, если шаг однозначен. */
    private fun remember(nodes: List<ComboNode>, nowMs: Long) {
        nodes.forEach { state.usedAt[it.id] = nowMs }
        nodes.singleOrNull()?.takeIf { it.isFork }?.let { state.lane = it.at.lane }
    }

    private fun chainFrom(node: ComboNode): List<ComboNode> = generateSequence(node) { it.chainNext() }.toList()

    private fun launcherOf(node: ComboNode): ComboNode {
        var cur = node
        while (cur.chain) cur = cur.previous.firstOrNull { it.next.contains(cur) } ?: break
        return cur
    }
}
