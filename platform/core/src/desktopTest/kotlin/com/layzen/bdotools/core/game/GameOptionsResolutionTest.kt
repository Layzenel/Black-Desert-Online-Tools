package com.layzen.bdotools.core.game

import java.nio.file.Files
import kotlin.io.path.writeText
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class GameOptionsResolutionTest {
    @Test
    fun readsClientResolutionAndRejectsMissingOrInvalidOptions() {
        val folder = Files.createTempDirectory("bdo-resolution")
        try {
            assertNull(readGameOptionsResolution(folder))

            val options = folder.resolve("GameOption.txt")
            options.writeText("\uFEFFwidth = 2560\r\nheight = 1440\r\n")
            assertEquals(2560 to 1440, readGameOptionsResolution(folder))

            options.writeText("width = 2560\r\nheight = 0\r\n")
            assertNull(readGameOptionsResolution(folder))
        } finally {
            folder.toFile().deleteRecursively()
        }
    }
}
