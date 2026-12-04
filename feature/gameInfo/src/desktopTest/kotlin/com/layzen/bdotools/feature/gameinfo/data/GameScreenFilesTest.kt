package com.layzen.bdotools.feature.gameinfo.data

import java.nio.file.Files
import kotlin.io.path.createDirectories
import kotlin.io.path.div
import kotlin.io.path.writeText
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class GameScreenFilesTest {
    @Test
    fun heightIsDividedByUiScale() {
        assertEquals(1800.0, parseUiHeight("""<Resolution Width="2560" Height="1440"/><UiScale Value="0.8"/>"""))
    }

    @Test
    fun missingScaleMeansFullSize() {
        assertEquals(1080.0, parseUiHeight("""<Resolution Width="1920" Height="1080"/>"""))
    }

    @Test
    fun readsFallbackResolutionAndKeepsSelectedAccountScale() {
        val folder = Files.createTempDirectory("bdo-grid")
        try {
            val selected = (folder / "UserCache" / "123").createDirectories() / "gamevariable.xml"
            selected.writeText("""<UiScale Value="0.8"/>""")
            val other = (folder / "UserCache" / "456").createDirectories() / "gamevariable.xml"
            other.writeText("""<Resolution Width="1920" Height="1080"/><UiScale Value="1"/>""")
            (folder / "GameOption.txt").writeText("width = 2560\r\nheight = 1440\r\n")

            assertEquals(1800.0, readUiHeight(folder, "123"))
            assertEquals(1080.0, readUiHeight(folder, "456"))
        } finally {
            folder.toFile().deleteRecursively()
        }
    }

    @Test
    fun missingResolutionIsUnknown() {
        assertNull(parseUiHeight("""<UiScale Value="1"/>"""))
    }
}
