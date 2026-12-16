package com.layzen.bdotools.feature.comboassist.data.history.packet

import com.layzen.bdotools.feature.comboassist.data.history.packet.offline.readPcap
import java.nio.file.Files
import java.nio.file.Path
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.TestTimeSource
import org.junit.Assume.assumeTrue

class PacketSkillReplayTest {
    @Test
    fun strikerLoopPveBothBranches() {
        val path = System.getenv("BDO_COMBO_PCAP").orEmpty()
        assumeTrue("Set BDO_COMBO_PCAP to the Striker Loop PVE recording",
            path.isNotBlank() && Files.isRegularFile(Path.of(path)))
        val skills = replay(Path.of(path))
        assertEquals(
            listOf(
                2481, 2482, 5338,
                5348, 2553, 2554, 2549, 2550, 5356, 3035, 3036, 2490, 5372,
                5348, 2553, 2554, 2549, 2550, 5357, 5358, 4042, 5361, 5359,
            ),
            skills,
        )
    }

    private fun replay(path: Path): List<Int> = buildList {
        val decoders = mutableMapOf<Int, PacketSkillDecoder>()
        val time = TestTimeSource()
        var elapsedMs = 0L
        readPcap(path) { payload ->
            if (!payload.incoming) return@readPcap
            time += (payload.elapsedMs - elapsedMs).coerceAtLeast(0L).milliseconds
            elapsedMs = maxOf(elapsedMs, payload.elapsedMs)
            val decoder = decoders.getOrPut(payload.session) { PacketSkillDecoder(PlayerActorLock(time)) }
            addAll(decoder.feed(payload.sequence, payload.bytes))
        }
    }
}
