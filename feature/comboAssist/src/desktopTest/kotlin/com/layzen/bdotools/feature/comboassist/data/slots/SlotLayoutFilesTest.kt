package com.layzen.bdotools.feature.comboassist.data.slots

import java.nio.file.Files
import kotlin.io.path.createDirectories
import kotlin.io.path.writeText
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class SlotLayoutFilesTest {
    @Test
    fun readsCooldownSlotsUsingGameOptionsWhenAccountHasNoResolution() {
        val folder = Files.createTempDirectory("bdo-slot-layout")
        try {
            val account = folder.resolve("UserCache/123")
            val character = account.resolve("11/456").createDirectories()
            val accountFile = account.resolve("gamevariable.xml")
            val slot = """<UIData Index="128" IsShow="true" RelativePosX="0.4" RelativePosY="0.6"/>"""
            accountFile.writeText(slot)
            character.resolve("gamevariable.xml").writeText("""<SkillCoolTimeSlot SlotNo="0" SkillNo="5338"/>""")

            assertTrue(SlotLayoutFiles.readAll(folder, account).isEmpty())

            folder.resolve("GameOption.txt").writeText("width = 2560\r\nheight = 1440\r\n")
            val layout = SlotLayoutFiles.readAll(folder, account).getValue("456")
            assertEquals(1440, layout.resolutionHeight)
            assertEquals(listOf(CooldownSlot(5338, 0.4, 0.6)), layout.slots)

            accountFile.writeText("<Resolution Width=\"1920\" Height=\"1080\"/>\n$slot")
            assertEquals(1440, SlotLayoutFiles.readAll(folder, account).getValue("456").resolutionHeight)
            Files.delete(folder.resolve("GameOption.txt"))
            assertTrue(SlotLayoutFiles.readAll(folder, account).isEmpty())
        } finally {
            folder.toFile().deleteRecursively()
        }
    }
}
