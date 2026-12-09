package com.layzen.bdotools.feature.comboassist.domain.settings

/**
 * Настройки окон поверх игры.
 *
 * @property slotTooltips показывать тултип умения, когда курсор задержался над слотом перезарядки
 * @property comboScale размер оверлея комбо в процентах от обычного
 * @property comboOpacity непрозрачность оверлея комбо в процентах: 100 — непрозрачный
 * @property schemaShown вместе с трекером показывать отдельное окно со схемой комбо
 * @property schemaShields показывать щиты защиты на умениях схемы
 * @property schemaControls показывать значки контролей на умениях схемы
 * @property schemaKeys под каждым умением схемы показывать, какими клавишами оно применяется
 * @property slotShields показывать на слотах перезарядки щиты защиты умения в PvP: устойчивость, защита спереди, неуязвимость
 * @property slotControls показывать под иконкой слота перезарядки значки контролей умения в PvP
 * @property trackerNoticeSeen игрок уже прочитал, как работает трекер: окно с объяснением при первом открытии больше не показывается
 * @property resetSeconds сколько секунд можно не жать умения комбо и филлеры (сверх ожидания перезарядки) — потом комбо начинается сначала
 */
data class OverlaySettings(
    val slotTooltips: Boolean = true,
    val comboScale: Int = 100,
    val comboOpacity: Int = 100,
    val schemaShown: Boolean = false,
    val schemaKeys: Boolean = false,
    val slotShields: Boolean = false,
    val slotControls: Boolean = false,
    val trackerNoticeSeen: Boolean = false,
    val resetSeconds: Int = DEFAULT_RESET_SECONDS,
    val schemaShields: Boolean = false,
    val schemaControls: Boolean = false,
) {
    private companion object {
        /** Как было до настройки: [com.layzen.bdotools.feature.comboassist.domain.tracker.TrackerSettings.idleMs]. */
        const val DEFAULT_RESET_SECONDS = 5
    }
}
