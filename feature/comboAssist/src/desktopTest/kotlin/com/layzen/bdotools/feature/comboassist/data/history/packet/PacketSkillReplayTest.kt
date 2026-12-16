package com.layzen.bdotools.feature.comboassist.data.history.packet

import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.zip.GZIPInputStream
import kotlin.test.Test
import kotlin.test.assertEquals
import org.junit.Assume.assumeTrue

class PacketSkillReplayTest {
    @Test
    fun strikerLoopPveBothBranches() {
        val path = System.getenv("BDO_COMBO_PCAP").orEmpty()
        assumeTrue("Set BDO_COMBO_PCAP to the Striker Loop PVE .pcap.gz recording", path.isNotBlank())
        val skills = GZIPInputStream(File(path).inputStream()).use { replay(it) }
        assertEquals(
            listOf(
                2481, 2482, 5338,
                5348, 2553, 2554, 2549, 2550, 5356, 3035, 3036, 2490, 5372,
                5348, 2553, 2554, 2549, 2550, 5357, 5358, 4042, 5361, 5359,
            ),
            skills,
        )
    }

    private fun replay(input: GZIPInputStream): List<Int> {
        val header = ByteBuffer.wrap(input.readNBytes(24)).order(ByteOrder.LITTLE_ENDIAN)
        assertEquals(0xA1B2C3D4.toInt(), header.getInt(0))
        assertEquals(101, header.getInt(20)) // LINKTYPE_RAW
        val decoder = PacketSkillDecoder()
        val skills = mutableListOf<Int>()
        while (true) {
            val record = input.readNBytes(16)
            if (record.isEmpty()) break
            assertEquals(16, record.size)
            val size = ByteBuffer.wrap(record).order(ByteOrder.LITTLE_ENDIAN).getInt(8)
            require(size in 20..65535)
            val packet = input.readNBytes(size)
            assertEquals(size, packet.size)
            skills += decodeIncoming(decoder, packet)
        }
        return skills
    }

    private fun decodeIncoming(decoder: PacketSkillDecoder, packet: ByteArray): List<Int> {
        val ip = ByteBuffer.wrap(packet)
        if (ip.get(0).toInt() shr 4 != 4 || ip.get(9).toInt() != 6) return emptyList()
        val tcp = (ip.get(0).toInt() and 15) * 4
        if (ip.getShort(tcp).toInt() != 8889) return emptyList()
        return buildList {
            readGameSegment(packet) { sequence, payload -> addAll(decoder.feed(sequence, payload)) }
        }
    }
}
