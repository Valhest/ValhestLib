package org.valhest.lib.gametest

import net.fabricmc.fabric.api.gametest.v1.GameTest
import net.fabricmc.loader.api.FabricLoader
import net.minecraft.gametest.framework.GameTestHelper

class SmokeTests {

    @GameTest
    fun libIsLoaded(helper: GameTestHelper) {
        helper.assertTrue(FabricLoader.getInstance().isModLoaded("valhestlib"), "valhestlib is loaded")
        helper.succeed()
    }
}
