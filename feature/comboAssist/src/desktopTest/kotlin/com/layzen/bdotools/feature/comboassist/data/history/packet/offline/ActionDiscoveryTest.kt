package com.layzen.bdotools.feature.comboassist.data.history.packet.offline

import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.file.Files
import kotlin.test.Test
import kotlin.test.assertContains
import org.junit.Rule
import org.junit.rules.TemporaryFolder

class ActionDiscoveryTest {
    @get:Rule
    val temporary = TemporaryFolder()
    private val reference = listOf(11, 23, 34, 45, 56, 67, 78, 89)

    @Test
    fun discoversShiftedFieldsAndChecksRemainingSteps() {
        for (offset in listOf(9, 37)) {
            val actions = listOf(0, 11, 23, 34, 99, 45, 56, 67, 78, 89)
            val result = discover(actions.map { frame(offset, it) })
            assertContains(result, "flag=${offset - 2} skill=$offset")
            assertContains(result, "loops=1")
        }
        assertContains(discover((listOf(0) + reference.take(6)).map { frame(9, it) }), "loops=0")
    }

    @Test
    fun rejectsAmbiguousIncompleteAndInconsistentData() {
        val actions = listOf(0) + reference
        val ambiguous = actions.map { frame(9, it) + frame(37, it) }
        assertContains(discover(ambiguous), "candidates=2 undecided")
        assertContains(discover(ambiguous, gap = true), "incomplete framing")
        val inconsistent = actions.map { frame(9, it, flag = 1) }
        assertContains(discover(inconsistent), "candidates=0 undecided")
    }

    private fun discover(frames: List<ByteArray>, gap: Boolean = false): String {
        var sequence = 0
        val packets = frames.mapIndexed { index, frame ->
            if (gap && index == 1) sequence++
            syntheticTcp(49000, true, sequence, payload = frame).also { sequence += frame.size }
        }
        val file = Files.write(temporary.newFile().toPath(), syntheticPcap(packets))
        return protocolCommand(listOf("discover", file.toString(), reference.joinToString(",")))
    }

    private fun frame(offset: Int, skill: Int, flag: Int = if (skill == 0) 0 else 1): ByteArray =
        ByteBuffer.allocate(48).order(ByteOrder.LITTLE_ENDIAN).apply {
            putShort(0, 48)
            putShort(3, (1000 + offset).toShort())
            putShort(offset - 2, flag.toShort())
            putShort(offset, skill.toShort())
        }.array()
}
