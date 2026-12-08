package org.valhest.lib.gametest

import net.minecraft.gametest.framework.GameTestHelper
import net.minecraft.network.chat.Component

fun <T> GameTestHelper.assertEquals(value: T, expected: T, name: String) {
    if (value != expected) {
        throw assertionException(Component.literal("$name: expected $expected, found $value"))
    }
}
