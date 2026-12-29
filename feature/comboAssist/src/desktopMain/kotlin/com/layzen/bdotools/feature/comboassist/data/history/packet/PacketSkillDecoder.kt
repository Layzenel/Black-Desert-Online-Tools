package com.layzen.bdotools.feature.comboassist.data.history.packet

import kotlin.time.TimeMark

/** Декодирует действия локального персонажа в одном входящем TCP-соединении. */
internal class PacketSkillDecoder(
    private val player: PlayerActorLock = PlayerActorLock(),
    private val profile: ProtocolProfile? = ProtocolProfiles.legacy,
    startsAligned: Boolean = false,
    private val canDeferAction: () -> Boolean = { true },
) {
    private data class DeferredAction(val actor: Int, val skill: Int, val deadline: TimeMark)

    private val framer = profile?.let {
        val actions = it.rules.filter { rule -> rule.kind == MessageKind.ACTION }
            .mapTo(mutableSetOf()) { rule -> FrameKey(rule.size, rule.opcode) }
        PacketFramer(it.framing, it.keys, startsAligned, actions)
    }
    private val health = ProtocolHealth(profile)
    private var continuity = 0L
    private var deferredAction: DeferredAction? = null

    /** Обрабатывает очередной TCP-сегмент и возвращает подтверждённые умения в порядке получения. */
    fun feed(sequence: Long, payload: ByteArray): List<Int> {
        if (profile == null || framer == null) return emptyList()
        val batch = framer.feed(sequence, payload)
        if (batch.gaps > 0) clearEvidence()
        if (deferredAction?.deadline?.hasPassedNow() == true) discardDeferredAction()
        val rules = batch.frames.map { profile.rule(it.bytes.size, it.opcode) }
        var unknown = 0
        var mismatches = 0
        for ((index, frame) in batch.frames.withIndex()) {
            if (rules[index] != null) continue
            if (profile.expectsFixedSize(frame.opcode)) mismatches++ else unknown++
        }
        val wasPermitted = health.permitsEvents
        health.record(batch, unknown, mismatches, hasActor = player.id != null)
        if (!wasPermitted || !health.permitsEvents) {
            clearEvidence()
            for (rule in rules) if (rule?.kind == MessageKind.ACTION) health.action(false)
            return emptyList()
        }
        return buildList {
            for ((index, frame) in batch.frames.withIndex()) {
                if (frame.continuity != continuity) {
                    clearEvidence()
                    continuity = frame.continuity
                }
                val rule = rules[index]
                if (rule != null) readFrame(frame.bytes, rule)?.let(::add)
            }
        }
    }

    /** Текущее состояние и агрегаты этого соединения. */
    fun diagnostics(): ProtocolReport = health.report(player.id != null)

    /** Состояние этого соединения для контроля выдачи умений. */
    val status: ProtocolStatus get() = health.status(player.id != null)

    /** Декодер подтвердил персонажа и прошёл проверку кадрирования для автовыбора. */
    val readyForSelection: Boolean get() = status == ProtocolStatus.HEALTHY && health.hasCleanAlignment

    /** Номер непрерывного участка для проверки отложенного действия при выборе профиля. */
    val streamGeneration: Long get() = continuity

    private fun readFrame(bytes: ByteArray, rule: MessageRule): Int? {
        val actor = rule.actor.read(bytes).toInt()
        if (rule.kind != MessageKind.ACTION) {
            player.observe(actor, rule)
            health.actorObserved()
            return resolveDeferredAction()
        }
        val skill = checkNotNull(rule.skill).read(bytes)
        val flag = checkNotNull(rule.flag).read(bytes)
        val validSkill = skill in 1..Int.MAX_VALUE.toLong()
        if (validSkill && flag == rule.flagValue && deferredAction == null) {
            val deadline = player.confirmationDeadline(actor)
            if (deadline != null && canDeferAction()) {
                deferredAction = DeferredAction(actor, skill.toInt(), deadline)
                return null
            }
        }
        val accepted = validSkill && player.accept(actor, skill.toInt(), flag, rule.flagValue)
        health.action(accepted)
        return if (accepted) skill.toInt() else null
    }

    private fun resolveDeferredAction(): Int? {
        val action = deferredAction ?: return null
        val confirmedActor = player.id ?: return null
        deferredAction = null
        val accepted = action.actor == confirmedActor && !action.deadline.hasPassedNow()
        health.action(accepted)
        return if (accepted) action.skill else null
    }

    private fun clearEvidence() {
        player.clearEvidence()
        discardDeferredAction()
    }

    private fun discardDeferredAction() {
        if (deferredAction != null) health.action(false)
        deferredAction = null
    }
}
