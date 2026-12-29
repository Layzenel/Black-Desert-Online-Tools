package com.layzen.bdotools.feature.comboassist.data.history.packet

import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.TimeMark
import kotlin.time.TimeSource

/** Один персонаж на одном соединении. Подтверждённый ID живёт до закрытия наблюдателя. */
internal class PlayerActorLock(
    private val clock: TimeSource = TimeSource.Monotonic,
    private val report: (String) -> Unit = {},
) {
    var id: Int? = null
        private set

    private data class Observation(
        val kind: MessageKind,
        val opcode: Int,
        val timestamp: TimeMark,
        val pairedMovementOpcodes: Set<Int>,
    ) {
        fun recent(): Boolean = timestamp.elapsedNow().inWholeMilliseconds <= 2000
    }

    private val movements = linkedMapOf<Int, List<Observation>>()
    private val confirmations = linkedMapOf<Int, List<Observation>>()

    /** Сопоставляет недавние сигналы для одного актёра из разных семейств сообщений. */
    fun observe(actor: Int, rule: MessageRule) = observe(actor, rule.kind, rule.opcode, rule.pairedMovementOpcodes)

    internal fun observe(actor: Int, kind: MessageKind, opcode: Int, pairedMovementOpcodes: Set<Int> = emptySet()) {
        if (id != null || !valid(actor)) return
        val isMovement = kind == MessageKind.MOVEMENT
        val supporting = (if (isMovement) confirmations else movements)[actor]?.firstOrNull {
            val movementOpcode = if (isMovement) opcode else it.opcode
            val allowed = if (isMovement) it.pairedMovementOpcodes else pairedMovementOpcodes
            it.opcode != opcode && it.recent() && (allowed.isEmpty() || movementOpcode in allowed)
        }
        if (supporting == null) {
            val observations = if (isMovement) movements else confirmations
            val previous = observations.remove(actor).orEmpty().filter {
                it.recent() && (it.opcode != opcode || it.pairedMovementOpcodes != pairedMovementOpcodes)
            }
            if (observations.size >= 128) observations.remove(observations.keys.first())
            observations[actor] = listOf(Observation(kind, opcode, clock.markNow(), pairedMovementOpcodes)) + previous
            return
        }
        val confirmationType = if (isMovement) supporting.kind else kind
        val movementOpcode = if (isMovement) opcode else supporting.opcode
        val confirmationOpcode = if (isMovement) supporting.opcode else opcode
        id = actor
        clearEvidence()
        report("actor locked=${actor.hexActor()} reason=movement+${confirmationType.name.lowercase()} " +
            "movementOpcode=$movementOpcode confirmationOpcode=$confirmationOpcode")
    }

    /** Разрыв TCP-последовательности сбрасывает только неполные свидетельства. */
    fun clearEvidence() {
        movements.clear()
        confirmations.clear()
    }

    /** Срок ожидания второго сигнала для уже наблюдавшегося актёра. */
    fun confirmationDeadline(actor: Int): TimeMark? {
        if (id != null || !valid(actor)) return null
        val hasEvidence = movements[actor].orEmpty().any { it.recent() } ||
            confirmations[actor].orEmpty().any { it.recent() }
        return if (hasEvidence) clock.markNow() + 100.milliseconds else null
    }

    /** Проверяет действие по правилу схемы и ранее подтверждённому ID. */
    fun accept(actor: Int, skill: Int, flag: Long, expectedFlag: Long = 1): Boolean {
        val reason = when {
            flag != expectedFlag -> "action flag=$flag"
            !valid(actor) -> "invalid actor"
            id == null -> "awaiting actor confirmation"
            id != actor -> "different actor, locked=${id?.hexActor()}"
            else -> return true
        }
        report("skill $skill actor=${actor.hexActor()} rejected: $reason")
        return false
    }

    private fun valid(actor: Int) = actor != 0 && actor != -1 && actor != -1024
}

internal fun Int.hexActor() = "0x" + toUInt().toString(16).uppercase().padStart(8, '0')
