package org.valhest.lib.gametest

import net.fabricmc.fabric.api.gametest.v1.GameTest
import net.minecraft.gametest.framework.GameTestHelper
import org.valhest.lib.extensions.hours
import org.valhest.lib.extensions.minutes
import org.valhest.lib.extensions.seconds
import org.valhest.lib.extensions.ticksToSeconds

class ExtensionTests {

    @GameTest
    fun timeConvertsToTicks(helper: GameTestHelper) {
        helper.assertValueEqual(5.seconds, 100, "seconds")
        helper.assertValueEqual(2.minutes, 2400, "minutes")
        helper.assertValueEqual(1.hours, 72000, "hours")
        helper.assertValueEqual(0.33.seconds, 7, "fractional seconds rounded to int")
        helper.assertValueEqual(0.5.seconds, 10, "fractional seconds")
        helper.assertValueEqual(0.5.minutes, 600, "fractional minutes")
        helper.assertValueEqual(0.5.hours, 36000, "fractional hours")
        helper.assertValueEqual(50.ticksToSeconds, 2.5f, "ticks to seconds")
        helper.succeed()
    }

}
