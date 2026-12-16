package com.layzen.bdotools.feature.comboassist.data.history.packet.offline

import java.io.ByteArrayOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.file.Files
import java.nio.file.Path
import java.util.zip.GZIPOutputStream
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class OfflinePcapTest {
    @Test
    fun recordsRetainDirectionAndNewConnectionsDoNotInheritSequence() {
        val capture = syntheticPcap(listOf(
            tcpPacket(5001, incoming = false, sequence = 10, flags = 0x02),
            tcpPacket(5001, incoming = true, sequence = 20, flags = 0x12, data = "first"),
            tcpPacket(5002, incoming = true, sequence = 30, data = "second"),
            tcpPacket(5001, incoming = false, sequence = 11, data = "outgoing"),
            tcpPacket(5001, incoming = false, sequence = 90, flags = 0x02),
            tcpPacket(5001, incoming = true, sequence = 80, data = "reconnect"),
        ))
        withCapture(capture) { path ->
            val payloads = mutableListOf<PcapPayload>()
            val report = readPcap(path, onPayload = payloads::add)
            assertEquals(6, report.records)
            assertEquals(3, report.sessions)
            assertEquals(listOf(1, 2, 1, 3), payloads.map { it.session })
            assertEquals(listOf(true, true, false, true), payloads.map { it.incoming })
            assertEquals(listOf(21L, 30L, 11L, 80L), payloads.map { it.sequence })
            assertEquals(listOf(3L, 6L, 9L, 15L), payloads.map { it.elapsedMs })
            assertEquals(listOf("first", "second", "outgoing", "reconnect"), payloads.map { it.bytes.decodeToString() })
        }
    }

    @Test
    fun gzipAndUncompressedCapturesYieldTheSamePayloadAndDigest() {
        val capture = syntheticPcap(listOf(tcpPacket(5001, incoming = true, sequence = 20, data = "payload")))
        val compressed = ByteArrayOutputStream()
        GZIPOutputStream(compressed).use { it.write(capture) }
        withCapture(capture) { rawPath ->
            withCapture(compressed.toByteArray()) { gzipPath ->
                val raw = mutableListOf<PcapPayload>()
                val gzip = mutableListOf<PcapPayload>()
                assertEquals(readPcap(rawPath, onPayload = raw::add), readPcap(gzipPath, onPayload = gzip::add))
                assertContentEquals(raw.single().bytes, gzip.single().bytes)
            }
        }
    }

    @Test
    fun corruptAndPhysicallyTruncatedFilesFailParsing() {
        val capture = syntheticPcap(listOf(tcpPacket(5001, incoming = true, sequence = 20, data = "payload")))
        val invalidMagic = capture.copyOf().apply { this[0] = 0 }
        val badOriginalLength = capture.copyOf().apply {
            ByteBuffer.wrap(this).order(ByteOrder.LITTLE_ENDIAN).putInt(36, 1)
        }
        for (invalid in listOf(invalidMagic, badOriginalLength, capture.copyOf(30), capture.copyOf(capture.size - 1))) {
            withCapture(invalid) { path -> assertFailsWith<IllegalArgumentException> { readPcap(path) {} } }
        }
    }

    @Test
    fun snapshotTruncationIsCountedWithoutPassingPartialBytesToDecoder() {
        val complete = tcpPacket(5001, incoming = true, sequence = 20, data = "payload")
        val capture = syntheticPcap(listOf(complete.copyOf(complete.size - 1)), originalSizes = listOf(complete.size))
        withCapture(capture) { path ->
            val report = readPcap(path) { error("Truncated record reached the TCP parser") }
            assertEquals(1, report.records)
            assertEquals(1, report.truncatedPackets)
        }
    }

    private fun withCapture(bytes: ByteArray, block: (Path) -> Unit) {
        val path = Files.createTempFile("offline-pcap-test", ".pcap")
        try {
            Files.write(path, bytes)
            block(path)
        } finally {
            Files.deleteIfExists(path)
        }
    }

    private fun tcpPacket(
        clientPort: Int,
        incoming: Boolean,
        sequence: Int,
        flags: Int = 0x10,
        data: String = "",
    ) = syntheticTcp(clientPort, incoming, sequence, flags, data.encodeToByteArray())
}
