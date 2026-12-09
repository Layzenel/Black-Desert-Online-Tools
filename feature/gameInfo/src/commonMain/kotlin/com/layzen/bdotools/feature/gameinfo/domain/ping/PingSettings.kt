package com.layzen.bdotools.feature.gameinfo.domain.ping

import com.layzen.bdotools.feature.gameinfo.domain.grid.GridStep

/**
 * Как показывать сведения об игре поверх неё: пинг и FPS (одно окно) и сетку на весь экран.
 *
 * @property shown показывать пинг
 * @property fpsShown показывать FPS справа от пинга; действует, только пока программа запущена от администратора
 * @property scale размер в процентах
 * @property opacity непрозрачность в процентах
 * @property gridShown показывать сетку на весь экран игры
 * @property gridStep шаг линий сетки
 * @property gridOpacity непрозрачность сетки в процентах
 * @property timeShown показывать время ПК справа от пинга и FPS
 * @property gameTimeShown показывать текущие день или ночь в игре и минуты до смены
 * @property separate показатели в собственных перемещаемых окнах
 * @property vertical располагать показатели общей панели вертикально
 */
data class PingSettings(
    val shown: Boolean = false,
    val scale: Int = 100,
    val opacity: Int = 100,
    val fpsShown: Boolean = false,
    val gridShown: Boolean = false,
    val gridStep: GridStep = GridStep.Medium,
    val gridOpacity: Int = 100,
    val timeShown: Boolean = false,
    val gameTimeShown: Boolean = false,
    val separate: Set<InfoMetric> = emptySet(),
    val vertical: Boolean = false,
)
