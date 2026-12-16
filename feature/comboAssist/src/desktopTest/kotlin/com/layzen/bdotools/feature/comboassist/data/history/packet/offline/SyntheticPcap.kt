package com.layzen.bdotools.feature.comboassist.data.history.packet.offline

import java.nio.ByteBuffer
import java.nio.ByteOrder

internal fun syntheticPcap(
    packets: List<ByteArray>,
    elapsedMs: List<Int> = packets.indices.map { it * 3 },
    originalSizes: List<Int> = packets.map { it.size },
): ByteArray {
    val output = ByteBuffer.allocate(24 + packets.sumOf { 16 + it.size }).order(ByteOrder.LITTLE_ENDIAN)
    output.putInt(0xa1b2c3d4.toInt()).putShort(2).putShort(4)
    output.putInt(0).putInt(0).putInt(65535).putInt(101)
    packets.forEachIndexed { index, packet ->
        val timestamp = elapsedMs[index]
        output.putInt(100 + timestamp / 1000).putInt(timestamp % 1000 * 1000)
        output.putInt(packet.size).putInt(originalSizes[index]).put(packet)
    }
    return output.array()
}

internal fun syntheticTcp(
    clientPort: Int,
    incoming: Boolean,
    sequence: Int,
    flags: Int = 0x10,
    payload: ByteArray = byteArrayOf(),
): ByteArray {
    val network = ByteBuffer.allocate(40 + payload.size)
    network.put(0, 0x45).putShort(2, network.capacity().toShort()).put(9, 6)
    val server = 0xc0000201.toInt()
    val client = 0xc0000202.toInt()
    network.putInt(12, if (incoming) server else client).putInt(16, if (incoming) client else server)
    network.putShort(20, if (incoming) 8889 else clientPort.toShort())
    network.putShort(22, if (incoming) clientPort.toShort() else 8889)
    network.putInt(24, sequence).put(32, 0x50).put(33, flags.toByte())
    network.position(40)
    network.put(payload)
    return network.array()
}
