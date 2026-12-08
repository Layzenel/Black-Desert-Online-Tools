package com.layzen.bdotools.feature.gameinfo.domain.time

import kotlin.time.Instant

/**
 * Текущая фаза игрового цикла.
 *
 * @property isNight сейчас идёт ночь
 * @property secondsLeft секунды до смены фазы, округлённые вверх
 */
internal data class GameDayCycle(val isNight: Boolean, val secondsLeft: Int) {
    companion object {
        private const val SECONDS_PER_MINUTE = 60
        private const val CYCLE_MINUTES = 240
        private const val NIGHT_MINUTES = 40
        private const val MOSCOW_OFFSET_MINUTES = 180
        private const val FIRST_NIGHT_MINUTE = 2 * 60 + 40

        /** Фаза по расписанию МСК (UTC+3) для абсолютного момента [now]. */
        fun at(now: Instant): GameDayCycle {
            val cycleSeconds = CYCLE_MINUTES * SECONDS_PER_MINUTE
            val offsetSeconds = (MOSCOW_OFFSET_MINUTES - FIRST_NIGHT_MINUTE) * SECONDS_PER_MINUTE
            val cycleSecond = (now.epochSeconds + offsetSeconds).mod(cycleSeconds.toLong()).toInt()
            val nightSeconds = NIGHT_MINUTES * SECONDS_PER_MINUTE
            val isNight = cycleSecond < nightSeconds
            val phaseEnd = if (isNight) nightSeconds else cycleSeconds
            return GameDayCycle(isNight, phaseEnd - cycleSecond)
        }
    }
}
