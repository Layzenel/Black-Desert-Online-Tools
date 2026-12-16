package com.layzen.bdotools.feature.comboassist.data.history.packet

import com.sun.jna.Memory
import java.net.InetAddress
import java.nio.ByteBuffer
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertNull

class PktMonCaptureTest {
    @Test
    fun timeComesFromMetadataAndNeverFromTcpData() {
        Memory(80).use { buffer ->
            val timestamp = 1797426000000L
            for (size in listOf(40L, 48L)) {
                buffer.clear()
                buffer.setLong(size - 8, (timestamp + 11644473600000L) * 10000)
                assertEquals(timestamp, captureTimeMs(buffer, 0, size))
            }
            assertNull(captureTimeMs(buffer, 0, 32))
        }
    }

    @Test
    fun acceptsOnlyIncomingGameConnectionOnTunnelAndEthernet() {
        val game = GameConnection(InetAddress.getByName("192.0.2.1"), 61000, InetAddress.getByName("192.0.2.2"), 1)
        val ip = ByteBuffer.allocate(42).apply {
            put(0, 0x45)
            put(9, 6)
            position(12)
            put(game.server.address)
            put(game.local.address)
            putShort(8889)
            putShort(game.localPort.toShort())
        }.array()
        assertContentEquals(ip, incomingGameIp(ip, game))
        assertContentEquals(ip, incomingGameIp(ByteArray(12) + byteArrayOf(8, 0) + ip, game))
        assertNull(incomingGameIp(ip, game.copy(localPort = 61001)))
        assertNull(incomingGameIp(ip, game.copy(server = game.local)))
        assertNull(incomingGameIp(ip.copyOf(30), game))
    }
}
