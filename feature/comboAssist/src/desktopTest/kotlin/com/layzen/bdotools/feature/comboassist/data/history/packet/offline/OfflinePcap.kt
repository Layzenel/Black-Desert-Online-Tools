package com.layzen.bdotools.feature.comboassist.data.history.packet.offline

import com.layzen.bdotools.feature.comboassist.data.history.packet.readGameSegment
import java.io.InputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.file.Files
import java.nio.file.Path
import java.security.DigestInputStream
import java.security.MessageDigest
import java.util.zip.GZIPInputStream

/** Обезличенный номер TCP-сеанса, направление, время от первого пакета, sequence и локальный payload. */
internal data class PcapPayload(
    val session: Int,
    val incoming: Boolean,
    val elapsedMs: Long,
    val sequence: Long,
    val bytes: ByteArray,
)

/** Сводка чтения записи. Хеш содержимого нужен только для проверки независимости выборок. */
internal data class PcapSummary(
    val records: Int,
    val truncatedPackets: Int,
    val sessions: Int,
    val durationMs: Long,
    val contentDigest: List<Byte>,
)

/** Читает classic PCAP из обычного или gzip-файла, разделяя IPv4 TCP-потоки и их направления. */
internal fun readPcap(path: Path, serverPort: Int = 8889, onPayload: (PcapPayload) -> Unit): PcapSummary {
    require(serverPort in 1..65535) { "Invalid server port" }
    return Files.newInputStream(path).buffered().use { file ->
        file.mark(2)
        val gzip = file.read() == 0x1f && file.read() == 0x8b
        file.reset()
        val decoded = if (gzip) GZIPInputStream(file) else file
        val digest = MessageDigest.getInstance("SHA-256")
        DigestInputStream(decoded, digest).use { input -> readRecords(input, serverPort, onPayload, digest) }
    }
}

private fun readRecords(
    input: InputStream,
    serverPort: Int,
    onPayload: (PcapPayload) -> Unit,
    digest: MessageDigest,
): PcapSummary {
    val header = input.exact(24, "PCAP header")
    val magic = ByteBuffer.wrap(header).int
    val little = magic == 0xd4c3b2a1.toInt() || magic == 0x4d3cb2a1
    val nanos = magic == 0xa1b23c4d.toInt() || magic == 0x4d3cb2a1
    require(little || nanos || magic == 0xa1b2c3d4.toInt()) { "Unsupported PCAP magic" }
    val order = if (little) ByteOrder.LITTLE_ENDIAN else ByteOrder.BIG_ENDIAN
    val global = ByteBuffer.wrap(header).order(order)
    val snapLength = global.getInt(16)
    val link = global.getInt(20)
    require(global.getShort(4).toInt() == 2 && global.getShort(6).toInt() == 4) { "Unsupported PCAP version" }
    require(snapLength in 1..262144 && link in listOf(1, 101, 228)) { "Unsupported PCAP link type or snap length" }

    val sessions = TcpSessions(serverPort, onPayload)
    var firstMs: Long? = null
    var records = 0
    var truncatedPackets = 0
    var durationMs = 0L
    while (true) {
        val recordBytes = input.readNBytes(16)
        if (recordBytes.isEmpty()) break
        require(recordBytes.size == 16) { "Truncated PCAP record header" }
        val record = ByteBuffer.wrap(recordBytes).order(order)
        val seconds = record.int.toLong() and 0xffffffffL
        val fraction = record.int
        val fractionLimit = if (nanos) 1_000_000_000 else 1_000_000
        require(fraction in 0 until fractionLimit) { "Invalid PCAP timestamp" }
        val timestamp = seconds * 1000 + fraction / (fractionLimit / 1000)
        val elapsed = timestamp - (firstMs ?: timestamp.also { firstMs = it })
        durationMs = maxOf(durationMs, elapsed)
        val captured = record.int
        val original = record.int.toLong() and 0xffffffffL
        require(captured in 0..snapLength && captured.toLong() <= original) { "Invalid PCAP record length" }
        val bytes = input.exact(captured, "PCAP record payload")
        records++
        if (captured.toLong() != original) {
            truncatedPackets++
            continue
        }
        val ip = if (link == 1) ethernetIpv4(bytes) else bytes
        if (ip != null) sessions.read(ip, elapsed)
    }
    return PcapSummary(records, truncatedPackets, sessions.count, durationMs, digest.digest().toList())
}

private fun InputStream.exact(size: Int, part: String): ByteArray =
    readNBytes(size).also { require(it.size == size) { "Truncated $part" } }

private fun ethernetIpv4(bytes: ByteArray): ByteArray? {
    if (bytes.size < 14) return null
    val ethernet = ByteBuffer.wrap(bytes)
    var header = 14
    var type = ethernet.getShort(12).toInt() and 0xffff
    while (type == 0x8100 || type == 0x88a8) {
        if (bytes.size < header + 4) return null
        type = ethernet.getShort(header + 2).toInt() and 0xffff
        header += 4
    }
    return if (type == 0x0800) bytes.copyOfRange(header, bytes.size) else null
}

/** Адреса и порты используются только в памяти для выделения соединений. */
private class TcpSessions(
    private val serverPort: Int,
    private val onPayload: (PcapPayload) -> Unit,
) {
    private data class Connection(val server: Int, val client: Int, val clientPort: Int)
    private data class Session(val ordinal: Int, val syn: Int?, var reset: Boolean = false)

    private val current = mutableMapOf<Connection, Session>()
    var count = 0
        private set

    fun read(ip: ByteArray, elapsed: Long) {
        if (ip.size < 40 || ip[0].toInt() ushr 4 != 4 || ip[9].toInt() != 6) return
        val data = ByteBuffer.wrap(ip)
        if (data.getShort(6).toInt() and 0x3fff != 0) return
        val start = (ip[0].toInt() and 15) * 4
        val end = data.getShort(2).toInt() and 0xffff
        if (start < 20 || end > ip.size || start + 20 > end) return
        val source = data.getShort(start).toInt() and 0xffff
        val destination = data.getShort(start + 2).toInt() and 0xffff
        if ((source == serverPort) == (destination == serverPort)) return
        val incoming = source == serverPort
        val connection = if (incoming) {
            Connection(data.getInt(12), data.getInt(16), destination)
        } else {
            Connection(data.getInt(16), data.getInt(12), source)
        }
        val flags = ip[start + 13].toInt() and 0xff
        val syn = if (!incoming && flags and 0x12 == 0x02) data.getInt(start + 4) else null
        val previous = current[connection]
        val session = if (previous == null || syn != null && (previous.syn != syn || previous.reset)) {
            Session(++count, syn).also { current[connection] = it }
        } else {
            previous
        }
        if (flags and 0x04 != 0) session.reset = true
        readGameSegment(ip) { sequence, payload ->
            val startSequence = if (flags and 0x02 != 0) (sequence + 1) and 0xffffffffL else sequence
            onPayload(PcapPayload(session.ordinal, incoming, elapsed, startSequence, payload))
        }
    }
}
