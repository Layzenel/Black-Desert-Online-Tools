package com.layzen.bdotools.feature.comboassist.data.history.packet

import java.nio.ByteBuffer

/** PktMon может отдать Ethernet или IP на туннеле. Повторно проверяем направление и оба конца TCP. */
internal fun incomingGameIp(frame: ByteArray, game: GameConnection): ByteArray? {
    if (frame.size < 40) return null
    val data = ByteBuffer.wrap(frame)
    val start = when {
        data.getShort(12).toInt() == 0x0800 && frame[14].toInt() ushr 4 == 4 -> 14
        frame[0].toInt() ushr 4 == 4 -> 0
        else -> return null
    }
    val tcp = start + (frame[start].toInt() and 15) * 4
    if (tcp < start + 20 || tcp + 20 > frame.size || frame[start + 9].toInt() != 6) return null
    if (data.getShort(tcp).toInt() != 8889 || data.getShort(tcp + 2) != game.localPort.toShort()) return null
    if (data.getInt(start + 12) != ByteBuffer.wrap(game.server.address).int ||
        data.getInt(start + 16) != ByteBuffer.wrap(game.local.address).int) return null
    return if (start == 0) frame else frame.copyOfRange(start, frame.size)
}
