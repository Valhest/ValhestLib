package org.valhest.lib.gametest

import net.fabricmc.fabric.api.gametest.v1.GameTest
import net.minecraft.ChatFormatting
import net.minecraft.gametest.framework.GameTestHelper
import net.minecraft.network.chat.TextColor
import net.minecraft.network.chat.contents.TranslatableContents
import org.valhest.lib.extensions.bold
import org.valhest.lib.extensions.color
import org.valhest.lib.extensions.hours
import org.valhest.lib.extensions.italic
import org.valhest.lib.extensions.minutes
import org.valhest.lib.extensions.plus
import org.valhest.lib.extensions.seconds
import org.valhest.lib.extensions.text
import org.valhest.lib.extensions.ticksToSeconds
import org.valhest.lib.extensions.translated
import org.valhest.lib.extensions.underlined

class ExtensionTests {

    @GameTest
    fun textHelpers(helper: GameTestHelper) {
        val title = "Valhest".text().color(ChatFormatting.GOLD).bold().italic().underlined()
        helper.assertEquals(title.string, "Valhest", "literal text")
        helper.assertTrue(title.style.isBold, "bold style")
        helper.assertTrue(title.style.isItalic, "italic style")
        helper.assertTrue(title.style.isUnderlined, "underlined style")
        helper.assertEquals(title.style.color, TextColor.fromLegacyFormat(ChatFormatting.GOLD), "text color")
        helper.assertEquals((title + " Lib".text()).string, "Valhest Lib", "joined components")

        val coloredTitle = "Valhest".text().color(0xFF5500)
        helper.assertEquals(coloredTitle.style.color, TextColor.fromRgb(0xFF5500), "rgb text color")

        val joined = title + " Lib"
        helper.assertEquals(joined.string, "Valhest Lib", "joined text")
        helper.assertEquals(title.string, "Valhest", "plus does not change the first one")

        val key = "block.minecraft.stone".translated().contents as TranslatableContents
        helper.assertEquals(key.key, "block.minecraft.stone", "translation key")

        val withArgs = "x".translated("a", 1).contents as TranslatableContents
        helper.assertEquals(withArgs.args.size, 2, "translation args")

        helper.succeed()
    }

    @GameTest
    fun timeConvertsToTicks(helper: GameTestHelper) {
        helper.assertEquals(5.seconds, 100, "seconds")
        helper.assertEquals(2.minutes, 2400, "minutes")
        helper.assertEquals(1.hours, 72000, "hours")
        helper.assertEquals(0.33.seconds, 7, "fractional seconds rounded to int")
        helper.assertEquals(0.5.seconds, 10, "fractional seconds")
        helper.assertEquals(0.5.minutes, 600, "fractional minutes")
        helper.assertEquals(0.5.hours, 36000, "fractional hours")
        helper.assertEquals(50.ticksToSeconds, 2.5f, "ticks to seconds")

        helper.succeed()
    }

}
