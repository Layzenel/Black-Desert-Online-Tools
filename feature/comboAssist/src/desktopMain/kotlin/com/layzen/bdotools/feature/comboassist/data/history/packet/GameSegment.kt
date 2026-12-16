package com.layzen.bdotools.feature.comboassist.data.history.packet

import java.nio.ByteBuffer

/** Извлекает данные TCP после фильтра PktMon. Фрагменты IP и усечённые пакеты пропускает целиком. */
internal fun readGameSegment(ip: ByteArray, onSegment: (Long, ByteArray) -> Unit) {
    if (ip.size < 40 || ip[0].toInt() ushr 4 != 4 || ip[9].toInt() != 6) return
    val data = ByteBuffer.wrap(ip)
    if (data.getShort(6).toInt() and 0x3fff != 0) return
    val end = data.getShort(2).toInt() and 0xffff
    val tcp = (ip[0].toInt() and 15) * 4
    if (tcp < 20 || end > ip.size || tcp + 20 > end) return
    val header = ((ip[tcp + 12].toInt() and 0xff) ushr 4) * 4
    if (header < 20 || tcp + header >= end) return
    val sequence = data.getInt(tcp + 4).toLong() and 0xffffffffL
    onSegment(sequence, ip.copyOfRange(tcp + header, end))
}
