package com.layzen.bdotools.feature.comboassist.data.history.packet

import java.nio.ByteBuffer
import java.nio.ByteOrder

/** Один входящий TCP-поток. Потеря байтов требует синхронизации кадров, но не смены персонажа. */
internal class PacketSkillDecoder(private val player: PlayerActorLock = PlayerActorLock()) {
    private var next: Long? = null
    private var tail = byteArrayOf()
    private var aligned = false

    fun feed(sequence: Long, payload: ByteArray): List<Int> {
        val delta = (sequence - (next ?: sequence)).toInt()
        if (delta <= -payload.size) return emptyList()
        if (delta > 0) {
            aligned = false
            tail = byteArrayOf()
            player.clearEvidence()
        }
        next = sequence + payload.size
        val bytes = tail + if (delta < 0) payload.copyOfRange(-delta, payload.size) else payload
        val input = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN)
        val skills = mutableListOf<Int>()
        var offset = 0
        while (offset + HEADER <= bytes.size) {
            val size = input.u16(offset)
            val opcode = input.u16(offset + 3)
            if (size < HEADER || input.get(offset + 2).toInt() != 0) aligned = false
            if (!aligned && !knownHeader(size, opcode, input.get(offset + 2))) {
                offset++
                continue
            }
            if (offset + size > bytes.size) break
            aligned = true
            readFrame(input, offset, size, opcode)?.let(skills::add)
            offset += size
        }
        tail = bytes.copyOfRange(offset, bytes.size)
        return skills
    }

    private fun knownHeader(size: Int, opcode: Int, flag: Byte) =
        flag.toInt() == 0 && (size == 70 && opcode == MOVEMENT ||
            size == 42 && opcode == POSITION || size == 46 && opcode == RESOURCE ||
            size == 161 && opcode == ACTION)

    // В записи Striker один и тот же actor встречается в личных обновлениях позиции и ресурса.
    // Действия 0x163e приходят также для соседей. Не выбираем актёра по первому увиденному умению.
    private fun readFrame(input: ByteBuffer, start: Int, size: Int, opcode: Int): Int? {
        when {
            opcode == MOVEMENT && size == 70 -> player.observe(input.getInt(start + 50), "movement")
            opcode == POSITION && size == 42 -> player.observe(input.getInt(start + 13), "position")
            opcode == RESOURCE && size == 46 -> player.observe(input.getInt(start + 13), "resource")
            opcode == ACTION && size == 161 -> {
                val skill = input.u16(start + 110)
                if (skill > 0 && player.accept(input.getInt(start + 24), skill, input.u16(start + 108))) return skill
            }
        }
        return null
    }

    private fun ByteBuffer.u16(offset: Int) = getShort(offset).toInt() and 0xffff

    private companion object {
        const val HEADER = 5
        const val MOVEMENT = 0x1aa4
        const val POSITION = 0x0cc8
        const val RESOURCE = 0x1222
        const val ACTION = 0x163e
    }
}
