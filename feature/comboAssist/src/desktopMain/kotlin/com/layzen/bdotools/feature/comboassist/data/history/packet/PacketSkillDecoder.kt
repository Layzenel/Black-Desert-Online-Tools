package com.layzen.bdotools.feature.comboassist.data.history.packet

/** Декодирует действия локального персонажа в одном входящем TCP-соединении. */
internal class PacketSkillDecoder(
    private val player: PlayerActorLock = PlayerActorLock(),
    private val profile: ProtocolProfile? = ProtocolProfiles.legacy,
    startsAligned: Boolean = false,
) {
    private val framer = profile?.let {
        val actions = it.rules.filter { rule -> rule.kind == MessageKind.ACTION }
            .mapTo(mutableSetOf()) { rule -> FrameKey(rule.size, rule.opcode) }
        PacketFramer(it.framing, it.keys, startsAligned, actions)
    }
    private val health = ProtocolHealth(profile)
    private var continuity = 0L

    /** Обрабатывает очередной TCP-сегмент и возвращает подтверждённые умения в порядке получения. */
    fun feed(sequence: Long, payload: ByteArray): List<Int> {
        if (profile == null || framer == null) return emptyList()
        val batch = framer.feed(sequence, payload)
        if (batch.gaps > 0) player.clearEvidence()
        val rules = batch.frames.map { profile.rule(it.bytes.size, it.opcode) }
        var unknown = 0
        var mismatches = 0
        for ((index, frame) in batch.frames.withIndex()) {
            if (rules[index] != null) continue
            if (profile.knowsOpcode(frame.opcode)) mismatches++ else unknown++
        }
        val wasPermitted = health.permitsEvents
        health.record(batch, unknown, mismatches)
        if (!wasPermitted || !health.permitsEvents) {
            player.clearEvidence()
            for (rule in rules) if (rule?.kind == MessageKind.ACTION) health.action(false)
            return emptyList()
        }
        return buildList {
            for ((index, frame) in batch.frames.withIndex()) {
                if (frame.continuity != continuity) {
                    player.clearEvidence()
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

    private fun readFrame(bytes: ByteArray, rule: MessageRule): Int? {
        val actor = rule.actor.read(bytes).toInt()
        if (rule.kind != MessageKind.ACTION) {
            player.observe(actor, rule.kind.name.lowercase())
            health.actorObserved()
            return null
        }
        val skill = checkNotNull(rule.skill).read(bytes)
        val flag = checkNotNull(rule.flag).read(bytes)
        val accepted = skill in 1..Int.MAX_VALUE.toLong() &&
            player.accept(actor, skill.toInt(), flag, rule.flagValue)
        health.action(accepted)
        return if (accepted) skill.toInt() else null
    }
}
