package com.layzen.bdotools.feature.comboassist.data.history.packet

import kotlin.time.TimeSource

/** Один персонаж на одном соединении. Подтверждённый ID живёт до закрытия наблюдателя. */
internal class PlayerActorLock(
    private val clock: TimeSource = TimeSource.Monotonic,
    private val report: (String) -> Unit = {},
) {
    var id: Int? = null
        private set

    private var movement: Int? = null
    private var confirmation: Int? = null
    private var confirmationType = ""
    private var movementAt = clock.markNow()
    private var confirmationAt = clock.markNow()

    fun observe(actor: Int, kind: String) {
        if (id != null || !valid(actor)) return
        if (kind == "movement") {
            movement = actor
            movementAt = clock.markNow()
        } else {
            confirmation = actor
            confirmationAt = clock.markNow()
            confirmationType = kind
        }
        if (movementAt.elapsedNow().inWholeMilliseconds > 2000 ||
            confirmationAt.elapsedNow().inWholeMilliseconds > 2000) return
        if (movement == actor && confirmation == actor) {
            id = actor
            report("actor locked=${actor.hexActor()} reason=movement+$confirmationType")
        }
    }

    /** Разрыв TCP-последовательности сбрасывает только неполные свидетельства. */
    fun clearEvidence() {
        movement = null
        confirmation = null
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
