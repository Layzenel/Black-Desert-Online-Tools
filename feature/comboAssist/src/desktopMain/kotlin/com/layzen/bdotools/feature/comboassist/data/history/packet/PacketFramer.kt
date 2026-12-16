package com.layzen.bdotools.feature.comboassist.data.history.packet

/** Кадр и номер непрерывного участка потока, пригодный для сброса частичных свидетельств. */
internal data class FramedMessage(val bytes: ByteArray, val opcode: Int, val continuity: Long)

/** Результат обработки сегмента. Счётчики ограничены одним входящим сегментом. */
internal data class FramedBatch(
    val frames: List<FramedMessage> = emptyList(),
    val inputBytes: Int = 0,
    val gaps: Int = 0,
    val resyncs: Int = 0,
    val invalidHeaders: Int = 0,
    val discardedBytes: Int = 0,
    val headerCandidates: Int = 0,
)

/** Собирает непрерывный TCP-поток и выделяет кадры по заданному заголовку. */
internal class PacketFramer(
    private val format: FrameFormat,
    private val anchors: Set<FrameKey>,
    startsAligned: Boolean = false,
    private val actionAnchors: Set<FrameKey> = emptySet(),
) {
    private var next: Long? = null
    private var tail = byteArrayOf()
    private var aligned = startsAligned
    private var continuity = 0L

    /** Число байтов, ожидающих продолжения в следующем сегменте. */
    val bufferedBytes: Int get() = tail.size

    /** Удаляет перекрытие и повторы, обрабатывает один IPv4 TCP-сегмент. */
    fun feed(sequence: Long, payload: ByteArray): FramedBatch {
        require(payload.size <= 65535) { "TCP segment exceeds IPv4 length limit" }
        val delta = (sequence - (next ?: sequence)).toInt()
        if (payload.isEmpty() || delta <= -payload.size) return FramedBatch()
        val gap = delta > 0
        if (gap) {
            loseAlignment()
            tail = byteArrayOf()
        }
        next = sequence + payload.size
        val overlap = if (delta < 0) -delta else 0
        val inputBytes = payload.size - overlap
        val bytes = tail.copyOf(tail.size + inputBytes)
        payload.copyInto(bytes, tail.size, overlap)
        return frame(bytes, inputBytes, if (gap) 1 else 0)
    }

    private fun frame(bytes: ByteArray, inputBytes: Int, gaps: Int): FramedBatch {
        val frames = mutableListOf<FramedMessage>()
        var resyncs = 0
        var invalid = 0
        var discarded = 0
        var candidates = 0
        var offset = 0
        while (offset <= bytes.size - format.headerSize) {
            val size = frameSize(bytes, offset)
            if (size == null && aligned) {
                invalid++
                loseAlignment()
            }
            val opcode = if (size != null) format.opcode.read(bytes, offset).toInt() else 0
            val anchor = if (!aligned && size != null) FrameKey(size, opcode) else null
            if (anchor != null) candidates++
            if (size == null || (!aligned && anchor !in anchors)) {
                discarded++
                offset++
                continue
            }
            val end = offset + size
            if (end > bytes.size) break
            // После потери границы одного совпадения заголовка action недостаточно.
            if (anchor in actionAnchors) {
                if (end > bytes.size - format.headerSize) break
                if (frameSize(bytes, end) == null) {
                    discarded++
                    offset++
                    continue
                }
            }
            if (!aligned) resyncs++
            aligned = true
            frames.add(FramedMessage(bytes.copyOfRange(offset, end), opcode, continuity))
            offset = end
        }
        tail = bytes.copyOfRange(offset, bytes.size)
        return FramedBatch(frames, inputBytes, gaps, resyncs, invalid, discarded, candidates)
    }

    private fun frameSize(bytes: ByteArray, offset: Int): Int? {
        if (format.guard.read(bytes, offset) != format.guardValue) return null
        val size = format.length.read(bytes, offset)
        return if (size in format.headerSize.toLong()..format.maxFrameSize.toLong()) size.toInt() else null
    }

    private fun loseAlignment() {
        aligned = false
        continuity++
    }
}
