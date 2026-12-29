package com.layzen.bdotools.feature.comboassist.data.history

import com.layzen.bdotools.feature.comboassist.domain.history.HistoryTrackingArea
import java.awt.image.BufferedImage

/**
 * Читает только разрешённую область истории; смена области начинает распознавание с чистого кадра.
 *
 * @property match сравнение иконок навыков
 * @property log журнал неудачных и успешных совпадений
 * @property capture захват выбранного прямоугольника
 * @property geometryForArea преобразование долей экрана в пиксели
 */
internal class HistoryFrameReader(
    private val match: (BufferedImage) -> IconMatch,
    private val log: WatchLog,
    private val capture: (HistoryGeometry) -> BufferedImage,
    private val geometryForArea: (HistoryTrackingArea) -> HistoryGeometry = { HistoryGeometry.forArea(it) },
) {
    private var area: HistoryTrackingArea? = null
    private var geometry: HistoryGeometry? = null
    private var lines = HistoryLines()
    private var iconChange = HistoryIconChange()
    private var miss: Pair<IconMatch, BufferedImage>? = null

    /** Умение нового применения или `null`; без [nextArea] ни захвата, ни сравнения иконок нет. */
    fun read(nextArea: HistoryTrackingArea?, now: Long): Int? {
        if (area != nextArea) reset(nextArea, now)
        val geometry = geometry ?: return null
        val frame = capture(geometry)
        val bottom = geometry.textPixels(frame, geometry.bottomBand) > geometry.minTextPixels
        val middle = geometry.textPixels(frame, geometry.middleBand) > geometry.minTextPixels
        return when (val step = lines.onFrame(bottom, middle, now)) {
            is HistoryLines.Step.Try -> tryRead(geometry, frame, step.shift, now)
            HistoryLines.Step.GaveUp -> { reportMiss(now); null }
            HistoryLines.Step.Idle -> {
                val match = match(geometry.icon(frame))
                iconChange.onFrame(match.skillNo.takeIf { match.accepted })?.also {
                    lines.openedByIcon(now)
                    log.line(now, "line found by icon change: skill $it score %.1f second %.1f".format(match.score, match.second))
                }
            }
        }
    }

    private fun reset(nextArea: HistoryTrackingArea?, now: Long) {
        area = nextArea
        geometry = nextArea?.let(geometryForArea)
        lines = HistoryLines()
        iconChange = HistoryIconChange()
        miss = null
        log.line(now, geometry?.let { "history area: $it" } ?: "history tracking disabled")
    }

    private fun tryRead(geometry: HistoryGeometry, frame: BufferedImage, shift: Boolean, now: Long): Int? {
        val icon = geometry.icon(frame)
        val match = match(icon)
        if (shift) log.line(now, "line opened by shift")
        if (match.accepted) {
            lines.recognized()
            iconChange.recognized(match.skillNo!!)
            miss = null
            log.line(now, "skill ${match.skillNo} score %.1f second %.1f".format(match.score, match.second))
            return match.skillNo
        }
        if (match.score < (miss?.first?.score ?: Double.MAX_VALUE)) miss = match to icon
        return null
    }

    private fun reportMiss(now: Long) {
        val best = miss
        log.line(now, "not recognized" + (best?.first?.let {
            ", best ${it.skillNo} score %.1f second %.1f".format(it.score, it.second)
        } ?: ""))
        best?.let { log.miss(now, it.second) }
        miss = null
    }
}
